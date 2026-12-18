package my.grabhud

import android.content.Context

enum class Verdict { GOOD, OK, BAD }
data class Targets(val tKm: Double, val tHr: Double, val cost: Double, val speed: Double)
data class Result(val perKm: Double, val perHr: Double, val net: Double, val verdict: Verdict)

object Calc {
    // RM/km dikira atas jumlah fare dan jumlah km (ambil + hantar)
    fun eval(fare: Double, pickKm: Double, tripKm: Double, t: Targets): Result {
        val km = maxOf(pickKm + tripKm, 0.1)
        val mins = km / maxOf(t.speed, 5.0) * 60.0
        val perKm = fare / km
        val perHr = fare / mins * 60.0
        val net = fare - km * t.cost
        val okKm = perKm >= t.tKm
        val okHr = perHr >= t.tHr
        val v = when {
            okKm && okHr -> Verdict.GOOD
            okKm || okHr || perKm >= t.tKm * 0.85 -> Verdict.OK
            else -> Verdict.BAD
        }
        return Result(perKm, perHr, net, v)
    }
}

object Parse {
    private val kmRe = Regex("^\\s*(\\d+(?:[.,]\\d+)?)\\s*(km|m)\\s*$", RegexOption.IGNORE_CASE)
    private val rmRe = Regex("RM\\s?(\\d+(?:[.,]\\d{1,2})?)", RegexOption.IGNORE_CASE)

    private fun num(s: String): Double? = s.replace(',', '.').toDoubleOrNull()

    // Teks yang hanya "1.9 km" atau "800 m"
    fun km(s: String): Double? {
        val m = kmRe.find(s) ?: return null
        val v = num(m.groupValues[1]) ?: return null
        return if (m.groupValues[2].equals("m", true)) v / 1000.0 else v
    }

    // Utamakan teks "RM72.70 + RM3.64" (tambang + caj) dan jumlahkan
    fun fare(list: List<String>): Double? {
        for (s in list) {
            if (s.contains("+")) {
                val a = rmRe.findAll(s).mapNotNull { num(it.groupValues[1]) }.toList()
                if (a.size >= 2) return a.sum()
            }
        }
        for (s in list) {
            val m = rmRe.find(s)
            if (m != null) return num(m.groupValues[1])
        }
        return null
    }
}

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("hud", Context.MODE_PRIVATE)
    fun load(c: Context): Targets {
        val p = sp(c)
        return Targets(
            p.getFloat("tKm", 1.5f).toDouble(), p.getFloat("tHr", 25f).toDouble(),
            p.getFloat("cost", 0.25f).toDouble(), p.getFloat("speed", 35f).toDouble()
        )
    }
    fun save(c: Context, t: Targets) {
        sp(c).edit().putFloat("tKm", t.tKm.toFloat()).putFloat("tHr", t.tHr.toFloat())
            .putFloat("cost", t.cost.toFloat()).putFloat("speed", t.speed.toFloat()).apply()
    }
    fun debug(c: Context): Boolean = sp(c).getBoolean("debug", false)
    fun setDebug(c: Context, v: Boolean) { sp(c).edit().putBoolean("debug", v).apply() }
    fun dump(c: Context): String = sp(c).getString("dump", "") ?: ""
    fun setDump(c: Context, s: String) { sp(c).edit().putString("dump", s).apply() }
}
