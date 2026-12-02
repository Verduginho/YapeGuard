package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.AppPreferences
import com.example.data.AvailableVoiceInfo
import com.example.data.ChimeType
import com.example.data.EleganceVoiceProfile
import com.example.data.NivelRiesgo
import com.example.data.PagoYape
import com.example.data.VoiceSettings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

sealed interface VoiceAlertItem {
    data class PaymentAlert(
        val pago: PagoYape,
        val settingsOverride: VoiceSettings? = null
    ) : VoiceAlertItem

    data class CustomMessage(
        val text: String,
        val isWarning: Boolean = false,
        val settingsOverride: VoiceSettings? = null
    ) : VoiceAlertItem
}

class VoiceAnnouncementManager(
    private val context: Context,
    private val preferences: AppPreferences
) : TextToSpeech.OnInitListener {

    private val tag = "VoiceManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val queue = Channel<VoiceAlertItem>(Channel.UNLIMITED)

    private var tts: TextToSpeech? = null
    private var previewJob: Job? = null
    private val ttsReady = CompletableDeferred<Boolean>()
    private val activeUtterances = mutableMapOf<String, CompletableDeferred<Unit>>()
    private var cachedSpanishVoices: List<Voice> = emptyList()

    private val dedupLock = Any()
    private val recentIncomingIds = LinkedHashMap<String, Long>(64, 0.75f, true)
    private val recentIncomingFingerprints = LinkedHashMap<String, Long>(64, 0.75f, true)

    private val _availableSpanishVoices = MutableStateFlow<List<AvailableVoiceInfo>>(emptyList())
    val availableSpanishVoices: StateFlow<List<AvailableVoiceInfo>> = _availableSpanishVoices.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext, this)
        startQueueConsumer()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts
            if (engine != null) {
                val locales = listOf(
                    Locale.forLanguageTag("es-PE"),
                    Locale.forLanguageTag("es-ES"),
                    Locale.forLanguageTag("es-US"),
                    Locale.forLanguageTag("es-MX"),
                    Locale.getDefault()
                )
                for (loc in locales) {
                    val res = engine.setLanguage(loc)
                    if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                        break
                    }
                }
                engine.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        utteranceId?.let { activeUtterances.remove(it)?.complete(Unit) }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        utteranceId?.let { activeUtterances.remove(it)?.complete(Unit) }
                    }
                    override fun onError(utteranceId: String?, errorCode: Int) {
                        utteranceId?.let { activeUtterances.remove(it)?.complete(Unit) }
                    }
                })
                discoverSpanishVoices(engine)
            }
            if (!ttsReady.isCompleted) ttsReady.complete(true)
            Log.i(tag, "TextToSpeech inicializado correctamente (${cachedSpanishVoices.size} voces en español)")
        } else {
            if (!ttsReady.isCompleted) ttsReady.complete(false)
            Log.e(tag, "Error inicializando TextToSpeech: $status")
        }
    }

    private fun discoverSpanishVoices(engine: TextToSpeech) {
        runCatching {
            val allVoices = engine.voices ?: return
            val spanish = allVoices
                .filter { it.locale?.language.equals("es", ignoreCase = true) }
                .sortedWith(
                    compareByDescending<Voice> { scoreVoiceElegance(it) }
                        .thenBy { it.isNetworkConnectionRequired }
                        .thenBy { it.name }
                )
            cachedSpanishVoices = spanish
            _availableSpanishVoices.value = spanish.mapIndexed { idx, voice ->
                AvailableVoiceInfo(
                    engineName = voice.name,
                    displayLabel = formatVoiceDisplayName(voice, idx),
                    localeTag = voice.locale?.toLanguageTag().orEmpty(),
                    qualityLabel = qualityLabelFor(voice)
                )
            }
            spanish.firstOrNull()?.let { best ->
                engine.voice = best
            }
        }.onFailure {
            Log.w(tag, "No se pudieron enumerar voces TTS: ${it.message}")
        }
    }

    private fun scoreVoiceElegance(voice: Voice): Int {
        var score = 0
        when (voice.quality) {
            Voice.QUALITY_VERY_HIGH -> score += 100
            Voice.QUALITY_HIGH -> score += 70
            Voice.QUALITY_NORMAL -> score += 35
            else -> score += 10
        }
        val lowerName = voice.name.lowercase(Locale.ROOT)
        // Priorizar motores locales/neurales de alta naturalidad y evitar voces robóticas antiguas
        if (!voice.isNetworkConnectionRequired) score += 25
        if (lowerName.contains("neural") || lowerName.contains("wavenet") || lowerName.contains("studio")) score += 45
        if (lowerName.contains("sfg") || lowerName.contains("esd") || lowerName.contains("ese") || lowerName.contains("esf")) score += 15
        when (voice.locale?.country?.uppercase(Locale.ROOT)) {
            "PE" -> score += 30
            "US" -> score += 22
            "ES" -> score += 20
            "MX" -> score += 16
        }
        if (voice.features?.contains("notInstalled") == true) score -= 200
        return score
    }

    private fun qualityLabelFor(voice: Voice): String {
        val net = if (voice.isNetworkConnectionRequired) "Red" else "Local"
        return when (voice.quality) {
            Voice.QUALITY_VERY_HIGH -> "Ultra HD • $net"
            Voice.QUALITY_HIGH -> "Alta Definición • $net"
            Voice.QUALITY_NORMAL -> "Estándar • $net"
            else -> "Básica • $net"
        }
    }

    private fun formatVoiceDisplayName(voice: Voice, index: Int): String {
        val countryName = when (voice.locale?.country?.uppercase(Locale.ROOT)) {
            "PE" -> "Español Perú"
            "ES" -> "Español España"
            "MX" -> "Español México"
            "US" -> "Español Latino"
            "AR" -> "Español Argentina"
            "CO" -> "Español Colombia"
            else -> "Español"
        }
        val lower = voice.name.lowercase(Locale.ROOT)
        val tier = when {
            lower.contains("neural") || lower.contains("wavenet") -> "Neural"
            voice.quality >= Voice.QUALITY_HIGH -> "Boutique HD"
            else -> "Voz ${index + 1}"
        }
        return "$countryName ($tier)"
    }

    fun enqueueIncomingPayment(pago: PagoYape, settings: VoiceSettings) {
        if (!settings.enabled) return
        if (isAlreadyAnnouncedRecently(pago)) {
            Log.d(tag, "Anuncio TTS omitido por deduplicación reciente: ${pago.nombrePagador} S/ ${pago.monto}")
            return
        }
        queue.trySend(VoiceAlertItem.PaymentAlert(pago, settingsOverride = settings))
    }

    fun repeatPaymentNow(pago: PagoYape, settings: VoiceSettings) {
        queue.trySend(VoiceAlertItem.PaymentAlert(pago, settingsOverride = settings))
    }

    fun enqueueMessage(message: String, isWarning: Boolean = false, settingsOverride: VoiceSettings? = null) {
        queue.trySend(VoiceAlertItem.CustomMessage(message, isWarning, settingsOverride))
    }

    fun speakPreview(settings: VoiceSettings) {
        previewJob?.cancel()
        activeUtterances.values.forEach { it.complete(Unit) }
        activeUtterances.clear()
        tts?.stop()
        previewJob = scope.launch {
            ttsReady.await()
            val samplePago = PagoYape(
                id = "preview-${System.currentTimeMillis()}",
                nombrePagador = "Valeria Mendoza",
                monto = 48.50,
                codigoSeguridad = "742",
                nivelRiesgo = NivelRiesgo.SEGURO
            )
            processSingleItem(
                VoiceAlertItem.PaymentAlert(samplePago, settingsOverride = settings),
                settingsOverride = settings
            )
        }
    }

    private fun isAlreadyAnnouncedRecently(pago: PagoYape): Boolean {
        val now = System.currentTimeMillis()
        val windowMs = 12_000L
        val normalizedName = pago.nombrePagador.trim().lowercase(Locale.ROOT)
        val fp = "$normalizedName|${String.format(Locale.US, "%.2f", pago.monto)}"
        synchronized(dedupLock) {
            val idTime = recentIncomingIds[pago.id]
            if (!pago.id.startsWith("local-") && idTime != null && (now - idTime) < windowMs) {
                return true
            }
            val fpTime = recentIncomingFingerprints[fp]
            if (fpTime != null && (now - fpTime) < windowMs) {
                return true
            }
            if (!pago.id.startsWith("local-")) {
                recentIncomingIds[pago.id] = now
            }
            recentIncomingFingerprints[fp] = now
            return false
        }
    }

    private fun startQueueConsumer() {
        scope.launch {
            ttsReady.await()
            for (item in queue) {
                val effectiveSettings = when (item) {
                    is VoiceAlertItem.PaymentAlert -> item.settingsOverride
                    is VoiceAlertItem.CustomMessage -> item.settingsOverride
                } ?: preferences.getSavedSessionOnce().second?.toVoiceSettings()
                    ?: preferences.getVoiceSettingsOnce()

                if (!effectiveSettings.enabled && item is VoiceAlertItem.PaymentAlert) continue
                processSingleItem(item, settingsOverride = effectiveSettings)
                delay(240L)
            }
        }
    }

    private suspend fun processSingleItem(item: VoiceAlertItem, settingsOverride: VoiceSettings) {
        _isSpeaking.value = true
        try {
            if (settingsOverride.forceMaxVolume) {
                boostStreamVolume(settingsOverride.targetVolumePercent)
            }

            applyPreferredVoice(settingsOverride)

            val (effectiveRate, effectivePitch) = resolveRateAndPitch(settingsOverride)
            val isFraudWarning = when (item) {
                is VoiceAlertItem.PaymentAlert -> item.pago.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO
                is VoiceAlertItem.CustomMessage -> item.isWarning
            }

            val textToSpeak = when (item) {
                is VoiceAlertItem.PaymentAlert -> buildSpokenPaymentText(item.pago, settingsOverride)
                is VoiceAlertItem.CustomMessage -> item.text
            }

            val totalReps = when (item) {
                is VoiceAlertItem.PaymentAlert -> settingsOverride.repetitions.coerceIn(1, 5)
                is VoiceAlertItem.CustomMessage -> 1
            }
            val pauseMs = settingsOverride.intervalSeconds.coerceIn(1, 8) * 1000L

            for (rep in 1..totalReps) {
                if (rep == 1) {
                    if (isFraudWarning) {
                        playWarningSirenChime()
                    } else {
                        playChime(settingsOverride.chimeType)
                    }
                } else {
                    // Breve pulso armónico sutil antes de repetir para señalar reiteración elegante
                    if (!isFraudWarning && settingsOverride.chimeType != ChimeType.SIN_SONIDO) {
                        playRepriseAccent()
                    } else if (isFraudWarning) {
                        playWarningSirenChime()
                    }
                }

                speakAndWait(textToSpeak, effectiveRate, effectivePitch)

                if (rep < totalReps) {
                    delay(pauseMs)
                }
            }
        } finally {
            _isSpeaking.value = false
        }
    }

    private fun resolveRateAndPitch(settings: VoiceSettings): Pair<Float, Float> {
        return when (settings.voiceProfile) {
            EleganceVoiceProfile.PERSONALIZADA -> settings.speechRate to settings.speechPitch
            EleganceVoiceProfile.SOFIA_EJECUTIVA,
            EleganceVoiceProfile.VALERIA_CONCIERGE,
            EleganceVoiceProfile.ELENA_BOUTIQUE -> settings.speechRate to settings.speechPitch
        }
    }

    private fun applyPreferredVoice(settings: VoiceSettings) {
        val engine = tts ?: return
        runCatching {
            val targetName = settings.preferredVoiceName.trim()
            val selected = if (targetName.isNotEmpty()) {
                cachedSpanishVoices.firstOrNull { it.name == targetName }
                    ?: cachedSpanishVoices.firstOrNull()
            } else {
                cachedSpanishVoices.firstOrNull()
            }
            if (selected != null && engine.voice?.name != selected.name) {
                engine.voice = selected
            }
        }
    }

    private fun buildSpokenPaymentText(pago: PagoYape, settings: VoiceSettings): String {
        val montoNatural = formatMontoNaturalParaVoz(pago.monto)
        val rawTemplate = if (pago.nivelRiesgo == NivelRiesgo.SOSPECHOSO_MONTO_BAJO) {
            settings.alertTemplate.ifBlank {
                "Atención en caja... alerta de monto bajo... {monto} soles... de {nombre}. Verificar comprobante."
            }
        } else {
            settings.template.ifBlank {
                "Pago confirmado... {monto} soles... enviado por {nombre}."
            }
        }

        val withMonto = if (rawTemplate.contains("{monto} soles", ignoreCase = true)) {
            rawTemplate.replace(Regex("\\{monto\\}\\s*soles", RegexOption.IGNORE_CASE), montoNatural)
        } else {
            rawTemplate.replace("{monto}", montoNatural)
        }

        val codigo = pago.codigoSeguridad.orEmpty().trim()
        return withMonto
            .replace("{nombre}", pago.nombrePagador.trim())
            .replace("{codigo}", if (codigo.isNotBlank()) "código $codigo" else "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }

    private fun formatMontoNaturalParaVoz(monto: Double): String {
        val enteros = monto.toInt()
        val centavos = kotlin.math.round((monto - enteros) * 100).toInt().coerceIn(0, 99)
        return when {
            enteros == 0 && centavos > 0 -> "$centavos céntimos"
            enteros == 1 && centavos == 0 -> "un sol"
            enteros == 1 && centavos > 0 -> "un sol con $centavos céntimos"
            centavos == 0 -> "$enteros soles"
            else -> "$enteros soles con $centavos céntimos"
        }
    }

    private fun boostStreamVolume(targetPercent: Int) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val target = ((max * targetPercent) / 100.0).toInt().coerceIn(1, max)
            val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (current < target) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            }
        }
    }

    private suspend fun speakAndWait(text: String, rate: Float, pitch: Float) {
        val engine = tts ?: return
        engine.setSpeechRate(rate.coerceIn(0.65f, 1.50f))
        engine.setPitch(pitch.coerceIn(0.70f, 1.40f))
        val utteranceId = UUID.randomUUID().toString()
        val deferred = CompletableDeferred<Unit>()
        activeUtterances[utteranceId] = deferred

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val code = engine.speak(text, TextToSpeech.QUEUE_ADD, params, utteranceId)
        if (code == TextToSpeech.ERROR) {
            activeUtterances.remove(utteranceId)
            return
        }
        withTimeoutOrNull(12_000L) {
            deferred.await()
        }
        activeUtterances.remove(utteranceId)
    }

    private fun playChime(type: ChimeType) {
        when (type) {
            ChimeType.SIN_SONIDO -> return
            ChimeType.ARPEGIO_CRISTALINO -> playHarmonicSequence(
                listOf(
                    listOf(523.25) to 95,          // C5
                    listOf(659.25) to 95,          // E5
                    listOf(783.99) to 95,          // G5
                    listOf(987.77, 1318.51) to 260 // B5 + E6 acorde suave
                ),
                gain = 0.42
            )
            ChimeType.CAMPANA_CONCIERGE -> playHarmonicSequence(
                listOf(
                    listOf(698.46, 1046.50) to 140, // F5 + C6
                    listOf(880.00, 1318.51) to 280  // A5 + E6
                ),
                gain = 0.44
            )
            ChimeType.CAJA_REGISTRADORA -> playHarmonicSequence(
                listOf(
                    listOf(1318.51) to 110,
                    listOf(1975.53) to 230
                ),
                gain = 0.45
            )
            ChimeType.PULSO_SUAVE -> playHarmonicSequence(
                listOf(listOf(880.0) to 170),
                gain = 0.36
            )
        }
    }

    private fun playRepriseAccent() {
        playHarmonicSequence(listOf(listOf(1046.50) to 110), gain = 0.24)
    }

    private fun playWarningSirenChime() {
        playHarmonicSequence(
            listOf(
                listOf(987.77) to 120,
                listOf(739.99) to 120,
                listOf(987.77) to 160
            ),
            gain = 0.52
        )
    }

    private fun playHarmonicSequence(notes: List<Pair<List<Double>, Int>>, gain: Double = 0.45) {
        runCatching {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
            if (totalSamples <= 0) return
            val pcm = ShortArray(totalSamples)
            var offset = 0

            for ((freqs, durationMs) in notes) {
                val count = (sampleRate * durationMs) / 1000
                val attackSamples = (sampleRate * 0.008).toInt().coerceAtLeast(1)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                    val decay = exp(-4.8 * (i.toDouble() / count))
                    val env = attack * decay
                    var mix = 0.0
                    for (freq in freqs) {
                        mix += sin(2.0 * PI * freq * t) + 0.24 * sin(4.0 * PI * freq * t)
                    }
                    val normalized = (mix / freqs.size.coerceAtLeast(1)) * gain * env
                    pcm[offset + i] = (normalized * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                }
                offset += count
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(notes.sumOf { it.second.toLong() } + 40L)
            track.stop()
            track.release()
        }
    }

    fun shutdown() {
        queue.close()
        tts?.stop()
        tts?.shutdown()
    }
}
