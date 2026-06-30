package com.emicalculator.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.emicalculator.domain.engine.AmortizationRow
import com.emicalculator.domain.engine.EmiResult
import com.emicalculator.presentation.viewmodel.EmiUiState
import com.emicalculator.presentation.viewmodel.EmiViewModel
import com.emicalculator.presentation.viewmodel.LoanInput
import com.emicalculator.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: EmiViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val result = state.result1

    Scaffold(topBar = { TopAppBar(title = { Text("EMI Calculator") }) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { LoanInputCard("Loan Details", state.loan1) { viewModel.updateLoan1 { _ -> it } } }
            item { result?.let { ResultCard(it) } ?: Text("Enter valid loan details") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(viewModel: EmiViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val result = if (state.activeSchedule == 1) state.result1 else state.result2

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Amortization Schedule") },
            actions = {
                FilterChip(
                    selected = state.activeSchedule == 1,
                    onClick = { viewModel.setActiveSchedule(1) },
                    label = { Text("Loan 1") },
                    modifier = Modifier.padding(end = 4.dp)
                )
                FilterChip(
                    selected = state.activeSchedule == 2,
                    onClick = { viewModel.setActiveSchedule(2) },
                    label = { Text("Loan 2") }
                )
            }
        )
    }) { padding ->
        if (result == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Calculate a loan first")
            }
            return@Scaffold
        }
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Month", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.5f))
                    Text("Principal", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Interest", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Balance", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
            }
            items(result.schedule) { row -> ScheduleRow(row) }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(viewModel: EmiViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Compare Loans") }) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { LoanInputCard(state.loan1.label, state.loan1) { viewModel.updateLoan1 { _ -> it } } }
            item { state.result1?.let { ResultCard(it, compact = true) } }
            item { HorizontalDivider() }
            item { LoanInputCard(state.loan2.label, state.loan2) { viewModel.updateLoan2 { _ -> it } } }
            item { state.result2?.let { ResultCard(it, compact = true) } }
            item {
                val r1 = state.result1
                val r2 = state.result2
                if (r1 != null && r2 != null) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            CompareRow("EMI", FormatUtils.currency(r1.emi), FormatUtils.currency(r2.emi))
                            CompareRow("Total Interest", FormatUtils.currency(r1.totalInterest), FormatUtils.currency(r2.totalInterest))
                            CompareRow("Total Payment", FormatUtils.currency(r1.totalPayment), FormatUtils.currency(r2.totalPayment))
                            val cheaper = if (r1.totalPayment < r2.totalPayment) "Loan 1 saves ${FormatUtils.currency(r2.totalPayment - r1.totalPayment)}" else "Loan 2 saves ${FormatUtils.currency(r1.totalPayment - r2.totalPayment)}"
                            Text(cheaper, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanInputCard(title: String, input: LoanInput, onChange: (LoanInput) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = input.amount,
                onValueChange = { onChange(input.copy(amount = it)) },
                label = { Text("Loan Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = input.rate,
                onValueChange = { onChange(input.copy(rate = it)) },
                label = { Text("Annual Interest (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = input.tenure,
                onValueChange = { onChange(input.copy(tenure = it)) },
                label = { Text(if (input.tenureInYears) "Tenure (Years)" else "Tenure (Months)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tenure unit:", modifier = Modifier.weight(1f))
                FilterChip(
                    selected = input.tenureInYears,
                    onClick = { onChange(input.copy(tenureInYears = true)) },
                    label = { Text("Years") }
                )
                Spacer(Modifier.width(8.dp))
                FilterChip(
                    selected = !input.tenureInYears,
                    onClick = { onChange(input.copy(tenureInYears = false)) },
                    label = { Text("Months") }
                )
            }
        }
    }
}

@Composable
private fun ResultCard(result: EmiResult, compact: Boolean = false) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!compact) Text("Results", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ResultLine("Monthly EMI", FormatUtils.currency(result.emi))
            ResultLine("Total Interest", FormatUtils.currency(result.totalInterest))
            ResultLine("Total Payment", FormatUtils.currency(result.totalPayment))
        }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ScheduleRow(row: AmortizationRow) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${row.month}", modifier = Modifier.weight(0.5f))
        Text(FormatUtils.currency(row.principal), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(FormatUtils.currency(row.interest), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(FormatUtils.currency(row.balance), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CompareRow(label: String, v1: String, v2: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f))
        Text(v1, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        Text(v2, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
    }
}
