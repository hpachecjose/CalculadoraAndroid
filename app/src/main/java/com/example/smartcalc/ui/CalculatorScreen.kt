package com.example.smartcalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.smartcalc.data.HistoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// --- Classes e Componentes que Faltavam (Adicionados para o código compilar) ---

// Classe de estado da UI
data class UiState(
    val expression: String = "",
    val result: String = "",
    val history: List<HistoryEntity> = emptyList(),
    val isDarkMode: Boolean = false
)

// Eventos da Calculadora
sealed class CalculatorEvent {
    data class Number(val number: String) : CalculatorEvent()
    data class Operation(val operation: String) : CalculatorEvent()
    object Clear : CalculatorEvent()
    object Delete : CalculatorEvent()
    object Calculate : CalculatorEvent()
    object Decimal : CalculatorEvent()
    object ToggleTheme : CalculatorEvent()
    object MemoryClear : CalculatorEvent()
    object MemoryRecall : CalculatorEvent()
    object MemoryStore : CalculatorEvent()
    object MemorySubtract : CalculatorEvent()
    data class ScientificFunction(val function: String) : CalculatorEvent()
    data class Constant(val constant: String) : CalculatorEvent()
    data class SelectHistoryItem(val item: HistoryEntity) : CalculatorEvent()
    object ClearHistory : CalculatorEvent()
}

// ViewModel de exemplo
class CalculatorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    fun onEvent(event: CalculatorEvent) {
        // A lógica da sua calculadora iria aqui
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(text = symbol)
    }
}

@Composable
fun CalculatorDisplay(expression: String, result: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(text = expression, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = result, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Keypad(onEvent: (CalculatorEvent) -> Unit, modifier: Modifier = Modifier) {
    // Layout de teclado de exemplo
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CalculatorButton(symbol = "7", onClick = { onEvent(CalculatorEvent.Number("7")) }, Modifier.weight(1f))
            CalculatorButton(symbol = "8", onClick = { onEvent(CalculatorEvent.Number("8")) }, Modifier.weight(1f))
            CalculatorButton(symbol = "9", onClick = { onEvent(CalculatorEvent.Number("9")) }, Modifier.weight(1f))
            CalculatorButton(symbol = "C", onClick = { onEvent(CalculatorEvent.Clear) }, Modifier.weight(1f))
        }
        // ... Adicione mais linhas para um teclado completo
    }
}

// --- Fim das Classes e Componentes Adicionados ---


@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel
) {
    val state by viewModel.uiState.collectAsState()
    var showHistory by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.onEvent(CalculatorEvent.ToggleTheme) },
                    modifier = Modifier.semantics { contentDescription = if (state.isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode" }
                ) {
                    Text(text = if (state.isDarkMode) "☀" else "🌙")
                }
                IconButton(
                    onClick = { showHistory = !showHistory },
                    modifier = Modifier.semantics { contentDescription = "Toggle History" }
                ) {
                    Text(text = "History")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (showHistory) {
                HistoryPanel(
                    history = state.history,
                    onItemClick = {
                        viewModel.onEvent(CalculatorEvent.SelectHistoryItem(it))
                        showHistory = false
                    },
                    onClearClick = { viewModel.onEvent(CalculatorEvent.ClearHistory) }
                )
            } else {
                CalculatorDisplay(
                    expression = state.expression,
                    result = state.result,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                MemoryRow(viewModel::onEvent)
                Spacer(modifier = Modifier.height(8.dp))
                ScientificRow(viewModel::onEvent)
                Spacer(modifier = Modifier.height(8.dp))
                Keypad(
                    onEvent = viewModel::onEvent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(2f)
                        .padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun MemoryRow(onEvent: (CalculatorEvent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        CalculatorButton("MC", { onEvent(CalculatorEvent.MemoryClear) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
        CalculatorButton("MR", { onEvent(CalculatorEvent.MemoryRecall) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
        CalculatorButton("M+", { onEvent(CalculatorEvent.MemoryStore) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
        CalculatorButton("M-", { onEvent(CalculatorEvent.MemorySubtract) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
    }
}

@Composable
fun ScientificRow(onEvent: (CalculatorEvent) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CalculatorButton("sin", { onEvent(CalculatorEvent.ScientificFunction("sin")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
            CalculatorButton("cos", { onEvent(CalculatorEvent.ScientificFunction("cos")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
            CalculatorButton("tan", { onEvent(CalculatorEvent.ScientificFunction("tan")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
            CalculatorButton("ln", { onEvent(CalculatorEvent.ScientificFunction("ln")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CalculatorButton("log", { onEvent(CalculatorEvent.ScientificFunction("log")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
            CalculatorButton("π", { onEvent(CalculatorEvent.Constant("π")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
            CalculatorButton("e", { onEvent(CalculatorEvent.Constant("e")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
            CalculatorButton("√", { onEvent(CalculatorEvent.ScientificFunction("sqrt")) }, Modifier.weight(1f).height(50.dp).padding(2.dp))
        }
    }
}

@Composable
fun HistoryPanel(
    history: List<HistoryEntity>,
    onItemClick: (HistoryEntity) -> Unit,
    onClearClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("History", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onClearClick) {
                Text("Clear All")
            }
        }
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
        )
    }
}

}
}
}
}
