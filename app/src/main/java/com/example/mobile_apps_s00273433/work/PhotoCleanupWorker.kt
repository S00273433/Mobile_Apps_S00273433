package com.example.mobile_apps_s00273433.work

import android.content.Context
import android.util.Log
import androidx.work.*
import com.example.mobile_apps_s00273433.data.AppDatabase
import com.example.mobile_apps_s00273433.util.photoDir
import java.util.concurrent.TimeUnit

class PhotoCleanupWorker(context: Context, params: WorkerParameters) :CoroutineWorker(context, params)
{
    override suspend fun doWork(): Result {
        val inUse =
            AppDatabase.get(applicationContext).projectDao().getPhotoPaths().toSet()
        val unused = photoDir(applicationContext).listFiles().orEmpty()
            .filter { it.absolutePath !in inUse }
        val deleted = unused.count { it.delete() }
        Log.i(TAG, "Deleted $deleted unused photo(s)")
        return Result.success(workDataOf(KEY_DELETED to deleted))
    }

    companion object {
        private const val TAG = "PhotoCleanup"
        private const val WORK_NAME = "photo_cleanup"
        const val KEY_DELETED = "deleted"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<PhotoCleanupWorker>(1,
                TimeUnit.DAYS)

                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}