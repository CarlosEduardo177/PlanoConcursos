package br.com.planoconcursos

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.*
import br.com.planoconcursos.data.*
import java.util.concurrent.TimeUnit

fun Context.needsPermission() = Build.VERSION.SDK_INT >= 33 &&
    checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

suspend fun notifyReport(base: Context) {
    if (base.needsPermission()) return
    val c = base.localized()
    val r = buildReport(AppDatabase.get(base).sessions().since(System.currentTimeMillis() - FIVE_DAYS_MS))
    val text = c.getString(
        R.string.notif_text, r.sessions, r.questions,
        r.math.percent, r.portuguese.percent, r.specific.percent,
    )
    val manager = base.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel("report", c.getString(R.string.report), NotificationManager.IMPORTANCE_DEFAULT)
    )
    val open = PendingIntent.getActivity(
        base, 0,
        Intent(base, MainActivity::class.java).putExtra("report", true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    manager.notify(
        1, Notification.Builder(base, "report")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(c.getString(R.string.report))
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
    )
}

class ReportWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        notifyReport(applicationContext)
        return Result.success()
    }
}

fun scheduleReport(context: Context) {
    val request = PeriodicWorkRequestBuilder<ReportWorker>(5, TimeUnit.DAYS)
        .setInitialDelay(5, TimeUnit.DAYS).build()
    WorkManager.getInstance(context)
        .enqueueUniquePeriodicWork("report", ExistingPeriodicWorkPolicy.KEEP, request)
}
