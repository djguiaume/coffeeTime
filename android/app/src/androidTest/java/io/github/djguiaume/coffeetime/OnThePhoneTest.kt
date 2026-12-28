package io.github.djguiaume.coffeetime

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime
import java.util.regex.Pattern

/**
 * One coffee break, the way a person does it: the page, the real home screen, the real notification.
 * tools/emulator-test.sh starts it at 12:40 on a Tuesday, with a coffee planned at 12:45.
 */
@RunWith(AndroidJUnit4::class)
class OnThePhoneTest {
    private val tools = InstrumentationRegistry.getInstrumentation()
    private val app: Context = tools.targetContext
    private val phone = UiDevice.getInstance(tools)
    private val store = Store(app)
    private var shot = 0

    private fun see(what: BySelector, seconds: Int = 15): UiObject2 {
        val found = phone.wait(Until.findObject(what), seconds * 1000L)
        if (found == null) picture("not-found")
        if (found == null) throw AssertionError("at ${store.today.now} not on screen: $what. There is: " +
            phone.findObjects(By.text(Pattern.compile(".+"))).mapNotNull { runCatching { it.text }.getOrNull() } + " Store: ${store.json}")
        return found
    }
    private fun picture(name: String) {
        Thread.sleep(700)
        val out = tools.uiAutomation.executeShellCommand("screencap -p /data/local/tmp/shots/%02d-%s.png".format(++shot, name))
        ParcelFileDescriptor.AutoCloseInputStream(out).use { it.readBytes() }
    }
    private fun open() = app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    /** The launcher often puts a new widget on the second page of the home screen. */
    private fun home() {
        phone.pressHome()
        val cup = By.desc("Tap the cup when you drink one")
        if (!phone.wait(Until.hasObject(cup), 4000)) phone.swipe(phone.displayWidth * 9 / 10, phone.displayHeight / 2, phone.displayWidth / 10, phone.displayHeight / 2, 15)
        see(cup)
    }
    private fun coffees() = store.today.coffees.size
    private fun until(what: String, seconds: Int = 15, ok: () -> Boolean) {
        repeat(seconds * 4) { if (ok()) return; Thread.sleep(250) }
        picture("failed"); throw AssertionError("waited for: $what. Store: ${store.json}")
    }

    @Test fun everyCupHasEveryMood() {
        for (cup in Store.CUPS) for (mood in listOf("awake", "set", "proud", "weekend", "jittery", "drowsy", "dip", "asleep", "pour"))
            assertNotNull("$cup $mood", app.getDrawable(CoffeeWidget.picture(app, cup, mood)))
    }

    @Test fun aCoffeeBreak() {
        open()
        /* the page in the app: one tap logs a coffee in the app's own store, and undo takes it back */
        see(By.textContains("Tap the cup"), 60).click()
        until("a coffee logged from the page") { coffees() == 1 }
        picture("page-after-tap")
        see(By.textContains("oops")).click()
        until("the coffee taken back") { coffees() == 0 }

        /* a coffee at 08:00 arrives from outside: the page shows it, and asks to allow reminders */
        val today = Store.dayOf(LocalDateTime.now()).toString()
        store.json = JSONObject(store.json).put("days", JSONObject("""{"$today":[{"t":480,"k":"coffee"}]}""")).toString()
        tools.runOnMainSync { Outside.page!!.invoke(); Outside.refresh(app) }
        /* the question covers the page as soon as it comes, so answer it before reading the page */
        if (android.os.Build.VERSION.SDK_INT >= 33) { see(By.text("Allow")); picture("allow-reminders"); see(By.text("Allow")).click() }
        see(By.textContains("Next coffee at 12:45"))
        picture("page-next-coffee")

        /* the settings open, Back closes them and stays in the app */
        see(By.text("settings")).click()
        see(By.textContains("Cups a day"))
        phone.swipe(phone.displayWidth / 2, phone.displayHeight * 4 / 5, phone.displayWidth / 2, phone.displayHeight / 3, 20)
        picture("settings")
        phone.pressBack()
        phone.wait(Until.gone(By.textContains("Cups a day")), 5000)
        see(By.textContains("Next coffee at 12:45"))

        /* the widget, on the real home screen */
        tools.runOnMainSync { AppWidgetManager.getInstance(app).requestPinAppWidget(ComponentName(app, CoffeeWidget::class.java), null, null) }
        val add = By.text(Pattern.compile("add (automatically|to home screen)", Pattern.CASE_INSENSITIVE))
        see(add); picture("add-widget"); see(add).click()
        until("the widget placed") { CoffeeWidget.ids(app).isNotEmpty() }
        phone.wait(Until.gone(add), 10_000)   /* going home any sooner interrupts the launcher while it places the widget */
        Thread.sleep(3000)
        home()
        see(By.desc("Next coffee at 12:45"))
        picture("widget-next-coffee")

        /* the reminder comes by itself at 12:45, and its button logs the coffee */
        until("12:45", 400) { store.today.now >= 765 }
        see(By.desc("Coffee time, now"), 30)
        picture("widget-coffee-time")
        phone.openNotification()
        see(By.text("Coffee time, now"))
        picture("reminder")
        val drank = By.text(Pattern.compile("I drank it", Pattern.CASE_INSENSITIVE))
        (phone.wait(Until.findObject(drank), 3000) ?: run { phone.findObject(By.text("Coffee time, now")).swipe(androidx.test.uiautomator.Direction.DOWN, 1f); see(drank) }).click()
        until("a coffee logged from the reminder") { coffees() == 2 }
        phone.wait(Until.gone(By.text("Coffee time, now")), 5000)
        home()
        picture("widget-after-reminder")

        /* a tap on the widget's cup logs one, a hasty second tap does not, and undo takes it back */
        see(By.desc("oops, undo")).click()
        until("the reminder's coffee taken back") { coffees() == 1 }
        val cup = By.desc("Tap the cup when you drink one")
        see(cup).click()
        until("a coffee logged from the widget") { coffees() == 2 }
        picture("widget-pouring")
        phone.findObject(cup)?.click()
        Thread.sleep(3500)
        assertEquals(2, coffees())
        picture("widget-after-tap")

        /* back in the app, the page knows */
        open()
        see(By.textContains("2 of 5 today"))
        picture("page-after-widget")
    }
}
