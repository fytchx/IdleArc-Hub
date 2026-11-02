package com.fytchx.ialauncher

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.webkit.WebView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject

/** Native side of petselect.js: turn card features into a filter list, then tick the matches. */
class PetSelect(private val act: Activity, private val web: WebView) {
    private val js = act.assets.open("petselect.js").bufferedReader().use { it.readText() }
    private var cards: List<Set<String>> = emptyList()

    fun begin() {
        web.evaluateJavascript("$js;window.__ialSel.begin()", null)
    }

    fun onScan(json: String) {
        val o = JSONObject(json)
        if (o.has("error")) {
            msg("Couldn't find a list there",
                "Tap right on a pet's picture. If it keeps failing, send a screenshot. The game may build its list in a way this can't read.")
            return
        }
        val fa = o.getJSONArray("feats")
        cards = List(fa.length()) { i -> fa.getJSONArray(i).let { a -> (0 until a.length()).map { a.getString(it) }.toSet() } }
        val n = cards.size
        if (n < 2) { msg("Only one pet found", "Scroll so more pets are showing, then try again."); return }

        // Only things that some pets have and others don't are useful filters.
        val counts = HashMap<String, Int>()
        cards.forEach { s -> s.forEach { counts[it] = (counts[it] ?: 0) + 1 } }
        val order = listOf("t:", "g:", "k:", "b:", "s:", "v:", "i:", "a:", "c:")
        val feats = counts.filter { it.value in 1 until n }.keys
            .sortedWith(compareBy<String> { k -> order.indexOfFirst { k.startsWith(it) } }.thenByDescending { counts[it] })
            .take(120)
        if (feats.isEmpty()) { msg("All pets look identical", "There's nothing on the cards to tell them apart."); return }

        val remembered = loadLast()
        val checked = BooleanArray(feats.size) { feats[it] in remembered }
        val labels = feats.map { label(it, counts[it] ?: 0) }.toTypedArray<CharSequence>()

        fun matches(): List<Int> {
            val want = feats.filterIndexed { i, _ -> checked[i] }
            if (want.isEmpty()) return emptyList()
            return cards.indices.filter { i -> want.all { it in cards[i] } }
        }
        fun title() = "Pets that have ALL ticked (${matches().size} of $n)"

        val dlg = AlertDialog.Builder(act)
            .setTitle(title())
            .setMultiChoiceItems(labels, checked) { d, i, on ->
                checked[i] = on
                (d as AlertDialog).setTitle(title())
            }
            .setPositiveButton("Select them") { _, _ ->
                val m = matches()
                saveLast(feats.filterIndexed { i, _ -> checked[i] })
                if (m.isEmpty()) { toast("Nothing matches"); return@setPositiveButton }
                web.evaluateJavascript("window.__ialSel.apply(${JSONArray(m)})", null)
            }
            .setNeutralButton("Reforge (×3)") { _, _ ->
                val m = matches()
                saveLast(feats.filterIndexed { i, _ -> checked[i] })
                val n3 = m.size / 3 * 3
                if (n3 == 0) { toast("Fewer than 3 match, so not enough for Reforge"); return@setNeutralButton }
                web.evaluateJavascript("window.__ialSel.apply(${JSONArray(m.take(n3))})", null)
            }
            .setNegativeButton("Cancel", null)
            .create()
        dlg.show()
    }

    fun onDone(json: String) {
        val o = JSONObject(json)
        when {
            o.optString("err") == "nochange" -> msg("Tapping a pet didn't select it",
                "Long-press one pet first to turn on IdleArc's select mode, then run Select pets again. Nothing else was changed.")
            o.optInt("total") == 0 -> toast("Those pets were already selected")
            else -> msg("Selected ${o.optInt("done")} pets",
                "Check the selection, then confirm in the game yourself. Reforge needs all pets to be the same rarity, so filter by one background colour.\n\n" +
                "If the game only draws the pets that are on screen, scroll down and run it again for the rest.")
        }
    }

    // ---------- labels ----------

    private fun label(k: String, count: Int): CharSequence {
        val v = k.substring(2)
        val text = when (k.take(2)) {
            "t:" -> "\"$v\""
            "g:" -> "\"${v.replace("#", "…")}\" (any amount)"
            "k:" -> "■ Background colour"
            "b:" -> "■ Border colour"
            "s:" -> "■ Glow colour"
            "v:" -> "Icon #$v"
            "i:" -> "Picture: $v"
            "a:" -> "Picture: $v"
            else -> "Style: $v"
        } + "  ·  $count"
        val sp = SpannableString(text)
        if (k.startsWith("b:") || k.startsWith("s:") || k.startsWith("k:")) {
            parseCss(v)?.let { sp.setSpan(ForegroundColorSpan(it), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE) }
        }
        return sp
    }

    private fun parseCss(c: String): Int? {
        val n = Regex("[0-9.]+").findAll(c).map { it.value.toFloat() }.toList()
        if (n.size < 3) return null
        return Color.rgb(n[0].toInt(), n[1].toInt(), n[2].toInt())
    }

    // ---------- remember last filter ----------

    private fun loadLast(): Set<String> {
        val a = Store.read(act, "petselect.json")?.optJSONArray("last") ?: return emptySet()
        return (0 until a.length()).map { a.getString(it) }.toSet()
    }

    private fun saveLast(keys: List<String>) = Store.write(act, "petselect.json", JSONObject().put("last", JSONArray(keys)))

    private fun msg(t: String, m: String) = AlertDialog.Builder(act).setTitle(t).setMessage(m).setPositiveButton("OK", null).show()
    private fun toast(s: String) = Toast.makeText(act, s, Toast.LENGTH_SHORT).show()
}
