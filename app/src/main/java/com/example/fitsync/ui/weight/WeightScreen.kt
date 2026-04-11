package com.example.fitsync.ui.weight

import WeightViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitsync.TodayHeader
import com.example.fitsync.data.model.WeightEntry

@Composable
fun WeightScreen(viewModel: WeightViewModel = viewModel()) {
    val history by viewModel.weightHistory.collectAsState(initial = emptyList())
    var weightInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TodayHeader(
            title = Strings.weight,
            subtitle = Strings.getToday
        )
        Text(
            text = Strings.weightControl,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        WeightInputCard(
            currentWeight = history.firstOrNull()?.weight ?: 0.0,
            inputValue = weightInput,
            onValueChange = { weightInput = it },
            onSave = {
                viewModel.saveWeight(weightInput.toDoubleOrNull() ?: 0.0)
                weightInput = ""
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth().height(175.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(Strings.dynamics, color = Color.White)
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(Strings.noData, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(Strings.history, color = Color.White, style = MaterialTheme.typography.titleLarge)

        history.forEach { entry ->
            HistoryRow(entry)
        }
    }
}

@Composable
fun WeightInputCard(currentWeight: Double, inputValue: String, onValueChange: (String) -> Unit, onSave: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(175.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(Strings.todayWeight, color = Color.Gray, style = MaterialTheme.typography.bodyLarge)

            Text(
                text = if (currentWeight > 0) "$currentWeight" else "--",
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFFD4FF00),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center

            ) {
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = onValueChange,
                    modifier = Modifier.width(120.dp),
                    textStyle = TextStyle(color = Color.White,
                            textAlign = TextAlign.Center,
                            fontSize = MaterialTheme.typography.titleLarge.fontSize,),
                    placeholder = {Text("50",
                        modifier = Modifier.fillMaxWidth(),
                        style = TextStyle(
                            color = Color.Gray.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            fontSize = MaterialTheme.typography.titleLarge.fontSize
                        )
                        ) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF00)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(120.dp),
                ) {
                    Text(Strings.save, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun HistoryRow(entry: WeightEntry) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(entry.date.toString(), color = Color.Gray)
        Text("${entry.weight} " + Strings.kg, color = Color.White, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(color = Color.DarkGray, thickness = 0.5.dp)
}

@Composable
fun AverageWeightCard(viewModel: WeightViewModel = viewModel()): String {
    val history by viewModel.weightHistory.collectAsState(initial = emptyList())

    val average = if (history.isEmpty()) 0.00
    else history.map { it.weight }.average()

    return "%.2f".format(average)
}