    package com.example.fitsync.ui.today

    import android.content.Context
    import androidx.compose.foundation.*
    import androidx.compose.foundation.layout.*

    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.*
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.*
    import com.example.fitsync.Header

    import java.time.LocalDate
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Check
    import androidx.compose.material3.*
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableIntStateOf
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.text.style.TextDecoration
    import androidx.lifecycle.viewmodel.compose.viewModel
    import coil.compose.AsyncImage
    import com.example.fitsync.data.db.entry.MealEntry
    import com.example.fitsync.data.db.entry.WorkoutPlanEntry
    import com.example.fitsync.data.model.WorkoutViewModel
    import com.example.fitsync.util.Strings
    import com.example.fitsync.util.Strings.getMuscleGroupDisplayName

    @Composable
    fun TodayScreen(
        allExercises: List<WorkoutPlanEntry>,
        allFood: List<MealEntry>,
        workoutViewModel: WorkoutViewModel = viewModel()
    ) {
        val today = remember { LocalDate.now() }
        val todayIndex = today.dayOfWeek.value - 1
        val todayExercises = allExercises.filter { it.dayOfWeek == todayIndex }
        val todayFood = allFood.filter { it.dayIndex == todayIndex }

        val dayLogs by workoutViewModel.getLogsForDate(today)
            .collectAsState(initial = emptyList())

        LaunchedEffect(todayExercises) {
            if (todayExercises.isNotEmpty()) {
                workoutViewModel.initDayLogs(todayExercises, today)
            }
        }

        val completedCount = dayLogs.count { it.isCompleted }
        val progress = if (dayLogs.isEmpty()) 0f
        else completedCount.toFloat() / dayLogs.size.toFloat()

        var selectedTab by remember { mutableIntStateOf(0) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(horizontal = 5.dp)
        ) {
            Header(title = Strings.appTitle, subtitle = Strings.getToday)

            // ტაბი
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Color(0xFF1A1A1A), RoundedCornerShape(100.dp))
                    .padding(4.dp)
            ) {
                listOf(Strings.workout, Strings.nutrition).forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                if (isSelected) Color(0xFFD4FF33) else Color.Transparent,
                                RoundedCornerShape(100.dp)
                            )
                            .clickable { selectedTab = index },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) Color.Black else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = Strings.fontFamily
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (selectedTab == 0) {
                    // ვარჯიში
                    if (todayExercises.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            RestDayView()
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(todayExercises, key = { it.id }) { exercise ->
                                val log = dayLogs.find { it.exerciseName == exercise.exerciseName }
                                TodayExerciseItem(
                                    exercise = exercise,
                                    isChecked = log?.isCompleted ?: false,
                                    onToggle = {
                                        workoutViewModel.toggleCompletion(
                                            exercise.exerciseName,
                                            today,
                                            log?.isCompleted ?: false
                                        )
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // კვება
                    if (todayFood.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                Strings.addToEmptyList,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        val grouped = todayFood.groupBy { entry ->
                            val index = entry.eatingTime.toIntOrNull()
                            if (index != null && index >= 0 && index < Strings.timeOfDay.size) {
                                Strings.timeOfDay[index]
                            } else entry.eatingTime
                        }.filter { it.key.isNotBlank() }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            grouped.forEach { (time, entries) ->
                                item {
                                    Text(
                                        text = time,
                                        color = Color(0xFFD4FF33),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                                items(entries) { food -> TodayFoodItem(food = food) }
                                item {
                                    HorizontalDivider(
                                        color = Color(0xFF2A2A2A),
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // პროგრეს ბარი
            if (selectedTab == 0 && todayExercises.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$completedCount / ${todayExercises.size}",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = Color(0xFFD4FF33),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFF2A2A2A))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    when {
                                        progress >= 1f -> Color(0xFF4CAF50)
                                        progress > 0f -> Color(0xFFD4FF33)
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun TodayFoodItem(food: MealEntry) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (food.imageUri != null) {
                        AsyncImage(
                            model = food.imageUri,
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column {
                        Text(food.foodName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = if (food.quantity > 0) "${food.quantity} ${Strings.piece}"
                            else "${food.grams} ${Strings.gr}",
                            color = Color.Gray, fontSize = 10.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.protein, color = Color(0xFFD4FF33), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${food.protein.toInt()}", color = Color.White, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.fat, color = Color.Magenta, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${food.fat.toInt()}", color = Color.White, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.carbs, color = Color.Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${food.carbs.toInt()}", color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun TodayExerciseItem(
        exercise: WorkoutPlanEntry,
        isChecked: Boolean,
        onToggle: () -> Unit
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onToggle() },
            color = if (isChecked) Color(0xFF1A1A1A) else Color(0xFF121212),
            shape = RoundedCornerShape(12.dp),
            border = if (isChecked) BorderStroke(1.dp, Color(0xFFD4FF33)) else null
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isChecked) Color(0xFFD4FF33) else Color.Transparent)
                            .border(2.dp, if (isChecked) Color(0xFFD4FF33) else Color.Gray, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecked) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(12.dp), tint = Color.Black)
                        }
                    }

                    if (exercise.imageUri != null) {
                        AsyncImage(
                            model = exercise.imageUri,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column {
                        Text(
                            text = exercise.exerciseName,
                            color = if (isChecked) Color.Gray else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textDecoration = if (isChecked)
                                TextDecoration.LineThrough else null
                        )
                        Text(
                            text = getMuscleGroupDisplayName(exercise.muscleGroup),
                            color = if (isChecked) Color.Gray else Color(0xFFD4FF33),
                            fontSize = 11.sp
                        )
                        if (exercise.comment.isNotBlank()) {
                            Text(
                                text = exercise.comment,
                                color = Color.Gray.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.sets, color = Color(0xFFD4FF33), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${exercise.sets}", color = if (isChecked) Color.Gray else Color.White, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.reps, color = Color.Magenta, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${exercise.reps}", color = if (isChecked) Color.Gray else Color.White, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.kg, color = Color.Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("${exercise.exerciseWeight}", color = if (isChecked) Color.Gray else Color.White, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun RestDayView() {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🛋️", fontSize = 80.sp)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = Strings.today,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = Strings.restDay,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }