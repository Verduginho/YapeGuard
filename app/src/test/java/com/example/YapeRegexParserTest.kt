package com.example

import com.example.data.NivelRiesgo
import com.example.service.YapeRegexParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YapeRegexParserTest {

    @Test
    fun parsesStandardYapePeruNotification() {
        val raw = "Yape! Juan Carlos Perez te envió un pago por S/ 25.50. El código de seguridad es 742"
        val parsed = YapeRegexParser.parse(raw)
        assertNotNull(parsed)
        assertEquals("Juan Carlos Perez", parsed!!.nombrePagador)
        assertEquals(25.50, parsed.monto, 0.001)
        assertEquals("742", parsed.codigoSeguridad)
    }

    @Test
    fun parsesConfirmacionAndRecibisteVariants() {
        val v1 = YapeRegexParser.parse("Confirmación de Pago. María López te envió un pago por S/ 120.00")
        assertNotNull(v1)
        assertEquals("María López", v1!!.nombrePagador)
        assertEquals(120.0, v1.monto, 0.001)

        val v2 = YapeRegexParser.parse("Recibiste S/ 0.10 de Pedro Castillo")
        assertNotNull(v2)
        assertEquals("Pedro Castillo", v2!!.nombrePagador)
        assertEquals(0.10, v2.monto, 0.001)
    }

    @Test
    fun deduplicatesWithinFifteenSeconds() {
        val t0 = 1_700_000_000_000L
        assertFalse(YapeRegexParser.isDuplicateWithinWindow("Ana Gomez", 18.0, t0))
        assertTrue(YapeRegexParser.isDuplicateWithinWindow("Ana Gomez", 18.0, t0 + 4_000L))
        assertFalse(YapeRegexParser.isDuplicateWithinWindow("Ana Gomez", 18.0, t0 + 16_000L))
    }

    @Test
    fun classifiesLowAmountAsSuspicious() {
        val riskLow = YapeRegexParser.classifyRisk(0.10, montoMinimoAlerta = 1.00, montoAltoAlerta = 100.00)
        assertEquals(NivelRiesgo.SOSPECHOSO_MONTO_BAJO, riskLow)

        val riskHigh = YapeRegexParser.classifyRisk(150.00, montoMinimoAlerta = 1.00, montoAltoAlerta = 100.00)
        assertEquals(NivelRiesgo.MONTO_ALTO, riskHigh)

        val riskSafe = YapeRegexParser.classifyRisk(15.00, montoMinimoAlerta = 1.00, montoAltoAlerta = 100.00)
        assertEquals(NivelRiesgo.SEGURO, riskSafe)
    }
}
