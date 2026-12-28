package io.github.djguiaume.coffeetime

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

/** The coffees and settings, in the same JSON as the website keeps in the browser. The page, the widget and the reminders all use this one copy. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("coffeetime", Context.MODE_PRIVATE)

    var json: String
        get() = prefs.getString(KEY, null) ?: "{}"
        set(value) { prefs.edit().putString(KEY, value).commit() }

    val today: Day get() = read(parse(), LocalDateTime.now())
    val cup: String get() = parse().optString("cup").takeIf { it in CUPS } ?: CUPS[0]

    var reminders: Boolean
        get() = parse().optBoolean("reminders", true)
        set(on) { json = parse().put("reminders", on).toString() }

    /** Whether Android's question about notifications was already shown once. */
    var asked: Boolean
        get() = prefs.getBoolean("asked", false)
        set(value) = prefs.edit().putBoolean("asked", value).apply()

    /** Logs a coffee now. False when nothing was logged: a day off, or a second tap within a few seconds. */
    @Synchronized fun drink(): Boolean {
        val now = LocalDateTime.now()
        val since = System.currentTimeMillis() - prefs.getLong("drankAt", 0)
        if (today.resting || since in 0..DOUBLE_TAP) return false
        val root = parse()
        val days = root.optJSONObject("days") ?: JSONObject().also { root.put("days", it) }
        val key = dayOf(now).toString()
        val list = days.optJSONArray(key) ?: JSONArray().also { days.put(key, it) }
        list.put(JSONObject().put("t", minuteOf(now)).put("k", "coffee"))
        json = root.toString()
        prefs.edit().putLong("drankAt", System.currentTimeMillis()).putString("undo", "$key ${minuteOf(now)}").apply()
        return true
    }

    /** The coffee logged from outside the page can be taken back for ten minutes, as in the page. */
    val canUndo: Boolean get() = undoable() != null

    @Synchronized fun undo() {
        val (key, t) = undoable() ?: return
        val root = parse()
        val list = root.optJSONObject("days")?.optJSONArray(key)
        if (list != null) {
            val at = (list.length() - 1 downTo 0).find { list.optJSONObject(it)?.optInt("t") == t }
            if (at != null) list.remove(at)
            json = root.toString()
        }
        forgetUndo()
    }

    fun forgetUndo() = prefs.edit().remove("undo").remove("drankAt").apply()

    private fun undoable(): Pair<String, Int>? {
        if (System.currentTimeMillis() - prefs.getLong("drankAt", 0) !in 0..UNDO) return null
        val (key, t) = prefs.getString("undo", null)?.split(" ") ?: return null
        return key to t.toInt()
    }

    private fun parse() = try { JSONObject(json) } catch (e: org.json.JSONException) { JSONObject() }

    companion object {
        private const val KEY = "coffeetime.v1"
        private const val DOUBLE_TAP = 3_000L
        const val UNDO = 10 * 60_000L
        val CUPS = listOf("mug", "espresso", "takeaway", "bowl", "glass")

        fun dayOf(at: LocalDateTime): LocalDate = at.minusMinutes(Day.START.toLong()).toLocalDate()
        private fun minuteOf(at: LocalDateTime) = (at.hour * 60 + at.minute).let { if (it < Day.START) it + 1440 else it }

        fun read(root: JSONObject, at: LocalDateTime): Day {
            val date = dayOf(at)
            fun number(name: String, usual: Int) = root.optInt(name, usual).takeIf { it != 0 } ?: usual
            val list = root.optJSONObject("days")?.optJSONArray(date.toString()) ?: JSONArray()
            val lunch = number("lunch", 750)
            return Day(
                now = minuteOf(at),
                coffees = (0 until list.length()).mapNotNull { list.optJSONObject(it) }.map { Coffee(it.optInt("t", -1), it.optString("k")) }
                    .filter { it.t >= 0 && Day.knows(it.kind) },
                french = root.optString("lang").ifEmpty { Locale.getDefault().language } == "fr",
                limit = number("limit", 5),
                last = number("last", 900),
                lunch = root.optJSONObject("lunchLog")?.optInt(date.toString(), -1)?.takeIf { it >= 0 } ?: lunch,
                until = number("until", 1080),
                resting = !root.optBoolean("weekends", true) && date.dayOfWeek in listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
            )
        }
    }
}
