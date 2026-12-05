package dev.english.coach.ai

import com.anthropic.core.JsonValue
import com.anthropic.models.beta.messages.BetaTool
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import dev.english.coach.data.Flashcard
import dev.english.coach.data.Repository

/**
 * Tools the coach agent can call. They run on the phone and act on local data,
 * which is what makes the coach more than a chatbot: it can save words to your deck,
 * remember your recurring mistakes, and pull your due words into practice.
 */
class CoachTools(private val repo: Repository) {

    private val mapper = jacksonObjectMapper()

    fun definitions(): List<BetaTool> = listOf(
        tool(
            "add_flashcards",
            "Save one or more words or phrases to the learner's flashcard deck. Use this when the learner asks to " +
                "save a word, or when you introduce a valuable C1/C2 word or an overlooked meaning they clearly did not know. " +
                "Do not save words the learner already knows well.",
            mapOf(
                "cards" to mapOf(
                    "type" to "array",
                    "items" to obj(
                        mapOf(
                            "word" to str("The word or phrase, in its base form."),
                            "part_of_speech" to str("e.g. noun, verb, adjective, phrasal verb, idiom."),
                            "definition" to str("Clear, concise learner-friendly definition of the specific sense."),
                            "example" to str("One natural example sentence using this sense."),
                            "note" to str("Why it is interesting: overlooked meaning, register, collocations, common confusion. Can be empty."),
                        )
                    ),
                )
            ),
        ),
        tool(
            "save_learner_note",
            "Remember something durable about the learner: a recurring mistake, a weak area, a goal, or a preference. " +
                "Keep notes short (one sentence). Notes are shown to you in future sessions.",
            mapOf("note" to str("The note to remember.")),
        ),
        tool(
            "get_study_words",
            "Get words from the learner's deck that are due for review or were recently learned, so you can weave them " +
                "into practice (questions, conversation, writing prompts).",
            mapOf("limit" to mapOf("type" to "integer", "description" to "How many words to return (1-30).")),
        ),
    )

    /** Returns (result text, isError). Inputs are validated because tool input is streamed eagerly. */
    fun execute(name: String, input: JsonValue): Pair<String, Boolean> = try {
        run(name, input)
    } catch (e: Exception) {
        "INVALID_JSON or tool failure: ${e.message}" to true
    }

    private fun run(name: String, input: JsonValue): Pair<String, Boolean> {
        @Suppress("UNCHECKED_CAST")
        val args = input.convert(Map::class.java) as? Map<String, Any?>
            ?: return ("INVALID_JSON: tool input was not an object" to true)
        return when (name) {
            "add_flashcards" -> {
                val raw = args["cards"] as? List<*> ?: return ("Missing 'cards' array" to true)
                val cards = raw.mapNotNull { item ->
                    val m = item as? Map<*, *> ?: return@mapNotNull null
                    val word = (m["word"] as? String)?.trim().orEmpty()
                    val def = (m["definition"] as? String)?.trim().orEmpty()
                    if (word.isEmpty() || def.isEmpty()) null else Flashcard.new(
                        word = word,
                        partOfSpeech = (m["part_of_speech"] as? String).orEmpty(),
                        definition = def,
                        example = (m["example"] as? String).orEmpty(),
                        note = (m["note"] as? String).orEmpty(),
                        tag = "Coach",
                    )
                }
                if (cards.isEmpty()) return ("No valid cards (each needs word and definition)" to true)
                val added = repo.addCards(cards)
                val skipped = cards.size - added.size
                "Saved ${added.size} card(s): ${added.joinToString { it.word }}" +
                    (if (skipped > 0) ". Skipped $skipped already in the deck." else "") to false
            }
            "save_learner_note" -> {
                val note = (args["note"] as? String)?.trim().orEmpty()
                if (note.isEmpty()) return ("Empty note" to true)
                repo.addNote(note)
                "Saved note." to false
            }
            "get_study_words" -> {
                val limit = ((args["limit"] as? Number)?.toInt() ?: 10).coerceIn(1, 30)
                val words = repo.studyWords(limit)
                if (words.isEmpty()) "The deck is empty." to false
                else mapper.writeValueAsString(words.map { mapOf("word" to it.word, "definition" to it.definition) }) to false
            }
            else -> "Unknown tool: $name" to true
        }
    }

    private fun tool(name: String, description: String, props: Map<String, Any>): BetaTool =
        BetaTool.builder()
            .name(name)
            .description(description)
            .strict(true)
            .eagerInputStreaming(true)
            .inputSchema(
                BetaTool.InputSchema.builder()
                    .properties(
                        BetaTool.InputSchema.Properties.builder().apply {
                            props.forEach { (k, v) -> putAdditionalProperty(k, JsonValue.from(v)) }
                        }.build()
                    )
                    .required(props.keys.toList())
                    .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                    .build()
            )
            .build()

    private fun str(desc: String) = mapOf("type" to "string", "description" to desc)

    private fun obj(props: Map<String, Any>) = mapOf(
        "type" to "object",
        "properties" to props,
        "required" to props.keys.toList(),
        "additionalProperties" to false,
    )
}
