package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.YapeGuardApp
import com.example.data.EstadoAtencion
import com.example.data.NuevoPagoInsert
import com.example.data.PagoYape
import com.example.data.RolUsuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class YapeNotificationListenerService : NotificationListenerService() {

    private val tag = "YapeListenerService"
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val YAPE_PACKAGE = "com.bcp.innovacxion.yapeapp"
        @Volatile
        var isListenerConnected: Boolean = false
            private set
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        isListenerConnected = true
        Log.i(tag, "NotificationListener conectado y blindado")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        isListenerConnected = false
        Log.w(tag, "NotificationListener desconectado! Solicitando requestRebind inmediato...")
        runCatching {
            requestRebind(ComponentName(this, YapeNotificationListenerService::class.java))
        }.onFailure {
            Log.e(tag, "Error en requestRebind", it)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return

        // Evitar procesar nuestras propias notificaciones persistentes
        if (sbn.packageName == packageName) return

        // Ignorar notificaciones de resumen agrupado sin contenido real
        if ((sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) {
            return
        }

        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()

        val combinedText = listOf(title, bigText.ifBlank { text }, subText)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .trim()

        if (combinedText.isBlank()) return

        serviceScope.launch {
            try {
                val app = YapeGuardApp.instance
                val keepAliveSettings = app.preferences.getKeepAliveSettingsOnce()
                val isOfficialYape = sbn.packageName == YAPE_PACKAGE
                val customAllowedPkg = keepAliveSettings.customPackageFilter.trim()
                val isTestPkgAllowed = keepAliveSettings.allowTestPackages &&
                    (customAllowedPkg.isBlank() || sbn.packageName == customAllowedPkg ||
                        combinedText.contains("Yape", ignoreCase = true) ||
                        combinedText.contains("S/", ignoreCase = true))

                if (!isOfficialYape && !isTestPkgAllowed) {
                    return@launch
                }

                val (usuario, tienda) = app.preferences.getSavedSessionOnce()
                if (usuario == null || tienda == null || usuario.rol != RolUsuario.JEFE) {
                    return@launch
                }

                val parsed = YapeRegexParser.parse(combinedText, tienda.regexPersonalizado)
                    ?: YapeRegexParser.parse(bigText.ifBlank { text }, tienda.regexPersonalizado)
                    ?: return@launch

                // Filtro Anti-Duplicados (Idempotencia de 15 segundos)
                if (YapeRegexParser.isDuplicateWithinWindow(parsed.nombrePagador, parsed.monto)) {
                    Log.d(tag, "Notificación duplicada descartada por LruCache: ${parsed.nombrePagador} S/ ${parsed.monto}")
                    return@launch
                }

                val risk = YapeRegexParser.classifyRisk(
                    monto = parsed.monto,
                    montoMinimoAlerta = tienda.montoMinimoAlerta,
                    montoAltoAlerta = tienda.montoAltoAlerta,
                    isSimulation = false
                )

                val insert = NuevoPagoInsert(
                    tiendaId = tienda.id,
                    nombrePagador = parsed.nombrePagador,
                    monto = parsed.monto,
                    codigoSeguridad = parsed.codigoSeguridad,
                    textoNotificacionRaw = parsed.rawText,
                    nivelRiesgo = risk,
                    estadoAtencion = EstadoAtencion.PENDIENTE,
                    anunciadoAltavoz = false
                )

                app.repository.registrarPagoConColaOffline(insert)
                if (tienda.ttsHabilitado && tienda.ttsEnJefe) {
                    val localPago = PagoYape(
                        id = "local-${System.currentTimeMillis()}",
                        tiendaId = tienda.id,
                        nombrePagador = parsed.nombrePagador,
                        monto = parsed.monto,
                        codigoSeguridad = parsed.codigoSeguridad,
                        textoNotificacionRaw = parsed.rawText,
                        nivelRiesgo = risk,
                        estadoAtencion = EstadoAtencion.PENDIENTE
                    )
                    app.voiceManager.enqueueIncomingPayment(localPago, tienda.toVoiceSettings())
                }
                Log.i(tag, "Pago Yape interceptado y enviado: ${parsed.nombrePagador} - S/ ${parsed.monto}")
            } catch (e: Exception) {
                Log.e(tag, "Error procesando notificación interceptada", e)
            }
        }
    }

    override fun onDestroy() {
        isListenerConnected = false
        serviceScope.cancel()
        super.onDestroy()
    }
}
