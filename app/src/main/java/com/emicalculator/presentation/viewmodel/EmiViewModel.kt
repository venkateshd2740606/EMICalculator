package com.emicalculator.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.emicalculator.domain.engine.EmiEngine
import com.emicalculator.domain.engine.EmiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class LoanInput(
    val label: String = "Loan 1",
    val amount: String = "1000000",
    val rate: String = "8.5",
    val tenure: String = "20",
    val tenureInYears: Boolean = true
)

data class EmiUiState(
    val loan1: LoanInput = LoanInput(),
    val loan2: LoanInput = LoanInput(label = "Loan 2", amount = "1500000", rate = "9.0", tenure = "15"),
    val result1: EmiResult? = null,
    val result2: EmiResult? = null,
    val activeSchedule: Int = 1
)

@HiltViewModel
class EmiViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(EmiUiState())
    val state = _state.asStateFlow()

    init { recalculate() }

    fun updateLoan1(block: (LoanInput) -> LoanInput) {
        _state.update { it.copy(loan1 = block(it.loan1)) }
        recalculate()
    }

    fun updateLoan2(block: (LoanInput) -> LoanInput) {
        _state.update { it.copy(loan2 = block(it.loan2)) }
        recalculate()
    }

    fun setActiveSchedule(which: Int) {
        _state.update { it.copy(activeSchedule = which) }
    }

    private fun recalculate() {
        val s = _state.value
        _state.update {
            it.copy(
                result1 = compute(s.loan1),
                result2 = compute(s.loan2)
            )
        }
    }

    private fun compute(input: LoanInput): EmiResult? {
        val principal = input.amount.toDoubleOrNull() ?: return null
        val rate = input.rate.toDoubleOrNull() ?: return null
        val tenureVal = input.tenure.toDoubleOrNull() ?: return null
        val months = if (input.tenureInYears) (tenureVal * 12).toInt() else tenureVal.toInt()
        if (months <= 0) return null
        return EmiEngine.calculate(principal, rate, months)
    }
}
