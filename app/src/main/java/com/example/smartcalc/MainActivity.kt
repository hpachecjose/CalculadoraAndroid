package com.example.smartcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.get
import com.example.smartcalc.data.AppDatabase
import com.example.smartcalc.data.HistoryRepository
import com.example.smartcalc.data.SettingsRepository
import com.example.smartcalc.domain.CalculatorEngine
import com.example.smartcalc.ui.CalculatorScreen
import com.example.smartcalc.ui.CalculatorViewModel
import com.example.smartcalc.ui.CalculatorViewModelFactory
import com.example.smartcalc.ui.theme.SmartCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual Dependency Injection
        val database = AppDatabase.getDatabase(this)
        val historyRepository = HistoryRepository(database.historyDao())
        val settingsRepository = SettingsRepository(this)
        val calculatorEngine = CalculatorEngine()
        
        val viewModelFactory = CalculatorViewModelFactory(
            calculatorEngine, 
            historyRepository, 
            settingsRepository
        )
        val viewModel = ViewModelProvider(this, viewModelFactory).get(CalculatorViewModel::class.java)

        setContent {
            val state by viewModel.uiState.collectAsState()
            
            SmartCalcTheme(
                darkTheme = state.isDarkMode
            ) {
                CalculatorScreen(viewModel = viewModel)
            }
        }
    }
}
