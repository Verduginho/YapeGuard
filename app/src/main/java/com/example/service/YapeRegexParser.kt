package com.example.service

import com.example.data.NivelRiesgo
import java.util.Locale
import kotlin.math.roundToLong

data class ParsedYapeNotification(
    val nombrePagador: String,
    val monto: Double,
    val codigoSeguridad: String?,
    val rawText: String
)

object YapeRegexParser {

    private const val DEDUP_WINDOW_MS = 15_000L
    private const val MAX_CACHE_SIZE = 64
    private val recentPaymentCache = object : LinkedHashMap<String, Long>(MAX_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>?): Boolean {
            return size > MAX_CACHE_SIZE
        }
    }

    // Patrones oficiales y variantes históricas de notificaciones de Yape en Perú
    private val defaultPatterns = listOf(
        // "Yape! Juan Perez te envió un pago por S/ 25.50" o "Confirmación de Pago. ..."
        Regex(
            pattern = """(?:Yape!|Confirmaci[oó]n\s+de\s+Pago\.?)\s*([A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9\s.'-]{2,60}?)\s+te\s+envi[oó]\s+un\s+pago\s+por\s+S/\s*([0-9]+(?:[.,][0-9]{1,2})?)""",
            option = RegexOption.IGNORE_CASE
        ),
        // "Juan Perez te envió un yapeo por S/ 10.00" o "te yapeó S/ 10.00"
        Regex(
            pattern = """([A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9\s.'-]{2,60}?)\s+te\s+(?:envi[oó]\s+un\s+yapeo\s+por|yape[oó])\s+S/\s*([0-9]+(?:[.,][0-9]{1,2})?)""",
            option = RegexOption.IGNORE_CASE
        ),
        // "Recibiste S/ 15.00 de Maria Lopez"
        Regex(
            pattern = """Recibiste\s+(?:un\s+pago\s+de\s+)?S/\s*([0-9]+(?:[.,][0-9]{1,2})?)\s+de\s+([A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9\s.'-]{2,60})""",
            option = RegexOption.IGNORE_CASE
        ),
        // Genérico: cualquier "[Nombre] ... S/ [Monto]"
        Regex(
            pattern = """([A-Za-zÁÉÍÓÚáéíóúÑñÜü\s.'-]{3,50}?)\s+(?:te\s+envi[oó]|envi[oó]|pag[oó])\s+.*?S/\s*([0-9]+(?:[.,][0-9]{1,2})?)""",
            option = RegexOption.IGNORE_CASE
        )
    )

    private val securityCodeRegex = Regex(
        pattern = """(?:c[oó]digo(?:\s+de\s+seguridad)?|seguridad|cod\.?)\s*(?:es|:|#)?\s*[:#]?\s*([0-9]{3,6})""",
        option = RegexOption.IGNORE_CASE
    )

    fun parse(rawText: String, customRegex: String? = null): ParsedYapeNotification? {
        val cleaned = rawText.replace("\n", " ").replace(Regex("\\s+"), " ").trim()
        if (cleaned.isBlank()) return null

        val code = securityCodeRegex.find(cleaned)?.groupValues?.getOrNull(1)?.trim()

        // 1. Intentar primero con el Regex personalizado del Jefe si existe
        if (!customRegex.isNullOrBlank()) {
            runCatching {
                val regex = Regex(customRegex.trim(), RegexOption.IGNORE_CASE)
                val match = regex.find(cleaned)
                if (match != null && match.groupValues.size >= 3) {
                    val g1 = match.groupValues[1].trim()
                    val g2 = match.groupValues[2].trim()
                    val parsed = resolveNameAndAmount(g1, g2)
                    if (parsed != null) {
                        return ParsedYapeNotification(parsed.first, parsed.second, code, cleaned)
                    }
                }
            }
        }

        // 2. Probar con los patrones integrados
        for ((index, regex) in defaultPatterns.withIndex()) {
            val match = regex.find(cleaned) ?: continue
            val g1 = match.groupValues.getOrNull(1)?.trim().orEmpty()
            val g2 = match.groupValues.getOrNull(2)?.trim().orEmpty()

            val parsed = if (index == 2) {
                // "Recibiste S/ [Monto] de [Nombre]"
                resolveNameAndAmount(g2, g1)
            } else {
                resolveNameAndAmount(g1, g2)
            }
            if (parsed != null) {
                val cleanName = parsed.first
                    .removePrefix("Yape!")
                    .removePrefix("Confirmación de Pago.")
                    .trim()
                if (cleanName.isNotBlank() && parsed.second > 0.0) {
                    return ParsedYapeNotification(cleanName, parsed.second, code, cleaned)
                }
            }
        }
        return null
    }

    private fun resolveNameAndAmount(nameCandidate: String, amountCandidate: String): Pair<String, Double>? {
        val normalizedAmt = amountCandidate.replace(",", ".").toDoubleOrNull()
        if (normalizedAmt != null && normalizedAmt > 0.0) {
            return cleanPayerName(nameCandidate) to normalizedAmt
        }
        val swappedAmt = nameCandidate.replace(",", ".").toDoubleOrNull()
        if (swappedAmt != null && swappedAmt > 0.0) {
            return cleanPayerName(amountCandidate) to swappedAmt
        }
        return null
    }

    private fun cleanPayerName(name: String): String {
        return name
            .replace(Regex("""^(?:Yape!|Confirmaci[oó]n\s+de\s+Pago\.?)\s*""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+(?:El\s+c[oó]digo|c[oó]digo\s+de\s+seguridad).*$""", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    @Synchronized
    fun isDuplicateWithinWindow(nombrePagador: String, monto: Double, nowMs: Long = System.currentTimeMillis()): Boolean {
        val minuteBucket = nowMs / 60_000L
        val centavos = (monto * 100.0).roundToLong()
        val normName = nombrePagador.lowercase(Locale.ROOT).replace(Regex("\\s+"), " ").trim()
        val key = "$normName|$centavos|$minuteBucket"
        val prevKey = "$normName|$centavos|${minuteBucket - 1}"

        val lastSeen = recentPaymentCache[key] ?: recentPaymentCache[prevKey]
        if (lastSeen != null && (nowMs - lastSeen) <= DEDUP_WINDOW_MS) {
            return true
        }
        recentPaymentCache[key] = nowMs
        return false
    }

    fun classifyRisk(
        monto: Double,
        montoMinimoAlerta: Double,
        montoAltoAlerta: Double,
        isSimulation: Boolean = false
    ): NivelRiesgo {
        return when {
            isSimulation -> NivelRiesgo.PRUEBA_SISTEMA
            monto < montoMinimoAlerta -> NivelRiesgo.SOSPECHOSO_MONTO_BAJO
            monto >= montoAltoAlerta -> NivelRiesgo.MONTO_ALTO
            else -> NivelRiesgo.SEGURO
        }
    }
}
