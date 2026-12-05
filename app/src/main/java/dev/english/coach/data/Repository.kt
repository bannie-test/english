package dev.english.coach.data

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File

data class StudyLogEntry(val day: Long = 0, val reviews: Int = 0, val practice: Int = 0)

private data class StoreFile(
    val cards: List<Flashcard> = emptyList(),
    val notes: List<String> = emptyList(),
    val log: List<StudyLogEntry> = emptyList(),
    val seeded: Boolean = false,
)

/**
 * Local, private storage: one JSON file in the app's files dir. Nothing leaves the phone
 * except what you send to Claude.
 */
class Repository(private val dir: File) {
    private val mapper = jacksonObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    private val file get() = File(dir, "store.json")
    private var state: StoreFile = load()

    @Synchronized private fun load(): StoreFile {
        val s = runCatching { if (file.exists()) mapper.readValue<StoreFile>(file) else null }.getOrNull() ?: StoreFile()
        return if (!s.seeded) s.copy(cards = s.cards + SeedWords.all().filter { seed -> s.cards.none { it.word.equals(seed.word, true) } }, seeded = true)
            .also { state = it; save() } else s
    }

    @Synchronized private fun save() {
        val tmp = File(dir, "store.json.tmp")
        mapper.writeValue(tmp, state)
        tmp.renameTo(file)
    }

    @Synchronized fun cards(): List<Flashcard> = state.cards

    @Synchronized fun notes(): List<String> = state.notes

    /** Due reviews first, then up to [newPerDay] new cards not yet introduced today. */
    @Synchronized fun reviewQueue(newPerDay: Int, today: Long = Flashcard.today()): List<Flashcard> {
        val due = state.cards.filter { it.introduced && it.due <= today }.sortedBy { it.due }
        val introducedToday = state.cards.count { it.introducedOn == today }
        val fresh = state.cards.filter { it.isNew }.take((newPerDay - introducedToday).coerceAtLeast(0))
        return due + fresh
    }

    @Synchronized fun dueCount(newPerDay: Int): Int = reviewQueue(newPerDay).size

    @Synchronized fun update(card: Flashcard) {
        state = state.copy(cards = state.cards.map { if (it.id == card.id) card else it })
        save()
    }

    @Synchronized fun introduce(card: Flashcard, grade: Grade) {
        val reviewed = Srs.review(card, grade).let { if (card.isNew) it.copy(introducedOn = Flashcard.today()) else it }
        update(reviewed)
        logActivity(reviews = 1)
    }

    /** Adds cards whose word is not already in the deck; returns the ones added. */
    @Synchronized fun addCards(cards: List<Flashcard>): List<Flashcard> {
        val existing = state.cards.map { it.word.lowercase() }.toMutableSet()
        val added = cards.filter { existing.add(it.word.lowercase()) }
        state = state.copy(cards = added + state.cards)
        save()
        return added
    }

    @Synchronized fun delete(card: Flashcard) {
        state = state.copy(cards = state.cards.filterNot { it.id == card.id })
        save()
    }

    @Synchronized fun addNote(note: String) {
        state = state.copy(notes = (state.notes + note).takeLast(40))
        save()
    }

    @Synchronized fun deleteNote(index: Int) {
        state = state.copy(notes = state.notes.filterIndexed { i, _ -> i != index })
        save()
    }

    /** Words worth practising: due soon or recently learned, mixed with hardest (most lapses). */
    @Synchronized fun studyWords(limit: Int): List<Flashcard> {
        val learned = state.cards.filter { it.introduced }
        val pool = (learned.sortedBy { it.due }.take(limit) + learned.sortedByDescending { it.lapses }.take(limit / 2))
            .distinctBy { it.id }
        return (if (pool.isEmpty()) state.cards.take(limit) else pool).take(limit)
    }

    @Synchronized fun logActivity(reviews: Int = 0, practice: Int = 0) {
        val today = Flashcard.today()
        val entry = state.log.lastOrNull()?.takeIf { it.day == today } ?: StudyLogEntry(today)
        val updated = entry.copy(reviews = entry.reviews + reviews, practice = entry.practice + practice)
        state = state.copy(log = (state.log.filterNot { it.day == today } + updated).takeLast(400))
        save()
    }

    /** Consecutive days (ending today or yesterday) with any activity. */
    @Synchronized fun streak(): Int {
        val days = state.log.filter { it.reviews + it.practice > 0 }.map { it.day }.toSet()
        var d = Flashcard.today()
        if (d !in days) d -= 1
        var n = 0
        while (d in days) { n++; d-- }
        return n
    }

    @Synchronized fun todayLog(): StudyLogEntry =
        state.log.lastOrNull()?.takeIf { it.day == Flashcard.today() } ?: StudyLogEntry(Flashcard.today())
}
