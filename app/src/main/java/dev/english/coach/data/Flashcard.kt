package dev.english.coach.data

import java.time.LocalDate
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/** A flashcard with SM-2 style spaced-repetition state. Dates are epoch days. */
data class Flashcard(
    val id: String = UUID.randomUUID().toString(),
    val word: String = "",
    val partOfSpeech: String = "",
    val definition: String = "",
    val example: String = "",
    val note: String = "",
    val tag: String = "",
    val ease: Double = 2.5,
    val intervalDays: Int = 0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val due: Long = 0,
    val introduced: Boolean = false,
    val addedOn: Long = today(),
    val introducedOn: Long = -1,
) {
    val isNew: Boolean get() = !introduced

    companion object {
        fun today(): Long = LocalDate.now().toEpochDay()

        fun new(word: String, partOfSpeech: String, definition: String, example: String, note: String, tag: String) =
            Flashcard(word = word, partOfSpeech = partOfSpeech, definition = definition, example = example, note = note, tag = tag)
    }
}

enum class Grade { AGAIN, HARD, GOOD, EASY }

object Srs {
    /** Applies a review grade and returns the updated card. */
    fun review(card: Flashcard, grade: Grade, today: Long = Flashcard.today()): Flashcard {
        var ease = card.ease
        var reps = card.reps
        var lapses = card.lapses
        val interval: Int
        when (grade) {
            Grade.AGAIN -> {
                ease = max(1.3, ease - 0.2)
                reps = 0
                lapses += 1
                interval = 0 // see again today
            }
            Grade.HARD -> {
                ease = max(1.3, ease - 0.15)
                interval = if (reps == 0) 1 else max(card.intervalDays + 1, (card.intervalDays * 1.2).roundToInt())
                reps += 1
            }
            Grade.GOOD -> {
                interval = when (reps) {
                    0 -> 1
                    1 -> 3
                    else -> max(card.intervalDays + 1, (card.intervalDays * ease).roundToInt())
                }
                reps += 1
            }
            Grade.EASY -> {
                ease += 0.15
                interval = when (reps) {
                    0 -> 4
                    else -> max(card.intervalDays + 2, (card.intervalDays * ease * 1.3).roundToInt())
                }
                reps += 1
            }
        }
        return card.copy(
            ease = ease, reps = reps, lapses = lapses, intervalDays = interval,
            due = today + interval, introduced = true,
        )
    }

    /** Human-readable "next review" label for a grade button. */
    fun preview(card: Flashcard, grade: Grade): String {
        val d = review(card, grade, 0).intervalDays
        return when {
            d == 0 -> "now"
            d < 30 -> "${d}d"
            d < 365 -> "${d / 30}mo"
            else -> "${d / 365}y"
        }
    }
}
