package nz.ac.canterbury.seng303.seng303_assignment_2.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import nz.ac.canterbury.seng303.seng303_assignment_2.AppDatabase

class LeaderboardResetWorker(
    private val context: Context,
    params: WorkerParameters
): CoroutineWorker(context, params) {
    private val notificationHelper = NotificationHelper(context)

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val userDao = db.userDao()

        userDao.resetAllDistances()

        notificationHelper.showNotification(
            context,
            title = "Leaderboard Reset",
            content = "Your distance reset! Walk hard today!"
        )

        return Result.success()
    }
}