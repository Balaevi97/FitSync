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
    import com.example.fitsync.ui.components.Header

    import java.time.LocalDate
    import androidx.compose.animation.core.Animatable
    import androidx.compose.animation.core.LinearEasing
    import androidx.compose.animation.core.Spring
    import androidx.compose.animation.core.spring
    import androidx.compose.animation.core.tween
    import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.lazy.itemsIndexed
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
    import androidx.compose.ui.geometry.Offset
    import androidx.compose.ui.geometry.Size
    import androidx.compose.ui.graphics.drawscope.rotate
    import androidx.compose.ui.graphics.graphicsLayer
    import androidx.compose.ui.input.pointer.pointerInput
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.layout.onSizeChanged
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.text.style.TextDecoration
    import androidx.compose.ui.zIndex
    import androidx.lifecycle.viewmodel.compose.viewModel
    import coil.compose.AsyncImage
    import com.example.fitsync.data.db.entry.MealEntry
    import com.example.fitsync.data.db.entry.WorkoutPlanEntry
    import com.example.fitsync.ui.components.FullImageDialog
    import com.example.fitsync.ui.plan.WorkoutViewModel
    import com.example.fitsync.util.Strings
    import com.example.fitsync.util.Strings.getMuscleGroupDisplayName
    import com.example.fitsync.util.WeekUtils
    import com.example.fitsync.util.NutritionConfig
    import kotlinx.coroutines.delay
    import kotlin.math.roundToInt
    import kotlin.math.sin
    import kotlin.random.Random

    @Composable
    fun TodayScreen(
        allExercises: List<WorkoutPlanEntry>,
        allFood: List<MealEntry>,
        workoutViewModel: WorkoutViewModel = viewModel()
    ) {
        val today = remember { LocalDate.now() }
        val todayIndex = today.dayOfWeek.value - 1
        val usedWeekIndices = remember(allExercises) { allExercises.map { it.weekIndex }.distinct() }
        val currentWeekIndex = remember(usedWeekIndices) { WeekUtils.currentWeekIndex(usedWeekIndices) }
        val todayExercises = allExercises.filter { it.dayOfWeek == todayIndex && it.weekIndex == currentWeekIndex }

        val context = LocalContext.current
        val sharedPref = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

        // "Workout Day / Rest Day" რეჯიმისთვის: კვირაში დაგეგმილი ვარჯიშის დღეების რაოდენობა vs სამიზნე
        val nutritionMode = NutritionConfig.getMode(sharedPref)
        val actualWorkoutDays = allExercises
            .filter { it.weekIndex == currentWeekIndex }
            .map { it.dayOfWeek }
            .distinct()
            .size
        val targetWorkoutDays = NutritionConfig.getTargetWorkoutDays(sharedPref)
        val isWorkoutDayToday = NutritionConfig.isWorkoutDay(actualWorkoutDays, targetWorkoutDays, todayExercises.isNotEmpty())

        val todayFood = if (nutritionMode == NutritionConfig.MODE_WORKOUT_REST) {
            val category = if (isWorkoutDayToday) NutritionConfig.WORKOUT_DAY_INDEX else NutritionConfig.REST_DAY_INDEX
            allFood.filter { it.dayIndex == category }
        } else {
            allFood.filter { it.dayIndex == todayIndex }
        }

        val dayLogs by workoutViewModel.getLogsForDate(today)
            .collectAsState(initial = emptyList())

        LaunchedEffect(todayExercises) {
            if (todayExercises.isNotEmpty()) {
                workoutViewModel.initDayLogs(todayExercises, today)
            }
        }

        val relevantLogs = dayLogs.filter { log -> todayExercises.any { it.exerciseName == log.exerciseName } }
        val completedCount = relevantLogs.count { it.isCompleted }
        val progress = if (todayExercises.isEmpty()) 0f
        else completedCount.toFloat() / todayExercises.size.toFloat()

        var selectedTab by remember { mutableIntStateOf(0) }

        // ვარჯიშების მორგებული თანმიმდევრობა (drag-and-drop), შენახული SharedPreferences-ში
        val orderKey = "exercise_order_${currentWeekIndex}_$todayIndex"

        var orderedExercises by remember(todayExercises, orderKey) {
            val storedOrder = sharedPref.getString(orderKey, null)
                ?.split(",")
                ?.mapNotNull { it.toLongOrNull() }
                ?: emptyList()
            val ordered = storedOrder.mapNotNull { id -> todayExercises.find { it.id == id } } +
                todayExercises.filter { ex -> ex.id !in storedOrder }
            mutableStateOf(ordered)
        }

        // წარმატების ანიმაცია, როცა ყველა ვარჯიში მონიშნულია
        var showCelebration by remember { mutableStateOf(false) }
        var celebrationShown by remember { mutableStateOf(false) }

        LaunchedEffect(progress, dayLogs.size) {
            if (progress >= 1f && dayLogs.isNotEmpty()) {
                if (!celebrationShown) {
                    showCelebration = true
                    celebrationShown = true
                }
            } else {
                celebrationShown = false
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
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
                        var draggedIndex by remember { mutableStateOf(-1) }
                        var dragOffsetY by remember { mutableStateOf(0f) }
                        var itemHeightPx by remember { mutableStateOf(0) }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            itemsIndexed(orderedExercises, key = { _, item -> item.id }) { index, exercise ->
                                val log = dayLogs.find { it.exerciseName == exercise.exerciseName }
                                val isDragging = index == draggedIndex
                                var wasDragged by remember { mutableStateOf(false) }
                                Box(
                                    modifier = Modifier
                                        .zIndex(if (isDragging) 1f else 0f)
                                        .graphicsLayer {
                                            translationY = if (isDragging) dragOffsetY else 0f
                                            scaleX = if (isDragging) 1.02f else 1f
                                            scaleY = if (isDragging) 1.02f else 1f
                                            shadowElevation = if (isDragging) 8f else 0f
                                        }
                                        .onSizeChanged { itemHeightPx = it.height }
                                ) {
                                    TodayExerciseItem(
                                        exercise = exercise,
                                        isChecked = log?.isCompleted ?: false,
                                        onToggle = {
                                            if (wasDragged) {
                                                wasDragged = false
                                            } else {
                                                workoutViewModel.toggleCompletion(
                                                    exercise.exerciseName,
                                                    today,
                                                    log?.isCompleted ?: false
                                                )
                                            }
                                        },
                                        dragModifier = Modifier.pointerInput(exercise.id) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    draggedIndex = index
                                                    wasDragged = false
                                                },
                                                onDragEnd = {
                                                    draggedIndex = -1
                                                    dragOffsetY = 0f
                                                    sharedPref.edit()
                                                        .putString(
                                                            orderKey,
                                                            orderedExercises.joinToString(",") { it.id.toString() }
                                                        )
                                                        .apply()
                                                },
                                                onDragCancel = {
                                                    draggedIndex = -1
                                                    dragOffsetY = 0f
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    wasDragged = true
                                                    dragOffsetY += dragAmount.y
                                                    if (itemHeightPx > 0) {
                                                        val moveBy = (dragOffsetY / itemHeightPx).roundToInt()
                                                        val targetIndex = (draggedIndex + moveBy)
                                                            .coerceIn(0, orderedExercises.size - 1)
                                                        if (targetIndex != draggedIndex) {
                                                            orderedExercises = orderedExercises.toMutableList().apply {
                                                                add(targetIndex, removeAt(draggedIndex))
                                                            }
                                                            dragOffsetY -= (targetIndex - draggedIndex) * itemHeightPx
                                                            draggedIndex = targetIndex
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    )
                                }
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
                            .toList()
                            .sortedBy { (time, _) -> Strings.timeOfDay.indexOf(time).let { if (it < 0) Int.MAX_VALUE else it } }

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

        if (showCelebration) {
            CompletionCelebration(onFinished = { showCelebration = false })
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
                        Text(Strings.formatValue(food.protein), color = Color.White, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.fat, color = Color.Magenta, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(Strings.formatValue(food.fat), color = Color.White, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.carbs, color = Color.Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(Strings.formatValue(food.carbs), color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun TodayExerciseItem(
        exercise: WorkoutPlanEntry,
        isChecked: Boolean,
        onToggle: () -> Unit,
        dragModifier: Modifier = Modifier
    ) {
        var showFullImage by remember { mutableStateOf(false) }

        Surface(
            modifier = Modifier.fillMaxWidth().then(dragModifier).clickable { onToggle() },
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
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showFullImage = true },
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
                        Text(Strings.sets, color = Color(0xFFD4FF33), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${exercise.sets}", color = if (isChecked) Color.Gray else Color.White, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.reps, color = Color.Magenta, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${exercise.reps}", color = if (isChecked) Color.Gray else Color.White, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(Strings.kg, color = Color.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${exercise.exerciseWeight}", color = if (isChecked) Color.Gray else Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        if (showFullImage && exercise.imageUri != null) {
            FullImageDialog(imageUri = exercise.imageUri, onDismiss = { showFullImage = false })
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

    @Composable
    fun CompletionCelebration(onFinished: () -> Unit) {
        val alpha = remember { Animatable(0f) }
        val scale = remember { Animatable(0f) }

        LaunchedEffect(Unit) {
            alpha.animateTo(1f, animationSpec = tween(250))
            scale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            delay(1600)
            alpha.animateTo(0f, animationSpec = tween(300))
            onFinished()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(10f)
                .background(Color.Black.copy(alpha = 0.6f * alpha.value)),
            contentAlignment = Alignment.Center
        ) {
            ConfettiOverlay(alpha = alpha.value)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                }
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD4FF33)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(56.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = Strings.allExercisesDone,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = Strings.fontFamily,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    }

    private data class ConfettiParticle(
        val x: Float,
        val startDelay: Float,
        val speed: Float,
        val size: Float,
        val color: Color,
        val rotationSpeed: Float
    )

    @Composable
    fun ConfettiOverlay(alpha: Float) {
        val particles = remember {
            List(40) {
                ConfettiParticle(
                    x = Random.nextFloat(),
                    startDelay = Random.nextFloat() * 0.3f,
                    speed = 0.7f + Random.nextFloat() * 0.6f,
                    size = 6f + Random.nextFloat() * 6f,
                    color = listOf(
                        Color(0xFFD4FF33),
                        Color.Cyan,
                        Color.Magenta,
                        Color(0xFF4CAF50),
                        Color.Yellow
                    ).random(),
                    rotationSpeed = (Random.nextFloat() - 0.5f) * 720f
                )
            }
        }
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            progress.animateTo(1f, animationSpec = tween(1800, easing = LinearEasing))
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val t = ((progress.value - p.startDelay) / (1f - p.startDelay)).coerceIn(0f, 1f)
                if (t <= 0f) return@forEach
                val y = t * p.speed * size.height
                val x = (p.x * size.width + sin(t * 10f + p.x * 30f) * 20f).coerceIn(0f, size.width)
                rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha * (1f - t * 0.3f)),
                        topLeft = Offset(x - p.size / 2, y - p.size / 2),
                        size = Size(p.size, p.size)
                    )
                }
            }
        }
    }