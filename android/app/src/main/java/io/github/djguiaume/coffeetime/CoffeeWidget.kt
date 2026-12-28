package io.github.djguiaume.coffeetime

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.text.LineBreaker
import android.os.Bundle
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.View
import android.widget.RemoteViews
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** The home screen widget: the sentence, and the cup to tap. A launcher can't load our handwriting, so the words are drawn as pictures. */
class CoffeeWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = Outside.refresh(context)
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        val store = Store(context)
        manager.updateAppWidget(id, draw(context, store, store.today, options, false))
    }

    companion object {
        private const val PAD = 12
        private const val GAP = 10
        private const val TOUCH = 48

        fun ids(context: Context): IntArray = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, CoffeeWidget::class.java))

        fun drawAll(context: Context, store: Store, day: Day, pouring: Boolean = false) {
            val manager = AppWidgetManager.getInstance(context)
            for (id in ids(context)) manager.updateAppWidget(id, draw(context, store, day, manager.getAppWidgetOptions(id), pouring))
        }

        private fun draw(context: Context, store: Store, day: Day, options: Bundle, pouring: Boolean): RemoteViews {
            /* upright, a widget is as wide as its smallest width and as high as its largest height */
            val w = max(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), 0).let { if (it == 0) 250 else it }
            val h = max(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0), 0).let { if (it == 0) 110 else it }
            return draw(context, day, store.cup, store.canUndo && !pouring, pouring, w, h)
        }

        /** w and h in dp. */
        fun draw(context: Context, day: Day, cup: String, undo: Boolean, pouring: Boolean, w: Int, h: Int): RemoteViews {
            val beside = w >= h * 1.25
            val inW = w - 2 * PAD
            val inH = h - 2 * PAD
            val cupW = if (beside) (inW - GAP) * .42f else inW.toFloat()
            val textW = if (beside) inW - cupW - GAP else inW.toFloat()
            val small = inH >= 84 || undo
            val foot = when { !small -> 0; undo -> min(TOUCH, inH / 2); else -> 22 }
            val textH = if (beside) inH - foot else (inH * .52f).toInt() - foot

            val views = RemoteViews(context.packageName, if (beside) R.layout.widget_beside else R.layout.widget_above)
            val ink = context.getColor(R.color.ink)
            views.setImageViewBitmap(R.id.head, words(context, day.head, R.font.shantell_bold, textW, textH.toFloat(), if (beside) 30f else 26f, ink, beside))
            views.setContentDescription(R.id.head, day.head)

            views.setViewVisibility(R.id.tally, if (small && !undo && day.tally.isNotEmpty()) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.undo, if (undo) View.VISIBLE else View.GONE)
            if (undo) {
                views.setImageViewBitmap(R.id.undo, words(context, day.undo, R.font.shantell, textW, foot.toFloat(), 17f, ink, beside, underline = true))
                views.setContentDescription(R.id.undo, day.undo)
                views.setOnClickPendingIntent(R.id.undo, Outside.broadcast(context, Outside.UNDO))
            } else if (small && day.tally.isNotEmpty()) {
                views.setImageViewBitmap(R.id.tally, words(context, day.tally, R.font.shantell, textW, foot.toFloat(), 16f,
                    context.getColor(if (day.tooMuch) R.color.red else R.color.pencil), beside))
                views.setContentDescription(R.id.tally, day.tally)
            }

            views.setImageViewResource(R.id.cup, picture(context, cup, if (pouring) "pour" else day.mood))
            views.setContentDescription(R.id.cup, day.tap)
            views.setOnClickPendingIntent(R.id.cup, if (day.resting) Outside.openApp(context) else Outside.broadcast(context, Outside.DRINK))
            views.setOnClickPendingIntent(android.R.id.background, Outside.openApp(context))
            return views
        }

        fun picture(context: Context, cup: String, mood: String): Int =
            context.resources.getIdentifier("${cup}_$mood", "drawable", context.packageName)

        /** The largest writing that fits, up to a size in dp. Lines are kept about equally long, and a time stays with the word before it. */
        private fun words(context: Context, text: String, font: Int, w: Float, h: Float, most: Float, color: Int, left: Boolean, underline: Boolean = false): Bitmap {
            val dp = context.resources.displayMetrics.density
            val width = max(1, (w * dp).toInt())
            val paint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply { this.color = color; typeface = context.resources.getFont(font); isUnderlineText = underline }
            val whole = text.replace(Regex(" (?=\\d\\d:)"), "\u00a0")
            var size = most
            var layout: StaticLayout
            while (true) {
                paint.textSize = size * dp
                layout = StaticLayout.Builder.obtain(whole, 0, whole.length, paint, width)
                    .setAlignment(if (left) Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_CENTER)
                    .setBreakStrategy(LineBreaker.BREAK_STRATEGY_BALANCED).setLineSpacing(0f, .92f).setIncludePad(false).build()
                val broken = whole.split(" ").any { paint.measureText(it) > width }
                if (size <= 11f || (!broken && layout.height <= h * dp)) break
                size -= 1f
            }
            val used = (0 until layout.lineCount).maxOf { layout.getLineWidth(it) }
            val bitmap = Bitmap.createBitmap(if (left) min(width, ceil(used).toInt() + 2) else width, max(1, layout.height + (4 * dp).toInt()), Bitmap.Config.ARGB_8888)
            layout.draw(Canvas(bitmap))
            return bitmap
        }
    }
}
