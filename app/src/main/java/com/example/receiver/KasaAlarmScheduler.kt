package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.BankAccount
import com.example.data.CreditCard
import java.util.*

object KasaAlarmScheduler {

    private const val TAG = "KasaAlarmScheduler"

    fun scheduleAlerts(context: Context, bankAccounts: List<BankAccount>, creditCards: List<CreditCard>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = Calendar.getInstance()

        // 1. Schedule Credit Card Due Date Reminders
        for (card in creditCards) {
            if (card.currentDebt <= 0) {
                // No debt, no need to alert
                cancelAlarm(context, 20000 + card.id)
                continue
            }

            val dueCal = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, card.dueDay.coerceIn(1, 31))
                set(Calendar.HOUR_OF_DAY, 9) // 09:00 in the morning
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (dueCal.before(now)) {
                dueCal.add(Calendar.MONTH, 1)
            }

            val intent = Intent(context, KasaAlarmReceiver::class.java).apply {
                putExtra("title", "Kredi Kartı Son Ödeme Uyarısı 💳")
                putExtra("message", "${card.cardName} kartınızın son ödeme günü yaklaşıyor! Güncel Borç: ₺${String.format(Locale.US, "%,.2f", card.currentDebt)}")
                putExtra("id", 20000 + card.id)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                20000 + card.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            scheduleAlarmCompat(alarmManager, dueCal.timeInMillis, pendingIntent)
            Log.d(TAG, "Scheduled credit card alarm for ${card.cardName} at ${dueCal.time}")
        }

        // 2. Schedule Overdraft (Minus Balance) reminder on 1st of month
        val negativeAccounts = bankAccounts.filter { it.balance < 0 }
        if (negativeAccounts.isEmpty()) {
            // No account is in minus, cancel minus alarm
            cancelAlarm(context, 30001)
        } else {
            val accountNamesStr = negativeAccounts.joinToString(", ") { it.bankName }
            val firstOfMonthCal = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 9) // 09:00 in the morning
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (firstOfMonthCal.before(now)) {
                firstOfMonthCal.add(Calendar.MONTH, 1)
            }

            val intent = Intent(context, KasaAlarmReceiver::class.java).apply {
                putExtra("title", "Hesap Bakiye Limit Uyarısı 🚨")
                putExtra("message", "Bugün ayın biri! Eksi bakiyede olan cüzdan hesaplarınız var (Örn: $accountNamesStr). Ekstra faiz işlememesi için hesaplarınızı kontrol edin.")
                putExtra("id", 30001)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                30001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            scheduleAlarmCompat(alarmManager, firstOfMonthCal.timeInMillis, pendingIntent)
            Log.d(TAG, "Scheduled monthly balance check alarm for ${firstOfMonthCal.time}")
        }
    }

    fun scheduleTestAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val testTime = System.currentTimeMillis() + 5000 // 5 seconds from now

        val intent = Intent(context, KasaAlarmReceiver::class.java).apply {
            putExtra("title", "Kasa Alarm Test Başarılı! 🔔")
            putExtra("message", "Tebrikler! Kasa sesli uyarı ve hatırlatıcı alarm sistemi kusursuz kuruldu. Vaktinde güvenli bildirimler alacaksınız.")
            putExtra("id", 99999)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            99999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleAlarmCompat(alarmManager, testTime, pendingIntent)
        Log.d(TAG, "Scheduled test alarm for 5 seconds in future")
    }

    private fun cancelAlarm(context: Context, id: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, KasaAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun scheduleAlarmCompat(alarmManager: AlarmManager, timeInMillis: Long, pendingIntent: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            // Safeguard against missing schedule exact alarm permission on API 33+
            alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        }
    }
}
