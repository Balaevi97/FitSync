package com.example.fitsync.ui.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.fitsync.TodayHeader

data class Exercise(
    val id: Long = System.currentTimeMillis(),
    var name: String,
    var weight: Double,
    var sets: Int,
    var reps: Int,
    var muscleGroup: String,
    var dayIndex: Int
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(exercises: SnapshotStateList<Exercise>) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSheet by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<Exercise?>(null) }
    var currentSelectedDay by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Color.Black,
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingExercise = Exercise(id = 0L, name = "", weight = 0.00, sets = 0, reps = 0, muscleGroup = "", dayIndex = currentSelectedDay)
                        showSheet = true
                    },
                    containerColor = Color(0xFFD4FF33),
                    shape = CircleShape
                ) { Icon(Icons.Default.Add, contentDescription = null) }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            TodayHeader(
                title = Strings.plan,
                subtitle = Strings.getToday
            )

            Spacer(modifier = Modifier.height(16.dp))
            PlanTabSwitcher(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

            if (selectedTab == 0) {
                WorkoutPlanContent(
                    exercises = exercises,
                    selectedDay = currentSelectedDay,
                    onDayChange = { currentSelectedDay = it },
                    onEditClick = { exercise ->
                        editingExercise = exercise
                        showSheet = true
                    }
                )
            } else {
                NutritionPlaceholder()
            }
        }

        if (showSheet && editingExercise != null) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                containerColor = Color(0xFF1A1A1A)
            ) {
                EditExerciseContent(
                    exercise = editingExercise!!,
                    onDismiss = { showSheet = false },
                    onSave = {
                        if (editingExercise!!.id == 0L) {
                            val newEx = editingExercise!!.copy(id = System.currentTimeMillis())
                            exercises.add(newEx)
                        } else {
                            val index = exercises.indexOfFirst { it.id == editingExercise!!.id }
                            if (index != -1) exercises[index] = editingExercise!!.copy()
                        }
                        showSheet = false
                    },
                    onDelete = {
                        exercises.removeIf { it.id == editingExercise!!.id }
                        showSheet = false
                    }
                )
            }
        }
    }
}

@Composable
fun WorkoutPlanContent(exercises: List<Exercise>, selectedDay: Int,  onDayChange: (Int) -> Unit, onEditClick: (Exercise) -> Unit) {

    val filteredExercises = exercises.filter { it.dayIndex == selectedDay }

    Column(modifier = Modifier.fillMaxSize()) {
        DayPicker(selectedDay = selectedDay, onDaySelected = { onDayChange(it) })

        if (filteredExercises.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(Strings.emptyList, color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredExercises.size) { index ->
                    ExerciseItem(exercise = filteredExercises[index], onEditClick = { onEditClick(filteredExercises[index]) })
                }
            }
        }
    }
}

@Composable
fun ExerciseItem(exercise: Exercise, onEditClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF121212),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "${exercise.name} / ${exercise.muscleGroup}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "${exercise.sets} " + Strings.sets + " • ${exercise.reps} " + Strings.reps + "  ${exercise.weight} " + Strings.kg,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

            Surface(
                modifier = Modifier.clickable { onEditClick() },
                color = Color(0xFF1A1A1A),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = Strings.edit,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun EditExerciseContent(
    exercise: Exercise,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    var name by remember { mutableStateOf(exercise.name) }
    var sets by remember { mutableStateOf(if (exercise.sets == 0) "" else exercise.sets.toString()) }
    var reps by remember { mutableStateOf(if (exercise.reps == 0) "" else exercise.reps.toString()) }
    var weight by remember { mutableStateOf(if (exercise.weight == 0.0) "" else exercise.weight.toString()) }

    Column(
        modifier = Modifier.padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(Strings.editWorkout, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(Strings.workoutName) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = sets,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) sets = newValue
                },
                label = { Text(Strings.sets) },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = reps,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) reps = newValue
                },
                label = { Text(Strings.reps) },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = weight,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() || it == '.' } && newValue.count { it == '.' } <= 1) {
                        weight = newValue
                    }
                },
                label = { Text(Strings.kg) },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }

        Button(
            onClick = {
                exercise.name = name
                exercise.sets = sets.toIntOrNull() ?: 0
                exercise.reps = reps.toIntOrNull() ?: 0
                exercise.weight = weight.toDoubleOrNull() ?: 0.0
                onSave()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(Strings.save, color = Color.Black, fontWeight = FontWeight.Bold)
        }

        if (exercise.id != 0L) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = BorderStroke(1.dp, Color.Red),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(Strings.delete, color = Color.Red)
            }
        }

        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
            Text(Strings.cancel, color = Color.Gray)
        }
    }
}


@Composable
fun DayPicker(selectedDay: Int, onDaySelected: (Int) -> Unit) {
    val days = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
        listOf("ორშ", "სამ", "ოთხ", "ხუთ", "პარ", "შაბ", "კვი")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(days) { index, day ->
            val isSelected = selectedDay == index

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A))
                    .clickable { onDaySelected(index) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = day,
                    color = if (isSelected) Color.Black else Color.Gray,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun NutritionPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🍏", fontSize = 60.sp)
            Text(
                "კვების მოდული დაემატება მალე",
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PlanTabSwitcher(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFF1A1A1A), RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        val tabs = listOf(Strings.workout, Strings.nutrition)
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (isSelected) Color(0xFFD4FF33) else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = if (isSelected) Color.Black else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun ExerciseCard(x0: Int) {
    TODO("Not yet implemented")
}



@Composable
fun DaysFilterRow() {
    TODO("Not yet implemented")
}

@Composable
fun DayPlanCard(dayName: String, workoutType: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = dayName, style = MaterialTheme.typography.titleMedium)
            Text(text = workoutType, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {}) {
                Text("გეგმის ნახვა/შეცვლა")
            }
        }
    }
}