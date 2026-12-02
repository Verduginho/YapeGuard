package com.example.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class RolUsuario {
    JEFE,
    EMPLEADO
}

@Serializable
enum class NivelRiesgo(val etiqueta: String) {
    SEGURO("Seguro"),
    SOSPECHOSO_MONTO_BAJO("Monto Bajo"),
    MONTO_ALTO("Monto Alto"),
    POSIBLE_DUPLICADO("Posible Duplicado"),
    PRUEBA_SISTEMA("Prueba")
}

@Serializable
enum class EstadoAtencion(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    VERIFICADO_DESPACHADO("Despachado"),
    OBSERVADO_FRAUDE("Observado Fraude")
}

@Serializable
enum class ChimeType(val label: String, val subtitle: String) {
    ARPEGIO_CRISTALINO("Arpegio Cristalino Boutique", "Acorde armónico suave estilo banca privada"),
    CAMPANA_CONCIERGE("Campana Concierge Dual", "Timbre cálido y distinguido de recepción"),
    CAJA_REGISTRADORA("Caja Registradora Clásica", "Doble tono metálico comercial"),
    PULSO_SUAVE("Pulso Sutil", "Nota única minimalista"),
    SIN_SONIDO("Solo Voz Elegante", "Sin timbre previo")
}

@Serializable
enum class EleganceVoiceProfile(
    val label: String,
    val description: String,
    val defaultRate: Float,
    val defaultPitch: Float
) {
    SOFIA_EJECUTIVA(
        label = "Sofía Ejecutiva",
        description = "Serena, pausada y distinguida (Banca Privada)",
        defaultRate = 0.94f,
        defaultPitch = 0.98f
    ),
    VALERIA_CONCIERGE(
        label = "Valeria Concierge",
        description = "Cálida, nítida y cordial para mostrador",
        defaultRate = 0.98f,
        defaultPitch = 1.04f
    ),
    ELENA_BOUTIQUE(
        label = "Elena Boutique",
        description = "Cadencia profunda, pausada y elegante",
        defaultRate = 0.89f,
        defaultPitch = 0.92f
    ),
    PERSONALIZADA(
        label = "Ajuste Fino Manual",
        description = "Control preciso de velocidad, tono y motor",
        defaultRate = 0.95f,
        defaultPitch = 1.00f
    )
}

@Serializable
data class TiendaConfig(
    val id: String = "",
    @SerialName("nombre_comercial") val nombreComercial: String = "",
    @SerialName("ruc_o_alias") val rucOAlias: String = "",
    @SerialName("monto_minimo_alerta") val montoMinimoAlerta: Double = 1.00,
    @SerialName("monto_alto_alerta") val montoAltoAlerta: Double = 100.00,
    @SerialName("regex_personalizado") val regexPersonalizado: String = "",
    @SerialName("tts_habilitado") val ttsHabilitado: Boolean = true,
    @SerialName("tts_en_jefe") val ttsEnJefe: Boolean = true,
    @SerialName("tts_repeticiones") val ttsRepeticiones: Int = 2,
    @SerialName("tts_intervalo_seg") val ttsIntervaloSeg: Int = 2,
    @SerialName("tts_velocidad") val ttsVelocidad: Float = 0.94f,
    @SerialName("tts_tono") val ttsTono: Float = 0.98f,
    @SerialName("tts_volumen_auto") val ttsVolumenAuto: Boolean = true,
    @SerialName("tts_volumen_porcentaje") val ttsVolumenPorcentaje: Int = 95,
    @SerialName("tts_timbre") val ttsTimbre: String = ChimeType.ARPEGIO_CRISTALINO.name,
    @SerialName("tts_perfil_voz") val ttsPerfilVoz: String = EleganceVoiceProfile.SOFIA_EJECUTIVA.name,
    @SerialName("tts_voz_nombre") val ttsVozNombre: String = "",
    @SerialName("tts_plantilla") val ttsPlantilla: String = "Pago confirmado... {monto} soles... enviado por {nombre}.",
    @SerialName("tts_plantilla_alerta") val ttsPlantillaAlerta: String = "Atención en caja... alerta de monto bajo... {monto} soles... de {nombre}. Verificar comprobante.",
    @SerialName("creado_en") val creadoEn: String = ""
) {
    fun resolvedChime(): ChimeType {
        return runCatching { ChimeType.valueOf(ttsTimbre) }.getOrDefault(ChimeType.ARPEGIO_CRISTALINO)
    }

    fun resolvedProfile(): EleganceVoiceProfile {
        return runCatching { EleganceVoiceProfile.valueOf(ttsPerfilVoz) }.getOrDefault(EleganceVoiceProfile.SOFIA_EJECUTIVA)
    }

    fun toVoiceSettings(): VoiceSettings {
        return VoiceSettings(
            enabled = ttsHabilitado,
            speakOnBossDevice = ttsEnJefe,
            repetitions = ttsRepeticiones.coerceIn(1, 5),
            intervalSeconds = ttsIntervaloSeg.coerceIn(1, 8),
            forceMaxVolume = ttsVolumenAuto,
            targetVolumePercent = ttsVolumenPorcentaje.coerceIn(50, 100),
            speechRate = ttsVelocidad.coerceIn(0.70f, 1.40f),
            speechPitch = ttsTono.coerceIn(0.75f, 1.35f),
            chimeType = resolvedChime(),
            voiceProfile = resolvedProfile(),
            preferredVoiceName = ttsVozNombre,
            template = ttsPlantilla.ifBlank { "Pago confirmado... {monto} soles... enviado por {nombre}." },
            alertTemplate = ttsPlantillaAlerta.ifBlank { "Atención en caja... alerta de monto bajo... {monto} soles... de {nombre}. Verificar comprobante." }
        )
    }

    fun withVoiceSettings(settings: VoiceSettings): TiendaConfig {
        return copy(
            ttsHabilitado = settings.enabled,
            ttsEnJefe = settings.speakOnBossDevice,
            ttsRepeticiones = settings.repetitions.coerceIn(1, 5),
            ttsIntervaloSeg = settings.intervalSeconds.coerceIn(1, 8),
            ttsVelocidad = settings.speechRate.coerceIn(0.70f, 1.40f),
            ttsTono = settings.speechPitch.coerceIn(0.75f, 1.35f),
            ttsVolumenAuto = settings.forceMaxVolume,
            ttsVolumenPorcentaje = settings.targetVolumePercent.coerceIn(50, 100),
            ttsTimbre = settings.chimeType.name,
            ttsPerfilVoz = settings.voiceProfile.name,
            ttsVozNombre = settings.preferredVoiceName.trim(),
            ttsPlantilla = settings.template.trim(),
            ttsPlantillaAlerta = settings.alertTemplate.trim()
        )
    }
}

@Serializable
data class UsuarioApp(
    val id: String = "",
    @SerialName("tienda_id") val tiendaId: String = "",
    @SerialName("jefe_id") val jefeId: String? = null,
    val username: String = "",
    @SerialName("nombre_completo") val nombreCompleto: String = "",
    val rol: RolUsuario = RolUsuario.EMPLEADO,
    @SerialName("caja_asignada") val cajaAsignada: String = "Caja Principal",
    val activo: Boolean = true,
    @SerialName("en_linea") val enLinea: Boolean = false,
    @SerialName("ultimo_latido") val ultimoLatido: String? = null,
    @SerialName("creado_en") val creadoEn: String = ""
)

@Serializable
data class CategoriaTransaccion(
    val id: String = "",
    @SerialName("tienda_id") val tiendaId: String = "",
    val nombre: String = "",
    @SerialName("color_hex") val colorHex: String = "#2DD4BF",
    @SerialName("icono_nombre") val iconoNombre: String = "storefront",
    @SerialName("es_sistema") val esSistema: Boolean = false,
    @SerialName("creado_en") val creadoEn: String = ""
)

@Serializable
data class PagoYape(
    val id: String = "",
    @SerialName("tienda_id") val tiendaId: String = "",
    @SerialName("nombre_pagador") val nombrePagador: String = "",
    val monto: Double = 0.0,
    @SerialName("codigo_seguridad") val codigoSeguridad: String? = null,
    @SerialName("texto_notificacion_raw") val textoNotificacionRaw: String = "",
    @SerialName("categoria_id") val categoriaId: String? = null,
    @SerialName("nivel_riesgo") val nivelRiesgo: NivelRiesgo = NivelRiesgo.SEGURO,
    @SerialName("estado_atencion") val estadoAtencion: EstadoAtencion = EstadoAtencion.PENDIENTE,
    @SerialName("atendido_por_id") val atendidoPorId: String? = null,
    @SerialName("atendido_por_nombre") val atendidoPorNombre: String? = null,
    @SerialName("nota_empleado") val notaEmpleado: String? = null,
    @SerialName("anunciado_altavoz") val anunciadoAltavoz: Boolean = false,
    @SerialName("fecha_hora") val fechaHora: String = ""
)

@Serializable
data class NuevoPagoInsert(
    @SerialName("tienda_id") val tiendaId: String,
    @SerialName("nombre_pagador") val nombrePagador: String,
    val monto: Double,
    @SerialName("codigo_seguridad") val codigoSeguridad: String? = null,
    @SerialName("texto_notificacion_raw") val textoNotificacionRaw: String,
    @SerialName("categoria_id") val categoriaId: String? = null,
    @SerialName("nivel_riesgo") val nivelRiesgo: NivelRiesgo = NivelRiesgo.SEGURO,
    @SerialName("estado_atencion") val estadoAtencion: EstadoAtencion = EstadoAtencion.PENDIENTE,
    @SerialName("anunciado_altavoz") val anunciadoAltavoz: Boolean = false
)

@Serializable
data class PendingPaymentQueueItem(
    val localId: String,
    val insert: NuevoPagoInsert,
    val createdEpochMs: Long
)

@Serializable
data class VoiceSettings(
    val enabled: Boolean = true,
    val speakOnBossDevice: Boolean = true,
    val repetitions: Int = 2,
    val intervalSeconds: Int = 2,
    val forceMaxVolume: Boolean = true,
    val targetVolumePercent: Int = 95,
    val speechRate: Float = 0.94f,
    val speechPitch: Float = 0.98f,
    val chimeType: ChimeType = ChimeType.ARPEGIO_CRISTALINO,
    val voiceProfile: EleganceVoiceProfile = EleganceVoiceProfile.SOFIA_EJECUTIVA,
    val preferredVoiceName: String = "",
    val template: String = "Pago confirmado... {monto} soles... enviado por {nombre}.",
    val alertTemplate: String = "Atención en caja... alerta de monto bajo... {monto} soles... de {nombre}. Verificar comprobante."
)

data class AvailableVoiceInfo(
    val engineName: String,
    val displayLabel: String,
    val localeTag: String,
    val qualityLabel: String
)

@Serializable
data class KeepAliveSettings(
    val wakeLockEnabled: Boolean = true,
    val wifiLockEnabled: Boolean = true,
    val silentAudioAntiKill: Boolean = false,
    val yapeWakeUpWorkerEnabled: Boolean = true,
    val allowTestPackages: Boolean = false,
    val customPackageFilter: String = ""
)

data class SystemShieldHealth(
    val notificationListenerGranted: Boolean = false,
    val batteryOptimizationIgnored: Boolean = false,
    val postNotificationsGranted: Boolean = false,
    val yapeInstalled: Boolean = false,
    val yapeStandbyBucketLabel: String = "Desconocido",
    val yapeStandbyHealthy: Boolean = false,
    val keepAliveServiceRunning: Boolean = false,
    val realtimeConnected: Boolean = false,
    val offlineQueueCount: Int = 0,
    val lastHeartbeatTime: String = "--:--:--"
) {
    val healthPercent: Int
        get() {
            var score = 0
            if (notificationListenerGranted) score += 30
            if (batteryOptimizationIgnored) score += 20
            if (keepAliveServiceRunning) score += 20
            if (realtimeConnected) score += 15
            if (yapeInstalled) score += 10
            if (postNotificationsGranted) score += 5
            return score.coerceIn(0, 100)
        }
}

sealed interface AuthResult {
    data class Success(val usuario: UsuarioApp, val tienda: TiendaConfig) : AuthResult
    data class Error(val message: String) : AuthResult
}

sealed interface SimpleOpResult {
    data object Success : SimpleOpResult
    data class Error(val message: String) : SimpleOpResult
}

enum class TtsSyncState {
    SYNCED,
    SYNCING,
    LOCAL_ONLY_SCHEMA,
    LOCAL_ONLY_OFFLINE
}

sealed interface TtsSyncResult {
    data class CloudSynced(val tienda: TiendaConfig) : TtsSyncResult
    data class LocalOnlySchemaOutdated(val message: String) : TtsSyncResult
    data class LocalOnlyError(val message: String) : TtsSyncResult
}
