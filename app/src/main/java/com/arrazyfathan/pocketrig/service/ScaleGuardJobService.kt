package com.arrazyfathan.pocketrig.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.arrazyfathan.pocketrig.di.PocketRigKoin
import com.arrazyfathan.pocketrig.domain.repository.PocketRigRepository
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ScaleGuardJobService : JobService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeGuardJob: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val repo = PocketRigKoin.get<PocketRigRepository>(this)
        if (!repo.getCurrentState().isAutoLockEnabled) {
            return false
        }

        repo.enforceAnimationScale()
        SurfaceSyncNotifier.notifyAll(this)

        activeGuardJob?.cancel()
        activeGuardJob = serviceScope.launch {
            delay(150L.milliseconds)
            if (repo.getCurrentState().isAutoLockEnabled) {
                repo.enforceAnimationScale()
            }

            delay(250L.milliseconds)
            if (repo.getCurrentState().isAutoLockEnabled) {
                repo.enforceAnimationScale()
                schedule(this@ScaleGuardJobService)
            }
            SurfaceSyncNotifier.notifyAll(this@ScaleGuardJobService)
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        activeGuardJob?.cancel()
        if (PocketRigKoin.get<PocketRigRepository>(this).getCurrentState().isAutoLockEnabled) {
            schedule(this)
        }
        return false
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val JOB_ID = 1005

        @JvmStatic
        fun schedule(context: Context) {
            val repo = PocketRigKoin.get<PocketRigRepository>(context)
            if (!repo.getCurrentState().isAutoLockEnabled) {
                return
            }
            val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
            val component = ComponentName(context, ScaleGuardJobService::class.java)

            val watchedUris = listOf(
                Settings.Global.getUriFor(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED),
                Settings.Global.getUriFor(Settings.Global.WINDOW_ANIMATION_SCALE),
                Settings.Global.getUriFor(Settings.Global.TRANSITION_ANIMATION_SCALE),
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
            )

            val builder = JobInfo.Builder(JOB_ID, component)
                .setTriggerContentUpdateDelay(0L)
                .setTriggerContentMaxDelay(50L)

            watchedUris.forEach { uri ->
                builder.addTriggerContentUri(JobInfo.TriggerContentUri(uri, 0))
            }

            scheduler.schedule(builder.build())
        }

        @JvmStatic
        fun cancel(context: Context) {
            context.getSystemService(JobScheduler::class.java)?.cancel(JOB_ID)
        }
    }
}
