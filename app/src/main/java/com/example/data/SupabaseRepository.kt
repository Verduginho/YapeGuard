package com.example.data

import android.util.Log
import com.example.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeOldRecord
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.UUID

sealed interface RealtimeEvent {
    data class PagoInsertado(val pago: PagoYape) : RealtimeEvent
    data class PagoActualizado(val pago: PagoYape) : RealtimeEvent
    data class PagoEliminado(val pagoId: String) : RealtimeEvent
    data class UsuarioActualizado(val usuario: UsuarioApp) : RealtimeEvent
    data class UsuarioInsertado(val usuario: UsuarioApp) : RealtimeEvent
    data class UsuarioEliminado(val usuarioId: String) : RealtimeEvent
    data class CategoriaCambiada(val tiendaId: String) : RealtimeEvent
    data class TiendaActualizada(val tienda: TiendaConfig) : RealtimeEvent
}

class SupabaseRepository(
    private val preferences: AppPreferences
) {
    private val tag = "SupabaseRepository"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val flushMutex = Mutex()
    private val realtimeMutex = Mutex()

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val _realtimeConnected = MutableStateFlow(false)
    val realtimeConnected: StateFlow<Boolean> = _realtimeConnected.asStateFlow()

    private val _realtimeEvents = MutableSharedFlow<RealtimeEvent>(extraBufferCapacity = 64)
    val realtimeEvents: SharedFlow<RealtimeEvent> = _realtimeEvents.asSharedFlow()

    private val realtimeStateLock = Any()
    private var activeChannel: RealtimeChannel? = null
    @Volatile
    private var realtimeJob: Job? = null
    @Volatile
    private var subscribedTiendaId: String? = null

    val isConfigured: Boolean
        get() {
            val url = BuildConfig.SUPABASE_URL.trim()
            val key = BuildConfig.SUPABASE_ANON_KEY.trim()
            return url.startsWith("https://") &&
                !url.contains("YOUR_PROJECT_ID") &&
                key.isNotBlank() &&
                !key.contains("YOUR_SUPABASE_ANON_KEY")
        }

    val client: SupabaseClient? by lazy {
        if (!isConfigured) {
            Log.w(tag, "Supabase URL o ANON_KEY aún no configurados en Secrets.")
            null
        } else {
            createSupabaseClient(
                supabaseUrl = BuildConfig.SUPABASE_URL.trim(),
                supabaseKey = BuildConfig.SUPABASE_ANON_KEY.trim()
            ) {
                httpEngine = OkHttp.create()
                defaultSerializer = KotlinXSerializer(json)
                install(Postgrest)
                install(Realtime)
            }
        }
    }

    private fun requireClient(): SupabaseClient {
        return client ?: throw IllegalStateException(
            "Configura SUPABASE_URL y SUPABASE_ANON_KEY en el panel Secrets de AI Studio."
        )
    }

    private fun extractFriendlyError(e: Exception, fallback: String): String {
        val raw = e.message ?: e.localizedMessage ?: return fallback
        val firstLine = raw
            .substringBefore("\nURL:")
            .substringBefore("URL:")
            .trim()
        return firstLine.ifBlank { fallback }.take(180)
    }

    suspend fun login(username: String, password: String): AuthResult {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_username", username.trim())
                put("p_password", password)
            }
            val result = supabase.postgrest.rpc("fn_login_usuario", params).decodeAs<JsonObject>()
            val ok = result["ok"]?.jsonPrimitive?.booleanOrNull == true
            if (!ok) {
                val err = result["error"]?.jsonPrimitive?.content ?: "Credenciales incorrectas"
                return AuthResult.Error(err)
            }
            val userObj = result["usuario"] ?: return AuthResult.Error("Respuesta de usuario vacía")
            val tiendaObj = result["tienda"] ?: return AuthResult.Error("Respuesta de tienda vacía")
            val usuario = json.decodeFromJsonElement<UsuarioApp>(userObj)
            val tienda = decodeTiendaWithLocalTtsFallback(tiendaObj.jsonObject)
            preferences.saveSession(usuario, tienda)
            AuthResult.Success(usuario, tienda)
        } catch (e: Exception) {
            Log.e(tag, "Error en login", e)
            AuthResult.Error(extractFriendlyError(e, "Error de conexión con Supabase"))
        }
    }

    suspend fun registrarJefeInicial(
        nombre: String,
        username: String,
        password: String,
        nombreTienda: String,
        rucOAlias: String
    ): AuthResult {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_nombre", nombre.trim())
                put("p_username", username.trim())
                put("p_password", password)
                put("p_nombre_tienda", nombreTienda.trim())
                put("p_ruc_o_alias", rucOAlias.trim())
            }
            val result = supabase.postgrest.rpc("fn_registrar_jefe_inicial", params).decodeAs<JsonObject>()
            val ok = result["ok"]?.jsonPrimitive?.booleanOrNull == true
            if (!ok) {
                val err = result["error"]?.jsonPrimitive?.content ?: "No se pudo crear el negocio"
                return AuthResult.Error(err)
            }
            val userObj = result["usuario"] ?: return AuthResult.Error("Usuario no devuelto")
            val tiendaObj = result["tienda"] ?: return AuthResult.Error("Tienda no devuelta")
            val usuario = json.decodeFromJsonElement<UsuarioApp>(userObj)
            val tienda = decodeTiendaWithLocalTtsFallback(tiendaObj.jsonObject)
            preferences.saveSession(usuario, tienda)
            AuthResult.Success(usuario, tienda)
        } catch (e: Exception) {
            Log.e(tag, "Error al registrar jefe", e)
            AuthResult.Error(extractFriendlyError(e, "Error al registrar negocio en Supabase"))
        }
    }

    suspend fun crearEmpleado(
        jefeId: String,
        tiendaId: String,
        nombre: String,
        username: String,
        password: String,
        caja: String
    ): Result<UsuarioApp> {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_jefe_id", jefeId)
                put("p_tienda_id", tiendaId)
                put("p_nombre", nombre.trim())
                put("p_username", username.trim())
                put("p_password", password)
                put("p_caja", caja.trim())
            }
            val result = supabase.postgrest.rpc("fn_crear_empleado", params).decodeAs<JsonObject>()
            val ok = result["ok"]?.jsonPrimitive?.booleanOrNull == true
            if (!ok) {
                return Result.failure(Exception(result["error"]?.jsonPrimitive?.content ?: "Error creando empleado"))
            }
            val empJson = result["empleado"] ?: return Result.failure(Exception("Respuesta vacía"))
            Result.success(json.decodeFromJsonElement<UsuarioApp>(empJson))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun editarEmpleado(
        jefeId: String,
        empleadoId: String,
        nombre: String,
        username: String,
        caja: String,
        nuevaPassword: String?
    ): SimpleOpResult {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_jefe_id", jefeId)
                put("p_empleado_id", empleadoId)
                put("p_nombre", nombre.trim())
                put("p_username", username.trim())
                put("p_caja", caja.trim())
                if (!nuevaPassword.isNullOrBlank()) {
                    put("p_nueva_password", nuevaPassword)
                }
            }
            val result = supabase.postgrest.rpc("fn_editar_empleado", params).decodeAs<JsonObject>()
            if (result["ok"]?.jsonPrimitive?.booleanOrNull == true) {
                SimpleOpResult.Success
            } else {
                SimpleOpResult.Error(result["error"]?.jsonPrimitive?.content ?: "Error editando empleado")
            }
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error de red")
        }
    }

    suspend fun cambiarEstadoEmpleado(
        jefeId: String,
        empleadoId: String,
        activo: Boolean
    ): SimpleOpResult {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_jefe_id", jefeId)
                put("p_empleado_id", empleadoId)
                put("p_activo", activo)
            }
            val result = supabase.postgrest.rpc("fn_cambiar_estado_empleado", params).decodeAs<JsonObject>()
            if (result["ok"]?.jsonPrimitive?.booleanOrNull == true) {
                SimpleOpResult.Success
            } else {
                SimpleOpResult.Error(result["error"]?.jsonPrimitive?.content ?: "Error actualizando estado")
            }
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error de red")
        }
    }

    suspend fun eliminarEmpleado(jefeId: String, empleadoId: String): SimpleOpResult {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_jefe_id", jefeId)
                put("p_empleado_id", empleadoId)
            }
            val result = supabase.postgrest.rpc("fn_eliminar_empleado", params).decodeAs<JsonObject>()
            if (result["ok"]?.jsonPrimitive?.booleanOrNull == true) {
                SimpleOpResult.Success
            } else {
                SimpleOpResult.Error(result["error"]?.jsonPrimitive?.content ?: "Error eliminando empleado")
            }
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error de red")
        }
    }

    suspend fun enviarHeartbeat(usuarioId: String, enLinea: Boolean = true): Result<Boolean> {
        return try {
            val supabase = requireClient()
            val params = buildJsonObject {
                put("p_usuario_id", usuarioId)
                put("p_en_linea", enLinea)
            }
            val result = supabase.postgrest.rpc("fn_heartbeat_usuario", params).decodeAs<JsonObject>()
            val existe = result["existe"]?.jsonPrimitive?.booleanOrNull ?: false
            val activo = result["activo"]?.jsonPrimitive?.booleanOrNull ?: false
            Result.success(existe && activo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cargarPagos(tiendaId: String): Result<List<PagoYape>> {
        return try {
            val supabase = requireClient()
            val pagos = supabase.postgrest["pagos_yape"]
                .select {
                    filter { eq("tienda_id", tiendaId) }
                    order("fecha_hora", Order.DESCENDING)
                    limit(200)
                }
                .decodeList<PagoYape>()
            Result.success(pagos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cargarEmpleados(tiendaId: String): Result<List<UsuarioApp>> {
        return try {
            val supabase = requireClient()
            val empleados = supabase.postgrest["usuarios_app"]
                .select {
                    filter {
                        eq("tienda_id", tiendaId)
                        eq("rol", "EMPLEADO")
                    }
                    order("creado_en", Order.DESCENDING)
                }
                .decodeList<UsuarioApp>()
            Result.success(empleados)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cargarCategorias(tiendaId: String): Result<List<CategoriaTransaccion>> {
        return try {
            val supabase = requireClient()
            val cats = supabase.postgrest["categorias_transaccion"]
                .select {
                    filter { eq("tienda_id", tiendaId) }
                    order("creado_en", Order.ASCENDING)
                }
                .decodeList<CategoriaTransaccion>()
            Result.success(cats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun decodeTiendaWithLocalTtsFallback(tiendaObj: JsonObject): TiendaConfig {
        val decoded = json.decodeFromJsonElement<TiendaConfig>(tiendaObj)
        val hasTtsColumnsInDb = tiendaObj.containsKey("tts_habilitado") || tiendaObj.containsKey("tts_repeticiones")
        val pendingTiendaId = preferences.getPendingTtsSyncTiendaOnce()
        if (!hasTtsColumnsInDb || pendingTiendaId == decoded.id) {
            val localTts = preferences.getVoiceSettingsForTiendaOnce(decoded.id)
            if (localTts != null) {
                return decoded.withVoiceSettings(localTts)
            }
        }
        if (hasTtsColumnsInDb) {
            preferences.saveVoiceSettingsForTienda(decoded.id, decoded.toVoiceSettings())
        }
        return decoded
    }

    suspend fun cargarTienda(tiendaId: String): Result<TiendaConfig> {
        return try {
            val supabase = requireClient()
            val tiendaJson = supabase.postgrest["tiendas"]
                .select {
                    filter { eq("id", tiendaId) }
                }
                .decodeSingle<JsonObject>()
            val tienda = decodeTiendaWithLocalTtsFallback(tiendaJson)
            preferences.updateSavedTienda(tienda)
            Result.success(tienda)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarConfigTienda(
        tiendaId: String,
        montoMinimo: Double,
        montoAlto: Double,
        regexPersonalizado: String
    ): Result<TiendaConfig> {
        return try {
            val supabase = requireClient()
            val body = buildJsonObject {
                put("monto_minimo_alerta", montoMinimo)
                put("monto_alto_alerta", montoAlto)
                put("regex_personalizado", regexPersonalizado.trim())
            }
            val updatedJson = supabase.postgrest["tiendas"]
                .update(body) {
                    select()
                    filter { eq("id", tiendaId) }
                }
                .decodeSingle<JsonObject>()
            val updated = decodeTiendaWithLocalTtsFallback(updatedJson)
            preferences.updateSavedTienda(updated)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarTtsTienda(
        tiendaId: String,
        settings: VoiceSettings
    ): TtsSyncResult {
        preferences.saveVoiceSettingsForTienda(tiendaId, settings)
        return try {
            val supabase = requireClient()
            val body = buildJsonObject {
                put("tts_habilitado", settings.enabled)
                put("tts_en_jefe", settings.speakOnBossDevice)
                put("tts_repeticiones", settings.repetitions.coerceIn(1, 5))
                put("tts_intervalo_seg", settings.intervalSeconds.coerceIn(1, 8))
                put("tts_velocidad", settings.speechRate.coerceIn(0.70f, 1.40f))
                put("tts_tono", settings.speechPitch.coerceIn(0.75f, 1.35f))
                put("tts_volumen_auto", settings.forceMaxVolume)
                put("tts_volumen_porcentaje", settings.targetVolumePercent.coerceIn(50, 100))
                put("tts_timbre", settings.chimeType.name)
                put("tts_perfil_voz", settings.voiceProfile.name)
                put("tts_voz_nombre", settings.preferredVoiceName.trim())
                put("tts_plantilla", settings.template.trim())
                put("tts_plantilla_alerta", settings.alertTemplate.trim())
            }
            val updated = supabase.postgrest["tiendas"]
                .update(body) {
                    select()
                    filter { eq("id", tiendaId) }
                }
                .decodeSingle<TiendaConfig>()
            preferences.setPendingTtsSyncTienda(null)
            preferences.updateSavedTienda(updated)
            TtsSyncResult.CloudSynced(updated)
        } catch (e: Exception) {
            Log.e(tag, "Error guardando configuración TTS de tienda", e)
            val rawMsg = (e.message ?: "").lowercase()
            val isMissingColumn = rawMsg.contains("pgrst204") ||
                rawMsg.contains("42703") ||
                rawMsg.contains("schema cache") ||
                (rawMsg.contains("tts_") && (rawMsg.contains("does not exist") || rawMsg.contains("could not find")))
            if (isMissingColumn) {
                preferences.setPendingTtsSyncTienda(null)
                TtsSyncResult.LocalOnlySchemaOutdated(
                    "Guardado en este dispositivo. Ejecuta el supabase_schema.sql actualizado en Supabase para sincronizar con las cajas."
                )
            } else {
                preferences.setPendingTtsSyncTienda(tiendaId)
                TtsSyncResult.LocalOnlyError(
                    extractFriendlyError(e, "Guardado localmente; pendiente de sincronizar con Supabase")
                )
            }
        }
    }

    suspend fun crearCategoria(
        tiendaId: String,
        nombre: String,
        colorHex: String,
        iconoNombre: String
    ): Result<CategoriaTransaccion> {
        return try {
            val supabase = requireClient()
            val body = buildJsonObject {
                put("tienda_id", tiendaId)
                put("nombre", nombre.trim())
                put("color_hex", colorHex)
                put("icono_nombre", iconoNombre)
                put("es_sistema", false)
            }
            val created = supabase.postgrest["categorias_transaccion"]
                .insert(body) { select() }
                .decodeSingle<CategoriaTransaccion>()
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarCategoria(categoriaId: String): SimpleOpResult {
        return try {
            val supabase = requireClient()
            supabase.postgrest["categorias_transaccion"]
                .delete {
                    filter { eq("id", categoriaId) }
                }
            SimpleOpResult.Success
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "No se pudo eliminar categoría")
        }
    }

    suspend fun registrarPagoConColaOffline(insert: NuevoPagoInsert): Result<PagoYape> {
        val localId = UUID.randomUUID().toString()
        val queueItem = PendingPaymentQueueItem(
            localId = localId,
            insert = insert,
            createdEpochMs = System.currentTimeMillis()
        )
        return try {
            val supabase = requireClient()
            val created = supabase.postgrest["pagos_yape"]
                .insert(insert) { select() }
                .decodeSingle<PagoYape>()
            flushOfflineQueue()
            Result.success(created)
        } catch (e: Exception) {
            Log.w(tag, "Fallo subida inmediata, encolando pago offline: ${e.message}")
            preferences.enqueueOfflinePayment(queueItem)
            Result.failure(e)
        }
    }

    suspend fun flushOfflineQueue() {
        flushMutex.withLock {
            val supabase = client ?: return
            val items = preferences.getOfflineQueueOnce()
            for (item in items) {
                try {
                    supabase.postgrest["pagos_yape"].insert(item.insert)
                    preferences.removeOfflinePayment(item.localId)
                    Log.d(tag, "Pago encolado sincronizado: ${item.localId}")
                } catch (e: Exception) {
                    Log.w(tag, "Reintento offline falló, se conserva en cola: ${e.message}")
                    break
                }
            }
            val pendingTtsTiendaId = preferences.getPendingTtsSyncTiendaOnce()
            if (!pendingTtsTiendaId.isNullOrBlank()) {
                val pendingSettings = preferences.getVoiceSettingsForTiendaOnce(pendingTtsTiendaId)
                if (pendingSettings != null) {
                    actualizarTtsTienda(pendingTtsTiendaId, pendingSettings)
                }
            }
        }
    }

    suspend fun actualizarEstadoPago(
        pagoId: String,
        estado: EstadoAtencion,
        atendidoPorId: String?,
        atendidoPorNombre: String?,
        nota: String? = null
    ): SimpleOpResult {
        return try {
            val supabase = requireClient()
            val body = buildJsonObject {
                put("estado_atencion", estado.name)
                if (atendidoPorId != null) put("atendido_por_id", atendidoPorId)
                if (atendidoPorNombre != null) put("atendido_por_nombre", atendidoPorNombre)
                if (nota != null) put("nota_empleado", nota)
            }
            supabase.postgrest["pagos_yape"].update(body) {
                filter { eq("id", pagoId) }
            }
            SimpleOpResult.Success
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error actualizando pago")
        }
    }

    suspend fun actualizarCategoriaPago(pagoId: String, categoriaId: String?): SimpleOpResult {
        return try {
            val supabase = requireClient()
            val body = buildJsonObject {
                if (categoriaId != null) {
                    put("categoria_id", categoriaId)
                } else {
                    put("categoria_id", kotlinx.serialization.json.JsonNull)
                }
            }
            supabase.postgrest["pagos_yape"].update(body) {
                filter { eq("id", pagoId) }
            }
            SimpleOpResult.Success
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error actualizando categoría")
        }
    }

    suspend fun marcarPagoAnunciado(pagoId: String): SimpleOpResult {
        return try {
            val supabase = requireClient()
            val body = buildJsonObject { put("anunciado_altavoz", true) }
            supabase.postgrest["pagos_yape"].update(body) {
                filter { eq("id", pagoId) }
            }
            SimpleOpResult.Success
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error marcando altavoz")
        }
    }

    suspend fun eliminarPago(pagoId: String): SimpleOpResult {
        return try {
            val supabase = requireClient()
            supabase.postgrest["pagos_yape"].delete {
                filter { eq("id", pagoId) }
            }
            SimpleOpResult.Success
        } catch (e: Exception) {
            SimpleOpResult.Error(e.localizedMessage ?: "Error eliminando pago")
        }
    }

    fun suscribirRealtime(tiendaId: String, force: Boolean = false) {
        val supabase = client ?: return
        val previousJob: Job?
        synchronized(realtimeStateLock) {
            if (!force && subscribedTiendaId == tiendaId && realtimeJob?.isActive == true) {
                Log.d(tag, "Suscripción Realtime ya activa para tienda $tiendaId; omitiendo reinicio redundante")
                return
            }
            previousJob = realtimeJob
            subscribedTiendaId = tiendaId
            realtimeJob = scope.launch {
                if (previousJob != null && previousJob.isActive) {
                    runCatching { previousJob.cancelAndJoin() }
                }
                realtimeMutex.withLock {
                    runCatching { activeChannel?.unsubscribe() }
                    activeChannel = null

                try {
                    supabase.realtime.connect()
                    val channel = supabase.realtime.channel("yapeguard-tienda-$tiendaId-${System.currentTimeMillis()}")
                    activeChannel = channel

                    val pagosFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                        table = "pagos_yape"
                    }
                    val usuariosFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                        table = "usuarios_app"
                    }
                    val categoriasFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                        table = "categorias_transaccion"
                    }
                    val tiendasFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                        table = "tiendas"
                    }

                    pagosFlow.onEach { action ->
                        when (action) {
                            is PostgresAction.Insert -> {
                                runCatching { action.decodeRecord<PagoYape>() }.getOrNull()?.let { pago ->
                                    if (pago.tiendaId == tiendaId) {
                                        _realtimeEvents.tryEmit(RealtimeEvent.PagoInsertado(pago))
                                    }
                                }
                            }
                            is PostgresAction.Update -> {
                                runCatching { action.decodeRecord<PagoYape>() }.getOrNull()?.let { pago ->
                                    if (pago.tiendaId == tiendaId) {
                                        _realtimeEvents.tryEmit(RealtimeEvent.PagoActualizado(pago))
                                    }
                                }
                            }
                            is PostgresAction.Delete -> {
                                val oldId = action.oldRecord["id"]?.jsonPrimitive?.content
                                if (oldId != null) {
                                    _realtimeEvents.tryEmit(RealtimeEvent.PagoEliminado(oldId))
                                }
                            }
                            else -> Unit
                        }
                    }.launchIn(this)

                    usuariosFlow.onEach { action ->
                        when (action) {
                            is PostgresAction.Insert -> {
                                runCatching { action.decodeRecord<UsuarioApp>() }.getOrNull()?.let { u ->
                                    if (u.tiendaId == tiendaId) {
                                        _realtimeEvents.tryEmit(RealtimeEvent.UsuarioInsertado(u))
                                    }
                                }
                            }
                            is PostgresAction.Update -> {
                                runCatching { action.decodeRecord<UsuarioApp>() }.getOrNull()?.let { u ->
                                    if (u.tiendaId == tiendaId) {
                                        _realtimeEvents.tryEmit(RealtimeEvent.UsuarioActualizado(u))
                                    }
                                }
                            }
                            is PostgresAction.Delete -> {
                                val oldId = action.oldRecord["id"]?.jsonPrimitive?.content
                                if (oldId != null) {
                                    _realtimeEvents.tryEmit(RealtimeEvent.UsuarioEliminado(oldId))
                                }
                            }
                            else -> Unit
                        }
                    }.launchIn(this)

                    categoriasFlow.onEach {
                        _realtimeEvents.tryEmit(RealtimeEvent.CategoriaCambiada(tiendaId))
                    }.launchIn(this)

                    tiendasFlow.onEach { action ->
                        if (action is PostgresAction.Update) {
                            runCatching { decodeTiendaWithLocalTtsFallback(action.record) }.getOrNull()?.let { tienda ->
                                if (tienda.id == tiendaId) {
                                    preferences.updateSavedTienda(tienda)
                                    _realtimeEvents.tryEmit(RealtimeEvent.TiendaActualizada(tienda))
                                }
                            }
                        }
                    }.launchIn(this)

                    channel.subscribe(blockUntilSubscribed = true)
                    _realtimeConnected.value = true
                    Log.d(tag, "Realtime conectado para tienda $tiendaId")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(tag, "Error suscribiendo Realtime", e)
                    _realtimeConnected.value = false
                    synchronized(realtimeStateLock) {
                        if (subscribedTiendaId == tiendaId) {
                            subscribedTiendaId = null
                        }
                    }
                }
                }
            }
        }
    }

    fun markRealtimeDisconnected() {
        _realtimeConnected.value = false
    }

    fun reconectarRealtime(tiendaId: String, force: Boolean = false) {
        if (force || (!_realtimeConnected.value && realtimeJob?.isActive != true)) {
            suscribirRealtime(tiendaId, force = force)
        }
    }

    fun desconectarRealtime() {
        val jobToCancel = synchronized(realtimeStateLock) {
            val j = realtimeJob
            realtimeJob = null
            subscribedTiendaId = null
            j
        }
        scope.launch {
            runCatching { jobToCancel?.cancelAndJoin() }
            realtimeMutex.withLock {
                runCatching { activeChannel?.unsubscribe() }
                activeChannel = null
                runCatching { client?.realtime?.disconnect() }
                _realtimeConnected.value = false
            }
        }
    }
}
