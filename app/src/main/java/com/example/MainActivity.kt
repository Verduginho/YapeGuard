package com.example

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.EstadoAtencion
import com.example.data.NivelRiesgo
import com.example.data.RolUsuario
import com.example.service.SystemShieldUtils
import com.example.ui.components.FintechBackdrop
import com.example.ui.components.OledServerKioskOverlay
import com.example.ui.components.YapeGuardDrawerContent
import com.example.ui.components.YapeGuardFloatingNavBar
import com.example.ui.components.YapeGuardTopBar
import com.example.ui.screens.AnimatedSplashScreen
import com.example.ui.screens.DualAuthScreen
import com.example.ui.screens.EmpleadoScreenHost
import com.example.ui.screens.JefeScreenHost
import com.example.ui.screens.empleadoNavItems
import com.example.ui.screens.jefeNavItems
import com.example.ui.theme.BgDeepSecondary
import com.example.ui.theme.YapeGuardProTheme
import com.example.ui.viewmodel.AppSessionState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            YapeGuardProTheme {
                YapeGuardRootApp()
            }
        }
    }
}

@Composable
fun YapeGuardRootApp(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val session by viewModel.session.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceSettings by viewModel.voiceSettings.collectAsStateWithLifecycle()
    val availableSpanishVoices by viewModel.availableSpanishVoices.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val keepAliveSettings by viewModel.keepAliveSettings.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshHealthSnapshot(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshHealthSnapshot(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(session) {
        if (session is AppSessionState.Authenticated && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!SystemShieldUtils.isPostNotificationsGranted(context)) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    AnimatedContent(
        targetState = session,
        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(220)) },
        label = "rootSessionTransition"
    ) { currentSession ->
        when (currentSession) {
            is AppSessionState.Splash -> {
                AnimatedSplashScreen()
            }

            is AppSessionState.Unauthenticated -> {
                DualAuthScreen(
                    isBusy = uiState.isBusy,
                    authError = uiState.authError,
                    kickedMessage = currentSession.kickedMessage,
                    supabaseConfigured = uiState.supabaseConfigured,
                    onClearError = viewModel::clearAuthError,
                    onLogin = viewModel::login,
                    onRegisterBoss = viewModel::registrarJefeInicial
                )
            }

            is AppSessionState.Authenticated -> {
                val usuario = currentSession.usuario
                val tienda = currentSession.tienda
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                var jefeSelectedTab by rememberSaveable { mutableIntStateOf(0) }
                var empleadoSelectedTab by rememberSaveable { mutableIntStateOf(0) }
                var showOledKiosk by rememberSaveable { mutableStateOf(false) }

                BackHandler(enabled = showOledKiosk) {
                    showOledKiosk = false
                }
                BackHandler(
                    enabled = !showOledKiosk &&
                        ((usuario.rol == RolUsuario.JEFE && jefeSelectedTab != 0) ||
                            (usuario.rol == RolUsuario.EMPLEADO && empleadoSelectedTab != 0))
                ) {
                    if (usuario.rol == RolUsuario.JEFE) jefeSelectedTab = 0 else empleadoSelectedTab = 0
                }

                if (showOledKiosk && usuario.rol == RolUsuario.JEFE) {
                    val validPagos = uiState.pagos.filter {
                        it.nivelRiesgo != NivelRiesgo.PRUEBA_SISTEMA &&
                            it.estadoAtencion != EstadoAtencion.OBSERVADO_FRAUDE
                    }
                    OledServerKioskOverlay(
                        health = uiState.health,
                        pagosHoyCount = validPagos.size,
                        totalHoy = validPagos.sumOf { it.monto },
                        onExit = { showOledKiosk = false }
                    )
                } else {
                    val pendingCount = uiState.pagos.count { it.estadoAtencion == EstadoAtencion.PENDIENTE }

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(drawerContainerColor = BgDeepSecondary) {
                                YapeGuardDrawerContent(
                                    usuario = usuario,
                                    tienda = tienda,
                                    health = uiState.health,
                                    onOpenOledKiosk = if (usuario.rol == RolUsuario.JEFE) {
                                        {
                                            scope.launch { drawerState.close() }
                                            showOledKiosk = true
                                        }
                                    } else null,
                                    onQuickDiagnostics = {
                                        scope.launch { drawerState.close() }
                                        if (usuario.rol == RolUsuario.JEFE) {
                                            jefeSelectedTab = 3
                                        } else {
                                            empleadoSelectedTab = 3
                                        }
                                    },
                                    onLogout = {
                                        scope.launch { drawerState.close() }
                                        viewModel.logout()
                                    }
                                )
                            }
                        }
                    ) {
                        FintechBackdrop {
                            Scaffold(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                                topBar = {
                                    YapeGuardTopBar(
                                        title = tienda.nombreComercial.ifBlank { "YapeGuard Pro" },
                                        subtitle = if (usuario.rol == RolUsuario.JEFE) "Modo Jefe" else usuario.cajaAsignada,
                                        realtimeConnected = uiState.health.realtimeConnected,
                                        pendingBadgeCount = pendingCount,
                                        onOpenDrawer = { scope.launch { drawerState.open() } },
                                        onBadgeClick = {
                                            if (usuario.rol == RolUsuario.JEFE) jefeSelectedTab = 1
                                            else empleadoSelectedTab = 1
                                        }
                                    )
                                },
                                bottomBar = {
                                    if (usuario.rol == RolUsuario.JEFE) {
                                        YapeGuardFloatingNavBar(
                                            items = jefeNavItems,
                                            selectedIndex = jefeSelectedTab,
                                            onSelect = { jefeSelectedTab = it }
                                        )
                                    } else {
                                        YapeGuardFloatingNavBar(
                                            items = empleadoNavItems,
                                            selectedIndex = empleadoSelectedTab,
                                            onSelect = { empleadoSelectedTab = it }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    if (usuario.rol == RolUsuario.JEFE) {
                                        JefeScreenHost(
                                            selectedTab = jefeSelectedTab,
                                            tienda = tienda,
                                            uiState = uiState,
                                            voiceSettings = voiceSettings,
                                            availableSpanishVoices = availableSpanishVoices,
                                            isSpeaking = isSpeaking,
                                            keepAliveSettings = keepAliveSettings,
                                            onSelectTab = { jefeSelectedTab = it },
                                            onRefreshData = { viewModel.refreshAllData(tienda.id) },
                                            onRefreshHealth = { viewModel.refreshHealthSnapshot(context) },
                                            onTestStoreSpeaker = viewModel::probarAltavozTiendaDesdeJefe,
                                            onPreviewVoice = viewModel::probarVozElegante,
                                            onUpdateVoiceSettings = viewModel::actualizarConfiguracionVozEnVivo,
                                            onSaveTtsSettings = viewModel::guardarConfiguracionTts,
                                            onSimulateYape = viewModel::dispararSimulacionYape,
                                            onCreateEmployee = viewModel::crearEmpleado,
                                            onEditEmployee = viewModel::editarEmpleado,
                                            onToggleEmployeeActive = viewModel::cambiarEstadoEmpleado,
                                            onDeleteEmployee = viewModel::eliminarEmpleado,
                                            onCreateCategory = viewModel::crearCategoria,
                                            onAssignCategory = viewModel::asignarCategoriaPago,
                                            onUpdatePagoEstado = { id, estado -> viewModel.actualizarEstadoPago(id, estado) },
                                            onDeletePago = viewModel::eliminarPago,
                                            onUpdateRules = viewModel::actualizarReglasAntiFraude,
                                            onUpdateKeepAlive = viewModel::updateKeepAliveSettings,
                                            onOpenOledKiosk = { showOledKiosk = true }
                                        )
                                    } else {
                                        EmpleadoScreenHost(
                                            selectedTab = empleadoSelectedTab,
                                            uiState = uiState,
                                            voiceSettings = voiceSettings,
                                            isSpeaking = isSpeaking,
                                            onRepeatVoice = viewModel::repetirPagoEnAltavoz,
                                            onConfirmDespachado = { id ->
                                                viewModel.actualizarEstadoPago(id, EstadoAtencion.VERIFICADO_DESPACHADO)
                                            },
                                            onReportFraud = { id ->
                                                viewModel.actualizarEstadoPago(id, EstadoAtencion.OBSERVADO_FRAUDE, "Reportado desde mostrador")
                                            },
                                            onAssignCategory = viewModel::asignarCategoriaPago,
                                            onSetExpectedAmount = viewModel::setExpectedCalculatorAmount,
                                            onTestLocalSpeaker = viewModel::probarAltavozLocal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
