package com.example.smartcalc.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.smartcalc.data.HistoryEntity
import com.example.smartcalc.data.HistoryRepository
import com.example.smartcalc.data.SettingsRepository
import com.example.smartcalc.domain.CalculatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val result: String = "",
    val history: List<HistoryEntity> = emptyList(),
    val isDarkMode: Boolean = false,
    val memory: Double = 0.0
)

class CalculatorViewModel(
    private val calculatorEngine: CalculatorEngine,
    private val historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _expression = MutableStateFlow("")
    private val _result = MutableStateFlow("")
    private val _memory = MutableStateFlow(0.0)
    
    // Combine flows to create a single UI state
    val uiState: StateFlow<CalculatorUiState> = combine(
        _expression,
        _result,
        historyRepository.allHistory,
        settingsRepository.isDarkMode,
        _memory
    ) { expression, result, history, isDarkMode, memory ->
        CalculatorUiState(expression, result, history, isDarkMode, memory)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalculatorUiState()
    )

    fun onEvent(event: CalculatorEvent) {
        when (event) {
            is CalculatorEvent.Number -> {
                _expression.value += event.number
            }
            is CalculatorEvent.Operator -> {
                 // Prevent invalid operator sequences if needed, but for now just append
                 _expression.value += event.operator
            }
            is CalculatorEvent.Decimal -> {
                if (!_expression.value.endsWith(".")) {
                     _expression.value += "."
                }
            }
            is CalculatorEvent.Clear -> {
                _expression.value = ""
                _result.value = ""
            }
            is CalculatorEvent.Delete -> {
                if (_expression.value.isNotEmpty()) {
                    _expression.value = _expression.value.dropLast(1)
                }
            }
            is CalculatorEvent.Calculate -> {
                calculateResult()
            }
            is CalculatorEvent.ScientificFunction -> {
                 _expression.value += "${event.function}("
            }
            is CalculatorEvent.ToggleTheme -> {
                viewModelScope.launch {
                    settingsRepository.saveThemePreference(!uiState.value.isDarkMode)
                }
            }
            is CalculatorEvent.ClearHistory -> {
                viewModelScope.launch {
                    historyRepository.deleteAll()
                }
            }
            is CalculatorEvent.SelectHistoryItem -> {
                 _expression.value = event.historyItem.result 
            }
            is CalculatorEvent.Constant -> {
                _expression.value += event.constant
            }
            is CalculatorEvent.MemoryClear -> {
                _memory.value = 0.0
            }
            is CalculatorEvent.MemoryStore -> {
                performMemoryOperation { current, value -> current + value }
            }
            is CalculatorEvent.MemorySubtract -> {
                performMemoryOperation { current, value -> current - value }
            }
            is CalculatorEvent.MemoryRecall -> {
                val memValue = _memory.value
                val formattedMem = if (memValue % 1.0 == 0.0) {
                    memValue.toLong().toString()
                } else {
                    memValue.toString()
                }
                
                // If expression is empty or ends with operator, just append
                // If ends with number, maybe implicit multiplication? Or just append (will look like number concatenation)
                // Let's just append for now.
                _expression.value += formattedMem
            }
        }
    }

    private fun performMemoryOperation(operation: (Double, Double) -> Double) {
        val valueToStore = try {
            if (_result.value.isNotEmpty()) {
                _result.value.toDouble()
            } else if (_expression.value.isNotEmpty()) {
                calculatorEngine.evaluate(_expression.value)
            } else {
                0.0
            }
        } catch (e: Exception) {
            0.0
        }
        _memory.value = operation(_memory.value, valueToStore)
    }

    private fun calculateResult() {
        val currentExpression = _expression.value
        try {
            val resultValue = calculatorEngine.evaluate(currentExpression)
            // Format result (remove .0 if integer)
            val formattedResult = if (resultValue % 1.0 == 0.0) {
                resultValue.toLong().toString()
            } else {
                resultValue.toString()
            }
            _result.value = formattedResult
            
            // Save to history
            viewModelScope.launch {
                historyRepository.insert(
                    HistoryEntity(
                        expression = currentExpression,
                        result = formattedResult
                    )
                )
            }
            // Optionally, update expression to result for chaining? 
            // Spec implies typical calculator behavior. Let's keep expression but show result.
            // Or maybe replace expression with result? 
            // Let's replace expression with result for continuous calculation.
            _expression.value = formattedResult 

        } catch (e: Exception) {
            _result.value = "Error"
        }
    }
}

sealed class CalculatorEvent {
    data class Number(val number: String) : CalculatorEvent()
    data class Operator(val operator: String) : CalculatorEvent()
    object Decimal : CalculatorEvent()
    object Clear : CalculatorEvent()
    object Delete : CalculatorEvent()
    object Calculate : CalculatorEvent()
    data class ScientificFunction(val function: String) : CalculatorEvent()
    object ToggleTheme : CalculatorEvent()
    object ClearHistory : CalculatorEvent()
    data class SelectHistoryItem(val historyItem: HistoryEntity) : CalculatorEvent()
    data class Constant(val constant: String) : CalculatorEvent()
    object MemoryStore : CalculatorEvent()
    object MemorySubtract : CalculatorEvent()
    object MemoryRecall : CalculatorEvent()
    object MemoryClear : CalculatorEvent()
}

class CalculatorViewModelFactory(
    private val calculatorEngine: CalculatorEngine,
    private val historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalculatorViewModel(calculatorEngine, historyRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
