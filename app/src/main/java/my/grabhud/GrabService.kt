package my.grabhud

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView

class GrabService : AccessibilityService() {
    private val wm by lazy { getSystemService(WINDOW_SERVICE) as WindowManager }
    private val h = Handler(Looper.getMainLooper())
    private val hideTask = Runnable { hideHud() }
    private var box: LinearLayout? = null
    private var big: TextView? = null
    private var small: TextView? = null
    private var lastRun = 0L
    private var lastDump = 0L
    private var lastKey = ""

    override fun onInterrupt() {}

    override fun onDestroy() {
        h.removeCallbacks(hideTask)
        hideHud()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val pkg = e?.packageName?.toString() ?: return
        if (!pkg.startsWith("com.grab")) return
        val now = SystemClock.uptimeMillis()
        if (now - lastRun < 100) return
        lastRun = now
        val root = rootInActiveWindow ?: return
        val texts = ArrayList<String>()
        collect(root, texts, 0)

        if (Prefs.debug(this) && now - lastDump > 1000 && texts.isNotEmpty()) {
            lastDump = now
            Prefs.setDump(this, texts.joinToString("\n").take(3000))
        }

        val kms = texts.mapNotNull { Parse.km(it) }
        val fare = Parse.fare(texts)
        if (fare == null || kms.size < 2) return

        val pick = kms[0]
        val trip = kms[1]
        val key = "$fare|$pick|$trip"
        if (key != lastKey || box == null) {
            lastKey = key
            val t = Prefs.load(this)
            val r = Calc.eval(fare, pick, trip, t)
            val color = Color.parseColor(
                when (r.verdict) {
                    Verdict.GOOD -> "#14C46A"
                    Verdict.OK -> "#FFB020"
                    Verdict.BAD -> "#FF4D4D"
                }
            )
            val label = when (r.verdict) {
                Verdict.GOOD -> "BERBALOI"
                Verdict.OK -> "BOLEH TAHAN"
                Verdict.BAD -> "TAK BERBALOI"
            }
            showHud(
                "RM%.2f/km".format(r.perKm), color,
                label + "\n" + "RM%.2f  %.1f km  RM%.0f/j  Bersih RM%.2f".format(fare, pick + trip, r.perHr, r.net)
            )
        }
        h.removeCallbacks(hideTask)
        h.postDelayed(hideTask, 2500)
    }

    private fun collect(n: AccessibilityNodeInfo?, out: MutableList<String>, depth: Int) {
        if (n == null || depth > 40) return
        val t = n.text?.toString()
        if (!t.isNullOrBlank()) {
            out.add(t.trim())
        } else {
            val c = n.contentDescription?.toString()
            if (!c.isNullOrBlank()) out.add(c.trim())
        }
        for (i in 0 until n.childCount) collect(n.getChild(i), out, depth + 1)
    }

    private fun showHud(title: String, color: Int, detail: String) {
        if (box == null) {
            val d = resources.displayMetrics.density
            val pad = (12 * d).toInt()
            val b = LinearLayout(this)
            b.orientation = LinearLayout.VERTICAL
            b.gravity = Gravity.CENTER_HORIZONTAL
            b.setPadding(pad, pad, pad, pad)
            val g = GradientDrawable()
            g.cornerRadius = 18 * d
            g.setColor(Color.parseColor("#F0000000"))
            b.background = g
            val t = TextView(this)
            t.textSize = 34f
            t.setTypeface(null, Typeface.BOLD)
            t.gravity = Gravity.CENTER
            val s = TextView(this)
            s.textSize = 14f
            s.setTextColor(Color.WHITE)
            s.gravity = Gravity.CENTER
            b.addView(t)
            b.addView(s)
            val p = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
            )
            p.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            p.y = (90 * d).toInt()
            wm.addView(b, p)
            box = b
            big = t
            small = s
        }
        big?.text = title
        big?.setTextColor(color)
        small?.text = detail
    }

    private fun hideHud() {
        val b = box
        if (b != null) {
            try { wm.removeView(b) } catch (e: Exception) { }
        }
        box = null
        big = null
        small = null
        lastKey = ""
    }
}
