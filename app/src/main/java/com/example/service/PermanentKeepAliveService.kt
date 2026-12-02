package com.example.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.YapeGuardApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PermanentKeepAliveService : Service() {

    private val tag = "PermanentKeepAlive"
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var heartbeatJob: Job? = null
    private var silentAudioJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    companion object {
        const val CHANNEL_ID = "yapeguard_keepalive_channel"
        const val NOTIFICATION_ID = 2026
        const val ACTION_START = "com.example.ACTION_START_KEEPALIVE"
        const val ACTION_REFRESH_LOCKS = "com.example.ACTION_REFRESH_LOCKS"
        const val ACTION_STOP = "com.example.ACTION_STOP_KEEPALIVE"

        @Volatile
        var isRunning: Boolean = false
            private set

        fun start(context: Context) {
            val intent = Intent(context, PermanentKeepAliveService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun refreshLocks(context: Context) {
            val intent = Intent(context, PermanentKeepAliveService::class.java).apply {
                action = ACTION_REFRESH_LOCKS
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PermanentKeepAliveService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        createNotificationChannel()
        startForegroundCompat()
        registerNetworkMonitor()
        startHeartbeatLoop()
        serviceScope.launch {
            YapeGuardApp.instance.preferences.setServiceRunning(true)
            applyKeepAliveSettings()
        }
        Log.i(tag, "PermanentKeepAliveService iniciado")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                releaseHardwareLocks()
                stopSilentAudioLoop()
                isRunning = false
                serviceScope.launch { YapeGuardApp.instance.preferences.setServiceRunning(false) }
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_REFRESH_LOCKS -> {
                serviceScope.launch { applyKeepAliveSettings() }
            }
            else -> {
                startForegroundCompat()
                serviceScope.launch { applyKeepAliveSettings() }
            }
        }
        return START_STICKY
    }

    private fun startForegroundCompat() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.keep_alive_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.keep_alive_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.keep_alive_notification_title))
            .setContentText(getString(R.string.keep_alive_notification_text))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()
    }

    private suspend fun applyKeepAliveSettings() {
        val settings = YapeGuardApp.instance.preferences.getKeepAliveSettingsOnce()
        if (settings.wakeLockEnabled) acquireWakeLock() else releaseWakeLock()
        if (settings.wifiLockEnabled) acquireWifiLock() else releaseWifiLock()
        if (settings.silentAudioAntiKill) startSilentAudioLoop() else stopSilentAudioLoop()
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "YapeGuardPro::KeepAliveWakeLock").apply {
            setReferenceCounted(false)
            acquire()
        }
        Log.d(tag, "PARTIAL_WAKE_LOCK adquirido")
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    @Suppress("DEPRECATION")
    private fun acquireWifiLock() {
        if (wifiLock?.isHeld == true) return
        val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            WifiManager.WIFI_MODE_FULL_LOW_LATENCY
        } else {
            WifiManager.WIFI_MODE_FULL_HIGH_PERF
        }
        wifiLock = wm.createWifiLock(mode, "YapeGuardPro::WifiLowLatencyLock").apply {
            setReferenceCounted(false)
            acquire()
        }
        Log.d(tag, "WifiLock de baja latencia adquirido")
    }

    private fun releaseWifiLock() {
        runCatching {
            if (wifiLock?.isHeld == true) wifiLock?.release()
        }
        wifiLock = null
    }

    private fun startSilentAudioLoop() {
        if (silentAudioJob?.isActive == true) return
        silentAudioJob = serviceScope.launch(Dispatchers.Default) {
            val sampleRate = 8000
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val silenceBuffer = ShortArray(bufferSize / 2) { 1 } // Pulso imperceptible de 1 LSB
            runCatching {
                track.setVolume(0.001f)
                track.play()
                while (isActive) {
                    track.write(silenceBuffer, 0, silenceBuffer.size)
                    delay(450L)
                }
            }.onFailure {
                Log.w(tag, "Audio silencioso detenido: ${it.message}")
            }
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun stopSilentAudioLoop() {
        silentAudioJob?.cancel()
        silentAudioJob = null
    }

    private fun startHeartbeatLoop() {
        heartbeatJob?.cancel()
        heartbeatJob = serviceScope.launch {
            val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            while (isActive) {
                try {
                    val app = YapeGuardApp.instance
                    val (usuario, _) = app.preferences.getSavedSessionOnce()
                    if (usuario != null && app.repository.isConfigured) {
                        app.repository.enviarHeartbeat(usuario.id, true)
                        app.repository.flushOfflineQueue()
                        app.preferences.setLastHeartbeat(formatter.format(Date()))
                    }
                } catch (e: Exception) {
                    Log.w(tag, "Heartbeat error: ${e.message}")
                }
                delay(25_000L)
            }
        }
    }

    private fun registerNetworkMonitor() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            @Volatile
            private var hadNetworkLoss = false

            override fun onAvailable(network: Network) {
                val wasLost = hadNetworkLoss
                hadNetworkLoss = false
                serviceScope.launch {
                    val app = YapeGuardApp.instance
                    val (usuario, tienda) = app.preferences.getSavedSessionOnce()
                    if (usuario != null && tienda != null && app.repository.isConfigured) {
                        app.repository.flushOfflineQueue()
                        app.repository.reconectarRealtime(tienda.id, force = wasLost)
                    }
                }
            }

            override fun onLost(network: Network) {
                hadNetworkLoss = true
                YapeGuardApp.instance.repository.markRealtimeDisconnected()
            }
        }
        networkCallback = callback
        runCatching { cm.registerNetworkCallback(request, callback) }
    }

    private fun unregisterNetworkMonitor() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        networkCallback?.let { cb ->
            runCatching { cm.unregisterNetworkCallback(cb) }
        }
        networkCallback = null
    }

    private fun releaseHardwareLocks() {
        releaseWakeLock()
        releaseWifiLock()
    }

    private fun scheduleResurrectionAlarm() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val restartIntent = Intent(applicationContext, BootReceiver::class.java).apply {
            action = BootReceiver.ACTION_RESTART_KEEPALIVE
        }
        val pendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            2027,
            restartIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = SystemClock.elapsedRealtime() + 3_000L
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        scheduleResurrectionAlarm()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        isRunning = false
        unregisterNetworkMonitor()
        releaseHardwareLocks()
        stopSilentAudioLoop()
        heartbeatJob?.cancel()
        serviceScope.cancel()
        scheduleResurrectionAlarm()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
