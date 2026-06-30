package com.emicalculator.domain.engine

import kotlin.math.pow

data class AmortizationRow(
    val month: Int,
    val principal: Double,
    val interest: Double,
    val balance: Double
)

data class EmiResult(
    val emi: Double,
    val totalInterest: Double,
    val totalPayment: Double,
    val schedule: List<AmortizationRow>
)

object EmiEngine {
    fun calculate(principal: Double, annualRatePercent: Double, tenureMonths: Int): EmiResult {
        if (principal <= 0 || tenureMonths <= 0) {
            return EmiResult(0.0, 0.0, 0.0, emptyList())
        }
        val r = annualRatePercent / 12.0 / 100.0
        val n = tenureMonths
        val emi = if (r == 0.0) principal / n
        else principal * r * (1 + r).pow(n) / ((1 + r).pow(n) - 1)

        val schedule = mutableListOf<AmortizationRow>()
        var balance = principal
        var totalInterest = 0.0
        for (month in 1..n) {
            val interest = balance * r
            val principalPaid = (emi - interest).coerceAtMost(balance)
            balance = (balance - principalPaid).coerceAtLeast(0.0)
            totalInterest += interest
            schedule += AmortizationRow(month, principalPaid, interest, balance)
        }
        val totalPayment = principal + totalInterest
        return EmiResult(emi, totalInterest, totalPayment, schedule)
    }
}
