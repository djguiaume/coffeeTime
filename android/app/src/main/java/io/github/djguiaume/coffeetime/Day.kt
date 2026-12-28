package io.github.djguiaume.coffeetime

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * What the page says about today, worked out without the page, so that the widget and the reminders work while it is closed.
 * The rules are those of src/index.html (forecast, plan, mugState and draw). PageParityTest compares the two:
 * when a rule or a sentence changes in the page, change it here too.
 *
 * Times are minutes after midnight. A day starts at 05:00, so 01:00 at night is 1500.
 */
data class Coffee(val t: Int, val kind: String)

data class Day(
    val now: Int,
    val coffees: List<Coffee>,
    val french: Boolean = false,
    val limit: Int = 5,
    val last: Int = 900,
    val lunch: Int = 750,
    val until: Int = 1080,
    val resting: Boolean = false,
) {
    private class Dip(val from: Int, var to: Int)

    private val words = if (french) FRENCH else ENGLISH
    private val cups = coffees.filter { it.kind != "decaf" }
    private val dips = dips(coffees)
    private val dip = dips.find { it.to > now }
    private val crash = dip?.takeIf { it.from < until }

    /** The coffees still needed today, soonest first. Empty until the first coffee. */
    val plan: List<Int> = if (resting) emptyList() else plan()

    val isCoffeeTime get() = plan.isNotEmpty() && plan[0] - now <= SOON

    val head: String = when {
        resting -> words.weekend
        cups.isEmpty() -> words.first
        isCoffeeTime -> words.now
        plan.isNotEmpty() -> words.next.format(clock(plan[0]))
        cups.size >= limit -> words.done.format(cups.size)
        now > last -> words.late.format(clock(last))
        else -> words.enough
    }

    /** The small sentence of the reminder. */
    val whyNow: String get() = if (crash != null && crash.from > now) words.skipIt.format(clock(crash.from)) else words.steady

    private val overLimit = cups.size > limit
    /** Over the cups a day, or over the caffeine called safe. */
    val tooMuch = overLimit || coffees.sumOf { dose(it.kind) } > SAFE
    val tally: String = when {
        resting && coffees.isEmpty() -> ""
        else -> (if (overLimit) words.over else words.tally).format(cups.size, limit)
    }
    val undo get() = words.undo
    val tap get() = if (resting) words.tapWeekend else words.tap
    val drank get() = words.drank
    val reminders get() = words.reminders

    val mood: String = mood()

    private fun mood(): String {
        val v = max(lift(now, coffees), lift(now + 45, coffees))
        val held = cups.isNotEmpty() && dips.none { it.to > now && it.from < until }
        return when {
            resting -> "weekend"
            tooMuch -> "jittery"
            v < FEEL -> "asleep"
            now in lunch + DIP_FROM..lunch + DIP_TO && cups.none { it.t >= lunch - 30 } -> "dip"
            v < FEEL * 1.6 -> "drowsy"
            held && now >= until -> "proud"
            held && plan.isEmpty() -> "set"
            else -> "awake"
        }
    }

    private fun plan(): List<Int> {
        val left = limit - cups.size
        if (cups.isEmpty() || left <= 0 || now > last) return emptyList()
        val out = mutableListOf<Int>()
        val want = toFive(lunch + DIP_FROM - 45)
        if (want in now..last && cups.none { it.t in lunch - 30..lunch + 90 }) out += want
        while (out.size < left) {
            val next = dips(coffees + out.map { Coffee(it, "coffee") }).find { d ->
                d.to > now && d.from < until &&
                    out.none { it >= (if (d.from > now) d.from - 50 else now) && it <= max(d.from, now) + 5 }
            } ?: break
            val t = min(max(toFive(next.from - 45), now), last)
            if (out.any { kotlin.math.abs(it - t) < 30 }) break
            val soon = out.indexOfFirst { it > t && it - t <= 90 }
            if (soon >= 0) out[soon] = t else out += t
        }
        return out.sorted()
    }

    private fun dips(list: List<Coffee>): List<Dip> {
        val found = mutableListOf<Dip>()
        var peak = 0.0
        var open: Dip? = null
        for (t in START..END step 5) {
            val v = lift(t, list)
            peak = max(peak, v)
            val low = peak >= FEEL && v < FEEL
            if (low && open == null) open = Dip(t, END).also { found += it }
            if (!low && open != null) {
                open.to = t
                open = null
            }
        }
        return found
    }

    /** Caffeine left in the body, in mg. */
    private fun lift(t: Int, list: List<Coffee>): Double = list.sumOf {
        val d = t - it.t
        if (d > 0) dose(it.kind) * KA / (KA - KE) * (exp(-KE * d) - exp(-KA * d)) else 0.0
    }

    companion object {
        const val START = 300
        private const val END = 1500
        private const val FEEL = 32.0
        private const val SAFE = 400
        private const val SOON = 2
        const val DIP_FROM = 60
        const val DIP_TO = 180
        private val KE = ln(2.0) / 300
        private val KA = ln(2.0) / 8.5

        fun knows(kind: String) = dose(kind) > 0
        private fun dose(kind: String) = when (kind) { "coffee" -> 65; "double" -> 130; "decaf" -> 3; else -> 0 }
        private fun toFive(t: Int) = floor(t / 5.0 + .5).toInt() * 5
        fun clock(t: Int) = "%02d:%02d".format(java.util.Locale.ROOT, t % 1440 / 60, t % 60)
    }
}

private class Words(
    val weekend: String, val first: String, val next: String, val now: String, val done: String, val late: String, val enough: String,
    val skipIt: String, val steady: String, val tally: String, val over: String, val undo: String, val tap: String, val tapWeekend: String,
    val drank: String, val reminders: String,
)

private val ENGLISH = Words(
    "Enjoy your weekend", "First coffee whenever you like", "Next coffee at %s", "Coffee time, now", "That was cup %d. Done for today",
    "No more coffee after %s", "No more coffee needed today", "Skip it and the coffee wears off around %s.", "It keeps your afternoon steady.",
    "%d of %d today", "%d of %d, over your limit", "oops, undo", "Tap the cup when you drink one", "Back on Monday", "I drank it", "Coffee reminders",
)
private val FRENCH = Words(
    "Bon week-end", "Premier café quand vous voulez", "Prochain café à %s", "C'est l'heure du café", "Tasse %d. Fini pour aujourd'hui",
    "Plus de café après %s", "Plus besoin de café aujourd'hui", "Sans lui, le café ne fait plus effet vers %s.", "Il garde votre après-midi stable.",
    "%d sur %d aujourd'hui", "%d sur %d, limite dépassée", "oups, annuler", "Touchez la tasse à chaque café", "De retour lundi", "C'est bu", "Rappels café",
)
