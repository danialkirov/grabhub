package my.grabhud

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val t = Prefs.load(this)
        val d = resources.displayMetrics.density
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        val pad = (20 * d).toInt()
        root.setPadding(pad, pad * 2, pad, pad)

        fun label(s: String): TextView {
            val tv = TextView(this)
            tv.text = s
            root.addView(tv)
            return tv
        }
        fun field(l: String, v: Double): EditText {
            label(l)
            val e = EditText(this)
            e.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            e.setText(v.toString())
            root.addView(e)
            return e
        }
        fun num(e: EditText): Double = e.text.toString().toDoubleOrNull() ?: 0.0
        fun btn(l: String, f: () -> Unit) {
            val b = Button(this)
            b.text = l
            b.setOnClickListener { f() }
            root.addView(b)
        }

        label("Grab HUD: sasaran saya")
        val eKm = field("Sasaran RM/km", t.tKm)
        val eHr = field("Sasaran RM/jam", t.tHr)
        val eCost = field("Kos minyak + servis (RM/km)", t.cost)
        val eSpd = field("Anggaran kelajuan purata (km/j), untuk kira RM/jam", t.speed)
        btn("1. Simpan sasaran") {
            Prefs.save(this, Targets(num(eKm), num(eHr), num(eCost), num(eSpd)))
        }
        btn("2. Buka tetapan Accessibility, hidupkan Grab HUD") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        label("Android 13+: kalau pilihan dikelabukan, buka Tetapan > Apps > Grab HUD > menu titik tiga > Allow restricted settings.")

        val cb = CheckBox(this)
        cb.text = "Mod debug (simpan teks skrin Grab untuk semakan)"
        cb.isChecked = Prefs.debug(this)
        cb.setOnCheckedChangeListener { _, on -> Prefs.setDebug(this, on) }
        root.addView(cb)
        val out = TextView(this)
        btn("Tunjuk teks terakhir yang dibaca dari Grab") {
            out.text = Prefs.dump(this).ifEmpty { "(kosong: belum ada teks dibaca dari app Grab)" }
        }
        root.addView(out)

        val sv = ScrollView(this)
        sv.addView(root)
        setContentView(sv)
    }
}
