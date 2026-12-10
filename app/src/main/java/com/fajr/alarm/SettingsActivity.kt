package com.fajr.alarm

import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class SettingsActivity : AppCompatActivity() {
    private lateinit var toneLbl: TextView
    private lateinit var timeBtn: Button
    private fun t(k: String) = S.t(this, k)

    private val pickFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { u: Uri? ->
        if (u != null) {
            try { contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            setTone(u.toString(), u.lastPathSegment ?: t("tone_own"))
        }
    }
    private val pickRt = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        @Suppress("DEPRECATION")
        val u = r.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        if (u != null) setTone(u.toString(), RingtoneManager.getRingtone(this, u)?.getTitle(this) ?: t("tone_sys"))
    }

    private fun setTone(uri: String?, name: String?) {
        Cfg.p(this).edit().putString("tone", uri).putString("toneName", name).apply(); showTone()
    }
    private fun showTone() { toneLbl.text = t("cur") + (Cfg.p(this).getString("toneName", null) ?: t("tone_def")) }

    private fun showTime() {
        val q = Cfg.p(this)
        timeBtn.text = t("time_btn") + ": " + String.format("%02d:%02d", q.getInt("mh", 5), q.getInt("mm", 0))
    }

    private fun pickTime() {
        val q = Cfg.p(this)
        TimePickerDialog(this, { _, h, m ->
            q.edit().putInt("mh", h).putInt("mm", m).apply()
            showTime()
            if (Scheduler.isOn(this)) Scheduler.schedule(this)
        }, q.getInt("mh", 5), q.getInt("mm", 0), false).show()
    }

    private fun setLang(l: String) { Cfg.p(this).edit().putString("lang", l).apply(); recreate() }

    private fun sw(label: String, key: String, def: Boolean) = SwitchCompat(this).apply {
        text = label; textSize = 16f; setTextColor(Ui.CREAM)
        isChecked = Cfg.p(this@SettingsActivity).getBoolean(key, def)
        setPadding(0, Ui.dp(this@SettingsActivity, 10), 0, Ui.dp(this@SettingsActivity, 10))
        setOnCheckedChangeListener { _, v -> Cfg.p(this@SettingsActivity).edit().putBoolean(key, v).apply() }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = Ui.BG
        val d = { v: Int -> Ui.dp(this, v) }
        fun head(s: String) = Ui.text(this, s, 18f, Ui.GOLD, true).apply { gravity = Gravity.START; setPadding(0, d(24), 0, d(8)) }
        fun lp() = LinearLayout.LayoutParams(-1, d(52)).apply { topMargin = d(8) }
        toneLbl = Ui.text(this, "", 15f).apply { gravity = Gravity.START }
        timeBtn = Ui.button(this, "", false) { pickTime() }
        showTime()
        val manualOn = Scheduler.isManual(this)
        timeBtn.visibility = if (manualOn) View.VISIBLE else View.GONE
        val manualSw = SwitchCompat(this).apply {
            text = t("manual_sw"); textSize = 16f; setTextColor(Ui.CREAM); isChecked = manualOn
            setPadding(0, d(10), 0, d(10))
            setOnCheckedChangeListener { _, v ->
                Cfg.p(this@SettingsActivity).edit().putBoolean("manual", v).apply()
                timeBtn.visibility = if (v) View.VISIBLE else View.GONE
                if (Scheduler.isOn(this@SettingsActivity)) Scheduler.schedule(this@SettingsActivity)
            }
        }
        val cur = S.lang(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(d(24), d(32), d(24), d(32))
            addView(Ui.button(this@SettingsActivity, t("back"), false) { finish() }, lp())
            addView(head("🕌 " + t("h_time")))
            addView(manualSw); addView(timeBtn, lp())
            addView(head("🔔 " + t("h_tone"))); addView(toneLbl)
            addView(Ui.button(this@SettingsActivity, t("btn_sys")) {
                pickRt.launch(Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                    .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM or RingtoneManager.TYPE_RINGTONE))
            }, lp())
            addView(Ui.button(this@SettingsActivity, t("btn_file")) { pickFile.launch(arrayOf("audio/*")) }, lp())
            addView(Ui.button(this@SettingsActivity, t("btn_reset"), false) { setTone(null, null) }, lp())
            addView(head("📷 " + t("h_cam")))
            addView(sw(t("sw_bright"), "bright", true))
            addView(sw(t("sw_ring"), "ringlight", false))
            addView(sw(t("sw_swap"), "swap", false))
            addView(head("🌐 " + t("h_lang")))
            addView(Ui.button(this@SettingsActivity, "বাংলা", cur == "bn") { setLang("bn") }, lp())
            addView(Ui.button(this@SettingsActivity, "English", cur == "en") { setLang("en") }, lp())
            addView(head("🤲 " + t("h_os")))
            addView(Ui.text(this@SettingsActivity, t("os_txt"), 14f).apply { gravity = Gravity.START })
            addView(Ui.button(this@SettingsActivity, t("btn_gh")) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Cfg.GITHUB)))
            }, lp())
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(col) })
        showTone()
    }
}
