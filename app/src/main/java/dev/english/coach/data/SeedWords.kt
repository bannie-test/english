package dev.english.coach.data

/**
 * Starter deck. Two kinds of cards:
 *  - "Hidden meaning": common words with a second sense advanced learners tend to miss.
 *  - "C1" / "C2": genuinely useful advanced vocabulary.
 * Format: word | part of speech | definition | example | note
 */
object SeedWords {
    private val hidden = """
table|verb|(UK) To formally put forward a proposal for discussion; (US) to postpone discussing it.|The minister tabled an amendment to the bill.|Opposite meanings in British and American English — a classic source of confusion in international meetings.
sanction|verb|To officially permit or approve something (as well as to penalise).|The board refused to sanction the merger.|A "contronym": it can mean both approve and punish. Context decides.
husband|verb|To use resources carefully and economically.|The team husbanded its energy for the final push.|Nothing to do with marriage; old farming sense of "manage thriftily".
champion|verb|To publicly support or fight for a cause or person.|She has long championed the rights of migrant workers.|Very common in journalism; much more natural than "support strongly".
stomach|verb|To tolerate or accept something unpleasant (usually negative).|I can't stomach his arrogance.|Mostly used with can't / couldn't / hard to.
court|verb|To try to win someone's favour or support; to risk (danger, disaster).|The party is courting younger voters. / He is courting disaster.|"Court controversy / court disaster" are strong collocations.
harbour|verb|To keep a thought or feeling, usually negative, secretly in your mind.|He still harbours resentment towards his old boss.|Collocates with doubts, suspicions, grudges, ambitions.
wanting|adjective|Lacking, or not good enough.|The plan was found wanting when tested.|Formal. "Found wanting" = shown to be inadequate.
moot|adjective|(UK) Open to debate; (US) no longer relevant because the situation has changed.|Whether it would have worked is a moot point now.|British and American usage differ; "moot point" is the safest phrase.
quite|adverb|(UK) Fairly / to some extent — but also "completely" with extreme adjectives.|The film was quite good. / You're quite right.|"Quite good" is lukewarm in British English, but "quite right" means totally right.
presently|adverb|(Traditionally) soon, shortly; (now also) currently.|The doctor will see you presently.|Older/British "soon" meaning still common in formal and literary writing.
fell|adjective|Fierce, cruel or deadly.|The village was destroyed in one fell swoop.|Only survives in "in one fell swoop" — all at once, in a single (destructive) action.
spare|adjective|(Of a person) thin and lean; (of style) simple, without decoration.|Her prose is spare and precise.|Praise for minimalist writing or design.
fast|adjective|Firmly fixed; loyal.|The colours are fast and won't run. / They remained fast friends.|Also "hold fast", "stand fast" = stay firm. Opposite of the speed meaning, in a way.
game|adjective|Willing to try something new, difficult or risky.|"Fancy a midnight swim?" "Sure, I'm game."|Informal and very natural in conversation.
quarry|noun|An animal or person being hunted or pursued.|The detectives finally cornered their quarry.|Different word from the stone quarry, same spelling.
sound|noun|A narrow stretch of water connecting two larger bodies of water.|They sailed across the sound to the island.|Also adjective "sound" = healthy, reliable: "sound advice", "safe and sound".
egregious|adjective|Outstandingly bad; shocking.|It was an egregious abuse of power.|Originally meant "remarkably good" — the meaning flipped. Now only negative.
nonplussed|adjective|So surprised and confused that you don't know how to react.|She was nonplussed by the sudden question.|Many native speakers wrongly use it to mean "unbothered". The standard meaning is "baffled".
enormity|noun|The great wickedness or seriousness of something bad.|The enormity of the crime shocked the nation.|Careful: purists object to using it to mean just "large size" ("the enormity of the task").
fulsome|adjective|Excessively flattering, to the point of insincerity; (now also) generous, abundant.|He gave a fulsome apology that no one believed.|Ambiguous: can sound like criticism. Use with care in formal writing.
bemused|adjective|Puzzled and confused.|He looked bemused when they started speaking Portuguese.|Not the same as "amused", although it is increasingly used that way.
restive|adjective|Unable to stay still or quiet, especially because of dissatisfaction.|The crowd was growing restive as the delay continued.|Not "restful" — almost the opposite.
noisome|adjective|Having an extremely unpleasant smell; offensive.|A noisome odour rose from the drains.|Nothing to do with noise.
peruse|verb|To read something thoroughly and carefully (also used informally for "skim").|She perused the contract before signing.|Traditional meaning is careful reading; the "glance over" meaning is newer.
cleave|verb|To split apart (cleave, clove, cloven) — OR to stick closely to (cleave to).|The axe cleaved the log. / He cleaved to his principles.|Another contronym: separate vs. cling.
oversight|noun|An unintentional failure to notice — OR the responsibility of supervising.|The error was an oversight. / The committee has oversight of the budget.|Two near-opposite meanings, both very common in professional English.
dust|verb|To remove dust from — OR to sprinkle powder onto.|Dust the shelves. / Dust the cake with icing sugar.|Contronym: removing vs. adding.
temper|verb|To make something less severe or extreme; to moderate.|She tempered her criticism with praise.|Also "temper expectations". Not about anger.
buff|noun|A person who is very interested in and knowledgeable about a subject.|He's a real history buff.|Informal. Also adjective "buff" = muscular (informal).
flat|noun|(Music) a note lowered by a semitone; (UK) an apartment; (of a drink) no longer fizzy.|This lemonade has gone flat.|Also "flat refusal" = absolute, firm refusal.
board|verb|To provide or receive meals and lodging for payment.|She boards with a family near the university.|Also "boarding school", "full board" at hotels.
terrific|adjective|Extremely good; (older) extremely great in size or causing terror.|We had a terrific time.|Its root is "terror"; the positive meaning is modern.
literally|adverb|In a literal way — but now also used as an intensifier for something not literally true.|I was literally dying of laughter.|Careful writers avoid the intensifier sense in formal English.
decimate|verb|To kill or destroy a large proportion of something.|Disease decimated the population.|Originally: kill one in every ten (Roman punishment). Some still object to the broader sense.
inflammable|adjective|Easily set on fire — exactly the same as "flammable".|Warning: inflammable liquid.|The "in-" here is NOT negative. A dangerous false friend.
invaluable|adjective|Extremely useful — so valuable it cannot be measured.|Your help has been invaluable.|Not "without value"!
ravel|verb|To tangle — or to untangle.|The threads ravelled.|Contronym. "Unravel" and "ravel" can mean the same thing.
overlook|verb|To fail to notice — OR to have a view over — OR to supervise.|Our room overlooks the sea.|Three distinct senses; "overlook a mistake" can also mean deliberately ignore/forgive it.
scan|verb|To look at quickly — OR to examine very carefully.|She scanned the document for errors.|Originally meant careful analysis (e.g. of poetry); now usually "skim".
consult|verb|To ask for advice — OR (of an expert) to give advice.|He consults for several tech firms.|"Consult a doctor" vs. "she consults for companies".
anticipate|verb|To expect — AND to take action in advance because of expecting something.|We anticipated the problem and changed the design.|The second sense is more precise and more advanced.
sanguine|adjective|Optimistic, especially in a difficult situation.|She remained sanguine about the company's prospects.|Root means "blood". Old meaning: blood-red. Today almost always "hopeful".
diffident|adjective|Modest or shy because of lacking self-confidence.|He was diffident about his achievements.|Not "different". Opposite: self-assured.
""".trimIndent()

    private val c1 = """
nuance|noun|A subtle difference in meaning, expression or sound.|The translation loses many of the nuances of the original.|Verb: "nuanced" — a nuanced argument.
ubiquitous|adjective|Present, appearing or found everywhere.|Smartphones have become ubiquitous.|Noun: ubiquity.
mitigate|verb|To make something bad less severe or serious.|Measures were taken to mitigate the risks.|Don't confuse with "militate (against)" = make less likely.
exacerbate|verb|To make a problem or bad situation worse.|The drought exacerbated food shortages.|Opposite of mitigate.
alleviate|verb|To make suffering or a problem less severe.|The medicine alleviates pain.|Collocations: alleviate poverty / symptoms / pressure.
scrutinise|verb|To examine closely and thoroughly.|Every claim was scrutinised by the committee.|Noun: under scrutiny.
undermine|verb|To weaken gradually or secretly.|Constant criticism undermined her confidence.|Very common in opinion writing.
bolster|verb|To support or strengthen.|The results bolstered his argument.|bolster confidence / morale / the economy.
discrepancy|noun|A lack of agreement between facts that should be the same.|There's a discrepancy between the two reports.|Collocation: discrepancy between X and Y.
compelling|adjective|Very convincing or interesting; demanding attention.|She made a compelling case for reform.|compelling evidence / argument / reason.
contentious|adjective|Likely to cause disagreement.|Immigration remains a contentious issue.|Synonym: controversial (but more formal).
pragmatic|adjective|Dealing with things sensibly and realistically.|We need a pragmatic approach.|Noun: pragmatism.
inadvertently|adverb|Without intention; accidentally.|I inadvertently deleted the file.|More formal than "by accident".
notwithstanding|preposition|In spite of.|Notwithstanding the cost, the project went ahead.|Can follow its noun: "the cost notwithstanding".
albeit|conjunction|Although; even if.|It was a success, albeit a limited one.|Followed by an adjective/phrase, not a full clause.
hitherto|adverb|Until now or until the point in time under discussion.|A hitherto unknown species was discovered.|Formal; common in academic writing.
tentative|adjective|Not certain or fixed; hesitant.|We reached a tentative agreement.|tentative plan / steps / smile.
ambivalent|adjective|Having mixed or contradictory feelings about something.|She's ambivalent about moving abroad.|Not the same as "indifferent" (not caring).
complacent|adjective|Too satisfied with yourself, so you don't try to improve or see danger.|We can't afford to become complacent.|Noun: complacency.
convoluted|adjective|Extremely complex and difficult to follow.|The plot was too convoluted.|convoluted argument / explanation.
detrimental|adjective|Tending to cause harm.|Smoking is detrimental to your health.|detrimental to + noun.
elusive|adjective|Difficult to find, catch, achieve or remember.|Success proved elusive.|An elusive answer / goal.
inherent|adjective|Existing as a natural, permanent part of something.|There are risks inherent in any investment.|inherent in / inherent to.
meticulous|adjective|Showing great attention to detail; very careful.|He kept meticulous records.|Strong positive for professional contexts.
precarious|adjective|Not securely held; dangerously likely to fall or collapse.|The company is in a precarious financial position.|precarious balance / existence / job.
resilient|adjective|Able to recover quickly from difficulties.|Children are often remarkably resilient.|Noun: resilience.
superfluous|adjective|Unnecessary, more than is needed.|Cut any superfluous words from your essay.|Great word for writing feedback.
unprecedented|adjective|Never done or known before.|The pandemic caused unprecedented disruption.|Overused in news — still essential.
vindicate|verb|To show that someone or something was right or justified.|The new evidence vindicated her.|Noun: vindication.
leverage|verb|To use something you have to maximum advantage.|We can leverage our existing network.|Business jargon; noun also = influence/power.
""".trimIndent()

    private val c2 = """
obfuscate|verb|To make something unclear or difficult to understand, often deliberately.|The report obfuscates the real cost.|Common in criticism of politicians and bureaucracy.
equivocate|verb|To use vague language to avoid committing yourself.|When asked directly, he equivocated.|Noun: equivocation. Adjective: unequivocal (= completely clear).
perfunctory|adjective|Done quickly, with minimum effort or interest.|She gave a perfunctory nod.|a perfunctory glance / check / apology.
recalcitrant|adjective|Stubbornly uncooperative towards authority.|a recalcitrant teenager|Formal; also of things: a recalcitrant engine.
intransigent|adjective|Refusing to change your views or behaviour.|Both sides remained intransigent.|Noun: intransigence.
obsequious|adjective|Too eager to please or obey.|The waiter was almost obsequious.|Negative. Synonym: servile, fawning.
magnanimous|adjective|Generous and forgiving, especially towards a rival or less powerful person.|She was magnanimous in victory.|Noun: magnanimity.
laconic|adjective|Using very few words.|His laconic reply: "No."|Positive or neutral — dry, efficient speech.
loquacious|adjective|Talking a lot.|a loquacious host|Opposite of laconic.
ephemeral|adjective|Lasting for a very short time.|Fame on social media is ephemeral.|Synonyms: fleeting, transient.
quintessential|adjective|Representing the most perfect or typical example.|It's the quintessential English pub.|Noun: quintessence.
serendipity|noun|The occurrence of fortunate events by chance.|They met by pure serendipity.|Adjective: serendipitous.
juxtapose|verb|To place close together for contrasting effect.|The exhibition juxtaposes old and new art.|Noun: juxtaposition.
proclivity|noun|A natural tendency to do something, often something bad.|a proclivity for exaggeration|Formal; similar to propensity.
propensity|noun|A natural tendency to behave in a particular way.|a propensity to take risks|propensity to do / for something.
insidious|adjective|Proceeding gradually and subtly but with harmful effects.|the insidious spread of misinformation|Stronger than "gradual": implies hidden danger.
pernicious|adjective|Having a harmful effect, especially gradually or subtly.|the pernicious influence of corruption|Close to insidious; more about damage than stealth.
sycophant|noun|A person who flatters powerful people to gain advantage.|The CEO surrounded himself with sycophants.|Adjective: sycophantic.
acquiesce|verb|To accept something reluctantly without protest.|She acquiesced to their demands.|acquiesce in / to.
belie|verb|To give a false impression of; to contradict.|His calm manner belied his nerves.|Advanced and elegant — great in writing.
eschew|verb|To deliberately avoid using or doing something.|He eschews social media.|Formal.
exculpate|verb|To show or declare that someone is not guilty.|The evidence exculpated him.|Opposite: inculpate.
gainsay|verb|To deny or contradict (usually in negatives).|There's no gainsaying her talent.|Literary/formal.
ineffable|adjective|Too great or extreme to be expressed in words.|the ineffable beauty of the mountains|Synonym: indescribable.
inveterate|adjective|Having a long-established habit unlikely to change.|an inveterate liar / gambler|Often negative.
mercurial|adjective|Subject to sudden, unpredictable changes of mood.|a mercurial genius|From Mercury (the planet/god).
munificent|adjective|More generous than is usual or necessary.|a munificent donation|Formal; positive.
obdurate|adjective|Stubbornly refusing to change your opinion.|He remained obdurate despite the evidence.|Close to intransigent.
pellucid|adjective|Translucently clear; (of writing) easily understood.|pellucid prose|Literary praise for clear writing.
recondite|adjective|Little known; obscure and difficult to understand.|recondite academic debates|Synonym: abstruse, esoteric.
salient|adjective|Most noticeable or important.|the salient points of the report|Very useful in summaries: "the salient features".
tacit|adjective|Understood or implied without being stated.|a tacit agreement|tacit approval / consent / knowledge.
vicarious|adjective|Experienced in imagination through the feelings or actions of another person.|She took vicarious pleasure in her son's success.|"Live vicariously through someone".
zeitgeist|noun|The defining spirit or mood of a particular period.|The film captured the zeitgeist of the 1990s.|German loanword; capitalised sometimes.
""".trimIndent()

    private fun parse(block: String, tag: String): List<Flashcard> = block.lines()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val p = line.split("|").map { it.trim() }
            if (p.size < 5) null else Flashcard.new(p[0], p[1], p[2], p[3], p[4], tag)
        }

    /** Interleaved so a new learner sees a mix of card types from day one. */
    fun all(): List<Flashcard> {
        val a = parse(hidden, "Hidden meaning")
        val b = parse(c1, "C1")
        val c = parse(c2, "C2")
        val out = mutableListOf<Flashcard>()
        val n = maxOf(a.size, b.size, c.size)
        for (i in 0 until n) {
            a.getOrNull(i)?.let(out::add)
            b.getOrNull(i)?.let(out::add)
            c.getOrNull(i)?.let(out::add)
        }
        return out
    }
}
