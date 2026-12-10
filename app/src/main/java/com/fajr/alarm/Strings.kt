package com.fajr.alarm

import android.content.Context
import java.util.Locale

/** Simple two-language (Bengali / English) string table. Add a new key here, then use S.t(context, "key"). */
object S {
    fun lang(c: Context): String = Cfg.p(c).getString("lang", null) ?: "bn"
    fun locale(c: Context): Locale = if (lang(c) == "en") Locale.ENGLISH else Locale("bn")
    fun t(c: Context, k: String): String {
        val e = M[k] ?: return k
        return if (lang(c) == "en") e.second else e.first
    }

    private val M: Map<String, Pair<String, String>> = mapOf(
        "next" to Pair("পরবর্তী ফজর", "Next Fajr"),
        "btn_on" to Pair("অ্যালার্ম চালু করুন", "Turn alarm on"),
        "btn_off" to Pair("অ্যালার্ম বন্ধ করুন", "Turn alarm off"),
        "test" to Pair("পরীক্ষা করুন", "Test alarm"),
        "st_on" to Pair("অ্যালার্ম চালু আছে", "Alarm is on"),
        "st_off" to Pair("অ্যালার্ম বন্ধ আছে", "Alarm is off"),
        "m_loc" to Pair("আপনার লোকেশন অনুযায়ী", "Based on your location"),
        "m_noloc" to Pair("ঢাকার সময় (লোকেশন পাওয়া যায়নি)", "Dhaka time (location not found)"),
        "m_manual" to Pair("নিজে ঠিক করা সময়", "Time set manually"),
        "back" to Pair("← ফিরে যান", "← Back"),
        "h_time" to Pair("ফজরের সময়", "Fajr time"),
        "manual_sw" to Pair("নিজে সময় ঠিক করব (অটোমেটিকের বদলে)", "Set time manually (instead of automatic)"),
        "time_btn" to Pair("সময় বদলান", "Change time"),
        "h_tone" to Pair("অ্যালার্মের রিংটোন", "Alarm ringtone"),
        "cur" to Pair("বর্তমান: ", "Current: "),
        "tone_def" to Pair("ডিফল্ট অ্যালার্ম", "Default alarm"),
        "tone_own" to Pair("নিজের ফাইল", "Custom file"),
        "tone_sys" to Pair("সিস্টেম রিংটোন", "System ringtone"),
        "btn_sys" to Pair("সিস্টেম রিংটোন বাছুন", "Choose system ringtone"),
        "btn_file" to Pair("নিজের অডিও ফাইল (আযান ইত্যাদি)", "Use my own audio file (e.g. Adhan)"),
        "btn_reset" to Pair("ডিফল্টে ফেরান", "Reset to default"),
        "h_cam" to Pair("ক্যামেরা ও আলো", "Camera and light"),
        "sw_bright" to Pair("স্ক্রিনের উজ্জ্বলতা সর্বোচ্চ", "Maximum screen brightness"),
        "sw_ring" to Pair("রিং-লাইট (চারপাশে সাদা আলো)", "Ring light (white light around the circle)"),
        "sw_swap" to Pair("ডান-বাম ঘোরানো উল্টো করুন (ভুল দিক ধরলে)", "Swap left/right turn (if direction is detected wrongly)"),
        "h_lang" to Pair("ভাষা", "Language"),
        "h_os" to Pair("ওপেন সোর্স", "Open source"),
        "os_txt" to Pair("কোড সবার জন্য উন্মুক্ত। উম্মাহর কল্যাণে নিজের মতো উন্নত করুন।", "The code is open for everyone. Improve it freely for the sake of the Ummah."),
        "btn_gh" to Pair("GitHub-এ কোড দেখুন", "View code on GitHub"),
        "head" to Pair("ফজরের সময় হয়েছে! অযু করে মুখ দেখান", "It is time for Fajr! Do wudu and show your face"),
        "step" to Pair("ধাপ", "Step"),
        "s0" to Pair("মুখ গোল বৃত্তের ভেতরে রাখুন", "Keep your face inside the circle"),
        "s1" to Pair("মাথা ডান দিকে ঘোরান", "Turn your head to the right"),
        "s2" to Pair("মাথা বাম দিকে ঘোরান", "Turn your head to the left"),
        "s3" to Pair("মৃদু হাসুন", "Smile gently"),
        "s4" to Pair("চোখে পলক দিন", "Blink your eyes"),
        "noface" to Pair("মুখ দেখা যাচ্ছে না, ক্যামেরার সামনে আসুন", "No face found, come in front of the camera"),
        "center" to Pair("মুখ বৃত্তের মাঝখানে আনুন", "Move your face to the middle of the circle"),
        "cam_perm" to Pair("ক্যামেরার অনুমতি দিন, নাহলে অ্যালার্ম বন্ধ হবে না।", "Allow camera permission, otherwise the alarm cannot be stopped."),
        "n_title" to Pair("ফজরের সময় হয়েছে", "It is time for Fajr"),
        "n_text" to Pair("অযু করে ক্যামেরায় মুখ যাচাই করুন", "Do wudu and verify your face on camera"),
        "sl_chan" to Pair("ঘুমের রিমাইন্ডার", "Sleep reminder"),
        "sl_title" to Pair("🌙 ঘুমের সময়", "🌙 Time to sleep"),
        "sl_msg" to Pair("ঘুমানোর সময় হয়েছে। আয়াতুল কুরসী ও দরূদ শরীফ পড়ে ঘুমান।", "It is time to sleep. Recite Ayatul Kursi and Durood before you sleep."),
        "sl_low" to Pair("🔋 ফোনে চার্জ আছে %d%%। ফজরের অ্যালার্মের জন্য এখনই চার্জে দিন।", "🔋 Battery is at %d%%. Please charge your phone now so the Fajr alarm can ring.")
    )
}
