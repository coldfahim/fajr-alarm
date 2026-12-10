package com.fajr.alarm

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var time: TextView
    private lateinit var sub: TextView
    private lateinit var toggle: Button
    private fun t(k: String) = S.t(this, k)

    private val perms = arrayOf(
        Manifest.permission.CAMERA, Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS
    )

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = Ui.BG
        val d = { v: Int -> Ui.dp(this, v) }
        fun spacer() = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, 0, 1f) }
        val gear = Ui.text(this, "⚙", 30f, Ui.GOLD).apply {
            gravity = Gravity.END; setPadding(d(12), d(8), d(12), d(8))
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
        }
        time = Ui.text(this, "--:--", 56f, Ui.CREAM, true)
        sub = Ui.text(this, "", 16f, Ui.GOLD)
        toggle = Ui.button(this, "") { if (Scheduler.isOn(this)) { Scheduler.cancel(this); refresh() } else enable() }
        val test = Ui.text(this, t("test"), 14f, Ui.GOLD).apply {
            setPadding(d(12), d(16), d(12), d(8))
            setOnClickListener {
                ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, AlarmService::class.java))
                startActivity(Intent(this@MainActivity, AlarmActivity::class.java))
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setBackgroundColor(Ui.BG)
            setPadding(d(24), d(40), d(24), d(24))
            addView(gear, LinearLayout.LayoutParams(-1, -2))
            addView(spacer())
            addView(Ui.text(this@MainActivity, "بِسْمِ ٱللَّٰهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", 22f, Ui.CREAM))
            addView(Ui.text(this@MainActivity, "☪", 64f, Ui.GOLD))
            addView(Ui.text(this@MainActivity, t("next"), 18f, Ui.GOLD))
            addView(time); addView(sub)
            addView(spacer())
            addView(toggle, LinearLayout.LayoutParams(-1, d(60)))
            addView(test, LinearLayout.LayoutParams(-1, -2))
        })
        if (Cfg.p(this).getString("lang", null) == null) askLang() else askOnce()
    }

    override fun onResume() {
        super.onResume()
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) locate()
        refresh()
    }

    private fun askLang() {
        AlertDialog.Builder(this).setTitle("ভাষা বাছুন / Choose language").setCancelable(false)
            .setItems(arrayOf<CharSequence>("বাংলা", "English")) { _, i ->
                Cfg.p(this).edit().putString("lang", if (i == 0) "bn" else "en").apply()
                recreate()
            }.show()
    }

    private fun askOnce() {
        val p = Cfg.p(this)
        if (p.getBoolean("asked", false)) return
        p.edit().putBoolean("asked", true).apply()
        requestPermissions(perms, 2)
    }

    private fun enable() = requestPermissions(perms, 1)

    override fun onRequestPermissionsResult(rc: Int, p: Array<out String>, r: IntArray) {
        super.onRequestPermissionsResult(rc, p, r)
        if (rc == 1) {
            Scheduler.schedule(this)
            if (Build.VERSION.SDK_INT >= 34 && !getSystemService(NotificationManager::class.java).canUseFullScreenIntent())
                startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$packageName")))
        }
        locate(); refresh()
    }

    @SuppressLint("MissingPermission")
    private fun locate() {
        try {
            val lm = getSystemService(LocationManager::class.java)
            val prov = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
                .firstOrNull { lm.isProviderEnabled(it) } ?: return
            LocationManagerCompat.getCurrentLocation(lm, prov, null, ContextCompat.getMainExecutor(this)) { l ->
                if (l != null) {
                    Scheduler.saveLoc(this, l)
                    if (Scheduler.isOn(this)) Scheduler.schedule(this)
                    refresh()
                }
            }
        } catch (_: Exception) {}
    }

    private fun refresh() {
        val on = Scheduler.isOn(this)
        time.text = SimpleDateFormat("hh:mm a", S.locale(this)).format(Date(Scheduler.nextFajr(this)))
        val mode = when {
            Scheduler.isManual(this) -> t("m_manual")
            Scheduler.hasLoc(this) -> t("m_loc")
            else -> t("m_noloc")
        }
        sub.text = mode + "\n" + t(if (on) "st_on" else "st_off")
        toggle.text = t(if (on) "btn_off" else "btn_on")
    }
}
