package com.example.smartreminder

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar

class MainActivity : Activity() {
    private lateinit var titleInput: EditText
    private lateinit var dateInput: EditText
    private lateinit var timeInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
            setPadding(28, 36, 28, 28)
        }
        fun label(text: String, size: Float = 16f) = TextView(this).apply {
            this.text = text
            textSize = size
            gravity = Gravity.RIGHT
            setPadding(0, 12, 0, 8)
        }
        root.addView(label("یادآور هوشمند", 25f))
        root.addView(label("یادآوری‌ها روی گوشی تنظیم می‌شوند و برای هشدار به اینترنت نیاز ندارند."))
        titleInput = EditText(this).apply { hint = "عنوان یادآوری"; textSize = 17f }
        dateInput = EditText(this).apply { hint = "تاریخ شمسی (مثلاً ۱۴۰۵/۰۹/۱۳)"; textSize = 17f }
        timeInput = EditText(this).apply { hint = "ساعت (مثلاً ۱۸:۳۰)"; textSize = 17f }
        root.addView(label("عنوان")); root.addView(titleInput)
        root.addView(label("تاریخ شمسی")); root.addView(dateInput)
        root.addView(label("ساعت")); root.addView(timeInput)
        root.addView(Button(this).apply { text = "ثبت یادآوری"; setOnClickListener { scheduleReminder() } })
        status = label("برای ثبت، عنوان و تاریخ و ساعت را وارد کن.")
        root.addView(status)
        setContentView(root)
    }

    private fun scheduleReminder() {
        val title = titleInput.text.toString().trim()
        val date = dateInput.text.toString().trim().toEnglishDigits()
        val time = timeInput.text.toString().trim().toEnglishDigits()
        if (title.isBlank()) { status.text = "لطفاً عنوان یادآوری را وارد کن."; return }
        try {
            val d = date.split('/', '-')
            val t = time.split(':')
            require(d.size == 3 && t.size == 2)
            val jy = d[0].toInt(); val jm = d[1].toInt(); val jd = d[2].toInt()
            val hour = t[0].toInt(); val minute = t[1].toInt()
            require(jm in 1..12 && jd in 1..31 && hour in 0..23 && minute in 0..59)
            val (gy, gm, gd) = Jalali.toGregorian(jy, jm, jd)
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, gy); set(Calendar.MONTH, gm - 1); set(Calendar.DAY_OF_MONTH, gd)
                set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            require(cal.timeInMillis > System.currentTimeMillis()) { "زمان باید در آینده باشد." }
            val id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
            val intent = Intent(this, ReminderReceiver::class.java).apply { putExtra("title", title); putExtra("id", id) }
            val pending = PendingIntent.getBroadcast(this, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val alarm = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (Build.VERSION.SDK_INT >= 31 && !alarm.canScheduleExactAlarms()) {
                status.text = "برای هشدار دقیق، اجازه Alarms & reminders را در تنظیمات گوشی فعال کن."
                startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)); return
            }
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
            status.text = "یادآوری ثبت شد: $date ساعت $time"
            titleInput.text.clear()
        } catch (_: Exception) {
            status.text = "تاریخ یا ساعت درست نیست. نمونه: ۱۴۰۵/۰۹/۱۳ و ۱۸:۳۰"
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
    }

    private fun String.toEnglishDigits(): String {
        val persian = "۰۱۲۳۴۵۶۷۸۹"; val arabic = "٠١٢٣٤٥٦٧٨٩"
        return map { c -> when { persian.indexOf(c) >= 0 -> '0' + persian.indexOf(c); arabic.indexOf(c) >= 0 -> '0' + arabic.indexOf(c); else -> c } }.joinToString("")
    }
}
