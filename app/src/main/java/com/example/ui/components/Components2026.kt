package com.example.ui.components

import android.app.Activity
import android.view.WindowManager
import androidx.core.graphics.toColorInt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CategoriaTransaccion
import com.example.data.EstadoAtencion
import com.example.data.NivelRiesgo
import com.example.data.PagoYape
import com.example.data.RolUsuario
import com.example.data.SystemShieldHealth
import com.example.data.TiendaConfig
import com.example.data.UsuarioApp
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BgDeepPrimary
import com.example.ui.theme.BgDeepSecondary
import com.example.ui.theme.BorderGradStart
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralFraudRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.SkyBlueInfo
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YapeDeepPurple
import com.example.ui.theme.YapeNeonPurple
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FintechBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "velvetBackdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "velvetDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgDeepPrimary, Color(0xFF0A0913), BgDeepPrimary)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val plumCenter = Offset(
                x = size.width * (0.85f - 0.10f * drift),
                y = size.height * (0.08f + 0.05f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(YapeNeonPurple.copy(alpha = 0.16f), Color.Transparent),
                    center = plumCenter,
                    radius = size.width * 0.92f
                ),
                center = plumCenter,
                radius = size.width * 0.92f
            )

            val mintCenter = Offset(
                x = size.width * (0.12f + 0.10f * drift),
                y = size.height * (0.78f - 0.06f * drift)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.09f), Color.Transparent),
                    center = mintCenter,
                    radius = size.width * 0.85f
                ),
                center = mintCenter,
                radius = size.width * 0.85f
            )

            val goldCenter = Offset(
                x = size.width * 0.50f,
                y = size.height * 0.35f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ChampagneGold.copy(alpha = 0.045f), Color.Transparent),
                    center = goldCenter,
                    radius = size.width * 0.70f
                ),
                center = goldCenter,
                radius = size.width * 0.70f
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Color? = null,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (accentBorder != null) {
        Brush.linearGradient(
            colors = listOf(
                accentBorder.copy(alpha = 0.52f),
                Color.White.copy(alpha = 0.12f),
                accentBorder.copy(alpha = 0.18f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.11f),
                Color.White.copy(alpha = 0.04f),
                Color.White.copy(alpha = 0.07f)
            )
        )
    }

    val clickableMod = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        Modifier.clip(shape)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (accentBorder != null) 10.dp else 4.dp,
                shape = shape,
                ambientColor = (accentBorder ?: Color.Black).copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.55f)
            )
            .then(clickableMod)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceGlass.copy(alpha = 0.94f),
                        BgDeepSecondary.copy(alpha = 0.96f)
                    )
                ),
                shape
            )
            .border(0.75.dp, borderBrush, shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.035f),
                            Color.Transparent
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun MetalBalanceCard(
    totalHoy: Double,
    countHoy: Int,
    ticketPromedio: Double,
    manana: Double,
    tarde: Double,
    noche: Double,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = YapeNeonPurple.copy(alpha = 0.3f),
                spotColor = Color.Black
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1E1933),
                        Color(0xFF12101E),
                        Color(0xFF1A1629)
                    )
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ChampagneGold.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.14f),
                        ElectricCyan.copy(alpha = 0.25f)
                    )
                ),
                shape = shape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_fintech_hero_mesh_1794708264843),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.22f)
        )

        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ChampagneGold.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.6.dp, ChampagneGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "RECAUDACIÓN DEL DÍA",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        letterSpacing = 1.1.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar saldo",
                        tint = TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedCounter(
                amount = totalHoy,
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$countHoy yapeos verificados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(text = "•", color = TextMuted)
                Text(
                    text = "Prom. S/ ${String.format(Locale.US, "%.2f", ticketPromedio)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldVerified
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ShiftLedgerStat("Mañana", manana, ChampagneGold, Modifier.weight(1f))
                ShiftLedgerStat("Tarde", tarde, YapeNeonPurple, Modifier.weight(1f))
                ShiftLedgerStat("Noche", noche, ElectricCyan, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ShiftLedgerStat(
    label: String,
    amount: Double,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "S/ ${String.format(Locale.US, "%.2f", amount)}",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun QuickActionCircle(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    Column(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = 0.18f),
                            SurfaceElevated.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(0.8.dp, accent.copy(alpha = 0.38f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LedgerContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun LedgerPaymentRow(
    pago: PagoYape,
    categoria: CategoriaTransaccion?,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    val isFraud = pago.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO ||
        pago.estadoAtencion == EstadoAtencion.OBSERVADO_FRAUDE
    val avatarAccent = when {
        isFraud -> CoralFraudRed
        pago.nivelRiesgo == NivelRiesgo.MONTO_ALTO -> ChampagneGold
        pago.nivelRiesgo == NivelRiesgo.PRUEBA_SISTEMA -> YapeNeonPurple
        else -> ElectricCyan
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pago_card_${pago.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(avatarAccent.copy(alpha = 0.14f))
                    .border(0.8.dp, avatarAccent.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarInitials(pago.nombrePagador),
                    style = MaterialTheme.typography.labelLarge,
                    color = avatarAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pago.nombrePagador,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatHoraExacta(pago.fechaHora),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    if (categoria != null) {
                        val c = parseColorHex(categoria.colorHex)
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(c)
                        )
                        Text(
                            text = categoria.nombre,
                            style = MaterialTheme.typography.labelSmall,
                            color = c,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!pago.atendidoPorNombre.isNullOrBlank()) {
                        Text(
                            text = "• ${pago.atendidoPorNombre}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldVerified,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RiskBadge(pago.nivelRiesgo)
                    EstadoBadge(pago.estadoAtencion)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+ S/ ${String.format(Locale.US, "%.2f", pago.monto)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isFraud) CoralFraudRed else EmeraldVerified,
                    fontWeight = FontWeight.Bold
                )
                if (!pago.codigoSeguridad.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "#${pago.codigoSeguridad}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = HairlineBorder,
                thickness = 0.6.dp,
                modifier = Modifier.padding(start = 74.dp, end = 16.dp)
            )
        }
    }
}

@Composable
fun VoiceWaveformCanvas(
    isSpeaking: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    accentColor: Color = ChampagneGold
) {
    val transition = rememberInfiniteTransition(label = "voiceWaveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpeaking) 750 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val activeColor by animateColorAsState(
        targetValue = when {
            !enabled -> TextMuted
            isSpeaking -> accentColor
            else -> ElectricCyan
        },
        label = "waveColor"
    )

    Canvas(modifier = modifier) {
        val barCount = 26
        val slot = size.width / barCount
        val barW = (slot * 0.48f).coerceAtLeast(3f)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val normPos = (i.toFloat() / (barCount - 1)) * 2f - 1f
            val bell = (1f - normPos * normPos).coerceIn(0.18f, 1f)
            val osc = ((sin(phase + i * 0.55f) + 1f) * 0.5f)
            val ampFactor = when {
                !enabled -> 0.14f
                isSpeaking -> (0.28f + 0.72f * osc) * bell
                else -> (0.18f + 0.22f * osc) * bell
            }
            val barH = (size.height * ampFactor).coerceAtLeast(4.dp.toPx())
            val x = i * slot + (slot - barW) / 2f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(activeColor, YapeNeonPurple.copy(alpha = 0.75f))
                ),
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

@Composable
fun satinTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SurfaceElevated.copy(alpha = 0.76f),
    unfocusedContainerColor = SurfaceGlass.copy(alpha = 0.65f),
    focusedBorderColor = ChampagneGold.copy(alpha = 0.72f),
    unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = TextSecondary,
    cursorColor = ChampagneGold
)

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    colors: List<Color> = listOf(YapeNeonPurple, YapeDeepPurple),
    contentColor: Color = TextPrimary
) {
    val shape = RoundedCornerShape(18.dp)
    val effectiveColors = if (enabled) colors else listOf(SurfaceElevated, SurfaceGlass)

    Surface(
        modifier = modifier
            .height(52.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                ambientColor = colors.first().copy(alpha = 0.45f),
                spotColor = Color.Black
            )
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = if (enabled) 0.18f else 0.06f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(effectiveColors))
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) contentColor else TextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) contentColor else TextMuted,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AnimatedCounter(
    amount: Double,
    modifier: Modifier = Modifier,
    prefix: String = "S/ ",
    style: TextStyle = MaterialTheme.typography.displayMedium,
    color: Color = TextPrimary
) {
    val formatted = remember(amount) {
        String.format(Locale.US, "%s%.2f", prefix, amount)
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        formatted.forEachIndexed { idx, char ->
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { height -> height } + fadeIn(tween(180))) togetherWith
                        (slideOutVertically { height -> -height } + fadeOut(tween(150)))
                },
                label = "digit_$idx"
            ) { targetChar ->
                Text(
                    text = targetChar.toString(),
                    style = style,
                    color = color
                )
            }
        }
    }
}

enum class RadarStatus {
    LISTENING,
    SAFE_PAYMENT,
    SUSPICIOUS_ALERT
}

@Composable
fun RadarPulseCanvas(
    status: RadarStatus,
    modifier: Modifier = Modifier,
    centerContent: @Composable BoxScope.() -> Unit = {}
) {
    val primaryColor by animateColorAsState(
        targetValue = when (status) {
            RadarStatus.LISTENING -> ElectricCyan
            RadarStatus.SAFE_PAYMENT -> EmeraldVerified
            RadarStatus.SUSPICIOUS_ALERT -> CoralFraudRed
        },
        animationSpec = tween(400),
        label = "radarColor"
    )
    val secondaryColor by animateColorAsState(
        targetValue = when (status) {
            RadarStatus.LISTENING -> ChampagneGold
            RadarStatus.SAFE_PAYMENT -> ElectricCyan
            RadarStatus.SUSPICIOUS_ALERT -> AmberWarning
        },
        animationSpec = tween(400),
        label = "radarSecondary"
    )

    val transition = rememberInfiniteTransition(label = "radarTransition")
    val wave1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == RadarStatus.SUSPICIOUS_ALERT) 1050 else 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave1"
    )
    val wave2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == RadarStatus.SUSPICIOUS_ALERT) 1050 else 2400, delayMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave2"
    )
    val wave3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (status == RadarStatus.SUSPICIOUS_ALERT) 1050 else 2400, delayMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave3"
    )
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = (minOf(size.width, size.height) / 2f) * 0.94f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.20f), Color.Transparent),
                    center = center,
                    radius = maxR
                ),
                center = center,
                radius = maxR
            )

            listOf(0.42f, 0.70f, 0.94f).forEach { factor ->
                drawCircle(
                    color = primaryColor.copy(alpha = 0.14f),
                    radius = maxR * factor,
                    center = center,
                    style = Stroke(width = 1.2f)
                )
            }

            listOf(wave1, wave2, wave3).forEach { progress ->
                val radius = maxR * (0.30f + 0.66f * progress)
                val alpha = (1f - progress) * 0.50f
                drawCircle(
                    color = primaryColor.copy(alpha = alpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.4f)
                )
            }

            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to Color.Transparent,
                    0.5f to secondaryColor.copy(alpha = 0.25f),
                    0.85f to primaryColor.copy(alpha = 0.80f),
                    1.0f to Color.Transparent,
                    center = center
                ),
                startAngle = sweepAngle,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(center.x - maxR * 0.70f, center.y - maxR * 0.70f),
                size = Size(maxR * 1.40f, maxR * 1.40f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }
        centerContent()
    }
}

@Composable
fun ShieldHealthGaugeCanvas(
    percent: Int,
    modifier: Modifier = Modifier
) {
    val animRatio by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "gaugeRatio"
    )
    val gaugeColor by animateColorAsState(
        targetValue = when {
            percent >= 80 -> EmeraldVerified
            percent >= 50 -> AmberWarning
            else -> CoralFraudRed
        },
        label = "gaugeColor"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 13.dp.toPx()
            val diameter = minOf(size.width, size.height) - stroke
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val startAngle = 145f
            val totalSweep = 250f

            drawArc(
                color = Color.White.copy(alpha = 0.07f),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(YapeNeonPurple, ChampagneGold, gaugeColor)
                ),
                startAngle = startAngle,
                sweepAngle = totalSweep * animRatio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = diameter / 2f - stroke * 0.9f
            val rInner = rOuter - 4.5.dp.toPx()
            for (i in 0..20) {
                val deg = startAngle + (totalSweep * i / 20f)
                val rad = Math.toRadians(deg.toDouble())
                val active = (i / 20f) <= animRatio
                drawLine(
                    color = if (active) ChampagneGold.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f),
                    start = Offset(cx + (rInner * cos(rad)).toFloat(), cy + (rInner * sin(rad)).toFloat()),
                    end = Offset(cx + (rOuter * cos(rad)).toFloat(), cy + (rOuter * sin(rad)).toFloat()),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = if (percent >= 80) "BLINDADO" else "REVISAR ESCUDO",
                style = MaterialTheme.typography.labelSmall,
                color = gaugeColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun RiskBadge(risk: NivelRiesgo, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (risk) {
        NivelRiesgo.SEGURO -> Triple(EmeraldVerified.copy(alpha = 0.14f), EmeraldVerified, "Seguro")
        NivelRiesgo.SOSPECHOSO_MONTO_BAJO -> Triple(CoralFraudRed.copy(alpha = 0.16f), CoralFraudRed, "Alerta Monto")
        NivelRiesgo.MONTO_ALTO -> Triple(ChampagneGold.copy(alpha = 0.14f), ChampagneGold, "Monto Alto")
        NivelRiesgo.POSIBLE_DUPLICADO -> Triple(AmberWarning.copy(alpha = 0.16f), AmberWarning, "Duplicado")
        NivelRiesgo.PRUEBA_SISTEMA -> Triple(YapeNeonPurple.copy(alpha = 0.18f), Color(0xFFC4B5FD), "Simulación")
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.6.dp, fg.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun EstadoBadge(estado: EstadoAtencion, modifier: Modifier = Modifier) {
    val (bg, fg) = when (estado) {
        EstadoAtencion.PENDIENTE -> AmberWarning.copy(alpha = 0.14f) to AmberWarning
        EstadoAtencion.VERIFICADO_DESPACHADO -> EmeraldVerified.copy(alpha = 0.14f) to EmeraldVerified
        EstadoAtencion.OBSERVADO_FRAUDE -> CoralFraudRed.copy(alpha = 0.16f) to CoralFraudRed
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.6.dp, fg.copy(alpha = 0.30f))
    ) {
        Text(
            text = estado.etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun YapeGuardTopBar(
    title: String,
    subtitle: String,
    realtimeConnected: Boolean,
    pendingBadgeCount: Int,
    onOpenDrawer: () -> Unit,
    onBadgeClick: (() -> Unit)? = null
) {
    val pulseTransition = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onOpenDrawer,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(SurfaceGlass.copy(alpha = 0.9f))
                .border(0.75.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                .testTag("drawer_menu_button")
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Abrir menú lateral",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (realtimeConnected) EmeraldVerified.copy(alpha = dotAlpha)
                            else AmberWarning
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (realtimeConnected) "En vivo • $subtitle" else "Reconectando • $subtitle",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (realtimeConnected) ElectricCyan else AmberWarning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = { onBadgeClick?.invoke() },
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(SurfaceGlass.copy(alpha = 0.9f))
                .border(0.75.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                .testTag("top_notifications_button")
        ) {
            BadgedBox(
                badge = {
                    if (pendingBadgeCount > 0) {
                        Badge(containerColor = CoralFraudRed, contentColor = TextPrimary) {
                            Text(pendingBadgeCount.coerceAtMost(99).toString())
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Pagos pendientes",
                    tint = if (pendingBadgeCount > 0) ChampagneGold else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

data class NavTabItem(
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun YapeGuardFloatingNavBar(
    items: List<NavTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                ),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF100F1C).copy(alpha = 0.96f),
            border = BorderStroke(
                0.8.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.14f),
                        YapeNeonPurple.copy(alpha = 0.25f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) ChampagneGold else TextMuted,
                        label = "navContent"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .then(
                                if (selected) {
                                    Modifier
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    YapeNeonPurple.copy(alpha = 0.28f),
                                                    ChampagneGold.copy(alpha = 0.14f)
                                                )
                                            )
                                        )
                                        .border(
                                            0.75.dp,
                                            ChampagneGold.copy(alpha = 0.35f),
                                            RoundedCornerShape(24.dp)
                                        )
                                } else Modifier
                            )
                            .clickable { onSelect(index) }
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YapeGuardDrawerContent(
    usuario: UsuarioApp,
    tienda: TiendaConfig,
    health: SystemShieldHealth,
    onOpenOledKiosk: (() -> Unit)?,
    onQuickDiagnostics: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepSecondary)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.img_shield_emblem_1794708266166),
                contentDescription = "YapeGuard Pro",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(0.9.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "YapeGuard Pro",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = tienda.nombreComercial.ifBlank { "Mi Negocio" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = usuario.nombreCompleto,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "@${usuario.username} • ${usuario.rol.name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Punto: ${usuario.cajaAsignada}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EmeraldVerified
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = HairlineBorder)
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "TELEMETRÍA EN VIVO",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(8.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DrawerStatusLine("Salud del Escudo", "${health.healthPercent}%", if (health.healthPercent >= 80) EmeraldVerified else AmberWarning)
                DrawerStatusLine("Realtime WebSocket", if (health.realtimeConnected) "Conectado" else "Reconectando", if (health.realtimeConnected) EmeraldVerified else CoralFraudRed)
                DrawerStatusLine("Servicio Inmortal", if (health.keepAliveServiceRunning) "Activo" else "Detenido", if (health.keepAliveServiceRunning) EmeraldVerified else AmberWarning)
                DrawerStatusLine("Último Latido", health.lastHeartbeatTime, SkyBlueInfo)
                DrawerStatusLine("Cola Offline", "${health.offlineQueueCount} pend.", if (health.offlineQueueCount == 0) EmeraldVerified else AmberWarning)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        NavigationDrawerItem(
            label = { Text(if (usuario.rol == RolUsuario.JEFE) "Centro de Escudo / Diagnóstico" else "Estado de Altavoz") },
            selected = false,
            onClick = onQuickDiagnostics,
            icon = { Icon(Icons.Default.Security, contentDescription = null) },
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = SurfaceGlass.copy(alpha = 0.65f),
                unselectedTextColor = TextPrimary,
                unselectedIconColor = ChampagneGold
            ),
            modifier = Modifier.testTag("drawer_diagnostics_item")
        )

        if (usuario.rol == RolUsuario.JEFE && onOpenOledKiosk != null) {
            Spacer(modifier = Modifier.height(8.dp))
            NavigationDrawerItem(
                label = { Text("Modo Servidor OLED Anti-Doze") },
                selected = false,
                onClick = onOpenOledKiosk,
                icon = { Icon(Icons.Default.NightlightRound, contentDescription = null) },
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = SurfaceGlass.copy(alpha = 0.65f),
                    unselectedTextColor = TextPrimary,
                    unselectedIconColor = YapeNeonPurple
                ),
                modifier = Modifier.testTag("drawer_oled_kiosk_item")
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("drawer_logout_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CoralFraudRed.copy(alpha = 0.16f),
                contentColor = CoralFraudRed
            ),
            border = BorderStroke(0.8.dp, CoralFraudRed.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesión Segura")
        }
    }
}

@Composable
private fun DrawerStatusLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = valueColor)
    }
}

@Composable
fun OledServerKioskOverlay(
    health: SystemShieldHealth,
    pagosHoyCount: Int,
    totalHoy: Double,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var currentTime by remember { mutableStateOf("--:--:--") }
    var shiftIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        var ticks = 0
        while (true) {
            currentTime = fmt.format(Date())
            if (ticks % 20 == 0) {
                shiftIndex = (shiftIndex + 1) % 4
            }
            ticks++
            delay(1_000L)
        }
    }

    val offsets = listOf(
        IntOffset(0, -40),
        IntOffset(18, 12),
        IntOffset(-18, 30),
        IntOffset(10, -15)
    )
    val currentOffset = offsets[shiftIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureOledBlack)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { currentOffset },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = "Escudo OLED Activo",
                tint = ChampagneGold.copy(alpha = 0.55f),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = currentTime,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 54.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary.copy(alpha = 0.55f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "MODO SERVIDOR OLED ANTI-DOZE",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold.copy(alpha = 0.60f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (health.notificationListenerGranted) "Interceptor Yape: ESCUCHANDO (0.1s)" else "Interceptor: Falta permiso",
                style = MaterialTheme.typography.bodyMedium,
                color = if (health.notificationListenerGranted) EmeraldVerified.copy(alpha = 0.7f) else CoralFraudRed
            )
            Text(
                text = "Hoy: $pagosHoyCount cobros • S/ ${String.format(Locale.US, "%.2f", totalHoy)}",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary.copy(alpha = 0.5f)
            )
            Text(
                text = "Último latido Supabase: ${health.lastHeartbeatTime}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted.copy(alpha = 0.5f)
            )
        }

        Button(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(52.dp)
                .testTag("exit_oled_kiosk_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = SurfaceGlass.copy(alpha = 0.45f),
                contentColor = TextSecondary
            ),
            border = BorderStroke(0.8.dp, BorderGradStart.copy(alpha = 0.5f))
        ) {
            Text("Salir del Modo Servidor OLED")
        }
    }
}

@Composable
fun HourlySalesBarChart(
    hourlyTotals: List<Pair<Int, Double>>,
    modifier: Modifier = Modifier
) {
    val maxAmount = (hourlyTotals.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "barChartProgress"
    )

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        ) {
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { frac ->
                val y = size.height * (1f - frac)
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.2f,
                    pathEffect = dashEffect
                )
            }

            val count = hourlyTotals.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.50f).coerceAtLeast(10f)

            hourlyTotals.forEachIndexed { idx, (_, amount) ->
                val ratio = ((amount / maxAmount).toFloat() * animProgress).coerceIn(0.05f, 1f)
                val barHeight = size.height * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight

                drawRoundRect(
                    color = Color.White.copy(alpha = 0.035f),
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(ChampagneGold, YapeNeonPurple.copy(alpha = 0.85f))
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                if (amount > 0.0) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.6f),
                        topLeft = Offset(left + 2f, top),
                        size = Size((barWidth - 4f).coerceAtLeast(2f), 3.5f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            hourlyTotals.forEach { (hour, _) ->
                Text(
                    text = "${hour}h",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

fun formatHoraExacta(isoString: String): String {
    if (isoString.isBlank()) return "--:--:--"
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSS",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
    for (p in patterns) {
        runCatching {
            val sdf = SimpleDateFormat(p, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(isoString)
            if (parsed != null) {
                return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(parsed)
            }
        }
    }
    return isoString.substringAfter("T").take(8).ifBlank { "--:--:--" }
}

fun parseHourFromIso(isoString: String): Int {
    val horaStr = formatHoraExacta(isoString)
    return horaStr.substringBefore(":").toIntOrNull() ?: 12
}

fun avatarInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "YP"
        parts.size == 1 -> parts.first().take(2).uppercase(Locale.getDefault())
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.getDefault())
    }
}

fun parseColorHex(hex: String, fallback: Color = ElectricCyan): Color {
    return runCatching {
        Color(hex.toColorInt())
    }.getOrDefault(fallback)
}

fun iconFromName(name: String): ImageVector {
    return when (name.lowercase(Locale.ROOT)) {
        "delivery_dining" -> Icons.Default.DeliveryDining
        "shopping_basket" -> Icons.Default.ShoppingBasket
        "local_cafe" -> Icons.Default.LocalCafe
        "build" -> Icons.Default.Build
        "warning" -> Icons.Default.Warning
        else -> Icons.Default.Storefront
    }
}
