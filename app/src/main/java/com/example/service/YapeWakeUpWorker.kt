package com.example.service

import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.YapeGuardApp
import com.example.data.SystemShieldHealth
import java.util.concurrent.TimeUnit

class YapeWakeUpWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settings = YapeGuardApp.instance.preferences.getKeepAliveSettingsOnce()
        if (!settings.yapeWakeUpWorkerEnabled) {
            return Result.success()
        }
        val installed = SystemShieldUtils.isYapeInstalled(applicationContext)
        val bucket = SystemShieldUtils.getYapeStandbyBucketInfo(applicationContext)
        Log.i("YapeWakeUpWorker", "Pulso de salud Yape: instalada=$installed, bucket=${bucket.first}")

        // Reintentar reconectar listener si se hubiese soltado
        if (!YapeNotificationListenerService.isListenerConnected &&
            SystemShieldUtils.isNotificationListenerEnabled(applicationContext)
        ) {
            runCatching {
                android.service.notification.NotificationListenerService.requestRebind(
                    ComponentName(applicationContext, YapeNotificationListenerService::class.java)
                )
            }
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "YapeWakeUpPeriodicWork"

        fun schedulePeriodic(context: Context) {
            val req = PeriodicWorkRequestBuilder<YapeWakeUpWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        }

        fun cancelPeriodic(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}

object SystemShieldUtils {

    const val YAPE_PACKAGE = "com.bcp.innovacxion.yapeapp"

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?: return false
        val expected = ComponentName(context, YapeNotificationListenerService::class.java).flattenToString()
        val shortExpected = ComponentName(context, YapeNotificationListenerService::class.java).flattenToShortString()
        return flat.split(":").any { it.equals(expected, ignoreCase = true) || it.equals(shortExpected, ignoreCase = true) }
    }

    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun isPostNotificationsGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isYapeInstalled(context: Context): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    YAPE_PACKAGE,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(YAPE_PACKAGE, 0)
            }
            true
        }.getOrDefault(false)
    }

    fun getYapeStandbyBucketInfo(context: Context): Pair<String, Boolean> {
        if (!isYapeInstalled(context)) return "No instalada" to false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return "Activo (API < 28)" to true
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            val bucket = usm?.appStandbyBucket ?: return "Desconocido" to true
            when (bucket) {
                UsageStatsManager.STANDBY_BUCKET_ACTIVE -> "ACTIVO (Óptimo)" to true
                UsageStatsManager.STANDBY_BUCKET_WORKING_SET -> "WORKING SET (Bueno)" to true
                UsageStatsManager.STANDBY_BUCKET_FREQUENT -> "FRECUENTE (Normal)" to true
                UsageStatsManager.STANDBY_BUCKET_RARE -> "RARE (Riesgo de retraso)" to false
                UsageStatsManager.STANDBY_BUCKET_RESTRICTED -> "RESTRINGIDO (Bloqueado)" to false
                else -> "EXEMPT / Óptimo" to true
            }
        }.getOrDefault("Activo" to true)
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun requestIgnoreBatteryOptimizations(context: Context) {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    fun openYapeBatteryDetails(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", YAPE_PACKAGE, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun warmUpYapeApp(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(YAPE_PACKAGE)
            ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }

    fun forceRebindNotificationListener(context: Context) {
        runCatching {
            android.service.notification.NotificationListenerService.requestRebind(
                ComponentName(context, YapeNotificationListenerService::class.java)
            )
        }
    }

    fun buildHealthSnapshot(
        context: Context,
        realtimeConnected: Boolean,
        offlineQueueCount: Int,
        lastHeartbeatTime: String
    ): SystemShieldHealth {
        val (bucketLabel, bucketHealthy) = getYapeStandbyBucketInfo(context)
        return SystemShieldHealth(
            notificationListenerGranted = isNotificationListenerEnabled(context),
            batteryOptimizationIgnored = isBatteryOptimizationIgnored(context),
            postNotificationsGranted = isPostNotificationsGranted(context),
            yapeInstalled = isYapeInstalled(context),
            yapeStandbyBucketLabel = bucketLabel,
            yapeStandbyHealthy = bucketHealthy,
            keepAliveServiceRunning = PermanentKeepAliveService.isRunning,
            realtimeConnected = realtimeConnected,
            offlineQueueCount = offlineQueueCount,
            lastHeartbeatTime = lastHeartbeatTime
        )
    }
}
