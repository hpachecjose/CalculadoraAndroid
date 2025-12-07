package com.example.smartcalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CalculatorDisplay(
    expression: String,
    result: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = expression,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 2
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (result.isEmpty()) "0" else result,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSecondaryContainer,
    contentDescription: String? = null
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onClick() }
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .then(modifier) // ensure size constraints propagate
    ) {
        Text(
            text = symbol,
            fontSize = 28.sp,
            color = contentColor
        )
    }
}

// Grid helper for keypad
@Composable
fun Keypad(
    onEvent: (CalculatorEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            CalculatorButton("C", { onEvent(CalculatorEvent.Clear) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp), 
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                contentDescription = "Clear")
            CalculatorButton("÷", { onEvent(CalculatorEvent.Operator("÷")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp), contentDescription = "Divide")
            CalculatorButton("×", { onEvent(CalculatorEvent.Operator("×")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp), contentDescription = "Multiply")
            CalculatorButton("⌫", { onEvent(CalculatorEvent.Delete) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp), contentDescription = "Delete")
        }
        Row(Modifier.fillMaxWidth().weight(1f)) {
            CalculatorButton("7", { onEvent(CalculatorEvent.Number("7")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("8", { onEvent(CalculatorEvent.Number("8")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("9", { onEvent(CalculatorEvent.Number("9")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("-", { onEvent(CalculatorEvent.Operator("-")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp),
                 containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                 contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                 contentDescription = "Subtract")
        }
        Row(Modifier.fillMaxWidth().weight(1f)) {
            CalculatorButton("4", { onEvent(CalculatorEvent.Number("4")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("5", { onEvent(CalculatorEvent.Number("5")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("6", { onEvent(CalculatorEvent.Number("6")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("+", { onEvent(CalculatorEvent.Operator("+")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp),
                 containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                 contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                 contentDescription = "Add")
        }
        Row(Modifier.fillMaxWidth().weight(1f)) {
            CalculatorButton("1", { onEvent(CalculatorEvent.Number("1")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("2", { onEvent(CalculatorEvent.Number("2")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("3", { onEvent(CalculatorEvent.Number("3")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            // Using Box for span effect or just simple button
             CalculatorButton("^", { onEvent(CalculatorEvent.Operator("^")) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
        }
        Row(Modifier.fillMaxWidth().weight(1f)) {
            CalculatorButton("0", { onEvent(CalculatorEvent.Number("0")) }, Modifier.weight(2f).fillMaxHeight().padding(4.dp))
            CalculatorButton(".", { onEvent(CalculatorEvent.Decimal) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp))
            CalculatorButton("=", { onEvent(CalculatorEvent.Calculate) }, Modifier.weight(1f).fillMaxHeight().padding(4.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                contentDescription = "Calculate")
        }
    }
}
