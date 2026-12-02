package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvailableVoiceInfo
import com.example.data.CategoriaTransaccion
import com.example.data.EstadoAtencion
import com.example.data.KeepAliveSettings
import com.example.data.NivelRiesgo
import com.example.data.PagoYape
import com.example.data.TiendaConfig
import com.example.data.UsuarioApp
import com.example.data.VoiceSettings
import com.example.service.SystemShieldUtils
import com.example.ui.components.EstadoBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.HourlySalesBarChart
import com.example.ui.components.LedgerContainer
import com.example.ui.components.LedgerPaymentRow
import com.example.ui.components.MetalBalanceCard
import com.example.ui.components.NavTabItem
import com.example.ui.components.QuickActionCircle
import com.example.ui.components.RadarPulseCanvas
import com.example.ui.components.RadarStatus
import com.example.ui.components.RiskBadge
import com.example.ui.components.ShieldHealthGaugeCanvas
import com.example.ui.components.formatHoraExacta
import com.example.ui.components.iconFromName
import com.example.ui.components.parseColorHex
import com.example.ui.components.parseHourFromIso
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BgDeepPrimary
import com.example.ui.theme.BgDeepSecondary
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralFraudRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YapeNeonPurple
import com.example.ui.viewmodel.MainUiState
import java.util.Locale

val jefeNavItems = listOf(
    NavTabItem("Inicio", Icons.Default.Dashboard, "jefe_nav_dashboard"),
    NavTabItem("Historial", Icons.Default.History, "jefe_nav_history"),
    NavTabItem("Cajeros", Icons.Default.Group, "jefe_nav_employees"),
    NavTabItem("Escudo", Icons.Default.Shield, "jefe_nav_shield"),
    NavTabItem("Estudio", Icons.Default.GraphicEq, "jefe_nav_stats")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JefeScreenHost(
    selectedTab: Int,
    tienda: TiendaConfig,
    uiState: MainUiState,
    voiceSettings: VoiceSettings,
    availableSpanishVoices: List<AvailableVoiceInfo>,
    isSpeaking: Boolean,
    keepAliveSettings: KeepAliveSettings,
    onSelectTab: (Int) -> Unit,
    onRefreshData: () -> Unit,
    onRefreshHealth: () -> Unit,
    onTestStoreSpeaker: () -> Unit,
    onPreviewVoice: (VoiceSettings) -> Unit,
    onUpdateVoiceSettings: (VoiceSettings) -> Unit,
    onSaveTtsSettings: (VoiceSettings) -> Unit,
    onSimulateYape: (String, Double) -> Unit,
    onCreateEmployee: (String, String, String, String) -> Unit,
    onEditEmployee: (String, String, String, String, String?) -> Unit,
    onToggleEmployeeActive: (String, Boolean) -> Unit,
    onDeleteEmployee: (String) -> Unit,
    onCreateCategory: (String, String, String) -> Unit,
    onAssignCategory: (String, String?) -> Unit,
    onUpdatePagoEstado: (String, EstadoAtencion) -> Unit,
    onDeletePago: (String) -> Unit,
    onUpdateRules: (Double, Double, String) -> Unit,
    onUpdateKeepAlive: ((KeepAliveSettings) -> KeepAliveSettings) -> Unit,
    onOpenOledKiosk: () -> Unit
) {
    var selectedPagoDetalle by remember { mutableStateOf<PagoYape?>(null) }

    when (selectedTab) {
        0 -> JefeDashboardScreen(
            uiState = uiState,
            voiceSettings = voiceSettings,
            onRefresh = onRefreshData,
            onPreviewVoice = { onPreviewVoice(voiceSettings) },
            onTestSpeaker = onTestStoreSpeaker,
            onGoToShield = { onSelectTab(3) },
            onGoToStudio = { onSelectTab(4) },
            onOpenOledKiosk = onOpenOledKiosk,
            onSelectPago = { selectedPagoDetalle = it }
        )
        1 -> JefeHistorialScreen(
            uiState = uiState,
            onCreateCategory = onCreateCategory,
            onSelectPago = { selectedPagoDetalle = it }
        )
        2 -> JefeEmpleadosScreen(
            empleados = uiState.empleados,
            pagos = uiState.pagos,
            onCreateEmployee = onCreateEmployee,
            onEditEmployee = onEditEmployee,
            onToggleActive = onToggleEmployeeActive,
            onDeleteEmployee = onDeleteEmployee
        )
        3 -> JefeEscudoScreen(
            uiState = uiState,
            keepAliveSettings = keepAliveSettings,
            onRefreshHealth = onRefreshHealth,
            onUpdateKeepAlive = onUpdateKeepAlive,
            onOpenOledKiosk = onOpenOledKiosk,
            onSimulateYape = onSimulateYape
        )
        4 -> JefeEstudioVozYReglasScreen(
            tienda = tienda,
            uiState = uiState,
            voiceSettings = voiceSettings,
            availableSpanishVoices = availableSpanishVoices,
            isSpeaking = isSpeaking,
            onPreviewVoice = onPreviewVoice,
            onUpdateVoiceSettings = onUpdateVoiceSettings,
            onSaveTtsSettings = onSaveTtsSettings,
            onSaveRules = onUpdateRules
        )
    }

    selectedPagoDetalle?.let { pago ->
        ModalBottomSheet(
            onDismissRequest = { selectedPagoDetalle = null },
            containerColor = BgDeepSecondary,
            contentColor = TextPrimary
        ) {
            PagoDetalleBottomSheet(
                pago = pago,
                categorias = uiState.categorias,
                onChangeCategory = { catId ->
                    onAssignCategory(pago.id, catId)
                    selectedPagoDetalle = pago.copy(categoriaId = catId)
                },
                onMarkDespachado = {
                    onUpdatePagoEstado(pago.id, EstadoAtencion.VERIFICADO_DESPACHADO)
                    selectedPagoDetalle = null
                },
                onMarkFraude = {
                    onUpdatePagoEstado(pago.id, EstadoAtencion.OBSERVADO_FRAUDE)
                    selectedPagoDetalle = null
                },
                onDelete = {
                    onDeletePago(pago.id)
                    selectedPagoDetalle = null
                },
                onClose = { selectedPagoDetalle = null }
            )
        }
    }
}

// ============================================================================
// PANTALLA JEFE 1: DASHBOARD PRIVATE BANKING & LEDGER EN VIVO
// ============================================================================
@Composable
fun JefeDashboardScreen(
    uiState: MainUiState,
    voiceSettings: VoiceSettings,
    onRefresh: () -> Unit,
    onPreviewVoice: () -> Unit,
    onTestSpeaker: () -> Unit,
    onGoToShield: () -> Unit,
    onGoToStudio: () -> Unit,
    onOpenOledKiosk: () -> Unit,
    onSelectPago: (PagoYape) -> Unit
) {
    val pagosValidos = remember(uiState.pagos) {
        uiState.pagos.filter { it.nivelRiesgo != NivelRiesgo.PRUEBA_SISTEMA && it.estadoAtencion != EstadoAtencion.OBSERVADO_FRAUDE }
    }
    val totalHoy = remember(pagosValidos) { pagosValidos.sumOf { it.monto } }
    val countHoy = pagosValidos.size
    val ticketPromedio = if (countHoy > 0) totalHoy / countHoy else 0.0

    val manana = remember(pagosValidos) { pagosValidos.filter { parseHourFromIso(it.fechaHora) in 0..11 }.sumOf { it.monto } }
    val tarde = remember(pagosValidos) { pagosValidos.filter { parseHourFromIso(it.fechaHora) in 12..18 }.sumOf { it.monto } }
    val noche = remember(pagosValidos) { pagosValidos.filter { parseHourFromIso(it.fechaHora) in 19..23 }.sumOf { it.monto } }

    val onlineEmpleados = uiState.empleados.count { it.activo && it.enLinea }
    val radarStatus = when {
        uiState.ultimoPagoRecibido?.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO -> RadarStatus.SUSPICIOUS_ALERT
        uiState.health.notificationListenerGranted && uiState.health.keepAliveServiceRunning -> RadarStatus.LISTENING
        else -> RadarStatus.SUSPICIOUS_ALERT
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Metal Hero Balance Card
        item {
            MetalBalanceCard(
                totalHoy = totalHoy,
                countHoy = countHoy,
                ticketPromedio = ticketPromedio,
                manana = manana,
                tarde = tarde,
                noche = noche,
                onRefresh = onRefresh
            )
        }

        // Dock de 4 Acciones Rápidas Circulares (Estilo Revolut / Apple Banking)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionCircle(
                    label = "Escuchar Voz",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    accent = ChampagneGold,
                    onClick = onPreviewVoice,
                    modifier = Modifier.weight(1f),
                    testTag = "jefe_quick_voice_preview"
                )
                QuickActionCircle(
                    label = "Probar Cajas",
                    icon = Icons.Default.Bolt,
                    accent = ElectricCyan,
                    onClick = onTestSpeaker,
                    modifier = Modifier.weight(1f),
                    testTag = "jefe_test_speaker_button"
                )
                QuickActionCircle(
                    label = "Modo OLED",
                    icon = Icons.Default.NightlightRound,
                    accent = YapeNeonPurple,
                    onClick = onOpenOledKiosk,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCircle(
                    label = "Voz & Reglas",
                    icon = Icons.Default.GraphicEq,
                    accent = EmeraldVerified,
                    onClick = onGoToStudio,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Telemetría Asimétrica
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1.25f),
                    accentBorder = if (uiState.health.notificationListenerGranted) EmeraldVerified else CoralFraudRed,
                    onClick = onGoToShield
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(44.dp)) {
                            RadarPulseCanvas(status = radarStatus, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Interceptor", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (uiState.health.notificationListenerGranted) "Capturando Yape" else "Activar Permiso",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.health.notificationListenerGranted) EmeraldVerified else CoralFraudRed
                            )
                            Text(
                                text = "TTS ${voiceSettings.repetitions}x • ${voiceSettings.voiceProfile.label.substringBefore(" ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.weight(0.95f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cajeros Activos", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$onlineEmpleados",
                                style = MaterialTheme.typography.displayMedium,
                                color = if (onlineEmpleados > 0) ElectricCyan else AmberWarning
                            )
                            Text(
                                text = " / ${uiState.empleados.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Text(
                            text = if (onlineEmpleados > 0) "En línea ahora" else "Sin turnos activos",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Encabezado del Ledger
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Movimientos Recientes",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "EN VIVO",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    letterSpacing = 1.sp
                )
            }
        }

        if (uiState.pagos.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_shield_emblem_1794708266166),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Radar Listo para Cobros", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cuando llegue un yapeo o envíes una prueba, aparecerá aquí al instante.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            item {
                val recentPagos = uiState.pagos.take(30)
                LedgerContainer {
                    recentPagos.forEachIndexed { idx, pago ->
                        val cat = uiState.categorias.find { it.id == pago.categoriaId }
                        LedgerPaymentRow(
                            pago = pago,
                            categoria = cat,
                            showDivider = idx < recentPagos.lastIndex,
                            onClick = { onSelectPago(pago) }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// PANTALLA JEFE 2: HISTORIAL AVANZADO Y CATEGORÍAS
// ============================================================================
private enum class HistFilter(val label: String) {
    TODOS("Todos"),
    VERIFICADOS("Verificados"),
    PENDIENTES("Pendientes"),
    SOSPECHOSOS("Sospechosos"),
    MONTOS_ALTOS("Montos Altos"),
    OBSERVADOS("Fraude"),
    PRUEBAS("Pruebas")
}

@Composable
fun JefeHistorialScreen(
    uiState: MainUiState,
    onCreateCategory: (String, String, String) -> Unit,
    onSelectPago: (PagoYape) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(HistFilter.TODOS) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var showNewCatDialog by remember { mutableStateOf(false) }

    val filteredPagos = remember(uiState.pagos, searchQuery, selectedFilter, selectedCategoryId) {
        uiState.pagos.filter { p ->
            val matchesQuery = searchQuery.isBlank() ||
                p.nombrePagador.contains(searchQuery, ignoreCase = true) ||
                String.format(Locale.US, "%.2f", p.monto).contains(searchQuery) ||
                (p.codigoSeguridad?.contains(searchQuery, ignoreCase = true) == true)

            val matchesFilter = when (selectedFilter) {
                HistFilter.TODOS -> true
                HistFilter.VERIFICADOS -> p.estadoAtencion == EstadoAtencion.VERIFICADO_DESPACHADO
                HistFilter.PENDIENTES -> p.estadoAtencion == EstadoAtencion.PENDIENTE
                HistFilter.SOSPECHOSOS -> p.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO
                HistFilter.MONTOS_ALTOS -> p.nivelRiesgo == NivelRiesgo.MONTO_ALTO
                HistFilter.OBSERVADOS -> p.estadoAtencion == EstadoAtencion.OBSERVADO_FRAUDE
                HistFilter.PRUEBAS -> p.nivelRiesgo == NivelRiesgo.PRUEBA_SISTEMA
            }

            val matchesCat = selectedCategoryId == null || p.categoriaId == selectedCategoryId
            matchesQuery && matchesFilter && matchesCat
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar por cliente, monto o código...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input"),
                colors = fintechTextFieldColors(),
                shape = RoundedCornerShape(16.dp)
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold.copy(alpha = 0.22f),
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                    label = { Text("Todas") }
                )
                uiState.categorias.forEach { cat ->
                    val c = parseColorHex(cat.colorHex)
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = {
                            selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                        },
                        leadingIcon = {
                            Icon(iconFromName(cat.iconoNombre), contentDescription = null, tint = c, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(cat.nombre) }
                    )
                }
                OutlinedButton(
                    onClick = { showNewCatDialog = true },
                    modifier = Modifier.testTag("add_category_button"),
                    border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nueva", color = ChampagneGold)
                }
            }
        }

        if (filteredPagos.isNotEmpty()) {
            item {
                LedgerContainer {
                    filteredPagos.forEachIndexed { idx, pago ->
                        val cat = uiState.categorias.find { it.id == pago.categoriaId }
                        LedgerPaymentRow(
                            pago = pago,
                            categoria = cat,
                            showDivider = idx < filteredPagos.lastIndex,
                            onClick = { onSelectPago(pago) }
                        )
                    }
                }
            }
        }
    }

    if (showNewCatDialog) {
        NewCategoryDialog(
            onDismiss = { showNewCatDialog = false },
            onCreate = { nombre, color, icono ->
                onCreateCategory(nombre, color, icono)
                showNewCatDialog = false
            }
        )
    }
}

@Composable
private fun NewCategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    val colors = listOf("#2DD4BF", "#8B5CF6", "#10B981", "#F5D08A", "#FB7185", "#38BDF8")
    var selectedColor by remember { mutableStateOf(colors.first()) }
    val icons = listOf("storefront", "delivery_dining", "shopping_basket", "local_cafe", "build")
    var selectedIcon by remember { mutableStateOf(icons.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgDeepSecondary,
        title = { Text("Nueva Categoría", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre (ej. Panadería)") },
                    singleLine = true,
                    colors = fintechTextFieldColors()
                )
                Text("Color", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { hex ->
                        val c = parseColorHex(hex)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { selectedColor = hex }
                                .padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == hex) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(BgDeepPrimary)
                                )
                            }
                        }
                    }
                }
                Text("Ícono", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    icons.forEach { ic ->
                        IconButton(
                            onClick = { selectedIcon = ic },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedIcon == ic) YapeNeonPurple.copy(alpha = 0.4f) else SurfaceElevated)
                        ) {
                            Icon(iconFromName(ic), contentDescription = ic, tint = TextPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(nombre, selectedColor, selectedIcon) },
                enabled = nombre.isNotBlank()
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun PagoDetalleBottomSheet(
    pago: PagoYape,
    categorias: List<CategoriaTransaccion>,
    onChangeCategory: (String?) -> Unit,
    onMarkDespachado: () -> Unit,
    onMarkFraude: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Radiografía del Pago", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(pago.nombrePagador, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text("Hora exacta: ${formatHoraExacta(pago.fechaHora)}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
            Text(
                text = "S/ ${String.format(Locale.US, "%.2f", pago.monto)}",
                style = MaterialTheme.typography.headlineLarge,
                color = ChampagneGold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RiskBadge(pago.nivelRiesgo)
            EstadoBadge(pago.estadoAtencion)
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Notificación Original de Yape:", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                Text(pago.textoNotificacionRaw, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                HorizontalDivider(color = HairlineBorder)
                Text(
                    text = "Altavoz en caja: ${if (pago.anunciadoAltavoz) "Anunciado" else "En espera / No anunciado"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = "Atendido por: ${pago.atendidoPorNombre ?: "Aún sin despachar"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }

        Text("Asignar Categoría:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.forEach { cat ->
                FilterChip(
                    selected = pago.categoriaId == cat.id,
                    onClick = { onChangeCategory(cat.id) },
                    label = { Text(cat.nombre) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onMarkDespachado,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = BgDeepPrimary)
            ) {
                Text("Despachado", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onMarkFraude,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CoralFraudRed, contentColor = BgDeepPrimary)
            ) {
                Text("Fraude", fontWeight = FontWeight.Bold)
            }
        }

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(0.8.dp, CoralFraudRed.copy(alpha = 0.5f))
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = CoralFraudRed)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Eliminar registro", color = CoralFraudRed)
        }
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Cerrar", color = TextSecondary)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ============================================================================
// PANTALLA JEFE 3: GESTIÓN TOTAL DE EMPLEADOS
// ============================================================================
@Composable
fun JefeEmpleadosScreen(
    empleados: List<UsuarioApp>,
    pagos: List<PagoYape>,
    onCreateEmployee: (String, String, String, String) -> Unit,
    onEditEmployee: (String, String, String, String, String?) -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDeleteEmployee: (String) -> Unit
) {
    var showCreateModal by remember { mutableStateOf(false) }
    var editingEmployee by remember { mutableStateOf<UsuarioApp?>(null) }
    var deletingEmployee by remember { mutableStateOf<UsuarioApp?>(null) }

    val pulseTrans = rememberInfiniteTransition(label = "onlinePulse")
    val onlineAlpha by pulseTrans.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "alpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = ChampagneGold.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Equipo de Mostrador", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                "Crea, edita o pausa cajeros en vivo. Todos heredan tu configuración de voz TTS.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showCreateModal = true },
                            modifier = Modifier.testTag("new_employee_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = BgDeepPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (empleados.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Aún no tienes cajeros creados", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Toca 'Nuevo' para crear las credenciales de tu tienda.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            } else {
                items(empleados, key = { it.id }) { emp ->
                    val atendidosCount = pagos.count { it.atendidoPorId == emp.id && it.estadoAtencion == EstadoAtencion.VERIFICADO_DESPACHADO }
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentBorder = if (!emp.activo) CoralFraudRed else if (emp.enLinea) EmeraldVerified else null
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                !emp.activo -> CoralFraudRed
                                                emp.enLinea -> EmeraldVerified.copy(alpha = onlineAlpha)
                                                else -> TextMuted
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(emp.nombreCompleto, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        text = "@${emp.username} • ${emp.cajaAsignada}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = when {
                                            !emp.activo -> "Acceso bloqueado"
                                            emp.enLinea -> "En línea escuchando altavoz"
                                            else -> "Desconectado • Últ. ${formatHoraExacta(emp.ultimoLatido.orEmpty())}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Switch(
                                    checked = emp.activo,
                                    onCheckedChange = { onToggleActive(emp.id, it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = BgDeepPrimary, checkedTrackColor = EmeraldVerified)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = SurfaceElevated,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "$atendidosCount cobros despachados",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldVerified,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Row {
                                    IconButton(onClick = { editingEmployee = emp }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = ChampagneGold)
                                    }
                                    IconButton(onClick = { deletingEmployee = emp }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = CoralFraudRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateModal = true },
            containerColor = ChampagneGold,
            contentColor = BgDeepPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 96.dp)
                .testTag("fab_new_employee")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Crear Empleado")
        }
    }

    if (showCreateModal) {
        EmployeeFormDialog(
            initial = null,
            onDismiss = { showCreateModal = false },
            onSubmit = { nombre, user, pass, caja ->
                onCreateEmployee(nombre, user, pass, caja)
                showCreateModal = false
            }
        )
    }

    editingEmployee?.let { emp ->
        EmployeeFormDialog(
            initial = emp,
            onDismiss = { editingEmployee = null },
            onSubmit = { nombre, user, pass, caja ->
                onEditEmployee(emp.id, nombre, user, caja, pass.ifBlank { null })
                editingEmployee = null
            }
        )
    }

    deletingEmployee?.let { emp ->
        AlertDialog(
            onDismissRequest = { deletingEmployee = null },
            containerColor = BgDeepSecondary,
            title = { Text("Eliminar Empleado", color = TextPrimary) },
            text = {
                Text(
                    "¿Eliminar definitivamente a ${emp.nombreCompleto} (@${emp.username})? Su sesión se cerrará al instante.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEmployee(emp.id)
                        deletingEmployee = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralFraudRed)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingEmployee = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EmployeeFormDialog(
    initial: UsuarioApp?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf(initial?.nombreCompleto.orEmpty()) }
    var caja by remember { mutableStateOf(initial?.cajaAsignada ?: "Caja Principal") }
    var username by remember { mutableStateOf(initial?.username.orEmpty()) }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgDeepSecondary,
        title = {
            Text(
                if (initial == null) "Nuevo Empleado" else "Editar Empleado",
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre Completo") },
                    singleLine = true,
                    colors = fintechTextFieldColors()
                )
                OutlinedTextField(
                    value = caja,
                    onValueChange = { caja = it },
                    label = { Text("Caja Asignada (ej. Mostrador 1)") },
                    singleLine = true,
                    colors = fintechTextFieldColors()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Nombre de Usuario") },
                    singleLine = true,
                    colors = fintechTextFieldColors()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(if (initial == null) "Contraseña" else "Nueva Contraseña (opcional)")
                    },
                    singleLine = true,
                    colors = fintechTextFieldColors()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                            password = (1..6).map { chars.random() }.joinToString("")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Generar clave", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            val msg = "Acceso YapeGuard Pro ($caja)\nUsuario: $username\nClave: ${password.ifBlank { "(mantener actual)" }}"
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Credenciales YapeGuard", msg))
                            Toast.makeText(context, "Credenciales copiadas para WhatsApp", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copiar WA", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(nombre, username, password, caja) },
                enabled = nombre.isNotBlank() && username.isNotBlank() && (initial != null || password.length >= 4)
            ) {
                Text(if (initial == null) "Crear Empleado" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

// ============================================================================
// PANTALLA JEFE 4: CENTRO DE ESCUDO ANTI-INACTIVIDAD Y SIMULADOR
// ============================================================================
@Composable
fun JefeEscudoScreen(
    uiState: MainUiState,
    keepAliveSettings: KeepAliveSettings,
    onRefreshHealth: () -> Unit,
    onUpdateKeepAlive: ((KeepAliveSettings) -> KeepAliveSettings) -> Unit,
    onOpenOledKiosk: () -> Unit,
    onSimulateYape: (String, Double) -> Unit
) {
    val context = LocalContext.current
    val health = uiState.health

    var simNombre by remember { mutableStateOf("Valeria Mendoza") }
    var simMonto by remember { mutableStateOf("25.50") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = if (health.healthPercent >= 80) EmeraldVerified else AmberWarning
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fintech_hero_mesh_1794708264843),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.18f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TELEMETRÍA ANTI-DOZE", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, letterSpacing = 1.sp)
                            IconButton(onClick = onRefreshHealth) {
                                Icon(Icons.Default.Refresh, contentDescription = "Verificar Salud", tint = ChampagneGold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        ShieldHealthGaugeCanvas(
                            percent = health.healthPercent,
                            modifier = Modifier.size(165.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Latido Supabase: ${health.lastHeartbeatTime} • Cola offline: ${health.offlineQueueCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item {
            ShieldActionCard(
                title = "1. Permiso de Lectura de Notificaciones",
                subtitle = if (health.notificationListenerGranted)
                    "Activo y vinculado al paquete oficial de Yape"
                else
                    "Requerido para interceptar los pagos de Yape al instante",
                healthy = health.notificationListenerGranted,
                primaryButtonLabel = if (health.notificationListenerGranted) "Reconectar (Rebind)" else "Activar Permiso",
                onPrimaryClick = {
                    if (health.notificationListenerGranted) {
                        SystemShieldUtils.forceRebindNotificationListener(context)
                        Toast.makeText(context, "Vínculo de notificación refrescado", Toast.LENGTH_SHORT).show()
                    } else {
                        SystemShieldUtils.openNotificationListenerSettings(context)
                    }
                    onRefreshHealth()
                }
            )
        }

        item {
            ShieldActionCard(
                title = "2. Exclusión de Batería (YapeGuard Pro)",
                subtitle = if (health.batteryOptimizationIgnored)
                    "Sin restricciones de Android Doze"
                else
                    "Android puede suspender la app en segundo plano. Exclúyela aquí.",
                healthy = health.batteryOptimizationIgnored,
                primaryButtonLabel = "Quitar Restricción",
                onPrimaryClick = {
                    SystemShieldUtils.requestIgnoreBatteryOptimizations(context)
                    onRefreshHealth()
                }
            )
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = if (health.yapeInstalled && health.yapeStandbyHealthy) ElectricCyan else AmberWarning
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("3. Escudo de App Oficial de Yape", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (health.yapeInstalled)
                                    "Yape detectada • Bucket: ${health.yapeStandbyBucketLabel}"
                                else
                                    "Yape (com.bcp.innovacxion.yapeapp) no detectada en este equipo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (health.yapeInstalled) EmeraldVerified else AmberWarning
                            )
                        }
                    }
                    Text(
                        text = "Ajustes de Yape -> Batería -> Sin restricciones para evitar retrasos de notificaciones.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { SystemShieldUtils.openYapeBatteryDetails(context) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = YapeNeonPurple)
                        ) {
                            Text("Batería de Yape", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                val ok = SystemShieldUtils.warmUpYapeApp(context)
                                if (!ok) Toast.makeText(context, "Yape no está instalada en este dispositivo", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(0.8.dp, ChampagneGold)
                        ) {
                            Text("Pulso Despertar", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pulso Despertador Automático (15 min)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Switch(
                            checked = keepAliveSettings.yapeWakeUpWorkerEnabled,
                            onCheckedChange = { checked ->
                                onUpdateKeepAlive { it.copy(yapeWakeUpWorkerEnabled = checked) }
                            }
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("4. Candados de Hardware y OEM", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    ToggleSettingRow(
                        label = "PARTIAL_WAKE_LOCK (CPU siempre atenta)",
                        checked = keepAliveSettings.wakeLockEnabled,
                        onCheckedChange = { c -> onUpdateKeepAlive { it.copy(wakeLockEnabled = c) } }
                    )
                    ToggleSettingRow(
                        label = "WifiLock Baja Latencia",
                        checked = keepAliveSettings.wifiLockEnabled,
                        onCheckedChange = { c -> onUpdateKeepAlive { it.copy(wifiLockEnabled = c) } }
                    )
                    ToggleSettingRow(
                        label = "Audio Silencioso Anti-Cierre (Xiaomi/Honor/Samsung)",
                        checked = keepAliveSettings.silentAudioAntiKill,
                        onCheckedChange = { c -> onUpdateKeepAlive { it.copy(silentAudioAntiKill = c) } }
                    )
                    ToggleSettingRow(
                        label = "Permitir notificaciones de prueba de otras apps",
                        checked = keepAliveSettings.allowTestPackages,
                        onCheckedChange = { c -> onUpdateKeepAlive { it.copy(allowTestPackages = c) } }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onOpenOledKiosk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("open_oled_kiosk_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = BgDeepPrimary, contentColor = ChampagneGold),
                        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.NightlightRound, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Activar Modo Servidor / Pantalla OLED", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = YapeNeonPurple) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulador de Yape Integrado", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Text(
                        "Envía un cobro ficticio a Supabase Realtime para probar la alerta visual y la voz TTS en las cajas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = simNombre,
                        onValueChange = { simNombre = it },
                        label = { Text("Nombre ficticio del cliente") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sim_nombre_input"),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = simMonto,
                        onValueChange = { simMonto = it },
                        label = { Text("Monto en S/ (ej. 25.50 o trampa 0.10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sim_monto_input"),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { simMonto = "25.50" }, modifier = Modifier.weight(1f)) {
                            Text("S/ 25.50", color = EmeraldVerified)
                        }
                        OutlinedButton(onClick = { simMonto = "0.10" }, modifier = Modifier.weight(1f)) {
                            Text("Trampa S/ 0.10", color = CoralFraudRed)
                        }
                    }
                    GradientActionButton(
                        text = "Disparar Simulación",
                        icon = Icons.Default.Bolt,
                        onClick = {
                            val amt = simMonto.replace(",", ".").toDoubleOrNull() ?: 10.0
                            onSimulateYape(simNombre, amt)
                        },
                        colors = listOf(ChampagneGold, Color(0xFFD6A858)),
                        contentColor = BgDeepPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sim_fire_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun ShieldActionCard(
    title: String,
    subtitle: String,
    healthy: Boolean,
    primaryButtonLabel: String,
    onPrimaryClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBorder = if (healthy) EmeraldVerified else CoralFraudRed
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (healthy) Icons.Default.VerifiedUser else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (healthy) EmeraldVerified else CoralFraudRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Button(
                onClick = onPrimaryClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (healthy) SurfaceElevated else CoralFraudRed,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(primaryButtonLabel)
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = BgDeepPrimary, checkedTrackColor = ChampagneGold)
        )
    }
}

// ============================================================================
// PANTALLA JEFE 5: ESTUDIO DE VOZ TTS + ANALÍTICA Y REGLAS ANTI-FRAUDE
// ============================================================================
@Composable
fun JefeEstudioVozYReglasScreen(
    tienda: TiendaConfig,
    uiState: MainUiState,
    voiceSettings: VoiceSettings,
    availableSpanishVoices: List<AvailableVoiceInfo>,
    isSpeaking: Boolean,
    onPreviewVoice: (VoiceSettings) -> Unit,
    onUpdateVoiceSettings: (VoiceSettings) -> Unit,
    onSaveTtsSettings: (VoiceSettings) -> Unit,
    onSaveRules: (Double, Double, String) -> Unit
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Voz TTS Elegante, 1 = Analítica y Reglas

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(18.dp),
            color = SurfaceElevated.copy(alpha = 0.65f),
            border = BorderStroke(0.75.dp, HairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Voz TTS Elegante", "Analítica y Reglas").forEachIndexed { idx, label ->
                    val selected = subTab == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { subTab = idx },
                        color = if (selected) ChampagneGold.copy(alpha = 0.18f) else Color.Transparent,
                        border = if (selected) BorderStroke(0.75.dp, ChampagneGold.copy(alpha = 0.45f)) else null,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ChampagneGold else TextMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (subTab == 0) {
            JefeVoiceStudioContent(
                settings = voiceSettings,
                availableSpanishVoices = availableSpanishVoices,
                isSpeaking = isSpeaking,
                isBusy = uiState.isBusy,
                syncState = uiState.ttsSyncState,
                syncDetail = uiState.ttsSyncDetail,
                onSettingsChange = onUpdateVoiceSettings,
                onPreviewVoice = onPreviewVoice,
                onSaveTtsSettings = onSaveTtsSettings
            )
        } else {
            JefeAnaliticaYReglasContent(
                tienda = tienda,
                uiState = uiState,
                onSaveRules = onSaveRules
            )
        }
    }
}

@Composable
private fun JefeAnaliticaYReglasContent(
    tienda: TiendaConfig,
    uiState: MainUiState,
    onSaveRules: (Double, Double, String) -> Unit
) {
    var minAlertStr by remember(tienda.montoMinimoAlerta) { mutableStateOf(String.format(Locale.US, "%.2f", tienda.montoMinimoAlerta)) }
    var highAlertStr by remember(tienda.montoAltoAlerta) { mutableStateOf(String.format(Locale.US, "%.2f", tienda.montoAltoAlerta)) }
    var customRegex by remember(tienda.regexPersonalizado) { mutableStateOf(tienda.regexPersonalizado) }

    val validPagos = remember(uiState.pagos) {
        uiState.pagos.filter { it.nivelRiesgo != NivelRiesgo.PRUEBA_SISTEMA && it.estadoAtencion != EstadoAtencion.OBSERVADO_FRAUDE }
    }

    val hourlyTotals = remember(validPagos) {
        val buckets = listOf(8, 10, 12, 14, 16, 18, 20, 22)
        buckets.map { startHour ->
            val sum = validPagos.filter {
                val h = parseHourFromIso(it.fechaHora)
                h in startHour..(startHour + 1)
            }.sumOf { it.monto }
            startHour to sum
        }
    }

    val totalsByEmployee = remember(validPagos) {
        validPagos.groupBy { it.atendidoPorNombre ?: "Sin despachar" }
            .mapValues { (_, list) -> list.sumOf { it.monto } to list.size }
    }

    val totalsByCategory = remember(validPagos, uiState.categorias) {
        validPagos.groupBy { pago ->
            uiState.categorias.find { it.id == pago.categoriaId }?.nombre ?: "Sin Categoría"
        }.mapValues { (_, list) -> list.sumOf { it.monto } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ventas por Hora", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("Distribución de ingresos hoy", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(14.dp))
                    HourlySalesBarChart(hourlyTotals = hourlyTotals)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cierre por Cajero y Categoría", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    totalsByEmployee.forEach { (name, pair) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$name (${pair.second})", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("S/ ${String.format(Locale.US, "%.2f", pair.first)}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        }
                    }
                    HorizontalDivider(color = HairlineBorder)
                    totalsByCategory.forEach { (catName, total) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(catName, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("S/ ${String.format(Locale.US, "%.2f", total)}", style = MaterialTheme.typography.labelLarge, color = EmeraldVerified)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = CoralFraudRed.copy(alpha = 0.6f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = CoralFraudRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reglas Anti-Engaño y Regex", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Text(
                        "Si un cliente yapea menos del monto mínimo seguro, el altavoz reproducirá la alerta de fraude automáticamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = minAlertStr,
                        onValueChange = { minAlertStr = it },
                        label = { Text("Monto Mínimo Seguro (S/)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = highAlertStr,
                        onValueChange = { highAlertStr = it },
                        label = { Text("Umbral de Monto Alto (S/)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = customRegex,
                        onValueChange = { customRegex = it },
                        label = { Text("Regex Personalizado Yape (opcional)") },
                        placeholder = { Text("Grupo 1 = Nombre, Grupo 2 = Monto") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )
                    GradientActionButton(
                        text = if (uiState.isBusy) "Guardando..." else "Guardar Reglas en Supabase",
                        icon = Icons.Default.CheckCircle,
                        enabled = !uiState.isBusy,
                        onClick = {
                            val minVal = minAlertStr.replace(",", ".").toDoubleOrNull() ?: 1.00
                            val highVal = highAlertStr.replace(",", ".").toDoubleOrNull() ?: 100.00
                            onSaveRules(minVal, highVal, customRegex)
                        },
                        colors = listOf(EmeraldVerified, ElectricCyan),
                        contentColor = BgDeepPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_antifraud_rules_button")
                    )
                }
            }
        }
    }
}
