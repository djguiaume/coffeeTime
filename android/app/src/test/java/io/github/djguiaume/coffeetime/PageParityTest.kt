package io.github.djguiaume.coffeetime

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset

/** The page itself ran on these made-up days (tools/page-cases.mjs). The widget and the reminder must say the same. */
class PageParityTest {
    @Test fun saysTheSameAsThePage() {
        val cases = JSONArray(File(System.getProperty("pageCases")!!).readText())
        assert(cases.length() > 1000)
        for (i in 0 until cases.length()) {
            val case = cases.getJSONObject(i)
            val day = Store.read(case.getJSONObject("store"), LocalDateTime.ofEpochSecond(case.getLong("at") / 1000, 0, ZoneOffset.UTC))
            val about = "case $i: $day"
            assertEquals(about, case.getString("head"), day.head)
            assertEquals(about, case.getString("mood"), day.mood)
            assertEquals(about, case.getString("tally"), day.tally.substringBefore(","))
            assertEquals(about, case.getBoolean("over"), day.tooMuch)
            assertEquals(about, case.getJSONArray("plan").let { p -> List(p.length()) { n -> p.getInt(n) } }, day.plan)
            if (day.isCoffeeTime) assertEquals(about, case.getString("sub"), day.whyNow)
        }
    }
}
