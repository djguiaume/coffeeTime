package io.github.djguiaume.coffeetime

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.time.LocalDateTime
import java.time.ZoneId

/** Everything that happens outside the page: the widget, the reminder and the alarms that keep them right. */
object Outside {
    const val DRINK = "io.github.djguiaume.coffeetime.DRINK"
    const val UNDO = "io.github.djguiaume.coffeetime.UNDO"
    const val REMIND = "io.github.djguiaume.coffeetime.REMIND"
    const val TICK = "io.github.djguiaume.coffeetime.TICK"
    private const val CHANNEL = "coffee"
    private const val NOTE = 1

    /** Set while the page is on screen or waiting behind another app, so that it hears about changes made elsewhere. */
    var page: (() -> Unit)? = null

    /** Call after any change to the store, and whenever time may have moved. */
    fun refresh(context: Context) {
        val store = Store(context)
        val day = store.today
        CoffeeWidget.drawAll(context, store, day)
        if (!day.isCoffeeTime) context.getSystemService(NotificationManager::class.java).cancel(NOTE)
        plan(context, store, day)
    }

    private fun plan(context: Context, store: Store, day: Day) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val remind = broadcast(context, REMIND)
        val next = day.plan.find { it > day.now }
        if (store.reminders && next != null) {
            if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis(next), remind)
            else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis(next), remind)
        } else alarms.cancel(remind)

        /* The widget looks again every ten minutes, and right when it is coffee time. This does not wake a sleeping phone. */
        val tick = broadcast(context, TICK)
        if (CoffeeWidget.ids(context).isNotEmpty()) {
            val soon = System.currentTimeMillis() + 10 * 60_000L
            val at = if (next != null && next - 2 > day.now) minOf(soon, millis(next - 2)) else soon
            if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) alarms.setExact(AlarmManager.RTC, at, tick) else alarms.set(AlarmManager.RTC, at, tick)
        } else alarms.cancel(tick)
    }

    private fun millis(minute: Int): Long =
        Store.dayOf(LocalDateTime.now()).atStartOfDay().plusMinutes(minute.toLong()).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun canNotify(context: Context) =
        (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()

    fun remind(context: Context) {
        val store = Store(context)
        val day = store.today
        if (!store.reminders || !day.isCoffeeTime || !canNotify(context)) return
        val notes = context.getSystemService(NotificationManager::class.java)
        notes.createNotificationChannel(NotificationChannel(CHANNEL, day.reminders, NotificationManager.IMPORTANCE_HIGH))
        notes.notify(NOTE, Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_cup)
            .setColor(context.getColor(R.color.coffee))
            .setContentTitle(day.head)
            .setContentText(day.whyNow)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(openApp(context))
            .setAutoCancel(true)
            .addAction(Notification.Action.Builder(null, day.drank, broadcast(context, DRINK)).build())
            .build())
    }

    fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(context, 0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE)

    fun broadcast(context: Context, action: String): PendingIntent = PendingIntent.getBroadcast(context, 0,
        Intent(action).setComponent(ComponentName(context, Taps::class.java)), PendingIntent.FLAG_IMMUTABLE)
}

/** Taps on the widget and the reminder, alarms, and the moments Android forgets the alarms (restart, update, clock change). */
class Taps : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val store = Store(context)
        when (intent.action) {
            Outside.DRINK -> if (store.drink()) {
                Outside.page?.invoke()
                /* the cup is seen being filled for a moment, then shows how it feels */
                if (CoffeeWidget.ids(context).isNotEmpty()) {
                    CoffeeWidget.drawAll(context, store, store.today, pouring = true)
                    val pending = goAsync()
                    Handler(Looper.getMainLooper()).postDelayed({ Outside.refresh(context); pending.finish() }, 1200)
                    return
                }
            }
            Outside.UNDO -> { store.undo(); Outside.page?.invoke() }
            Outside.REMIND -> Outside.remind(context)
        }
        Outside.refresh(context)
    }
}
