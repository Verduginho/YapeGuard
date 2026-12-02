package com.example

import com.example.data.ChimeType
import com.example.data.EleganceVoiceProfile
import com.example.data.TiendaConfig
import com.example.data.VoiceSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceSettingsMappingTest {

    @Test
    fun tiendaConfigMapsAndClampsVoiceSettingsSafely() {
        val tienda = TiendaConfig(
            id = "t1",
            nombreComercial = "Boutique Lima",
            ttsHabilitado = true,
            ttsEnJefe = false,
            ttsRepeticiones = 12,
            ttsIntervaloSeg = 0,
            ttsVelocidad = 0.94f,
            ttsTono = 0.98f,
            ttsVolumenAuto = true,
            ttsVolumenPorcentaje = 95,
            ttsTimbre = ChimeType.CAMPANA_CONCIERGE.name,
            ttsPerfilVoz = EleganceVoiceProfile.ELENA_BOUTIQUE.name,
            ttsVozNombre = "es-pe-neural"
        )
        val settings = tienda.toVoiceSettings()
        assertTrue(settings.enabled)
        assertEquals(false, settings.speakOnBossDevice)
        assertEquals(5, settings.repetitions)
        assertEquals(1, settings.intervalSeconds)
        assertEquals(ChimeType.CAMPANA_CONCIERGE, settings.chimeType)
        assertEquals(EleganceVoiceProfile.ELENA_BOUTIQUE, settings.voiceProfile)
        assertEquals("es-pe-neural", settings.preferredVoiceName)
    }

    @Test
    fun unknownEnumsFallbackGracefully() {
        val tienda = TiendaConfig(
            ttsTimbre = "INVALID_CHIME",
            ttsPerfilVoz = "INVALID_PROFILE"
        )
        val settings = tienda.toVoiceSettings()
        assertEquals(ChimeType.ARPEGIO_CRISTALINO, settings.chimeType)
        assertEquals(EleganceVoiceProfile.SOFIA_EJECUTIVA, settings.voiceProfile)
    }

    @Test
    fun withVoiceSettingsPreservesAllFields() {
        val base = TiendaConfig(id = "t1", nombreComercial = "Mi Tienda", montoMinimoAlerta = 2.5)
        val custom = VoiceSettings(
            enabled = false,
            speakOnBossDevice = false,
            repetitions = 4,
            intervalSeconds = 5,
            forceMaxVolume = false,
            targetVolumePercent = 80,
            speechRate = 1.12f,
            speechPitch = 0.91f,
            chimeType = ChimeType.CAJA_REGISTRADORA,
            voiceProfile = EleganceVoiceProfile.PERSONALIZADA,
            preferredVoiceName = "es-es-studio",
            template = "Confirmado {monto} de {nombre}",
            alertTemplate = "Alerta {monto} de {nombre}"
        )
        val updated = base.withVoiceSettings(custom)
        assertEquals("t1", updated.id)
        assertEquals(2.5, updated.montoMinimoAlerta, 0.001)
        assertEquals(custom, updated.toVoiceSettings())
    }
}
