package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvailableVoiceInfo
import com.example.data.ChimeType
import com.example.data.EleganceVoiceProfile
import com.example.data.TtsSyncState
import com.example.data.VoiceSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.VoiceWaveformCanvas
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BgDeepPrimary
import com.example.ui.theme.BgDeepSecondary
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YapeNeonPurple
import java.util.Locale

@Composable
fun JefeVoiceStudioContent(
    settings: VoiceSettings,
    availableSpanishVoices: List<AvailableVoiceInfo>,
    isSpeaking: Boolean,
    isBusy: Boolean,
    syncState: TtsSyncState,
    syncDetail: String?,
    onSettingsChange: (VoiceSettings) -> Unit,
    onPreviewVoice: (VoiceSettings) -> Unit,
    onSaveTtsSettings: (VoiceSettings) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Consola Principal + Waveform en Vivo + Estado de Sincronización
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = ChampagneGold.copy(alpha = 0.55f),
                cornerRadius = 26.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ChampagneGold.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = ChampagneGold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Estudio de Voz Elegante", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(
                                    "Cambios aplicados en vivo al instante.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onPreviewVoice(settings) }
                                .testTag("jefe_top_preview_tts_button"),
                            color = ChampagneGold.copy(alpha = 0.16f),
                            border = BorderStroke(0.75.dp, ChampagneGold.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Probar voz",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Probar", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                            }
                        }
                    }

                    TtsSyncStatusBanner(syncState = syncState, syncDetail = syncDetail)

                    VoiceWaveformCanvas(
                        isSpeaking = isSpeaking,
                        enabled = settings.enabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp),
                        accentColor = ChampagneGold
                    )

                    HorizontalDivider(color = HairlineBorder, thickness = 0.6.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Anunciar Yapes por Altavoz", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Text("Se dispara al instante en las cajas conectadas", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.enabled,
                            onCheckedChange = { onSettingsChange(settings.copy(enabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = BgDeepPrimary, checkedTrackColor = EmeraldVerified)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Anunciar también en celular del Jefe", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text("Además de las cajas, habla aquí al interceptar el Yape", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.speakOnBossDevice,
                            onCheckedChange = { onSettingsChange(settings.copy(speakOnBossDevice = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = BgDeepPrimary, checkedTrackColor = ChampagneGold)
                        )
                    }
                }
            }
        }

        // 2. Repeticiones e Intervalo
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Repeat, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Repeticiones por cada Yape", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Text(
                        "El altavoz repetirá el monto y cliente este número de veces para evitar confusiones en tienda con ruido.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { count ->
                            val selected = settings.repetitions == count
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSettingsChange(settings.copy(repetitions = count)) }
                                    .testTag("tts_rep_$count"),
                                color = if (selected) ChampagneGold.copy(alpha = 0.22f) else SurfaceElevated.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    0.9.dp,
                                    if (selected) ChampagneGold else HairlineBorder
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${count}x",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) ChampagneGold else TextSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    if (settings.repetitions > 1) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Pausa entre repeticiones",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 2, 3, 5).forEach { sec ->
                                val selected = settings.intervalSeconds == sec
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSettingsChange(settings.copy(intervalSeconds = sec)) },
                                    color = if (selected) YapeNeonPurple.copy(alpha = 0.28f) else SurfaceElevated.copy(alpha = 0.55f),
                                    border = BorderStroke(0.8.dp, if (selected) YapeNeonPurple else HairlineBorder),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${sec}s",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) TextPrimary else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Perfil de Voz Elegante (Curado)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Estilo y Cadencia de Voz", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }

                    EleganceVoiceProfile.entries.forEach { profile ->
                        val selected = settings.voiceProfile == profile
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    val updated = if (profile == EleganceVoiceProfile.PERSONALIZADA) {
                                        settings.copy(voiceProfile = profile)
                                    } else {
                                        settings.copy(
                                            voiceProfile = profile,
                                            speechRate = profile.defaultRate,
                                            speechPitch = profile.defaultPitch
                                        )
                                    }
                                    onSettingsChange(updated)
                                },
                            color = if (selected) ChampagneGold.copy(alpha = 0.14f) else SurfaceElevated.copy(alpha = 0.5f),
                            border = BorderStroke(0.85.dp, if (selected) ChampagneGold else HairlineBorder),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) ChampagneGold else TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = profile.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Velocidad: ${String.format(Locale.US, "%.2fx", settings.speechRate)}  •  Tono: ${String.format(Locale.US, "%.2fx", settings.speechPitch)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                    Slider(
                        value = settings.speechRate,
                        onValueChange = {
                            onSettingsChange(settings.copy(speechRate = it, voiceProfile = EleganceVoiceProfile.PERSONALIZADA))
                        },
                        valueRange = 0.75f..1.30f,
                        colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = YapeNeonPurple)
                    )
                    Slider(
                        value = settings.speechPitch,
                        onValueChange = {
                            onSettingsChange(settings.copy(speechPitch = it, voiceProfile = EleganceVoiceProfile.PERSONALIZADA))
                        },
                        valueRange = 0.80f..1.25f,
                        colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Volumen Alta Prioridad (${settings.targetVolumePercent}%)", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text("Sube el altavoz automáticamente antes de hablar", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.forceMaxVolume,
                            onCheckedChange = { onSettingsChange(settings.copy(forceMaxVolume = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = BgDeepPrimary, checkedTrackColor = ElectricCyan)
                        )
                    }

                    if (settings.forceMaxVolume) {
                        Slider(
                            value = settings.targetVolumePercent.toFloat(),
                            onValueChange = { onSettingsChange(settings.copy(targetVolumePercent = it.toInt())) },
                            valueRange = 60f..100f,
                            colors = SliderDefaults.colors(thumbColor = EmeraldVerified, activeTrackColor = EmeraldVerified)
                        )
                    }
                }
            }
        }

        // 4. Selección de Motor de Voz Español Instalado (HD / Neural)
        if (availableSpanishVoices.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("VOZ EN ESPAÑOL DEL MOTOR", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, letterSpacing = 1.sp)
                        VoiceOptionPill(
                            title = "Selección Inteligente Automática (Recomendado)",
                            subtitle = "Elige la voz en español de mayor calidad disponible en cada equipo",
                            selected = settings.preferredVoiceName.isBlank(),
                            onClick = { onSettingsChange(settings.copy(preferredVoiceName = "")) }
                        )
                        availableSpanishVoices.take(5).forEach { v ->
                            VoiceOptionPill(
                                title = v.displayLabel,
                                subtitle = "${v.localeTag} • ${v.qualityLabel}",
                                selected = settings.preferredVoiceName == v.engineName,
                                onClick = { onSettingsChange(settings.copy(preferredVoiceName = v.engineName)) }
                            )
                        }
                    }
                }
            }
        }

        // 5. Timbre Sonoro Boutique
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Timbre Sonoro de Apertura", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    ChimeType.entries.forEach { chime ->
                        val selected = settings.chimeType == chime
                        VoiceOptionPill(
                            title = chime.label,
                            subtitle = chime.subtitle,
                            selected = selected,
                            onClick = { onSettingsChange(settings.copy(chimeType = chime)) }
                        )
                    }
                }
            }
        }

        // 6. Plantillas Elegantes y Botones de Prueba / Sincronización
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("PLANTILLAS DE LOCUCIÓN", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, letterSpacing = 1.sp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("{monto}", "{nombre}", "{codigo}").forEach { token ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onSettingsChange(settings.copy(template = "${settings.template.trim()} $token"))
                                    },
                                color = ChampagneGold.copy(alpha = 0.12f),
                                border = BorderStroke(0.6.dp, ChampagneGold.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "+ $token",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = settings.template,
                        onValueChange = { onSettingsChange(settings.copy(template = it)) },
                        label = { Text("Frase para Pago Seguro") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = settings.alertTemplate,
                        onValueChange = { onSettingsChange(settings.copy(alertTemplate = it)) },
                        label = { Text("Frase de Alerta (Monto Sospechoso)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fintechTextFieldColors(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onPreviewVoice(settings) },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("jefe_preview_tts_button"),
                            border = BorderStroke(0.9.dp, ChampagneGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Escuchar", maxLines = 1)
                        }

                        GradientActionButton(
                            text = if (isBusy) "Sincronizando..." else "Guardar y Sincronizar",
                            icon = Icons.Default.Sync,
                            enabled = !isBusy,
                            onClick = { onSaveTtsSettings(settings) },
                            colors = listOf(ChampagneGold, Color(0xFFD6A858)),
                            contentColor = BgDeepPrimary,
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("jefe_save_tts_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TtsSyncStatusBanner(
    syncState: TtsSyncState,
    syncDetail: String?
) {
    val (bg, border, icon, label) = when (syncState) {
        TtsSyncState.SYNCED -> Quadruple(
            EmeraldVerified.copy(alpha = 0.12f),
            EmeraldVerified.copy(alpha = 0.38f),
            Icons.Default.CloudDone,
            "Activo y sincronizado con las cajas"
        )
        TtsSyncState.SYNCING -> Quadruple(
            ElectricCyan.copy(alpha = 0.12f),
            ElectricCyan.copy(alpha = 0.38f),
            Icons.Default.Sync,
            "Aplicado localmente • Sincronizando con Supabase..."
        )
        TtsSyncState.LOCAL_ONLY_SCHEMA -> Quadruple(
            AmberWarning.copy(alpha = 0.14f),
            AmberWarning.copy(alpha = 0.45f),
            Icons.Default.Warning,
            syncDetail ?: "Guardado en este equipo. Actualiza el SQL de Supabase para sincronizar con Empleados."
        )
        TtsSyncState.LOCAL_ONLY_OFFLINE -> Quadruple(
            AmberWarning.copy(alpha = 0.12f),
            AmberWarning.copy(alpha = 0.40f),
            Icons.Default.CloudOff,
            syncDetail ?: "Guardado localmente. Pendiente de sincronizar con Supabase."
        )
    }

    val tintColor = when (syncState) {
        TtsSyncState.SYNCED -> EmeraldVerified
        TtsSyncState.SYNCING -> ElectricCyan
        TtsSyncState.LOCAL_ONLY_SCHEMA, TtsSyncState.LOCAL_ONLY_OFFLINE -> AmberWarning
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = bg,
        border = BorderStroke(0.7.dp, border),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tintColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tintColor
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun VoiceOptionPill(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = if (selected) YapeNeonPurple.copy(alpha = 0.24f) else BgDeepSecondary.copy(alpha = 0.72f),
        border = BorderStroke(0.75.dp, if (selected) ChampagneGold.copy(alpha = 0.65f) else HairlineBorder),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) ChampagneGold else TextPrimary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ChampagneGold)
                )
            }
        }
    }
}
