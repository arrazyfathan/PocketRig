package com.arrazyfathan.pocketrig.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import com.arrazyfathan.pocketrig.R
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.model.RigProfile
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository

class AutoRevertJobService : JobService() {

    override fun onStartJob(params: JobParameters): Boolean {
        val repo = PocketRigKoin.get<PocketRigRepository>(this)
        val state = repo.getCurrentState()
        if (state.hasPermission && state.isDevOptionsEnabled) {
            repo.applyProfile(RigProfile.POCKET_SAFE)
            ScaleGuardJobService.schedule(this)
            Toast.makeText(
                this,
                getString(R.string.sys_toast_auto_reverted),
                Toast.LENGTH_SHORT
            ).show()
        }
        return false
    }

    override fun onStopJob(params: JobParameters): Boolean = false

    companion object {
        private const val JOB_ID = 1006

        @JvmStatic
        fun schedule(context: Context, delayMillis: Long) {
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            val component = ComponentName(context, AutoRevertJobService::class.java)

            val jobInfo = JobInfo.Builder(JOB_ID, component)
                .setMinimumLatency(delayMillis)
                .setOverrideDeadline(delayMillis + 15_000L)
                .build()

            scheduler.schedule(jobInfo)
        }

        @JvmStatic
        fun cancel(context: Context) {
            context.getSystemService(JobScheduler::class.java)?.cancel(JOB_ID)
        }
    }
}
