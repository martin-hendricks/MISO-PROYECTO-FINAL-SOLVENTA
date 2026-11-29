package com.grupo8_uniandes.solventa.domain.bff.offer

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Microseguro de vida stores its sum in COP. The phone converts the typed
 * amount with the same rates as ms-cotizacion before that catalog check.
 */
internal object SumInsuredBand {
    private val minimumCop = BigDecimal("1000000")
    private val maximumCop = BigDecimal("100000000")
    private val copPerUnit = mapOf(
        "COP" to BigDecimal.ONE,
        "MXN" to BigDecimal("220"),
        "CLP" to BigDecimal("4.5"),
        "PEN" to BigDecimal("1100"),
    )

    fun refusal(amount: Long, currency: String): String? {
        val code = currency.trim().uppercase()
        val rate = copPerUnit[code] ?: return null
        val inCop = BigDecimal(amount).multiply(rate).setScale(2, RoundingMode.HALF_EVEN)
        if (inCop >= minimumCop && inCop <= maximumCop) return null
        val minimum = minimumCop.divide(rate, 0, RoundingMode.CEILING).toLong()
        val maximum = maximumCop.divide(rate, 0, RoundingMode.FLOOR).toLong()
        return "La suma asegurada debe estar entre $minimum y $maximum $code"
    }
}
