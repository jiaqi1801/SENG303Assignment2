package nz.ac.canterbury.seng303.seng303_assignment_2.util

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

fun scheduleDailyReset(context: Context) {
    val currentTime = Calendar.getInstance()
    val dueTime = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        if (before(currentTime)) add(Calendar.DAY_OF_MONTH, 1)
    }

    val delay = dueTime.timeInMillis - currentTime.timeInMillis

    val workRequest = OneTimeWorkRequestBuilder<LeaderboardResetWorker>()
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .addTag("daily_leaderboard_reset")
        .build()

    WorkManager.getInstance(context).enqueue(workRequest)
}