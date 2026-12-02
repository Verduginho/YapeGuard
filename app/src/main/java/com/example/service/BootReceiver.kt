package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.YapeGuardApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_RESTART_KEEPALIVE = "com.example.ACTION_RESTART_KEEPALIVE"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        Log.i("YapeGuardBootReceiver", "Evento recibido: $action")
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == ACTION_RESTART_KEEPALIVE
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val (user, tienda) = YapeGuardApp.instance.preferences.getSavedSessionOnce()
                    if (user != null && tienda != null) {
                        PermanentKeepAliveService.start(context)
                        YapeWakeUpWorker.schedulePeriodic(context)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
