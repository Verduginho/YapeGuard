package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.YapeGuardApp
import com.example.data.AuthResult
import com.example.data.AvailableVoiceInfo
import com.example.data.CategoriaTransaccion
import com.example.data.EstadoAtencion
import com.example.data.KeepAliveSettings
import com.example.data.NivelRiesgo
import com.example.data.NuevoPagoInsert
import com.example.data.PagoYape
import com.example.data.RealtimeEvent
import com.example.data.RolUsuario
import com.example.data.SimpleOpResult
import com.example.data.SystemShieldHealth
import com.example.data.TiendaConfig
import com.example.data.TtsSyncResult
import com.example.data.TtsSyncState
import com.example.data.UsuarioApp
import com.example.data.VoiceSettings
import com.example.service.PermanentKeepAliveService
import com.example.service.SystemShieldUtils
import com.example.service.VoiceAnnouncementManager
import com.example.service.YapeRegexParser
import com.example.service.YapeWakeUpWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface AppSessionState {
    data object Splash : AppSessionState
    data class Unauthenticated(val kickedMessage: String? = null) : AppSessionState
    data class Authenticated(val usuario: UsuarioApp, val tienda: TiendaConfig) : AppSessionState
}

data class MainUiState(
    val isBusy: Boolean = false,
    val authError: String? = null,
    val snackbarMessage: String? = null,
    val pagos: List<PagoYape> = emptyList(),
    val empleados: List<UsuarioApp> = emptyList(),
    val categorias: List<CategoriaTransaccion> = emptyList(),
    val ultimoPagoRecibido: PagoYape? = null,
    val ultimoPagoEpochMs: Long = 0L,
    val expectedCalculatorAmount: Double? = null,
    val lastCalculatorComparisonResult: String? = null,
    val health: SystemShieldHealth = SystemShieldHealth(),
    val supabaseConfigured: Boolean = true,
    val ttsSyncState: TtsSyncState = TtsSyncState.SYNCED,
    val ttsSyncDetail: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app: YapeGuardApp = application as YapeGuardApp
    private val prefs = app.preferences
    private val repo = app.repository
    private val voice: VoiceAnnouncementManager = app.voiceManager

    private val _session = MutableStateFlow<AppSessionState>(AppSessionState.Splash)
    val session: StateFlow<AppSessionState> = _session.asStateFlow()

    private val _uiState = MutableStateFlow(
        MainUiState(supabaseConfigured = repo.isConfigured)
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var ttsSyncJob: Job? = null
    @Volatile
    private var lastLocalTtsEditEpochMs: Long = 0L

    // Configuración TTS 100% centralizada desde la Tienda del Jefe (Supabase Realtime)
    val voiceSettings: StateFlow<VoiceSettings> = _session
        .map { state ->
            when (state) {
                is AppSessionState.Authenticated -> state.tienda.toVoiceSettings()
                else -> VoiceSettings()
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, VoiceSettings())

    val availableSpanishVoices: StateFlow<List<AvailableVoiceInfo>> = voice.availableSpanishVoices
    val isSpeaking: StateFlow<Boolean> = voice.isSpeaking

    val keepAliveSettings: StateFlow<KeepAliveSettings> = prefs.keepAliveSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeepAliveSettings())

    init {
        restoreSession()
        observeRealtimeEvents()
        observeSystemHealth()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            delay(1300L)
            val (user, tienda) = prefs.getSavedSessionOnce()
            if (user != null && tienda != null) {
                if (repo.isConfigured) {
                    val activeCheck = repo.enviarHeartbeat(user.id, true)
                    if (activeCheck.isSuccess && activeCheck.getOrDefault(false) == false) {
                        prefs.clearSession()
                        _session.value = AppSessionState.Unauthenticated(
                            "Tu cuenta fue desactivada o eliminada por el administrador."
                        )
                        return@launch
                    }
                }
                activateAuthenticatedSession(user, tienda)
            } else {
                _session.value = AppSessionState.Unauthenticated()
            }
        }
    }

    private fun activateAuthenticatedSession(usuario: UsuarioApp, tienda: TiendaConfig) {
        _session.value = AppSessionState.Authenticated(usuario, tienda)
        PermanentKeepAliveService.start(app)
        YapeWakeUpWorker.schedulePeriodic(app)
        refreshAllData(tienda.id)
        if (repo.isConfigured) {
            repo.suscribirRealtime(tienda.id)
        }
        refreshHealthSnapshot(app)
    }

    private fun observeSystemHealth() {
        viewModelScope.launch {
            combine(
                repo.realtimeConnected,
                prefs.offlineQueueFlow,
                prefs.lastHeartbeatFlow,
                prefs.serviceRunningFlow
            ) { rt, queue, hb, _ ->
                Triple(rt, queue.size, hb)
            }.collect { (rt, qSize, hb) ->
                _uiState.update { state ->
                    state.copy(
                        health = SystemShieldUtils.buildHealthSnapshot(
                            context = app,
                            realtimeConnected = rt,
                            offlineQueueCount = qSize,
                            lastHeartbeatTime = hb
                        )
                    )
                }
            }
        }
    }

    fun refreshHealthSnapshot(context: Context = app) {
        viewModelScope.launch {
            val rt = repo.realtimeConnected.value
            val qSize = prefs.getOfflineQueueOnce().size
            val hb = prefs.lastHeartbeatFlow.stateIn(viewModelScope).value
            _uiState.update {
                it.copy(
                    health = SystemShieldUtils.buildHealthSnapshot(
                        context = context,
                        realtimeConnected = rt,
                        offlineQueueCount = qSize,
                        lastHeartbeatTime = hb
                    )
                )
            }
        }
    }

    private fun observeRealtimeEvents() {
        viewModelScope.launch {
            repo.realtimeEvents.collect { event ->
                val currentSession = _session.value as? AppSessionState.Authenticated ?: return@collect
                when (event) {
                    is RealtimeEvent.PagoInsertado -> {
                        val pago = event.pago
                        _uiState.update { state ->
                            val dedupList = (listOf(pago) + state.pagos.filterNot { it.id == pago.id })
                            state.copy(
                                pagos = dedupList,
                                ultimoPagoRecibido = pago,
                                ultimoPagoEpochMs = System.currentTimeMillis()
                            )
                        }
                        handleIncomingPaymentAlert(pago, currentSession.usuario, currentSession.tienda)
                    }

                    is RealtimeEvent.PagoActualizado -> {
                        val pago = event.pago
                        _uiState.update { state ->
                            val updatedList = state.pagos.map { if (it.id == pago.id) pago else it }
                            val updatedLatest = if (state.ultimoPagoRecibido?.id == pago.id) pago else state.ultimoPagoRecibido
                            state.copy(pagos = updatedList, ultimoPagoRecibido = updatedLatest)
                        }
                    }

                    is RealtimeEvent.PagoEliminado -> {
                        _uiState.update { state ->
                            state.copy(
                                pagos = state.pagos.filterNot { it.id == event.pagoId },
                                ultimoPagoRecibido = if (state.ultimoPagoRecibido?.id == event.pagoId) null else state.ultimoPagoRecibido
                            )
                        }
                    }

                    is RealtimeEvent.UsuarioInsertado -> {
                        if (event.usuario.rol == RolUsuario.EMPLEADO) {
                            _uiState.update { state ->
                                val list = listOf(event.usuario) + state.empleados.filterNot { it.id == event.usuario.id }
                                state.copy(empleados = list)
                            }
                        }
                    }

                    is RealtimeEvent.UsuarioActualizado -> {
                        val u = event.usuario
                        if (u.id == currentSession.usuario.id && !u.activo) {
                            forceKickOut("El Jefe desactivó tu acceso en tiempo real.")
                            return@collect
                        }
                        if (u.rol == RolUsuario.EMPLEADO) {
                            _uiState.update { state ->
                                state.copy(empleados = state.empleados.map { if (it.id == u.id) u else it })
                            }
                        }
                    }

                    is RealtimeEvent.UsuarioEliminado -> {
                        if (event.usuarioId == currentSession.usuario.id) {
                            forceKickOut("Tu cuenta fue eliminada por el administrador.")
                            return@collect
                        }
                        _uiState.update { state ->
                            state.copy(empleados = state.empleados.filterNot { it.id == event.usuarioId })
                        }
                    }

                    is RealtimeEvent.CategoriaCambiada -> {
                        repo.cargarCategorias(event.tiendaId).onSuccess { cats ->
                            _uiState.update { it.copy(categorias = cats) }
                        }
                    }

                    is RealtimeEvent.TiendaActualizada -> {
                        val hasRecentLocalTtsEdit = currentSession.usuario.rol == RolUsuario.JEFE &&
                            (ttsSyncJob?.isActive == true || (System.currentTimeMillis() - lastLocalTtsEditEpochMs) < 4_000L)
                        _session.update { sess ->
                            if (sess is AppSessionState.Authenticated && sess.tienda.id == event.tienda.id) {
                                val nextTienda = if (hasRecentLocalTtsEdit) {
                                    event.tienda.withVoiceSettings(sess.tienda.toVoiceSettings())
                                } else {
                                    event.tienda
                                }
                                sess.copy(tienda = nextTienda)
                            } else {
                                sess
                            }
                        }
                    }
                }
            }
        }
    }

    private fun handleIncomingPaymentAlert(
        pago: PagoYape,
        usuario: UsuarioApp,
        tienda: TiendaConfig
    ) {
        val settings = tienda.toVoiceSettings()
        val shouldSpeakOnThisDevice = settings.enabled && (
            usuario.rol == RolUsuario.EMPLEADO ||
                (usuario.rol == RolUsuario.JEFE && settings.speakOnBossDevice)
            )

        if (shouldSpeakOnThisDevice) {
            voice.enqueueIncomingPayment(pago, settings)
        }

        if (usuario.rol == RolUsuario.EMPLEADO) {
            viewModelScope.launch {
                repo.marcarPagoAnunciado(pago.id)
            }

            val expected = _uiState.value.expectedCalculatorAmount
            if (expected != null && expected > 0.0) {
                val diff = expected - pago.monto
                if (diff > 0.01) {
                    val faltanteStr = String.format(Locale.US, "%.2f", diff)
                    val msg = "FALTAN S/ $faltanteStr - NO ENTREGAR PRODUCTO"
                    _uiState.update { it.copy(lastCalculatorComparisonResult = msg) }
                    if (settings.enabled) {
                        voice.enqueueMessage(
                            "Atención en caja... faltan $faltanteStr soles... no entregar producto.",
                            isWarning = true,
                            settingsOverride = settings
                        )
                    }
                } else {
                    val msg = "MONTO EXACTO CUBIERTO"
                    _uiState.update { it.copy(lastCalculatorComparisonResult = msg) }
                    if (settings.enabled) {
                        voice.enqueueMessage(
                            "Monto exacto cubierto.",
                            isWarning = false,
                            settingsOverride = settings
                        )
                    }
                }
            }
        }
    }

    private fun forceKickOut(reason: String) {
        viewModelScope.launch {
            repo.desconectarRealtime()
            PermanentKeepAliveService.stop(app)
            prefs.clearSession()
            _uiState.value = MainUiState(supabaseConfigured = repo.isConfigured)
            _session.value = AppSessionState.Unauthenticated(reason)
        }
    }

    fun refreshAllData(tiendaId: String? = null) {
        val tid = tiendaId ?: (_session.value as? AppSessionState.Authenticated)?.tienda?.id ?: return
        if (!repo.isConfigured) return
        viewModelScope.launch {
            repo.cargarPagos(tid).onSuccess { pagos ->
                _uiState.update { state ->
                    state.copy(
                        pagos = pagos,
                        ultimoPagoRecibido = state.ultimoPagoRecibido ?: pagos.firstOrNull()
                    )
                }
            }
            repo.cargarEmpleados(tid).onSuccess { emps ->
                _uiState.update { it.copy(empleados = emps) }
            }
            repo.cargarCategorias(tid).onSuccess { cats ->
                _uiState.update { it.copy(categorias = cats) }
            }
            repo.cargarTienda(tid).onSuccess { tienda ->
                val hasRecentLocalTtsEdit = ttsSyncJob?.isActive == true ||
                    (System.currentTimeMillis() - lastLocalTtsEditEpochMs) < 4_000L
                _session.update { curr ->
                    if (curr is AppSessionState.Authenticated && curr.tienda.id == tienda.id) {
                        val nextTienda = if (curr.usuario.rol == RolUsuario.JEFE && hasRecentLocalTtsEdit) {
                            tienda.withVoiceSettings(curr.tienda.toVoiceSettings())
                        } else {
                            tienda
                        }
                        curr.copy(tienda = nextTienda)
                    } else {
                        curr
                    }
                }
            }
        }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Ingresa usuario y contraseña.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null) }
            when (val res = repo.login(username, password)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isBusy = false, authError = null) }
                    activateAuthenticatedSession(res.usuario, res.tienda)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isBusy = false, authError = res.message) }
                }
            }
        }
    }

    fun registrarJefeInicial(
        nombre: String,
        username: String,
        password: String,
        nombreTienda: String,
        rucOAlias: String
    ) {
        if (nombre.isBlank() || username.isBlank() || password.length < 4 || nombreTienda.isBlank()) {
            _uiState.update { it.copy(authError = "Completa todos los campos (clave mín. 4 caracteres).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null) }
            when (val res = repo.registrarJefeInicial(nombre, username, password, nombreTienda, rucOAlias)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isBusy = false, authError = null) }
                    activateAuthenticatedSession(res.usuario, res.tienda)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isBusy = false, authError = res.message) }
                }
            }
        }
    }

    fun logout() {
        val current = _session.value as? AppSessionState.Authenticated
        viewModelScope.launch {
            if (current != null && repo.isConfigured) {
                runCatching { repo.enviarHeartbeat(current.usuario.id, false) }
            }
            repo.desconectarRealtime()
            PermanentKeepAliveService.stop(app)
            YapeWakeUpWorker.cancelPeriodic(app)
            prefs.clearSession()
            _uiState.value = MainUiState(supabaseConfigured = repo.isConfigured)
            _session.value = AppSessionState.Unauthenticated()
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    // --- Operaciones de Jefe sobre Empleados ---
    fun crearEmpleado(nombre: String, username: String, password: String, caja: String) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            repo.crearEmpleado(sess.usuario.id, sess.tienda.id, nombre, username, password, caja)
                .onSuccess { emp ->
                    _uiState.update { state ->
                        val list = listOf(emp) + state.empleados.filterNot { it.id == emp.id }
                        state.copy(isBusy = false, empleados = list, snackbarMessage = "Empleado ${emp.nombreCompleto} creado")
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isBusy = false, snackbarMessage = err.message ?: "Error creando empleado") }
                }
        }
    }

    fun editarEmpleado(empleadoId: String, nombre: String, username: String, caja: String, nuevaClave: String?) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        viewModelScope.launch {
            when (val res = repo.editarEmpleado(sess.usuario.id, empleadoId, nombre, username, caja, nuevaClave)) {
                is SimpleOpResult.Success -> {
                    refreshAllData(sess.tienda.id)
                    showMessage("Datos del empleado actualizados")
                }
                is SimpleOpResult.Error -> showMessage(res.message)
            }
        }
    }

    fun cambiarEstadoEmpleado(empleadoId: String, activo: Boolean) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        viewModelScope.launch {
            when (val res = repo.cambiarEstadoEmpleado(sess.usuario.id, empleadoId, activo)) {
                is SimpleOpResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            empleados = state.empleados.map {
                                if (it.id == empleadoId) it.copy(activo = activo, enLinea = if (!activo) false else it.enLinea) else it
                            },
                            snackbarMessage = if (activo) "Acceso habilitado" else "Acceso bloqueado en tiempo real"
                        )
                    }
                }
                is SimpleOpResult.Error -> showMessage(res.message)
            }
        }
    }

    fun eliminarEmpleado(empleadoId: String) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        viewModelScope.launch {
            when (val res = repo.eliminarEmpleado(sess.usuario.id, empleadoId)) {
                is SimpleOpResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            empleados = state.empleados.filterNot { it.id == empleadoId },
                            snackbarMessage = "Empleado eliminado"
                        )
                    }
                }
                is SimpleOpResult.Error -> showMessage(res.message)
            }
        }
    }

    // --- Operaciones sobre Pagos y Categorías ---
    fun actualizarEstadoPago(pagoId: String, estado: EstadoAtencion, nota: String? = null) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        viewModelScope.launch {
            when (val res = repo.actualizarEstadoPago(pagoId, estado, sess.usuario.id, sess.usuario.nombreCompleto, nota)) {
                is SimpleOpResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            pagos = state.pagos.map {
                                if (it.id == pagoId) {
                                    it.copy(
                                        estadoAtencion = estado,
                                        atendidoPorId = sess.usuario.id,
                                        atendidoPorNombre = sess.usuario.nombreCompleto,
                                        notaEmpleado = nota ?: it.notaEmpleado
                                    )
                                } else it
                            },
                            snackbarMessage = "Estado actualizado: ${estado.etiqueta}"
                        )
                    }
                }
                is SimpleOpResult.Error -> showMessage(res.message)
            }
        }
    }

    fun asignarCategoriaPago(pagoId: String, categoriaId: String?) {
        viewModelScope.launch {
            when (val res = repo.actualizarCategoriaPago(pagoId, categoriaId)) {
                is SimpleOpResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            pagos = state.pagos.map { if (it.id == pagoId) it.copy(categoriaId = categoriaId) else it },
                            snackbarMessage = "Categoría asignada"
                        )
                    }
                }
                is SimpleOpResult.Error -> showMessage(res.message)
            }
        }
    }

    fun eliminarPago(pagoId: String) {
        viewModelScope.launch {
            when (val res = repo.eliminarPago(pagoId)) {
                is SimpleOpResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            pagos = state.pagos.filterNot { it.id == pagoId },
                            snackbarMessage = "Registro eliminado"
                        )
                    }
                }
                is SimpleOpResult.Error -> showMessage(res.message)
            }
        }
    }

    fun crearCategoria(nombre: String, colorHex: String, iconoNombre: String) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        if (nombre.isBlank()) return
        viewModelScope.launch {
            repo.crearCategoria(sess.tienda.id, nombre, colorHex, iconoNombre)
                .onSuccess { cat ->
                    _uiState.update { state ->
                        state.copy(
                            categorias = state.categorias + cat,
                            snackbarMessage = "Categoría '${cat.nombre}' creada"
                        )
                    }
                }
                .onFailure { showMessage(it.message ?: "Error creando categoría") }
        }
    }

    fun actualizarReglasAntiFraude(montoMinimo: Double, montoAlto: Double, regexCustom: String) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        if (sess.usuario.rol != RolUsuario.JEFE) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            repo.actualizarConfigTienda(sess.tienda.id, montoMinimo, montoAlto, regexCustom)
                .onSuccess { updated ->
                    _session.update { current ->
                        if (current is AppSessionState.Authenticated && current.tienda.id == updated.id) {
                            current.copy(tienda = updated.withVoiceSettings(current.tienda.toVoiceSettings()))
                        } else current
                    }
                    _uiState.update {
                        it.copy(isBusy = false, snackbarMessage = "Reglas anti-estafa guardadas en la nube")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isBusy = false, snackbarMessage = err.message ?: "Error guardando reglas")
                    }
                }
        }
    }

    // --- Configuración TTS Exclusiva del Jefe (aplicación inmediata + sincronización Realtime) ---
    fun actualizarConfiguracionVozEnVivo(settings: VoiceSettings) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        if (sess.usuario.rol != RolUsuario.JEFE) return
        val editStamp = System.currentTimeMillis()
        lastLocalTtsEditEpochMs = editStamp
        val updatedLocalTienda = sess.tienda.withVoiceSettings(settings)
        _session.update { current ->
            if (current is AppSessionState.Authenticated && current.tienda.id == sess.tienda.id) {
                current.copy(tienda = current.tienda.withVoiceSettings(settings))
            } else current
        }
        _uiState.update { it.copy(ttsSyncState = TtsSyncState.SYNCING, ttsSyncDetail = null) }

        ttsSyncJob?.cancel()
        ttsSyncJob = viewModelScope.launch {
            prefs.saveVoiceSettingsForTienda(sess.tienda.id, settings)
            prefs.updateSavedTienda(updatedLocalTienda)
            delay(650L)
            ejecutarSyncTtsEnNube(sess.tienda.id, settings, editStamp, showFeedback = false)
        }
    }

    fun guardarConfiguracionTts(settings: VoiceSettings) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        if (sess.usuario.rol != RolUsuario.JEFE) return
        val editStamp = System.currentTimeMillis()
        lastLocalTtsEditEpochMs = editStamp
        val updatedLocalTienda = sess.tienda.withVoiceSettings(settings)
        _session.update { current ->
            if (current is AppSessionState.Authenticated && current.tienda.id == sess.tienda.id) {
                current.copy(tienda = current.tienda.withVoiceSettings(settings))
            } else current
        }

        ttsSyncJob?.cancel()
        ttsSyncJob = viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, ttsSyncState = TtsSyncState.SYNCING, ttsSyncDetail = null) }
            prefs.saveVoiceSettingsForTienda(sess.tienda.id, settings)
            prefs.updateSavedTienda(updatedLocalTienda)
            ejecutarSyncTtsEnNube(sess.tienda.id, settings, editStamp, showFeedback = true)
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    private suspend fun ejecutarSyncTtsEnNube(
        tiendaId: String,
        settings: VoiceSettings,
        editStamp: Long,
        showFeedback: Boolean
    ) {
        when (val result = repo.actualizarTtsTienda(tiendaId, settings)) {
            is TtsSyncResult.CloudSynced -> {
                if (lastLocalTtsEditEpochMs == editStamp) {
                    _session.update { current ->
                        if (current is AppSessionState.Authenticated && current.tienda.id == tiendaId) {
                            current.copy(tienda = result.tienda)
                        } else current
                    }
                }
                _uiState.update {
                    it.copy(
                        ttsSyncState = TtsSyncState.SYNCED,
                        ttsSyncDetail = null,
                        snackbarMessage = if (showFeedback) {
                            "Voz TTS (${settings.repetitions}x) guardada y sincronizada con todas las cajas"
                        } else it.snackbarMessage
                    )
                }
            }
            is TtsSyncResult.LocalOnlySchemaOutdated -> {
                _uiState.update {
                    it.copy(
                        ttsSyncState = TtsSyncState.LOCAL_ONLY_SCHEMA,
                        ttsSyncDetail = result.message,
                        snackbarMessage = if (showFeedback) result.message else it.snackbarMessage
                    )
                }
            }
            is TtsSyncResult.LocalOnlyError -> {
                _uiState.update {
                    it.copy(
                        ttsSyncState = TtsSyncState.LOCAL_ONLY_OFFLINE,
                        ttsSyncDetail = result.message,
                        snackbarMessage = if (showFeedback) result.message else it.snackbarMessage
                    )
                }
            }
        }
    }

    fun probarVozElegante(settings: VoiceSettings = voiceSettings.value) {
        voice.speakPreview(settings)
    }

    // --- Simulador & Pruebas ---
    fun dispararSimulacionYape(nombre: String, monto: Double) {
        val sess = _session.value as? AppSessionState.Authenticated ?: return
        val montoSeguro = monto.coerceAtLeast(0.01)
        val nombreLimpio = nombre.ifBlank { "Cliente Simulado" }
        val rawText = "Yape! $nombreLimpio te envió un pago por S/ ${String.format(Locale.US, "%.2f", montoSeguro)}. El código de seguridad es 842"
        val risk = YapeRegexParser.classifyRisk(
            monto = montoSeguro,
            montoMinimoAlerta = sess.tienda.montoMinimoAlerta,
            montoAltoAlerta = sess.tienda.montoAltoAlerta,
            isSimulation = montoSeguro >= sess.tienda.montoMinimoAlerta
        )
        viewModelScope.launch {
            val insert = NuevoPagoInsert(
                tiendaId = sess.tienda.id,
                nombrePagador = nombreLimpio,
                monto = montoSeguro,
                codigoSeguridad = "842",
                textoNotificacionRaw = rawText,
                nivelRiesgo = risk,
                estadoAtencion = EstadoAtencion.PENDIENTE
            )
            repo.registrarPagoConColaOffline(insert)
                .onSuccess { showMessage("Simulación enviada a Supabase Realtime") }
                .onFailure { showMessage("Encolado offline (verifica conexión/Secrets)") }
        }
    }

    fun probarAltavozTiendaDesdeJefe() {
        dispararSimulacionYape("Valeria Mendoza", 48.50)
    }

    // --- Controles de Reproducción y Verificador (Empleado sin permiso de edición TTS) ---
    fun repetirPagoEnAltavoz(pago: PagoYape) {
        voice.repeatPaymentNow(pago, voiceSettings.value)
    }

    fun probarAltavozLocal() {
        voice.speakPreview(voiceSettings.value)
    }

    fun updateKeepAliveSettings(transform: (KeepAliveSettings) -> KeepAliveSettings) {
        viewModelScope.launch {
            val updated = transform(keepAliveSettings.value)
            prefs.saveKeepAliveSettings(updated)
            PermanentKeepAliveService.refreshLocks(app)
            if (updated.yapeWakeUpWorkerEnabled) {
                YapeWakeUpWorker.schedulePeriodic(app)
            } else {
                YapeWakeUpWorker.cancelPeriodic(app)
            }
        }
    }

    fun setExpectedCalculatorAmount(amount: Double?) {
        _uiState.update {
            it.copy(
                expectedCalculatorAmount = amount,
                lastCalculatorComparisonResult = null
            )
        }
    }
}
