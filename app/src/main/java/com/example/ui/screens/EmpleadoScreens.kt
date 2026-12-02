package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EstadoAtencion
import com.example.data.NivelRiesgo
import com.example.data.PagoYape
import com.example.data.VoiceSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.LedgerContainer
import com.example.ui.components.LedgerPaymentRow
import com.example.ui.components.NavTabItem
import com.example.ui.components.RadarPulseCanvas
import com.example.ui.components.RadarStatus
import com.example.ui.components.RiskBadge
import com.example.ui.components.VoiceWaveformCanvas
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BgDeepPrimary
import com.example.ui.theme.BgDeepSecondary
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralFraudRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YapeDeepPurple
import com.example.ui.theme.YapeNeonPurple
import com.example.ui.viewmodel.MainUiState
import kotlinx.coroutines.delay
import java.util.Locale

val empleadoNavItems = listOf(
    NavTabItem("Radar", Icons.Default.Radar, "emp_nav_radar"),
    NavTabItem("Turno", Icons.AutoMirrored.Filled.ListAlt, "emp_nav_shift"),
    NavTabItem("Verificar", Icons.Default.Calculate, "emp_nav_calc"),
    NavTabItem("Altavoz", Icons.Default.SettingsVoice, "emp_nav_voice")
)

@Composable
fun EmpleadoScreenHost(
    selectedTab: Int,
    uiState: MainUiState,
    voiceSettings: VoiceSettings,
    isSpeaking: Boolean,
    onRepeatVoice: (PagoYape) -> Unit,
    onConfirmDespachado: (String) -> Unit,
    onReportFraud: (String) -> Unit,
    onAssignCategory: (String, String?) -> Unit,
    onSetExpectedAmount: (Double?) -> Unit,
    onTestLocalSpeaker: () -> Unit
) {
    when (selectedTab) {
        0 -> EmpleadoRadarLiveScreen(
            uiState = uiState,
            voiceSettings = voiceSettings,
            isSpeaking = isSpeaking,
            onRepeatVoice = onRepeatVoice,
            onConfirmDespachado = onConfirmDespachado,
            onReportFraud = onReportFraud,
            onAssignCategory = onAssignCategory
        )
        1 -> EmpleadoMovimientosScreen(
            uiState = uiState,
            onRepeatVoice = onRepeatVoice,
            onConfirmDespachado = onConfirmDespachado,
            onReportFraud = onReportFraud
        )
        2 -> EmpleadoVerificadorCuentaScreen(
            uiState = uiState,
            onSetExpectedAmount = onSetExpectedAmount
        )
        3 -> EmpleadoAltavozReadOnlyScreen(
            voiceSettings = voiceSettings,
            isSpeaking = isSpeaking,
            onTestSpeaker = onTestLocalSpeaker
        )
    }
}

// ============================================================================
// PANTALLA EMPLEADO 1: RADAR DE CAJA EN VIVO Y ALERTA EN ALTAVOZ
// ============================================================================
@Composable
fun EmpleadoRadarLiveScreen(
    uiState: MainUiState,
    voiceSettings: VoiceSettings,
    isSpeaking: Boolean,
    onRepeatVoice: (PagoYape) -> Unit,
    onConfirmDespachado: (String) -> Unit,
    onReportFraud: (String) -> Unit,
    onAssignCategory: (String, String?) -> Unit
) {
    val context = LocalContext.current
    val volumePercent = remember(uiState.ultimoPagoEpochMs) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            (cur * 100) / max
        }.getOrDefault(100)
    }

    val latest = uiState.ultimoPagoRecibido ?: uiState.pagos.firstOrNull()
    val isSuspicious = latest?.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO

    var elapsedSeconds by remember(uiState.ultimoPagoEpochMs) { mutableLongStateOf(0L) }
    LaunchedEffect(uiState.ultimoPagoEpochMs) {
        if (uiState.ultimoPagoEpochMs > 0L) {
            while (true) {
                elapsedSeconds = ((System.currentTimeMillis() - uiState.ultimoPagoEpochMs) / 1000L).coerceAtLeast(0L)
                delay(1_000L)
            }
        }
    }

    val flashTransition = rememberInfiniteTransition(label = "fraudFlash")
    val flashAlpha by flashTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "flashAlpha"
    )

    val radarStatus = when {
        latest == null -> RadarStatus.LISTENING
        isSuspicious -> RadarStatus.SUSPICIOUS_ALERT
        else -> RadarStatus.SAFE_PAYMENT
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stage Acústico de Mostrador
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = when {
                    isSuspicious -> CoralFraudRed.copy(alpha = flashAlpha)
                    isSpeaking -> ChampagneGold.copy(alpha = 0.75f)
                    else -> null
                },
                cornerRadius = 28.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(144.dp), contentAlignment = Alignment.Center) {
                        RadarPulseCanvas(status = radarStatus, modifier = Modifier.fillMaxSize()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = if (isSuspicious) Icons.Default.Warning else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Estado Radar",
                                    tint = if (isSuspicious) CoralFraudRed else ChampagneGold,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when {
                                        isSpeaking -> "ANUNCIANDO"
                                        voiceSettings.enabled -> "ALTAVOZ LISTO"
                                        else -> "SILENCIADO"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (voiceSettings.enabled) EmeraldVerified else AmberWarning
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    VoiceWaveformCanvas(
                        isSpeaking = isSpeaking,
                        enabled = voiceSettings.enabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .padding(horizontal = 20.dp),
                        accentColor = ChampagneGold
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${voiceSettings.voiceProfile.label} • ${voiceSettings.repetitions}x repeticiones",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Volumen: $volumePercent% ${if (voiceSettings.forceMaxVolume) "• Auto-Max ${voiceSettings.targetVolumePercent}%" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Tarjeta Hero del Último Yape Recibido
        if (latest != null) {
            item(key = latest.id) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                ) {
                    val glowColor by animateColorAsState(
                        targetValue = if (isSuspicious) CoralFraudRed else EmeraldVerified,
                        label = "impactColor"
                    )
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empleado_latest_payment_card"),
                        accentBorder = if (isSuspicious) CoralFraudRed.copy(alpha = flashAlpha) else glowColor.copy(alpha = 0.65f),
                        cornerRadius = 28.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            glowColor.copy(alpha = if (isSuspicious) 0.20f else 0.12f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (isSuspicious) {
                                Surface(
                                    color = CoralFraudRed,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "¡ATENCIÓN! VERIFICAR MONTO BAJO: S/ ${String.format(Locale.US, "%.2f", latest.monto)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            } else {
                                RiskBadge(latest.nivelRiesgo)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            Text(
                                text = "S/ ${String.format(Locale.US, "%.2f", latest.monto)}",
                                fontFamily = SpaceGroteskFontFamily,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSuspicious) CoralFraudRed else EmeraldVerified
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = latest.nombrePagador.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            if (!latest.codigoSeguridad.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = ChampagneGold.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.75.dp, ChampagneGold.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "Código de Seguridad: ${latest.codigoSeguridad}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (uiState.ultimoPagoEpochMs > 0L) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Recibido hace $elapsedSeconds segundos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberWarning
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (uiState.categorias.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.categorias.forEach { cat ->
                                        FilterChip(
                                            selected = latest.categoriaId == cat.id,
                                            onClick = { onAssignCategory(latest.id, cat.id) },
                                            label = { Text(cat.nombre) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = YapeNeonPurple.copy(alpha = 0.32f),
                                                selectedLabelColor = ChampagneGold
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            GradientActionButton(
                                text = "Repetir en Altavoz (${voiceSettings.repetitions}x)",
                                icon = Icons.AutoMirrored.Filled.VolumeUp,
                                onClick = { onRepeatVoice(latest) },
                                colors = listOf(YapeNeonPurple, YapeDeepPurple),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("emp_repeat_voice_button")
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onConfirmDespachado(latest.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("emp_confirm_dispatch_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = BgDeepPrimary),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Despachar", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onReportFraud(latest.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("emp_report_fraud_button"),
                                    border = BorderStroke(0.8.dp, CoralFraudRed.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.ReportProblem, contentDescription = null, tint = CoralFraudRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reportar", color = CoralFraudRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// PANTALLA EMPLEADO 2: MOVIMIENTOS DEL TURNO
// ============================================================================
@Composable
fun EmpleadoMovimientosScreen(
    uiState: MainUiState,
    onRepeatVoice: (PagoYape) -> Unit,
    onConfirmDespachado: (String) -> Unit,
    onReportFraud: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    val tabs = listOf("Pendientes", "Despachados", "Alertas")

    val filtered = remember(uiState.pagos, selectedTab, search) {
        uiState.pagos.filter { p ->
            val matchQuery = search.isBlank() ||
                p.nombrePagador.contains(search, ignoreCase = true) ||
                String.format(Locale.US, "%.2f", p.monto).contains(search)

            val matchTab = when (selectedTab) {
                0 -> p.estadoAtencion == EstadoAtencion.PENDIENTE
                1 -> p.estadoAtencion == EstadoAtencion.VERIFICADO_DESPACHADO
                else -> p.estadoAtencion == EstadoAtencion.OBSERVADO_FRAUDE || p.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO
            }
            matchQuery && matchTab
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = ChampagneGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ChampagneGold
                )
            },
            divider = { HorizontalDivider(color = HairlineBorder) }
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    selectedContentColor = ChampagneGold,
                    unselectedContentColor = TextMuted,
                    text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Buscar cliente o monto...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fintechTextFieldColors(),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            if (filtered.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = TextMuted)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Sin movimientos en esta pestaña", color = TextSecondary)
                        }
                    }
                }
            } else {
                item {
                    LedgerContainer {
                        filtered.forEachIndexed { index, pago ->
                            val cat = uiState.categorias.find { it.id == pago.categoriaId }
                            Column {
                                LedgerPaymentRow(
                                    pago = pago,
                                    categoria = cat,
                                    showDivider = pago.estadoAtencion != EstadoAtencion.PENDIENTE && index < filtered.lastIndex,
                                    onClick = { onRepeatVoice(pago) }
                                )
                                if (pago.estadoAtencion == EstadoAtencion.PENDIENTE) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 74.dp, end = 16.dp, bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onConfirmDespachado(pago.id) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = BgDeepPrimary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Despachar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onReportFraud(pago.id) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            border = BorderStroke(0.8.dp, CoralFraudRed.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Reportar", color = CoralFraudRed, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    if (index < filtered.lastIndex) {
                                        HorizontalDivider(
                                            color = HairlineBorder,
                                            thickness = 0.6.dp,
                                            modifier = Modifier.padding(start = 74.dp, end = 16.dp)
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

// ============================================================================
// PANTALLA EMPLEADO 3: VERIFICADOR RÁPIDO DE CUENTA Y VUELTO
// ============================================================================
@Composable
fun EmpleadoVerificadorCuentaScreen(
    uiState: MainUiState,
    onSetExpectedAmount: (Double?) -> Unit
) {
    var digitsStr by remember {
        mutableStateOf(uiState.expectedCalculatorAmount?.let { String.format(Locale.US, "%.2f", it) } ?: "")
    }
    val expected = digitsStr.toDoubleOrNull()
    val latest = uiState.ultimoPagoRecibido ?: uiState.pagos.firstOrNull()

    val comparisonBanner = remember(expected, latest, uiState.lastCalculatorComparisonResult) {
        when {
            !uiState.lastCalculatorComparisonResult.isNullOrBlank() -> uiState.lastCalculatorComparisonResult
            expected != null && expected > 0.0 && latest != null -> {
                val diff = expected - latest.monto
                if (diff > 0.01) {
                    "FALTAN S/ ${String.format(Locale.US, "%.2f", diff)} — NO ENTREGAR"
                } else if (diff < -0.01) {
                    "PAGO CUBIERTO (Vuelto: S/ ${String.format(Locale.US, "%.2f", -diff)})"
                } else {
                    "MONTO EXACTO CUBIERTO"
                }
            }
            else -> null
        }
    }

    val isShort = comparisonBanner?.startsWith("FALTAN") == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentBorder = when {
                isShort -> CoralFraudRed
                comparisonBanner != null -> EmeraldVerified
                else -> ChampagneGold.copy(alpha = 0.45f)
            },
            cornerRadius = 26.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("TOTAL DEL PEDIDO A COBRAR", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, letterSpacing = 1.1.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "S/ ${if (digitsStr.isBlank()) "0.00" else digitsStr}",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (latest != null)
                        "Último Yape: S/ ${String.format(Locale.US, "%.2f", latest.monto)} (${latest.nombrePagador})"
                    else
                        "Esperando Yape entrante para comparar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                if (comparisonBanner != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = if (isShort) CoralFraudRed.copy(alpha = 0.16f) else EmeraldVerified.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.8.dp, if (isShort) CoralFraudRed else EmeraldVerified)
                    ) {
                        Text(
                            text = comparisonBanner,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isShort) CoralFraudRed else EmeraldVerified,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }
                }
            }
        }

        val keypadRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf(".", "0", "DEL")
        )
        keypadRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                when (key) {
                                    "DEL" -> if (digitsStr.isNotEmpty()) digitsStr = digitsStr.dropLast(1)
                                    "." -> if (!digitsStr.contains(".")) digitsStr += if (digitsStr.isEmpty()) "0." else "."
                                    else -> if (digitsStr.length < 8) digitsStr += key
                                }
                                onSetExpectedAmount(digitsStr.toDoubleOrNull())
                            }
                            .testTag("calc_key_$key"),
                        color = SurfaceElevated.copy(alpha = 0.85f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "DEL") {
                                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Borrar", tint = ChampagneGold)
                            } else {
                                Text(key, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                digitsStr = ""
                onSetExpectedAmount(null)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.75.dp, HairlineBorder)
        ) {
            Text("Limpiar Verificador", color = TextSecondary)
        }
    }
}

// ============================================================================
// PANTALLA EMPLEADO 4: ALTAVOZ DE CAJA (ESTRICTAMENTE SOLO LECTURA - SINCRONIZADO POR JEFE)
// ============================================================================
@Composable
fun EmpleadoAltavozReadOnlyScreen(
    voiceSettings: VoiceSettings,
    isSpeaking: Boolean,
    onTestSpeaker: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner de Bloqueo Administrativo (Solo el Jefe puede configurar)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentBorder = ChampagneGold.copy(alpha = 0.45f),
            cornerRadius = 26.dp
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ChampagneGold.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Solo lectura", tint = ChampagneGold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Altavoz Sincronizado", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Configuración administrada exclusivamente por tu Jefe en tiempo real.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                VoiceWaveformCanvas(
                    isSpeaking = isSpeaking,
                    enabled = voiceSettings.enabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp),
                    accentColor = ChampagneGold
                )

                Surface(
                    color = (if (voiceSettings.enabled) EmeraldVerified else AmberWarning).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        0.75.dp,
                        (if (voiceSettings.enabled) EmeraldVerified else AmberWarning).copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = if (voiceSettings.enabled) EmeraldVerified else AmberWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (voiceSettings.enabled) "Anuncio Automático Activo" else "Altavoz Pausado por el Jefe",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (voiceSettings.enabled) EmeraldVerified else AmberWarning
                            )
                        }
                        Text(
                            text = "${voiceSettings.repetitions}x",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                }
            }
        }

        // Resumen Solo Lectura de Parámetros Configurados por el Jefe
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PARÁMETROS DE VOZ ACTUALES", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, letterSpacing = 1.1.sp)
                ReadOnlySpecRow("Perfil de Voz", voiceSettings.voiceProfile.label)
                HorizontalDivider(color = HairlineBorder, thickness = 0.6.dp)
                ReadOnlySpecRow("Repeticiones por Pago", "${voiceSettings.repetitions} veces (cada ${voiceSettings.intervalSeconds}s)")
                HorizontalDivider(color = HairlineBorder, thickness = 0.6.dp)
                ReadOnlySpecRow("Timbre de Entrada", voiceSettings.chimeType.label)
                HorizontalDivider(color = HairlineBorder, thickness = 0.6.dp)
                ReadOnlySpecRow("Velocidad / Tono", "${String.format(Locale.US, "%.2fx", voiceSettings.speechRate)} / ${String.format(Locale.US, "%.2fx", voiceSettings.speechPitch)}")
                HorizontalDivider(color = HairlineBorder, thickness = 0.6.dp)
                ReadOnlySpecRow(
                    "Volumen Automático",
                    if (voiceSettings.forceMaxVolume) "Activado (${voiceSettings.targetVolumePercent}%)" else "Manual del dispositivo"
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PLANTILLA DE ANUNCIO ACTIVA", style = MaterialTheme.typography.labelSmall, color = TextMuted, letterSpacing = 1.sp)
                Surface(
                    color = BgDeepSecondary,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.6.dp, HairlineBorder)
                ) {
                    Text(
                        text = voiceSettings.template,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                GradientActionButton(
                    text = "Escuchar Prueba del Altavoz",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    onClick = onTestSpeaker,
                    colors = listOf(ChampagneGold, Color(0xFFD6A858)),
                    contentColor = BgDeepPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("emp_test_local_speaker_button")
                )
            }
        }
    }
}

@Composable
private fun ReadOnlySpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}
