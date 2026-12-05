package dev.english.coach.ai

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import dev.english.coach.data.Flashcard

data class ListeningExercise(
    val title: String = "",
    val script: String = "",
    val questions: List<String> = emptyList(),
    val dictation: String = "",
)

data class GeneratedCard(
    val word: String = "",
    @JsonProperty("part_of_speech") val partOfSpeech: String = "",
    val definition: String = "",
    val example: String = "",
    val note: String = "",
)

private data class CardPack(val cards: List<GeneratedCard> = emptyList())

object Exercises {
    private val mapper = jacksonObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

    fun listening(client: CoachClient, topic: String, kind: String, length: String): ListeningExercise {
        val json = client.structured(Prompts.LISTENING_SYSTEM, Prompts.listeningPrompt(topic, kind, length), Prompts.listeningSchema)
        return mapper.readValue(json)
    }

    fun cardPack(client: CoachClient, count: Int, theme: String, kind: String, exclude: List<String>): List<Flashcard> {
        val json = client.structured(Prompts.CARDS_SYSTEM, Prompts.cardsPrompt(count, theme, kind, exclude), Prompts.cardsSchema)
        val tag = if (kind.contains("hidden", ignoreCase = true) || kind.contains("overlooked", ignoreCase = true)) "Hidden meaning" else "AI"
        return mapper.readValue<CardPack>(json).cards
            .filter { it.word.isNotBlank() && it.definition.isNotBlank() }
            .map { Flashcard.new(it.word.trim(), it.partOfSpeech, it.definition, it.example, it.note, tag) }
    }

    /** Appended to the listening system prompt so the coach knows the hidden script. */
    fun listeningContext(ex: ListeningExercise): String = buildString {
        append("\n\nCURRENT EXERCISE (the learner cannot see this script unless they reveal it)\n")
        append("Title: ").append(ex.title).append("\n\nSCRIPT:\n").append(ex.script)
        append("\n\nQUESTIONS:\n")
        ex.questions.forEachIndexed { i, q -> append(i + 1).append(". ").append(q).append('\n') }
        append("\nDICTATION EXCERPT: ").append(ex.dictation)
    }
}
