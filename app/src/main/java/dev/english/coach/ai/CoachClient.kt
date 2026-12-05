package dev.english.coach.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.UnauthorizedException
import com.anthropic.errors.AnthropicIoException
import com.anthropic.errors.RateLimitException
import com.anthropic.helpers.BetaMessageAccumulator
import com.anthropic.models.beta.messages.BetaContentBlockParam
import com.anthropic.models.beta.messages.BetaJsonOutputFormat
import com.anthropic.models.beta.messages.BetaMessage
import com.anthropic.models.beta.messages.BetaMessageParam
import com.anthropic.models.beta.messages.BetaOutputConfig
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.BetaToolResultBlockParam
import com.anthropic.models.beta.messages.MessageCreateParams
import com.anthropic.core.JsonValue
import java.time.Duration

/** Models the user can choose in Settings. Opus 5.5 is the default. */
enum class CoachModel(val id: String, val label: String) {
    OPUS("claude-opus-5-5", "Claude Opus 5.5 (best)"),
    SONNET("claude-sonnet-5-5", "Claude Sonnet 5.5 (faster, cheaper)"),
    HAIKU("claude-haiku-5-5", "Claude Haiku 5.5 (fastest, cheapest)");

    companion object {
        fun fromId(id: String?): CoachModel = entries.firstOrNull { it.id == id } ?: OPUS
    }
}

class CoachException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Thin wrapper around the official Anthropic Java SDK.
 *
 * - [runTurn] streams one coach turn and runs the local tool loop (flashcards, learner notes).
 * - [structured] asks for JSON that matches a schema (used for listening scripts and card packs).
 *
 * All calls are blocking: call them from Dispatchers.IO.
 */
class CoachClient(apiKey: String, private val model: CoachModel) {

    private val client: AnthropicClient = AnthropicOkHttpClient.builder()
        .apiKey(apiKey)
        .timeout(Duration.ofMinutes(5))
        .build()

    private fun baseParams(system: String, maxTokens: Long, effort: BetaOutputConfig.Effort): MessageCreateParams.Builder {
        val b = MessageCreateParams.builder()
            .model(model.id)
            .maxTokens(maxTokens)
            .system(system)
        // Opus 5.5 / Sonnet 5.5 can decline some requests (stop_reason "refusal");
        // server-side fallbacks retry on a suitable model automatically.
        if (model != CoachModel.HAIKU) {
            b.addBeta(FALLBACK_BETA).fallbacksDefault()
        }
        return b
    }

    /**
     * Runs one user turn: streams text to [onText] (the full text of the turn so far),
     * executes any tool calls via [tools], and appends everything to [history].
     * Returns the final assistant text of the turn.
     */
    fun runTurn(
        system: String,
        history: MutableList<BetaMessageParam>,
        tools: CoachTools?,
        effort: BetaOutputConfig.Effort = BetaOutputConfig.Effort.MEDIUM,
        onText: (String) -> Unit,
    ): String {
        val turnText = StringBuilder()
        var safety = 0
        while (true) {
            if (++safety > 8) break
            val builder = baseParams(system, 32000L, effort)
                .outputConfig(BetaOutputConfig.builder().effort(effort).build())
                .messages(history)
            tools?.definitions()?.forEach { builder.addTool(it) }

            val message = streamOnce(builder.build()) { delta ->
                turnText.append(delta)
                onText(turnText.toString())
            }
            // Keep the full assistant message (thinking, tool calls, fallback blocks) unchanged.
            history.add(message.toParam())

            when (message.stopReason().orElse(null)) {
                BetaStopReason.TOOL_USE -> {
                    val results = message.content().mapNotNull { it.toolUse().orElse(null) }.map { call ->
                        val (output, isError) = tools?.execute(call.name(), call._input())
                            ?: ("No tools are available in this mode." to true)
                        BetaContentBlockParam.ofToolResult(
                            BetaToolResultBlockParam.builder()
                                .toolUseId(call.id())
                                .content(output)
                                .isError(isError)
                                .build()
                        )
                    }
                    history.add(BetaMessageParam.ofUserOfContentBlockParams(results))
                    if (turnText.isNotEmpty() && !turnText.endsWith("\n")) {
                        turnText.append("\n\n")
                        onText(turnText.toString())
                    }
                }
                BetaStopReason.PAUSE_TURN -> continue
                BetaStopReason.REFUSAL -> {
                    turnText.append("\n\n_(The model declined this request. Try rephrasing.)_")
                    onText(turnText.toString())
                    break
                }
                BetaStopReason.MAX_TOKENS -> {
                    turnText.append("\n\n_(Reply was cut off — ask me to continue.)_")
                    onText(turnText.toString())
                    break
                }
                else -> break
            }
        }
        return turnText.toString()
    }

    private fun streamOnce(params: MessageCreateParams, onDelta: (String) -> Unit): BetaMessage = guard {
        val acc = BetaMessageAccumulator.create()
        client.beta().messages().createStreaming(params).use { stream ->
            stream.stream().forEach { event ->
                acc.accumulate(event)
                event.contentBlockDelta().flatMap { it.delta().text() }.ifPresent { onDelta(it.text()) }
            }
        }
        acc.message()
    }

    /** One-shot request whose answer must match [schema] (a JSON Schema object). Returns raw JSON text. */
    fun structured(
        system: String,
        prompt: String,
        schema: Map<String, Any>,
        effort: BetaOutputConfig.Effort = BetaOutputConfig.Effort.MEDIUM,
    ): String = guard {
        val format = BetaJsonOutputFormat.builder()
            .schema(
                BetaJsonOutputFormat.Schema.builder().apply {
                    schema.forEach { (k, v) -> putAdditionalProperty(k, JsonValue.from(v)) }
                }.build()
            )
            .build()
        val params = baseParams(system, 16000L, effort)
            .outputConfig(BetaOutputConfig.builder().effort(effort).format(format).build())
            .addUserMessage(prompt)
            .build()
        val msg = client.beta().messages().create(params)
        if (msg.stopReason().orElse(null) == BetaStopReason.REFUSAL) {
            throw CoachException("The model declined this request. Try a different topic.")
        }
        msg.content().mapNotNull { it.text().orElse(null)?.text() }.joinToString("")
    }

    private inline fun <T> guard(block: () -> T): T = try {
        block()
    } catch (e: UnauthorizedException) {
        throw CoachException("API key was rejected. Check it in Settings.", e)
    } catch (e: RateLimitException) {
        throw CoachException("Rate limited by the API. Wait a moment and try again.", e)
    } catch (e: AnthropicServiceException) {
        throw CoachException("API error ${e.statusCode()}: ${e.message}", e)
    } catch (e: AnthropicIoException) {
        throw CoachException("Network problem: ${e.message}", e)
    }

    companion object {
        const val FALLBACK_BETA = "server-side-fallback-2026-07-01"
    }
}
