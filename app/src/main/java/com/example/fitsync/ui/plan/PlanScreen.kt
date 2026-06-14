    package com.example.fitsync.ui.plan

    import android.content.Context
    import android.widget.Toast
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.horizontalScroll
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.LazyRow
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.lazy.itemsIndexed
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Add
    import androidx.compose.material.icons.filled.Close
    import androidx.compose.material.icons.filled.Delete
    import androidx.compose.material.icons.filled.Edit
    import androidx.compose.material.icons.filled.Search
    import androidx.compose.material3.*
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.collectAsState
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
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.text.SpanStyle
    import androidx.compose.ui.text.buildAnnotatedString
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.text.withStyle
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import coil.compose.AsyncImage
    import com.example.fitsync.ui.components.Header
    import com.example.fitsync.ui.components.FullImageDialog
    import com.example.fitsync.data.db.entry.WorkoutPlanEntry
    import com.example.fitsync.ui.catalog.CatalogViewModel
    import com.example.fitsync.util.Strings
    import kotlin.text.isBlank
    import kotlin.text.toDoubleOrNull
    import androidx.compose.ui.platform.LocalContext
    import com.example.fitsync.data.db.entry.MealEntry
    import com.example.fitsync.util.Strings.formatValue
    import com.example.fitsync.util.Strings.getMuscleGroupDisplayName
    import com.example.fitsync.util.LanguageConfig
    import com.example.fitsync.util.WeekUtils
    import com.example.fitsync.util.NutritionConfig
    import androidx.compose.foundation.gestures.detectTapGestures
    import androidx.compose.ui.input.pointer.pointerInput
    import kotlinx.coroutines.withTimeoutOrNull

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PlanScreen(
        exercises: SnapshotStateList<WorkoutPlanEntry>,
        nutrition: SnapshotStateList<MealEntry>,
        workoutViewModel: WorkoutViewModel = viewModel(),
        catalogViewModel: CatalogViewModel = viewModel()
    ) {
        val context = LocalContext.current
        val sharedPref = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

        val todayDayOfWeek = remember { WeekUtils.todayDayOfWeek() }

        var selectedTab by remember { mutableIntStateOf(0) }
        var selectedWeekIndex by remember { mutableIntStateOf(0) }
        var weekIndexInitialized by remember { mutableStateOf(false) }
        var currentSelectedDay by remember { mutableIntStateOf(todayDayOfWeek) }
        var currentSelectedDayForFood by remember { mutableIntStateOf(todayDayOfWeek) }

        var showSheet by remember { mutableStateOf(false) }
        var editingExercise by remember { mutableStateOf<WorkoutPlanEntry?>(null) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        var showFoodDialog by remember { mutableStateOf(false) }
        var editingMealEntry by remember { mutableStateOf<MealEntry?>(null) }

        var showNutritionModeChoice by remember { mutableStateOf(false) }
        var nutritionMode by remember { mutableStateOf(NutritionConfig.getMode(sharedPref)) }
        var showDeleteNutritionConfirm by remember { mutableStateOf(false) }

        var showDeleteDialog by remember { mutableStateOf(false) }
        var itemToDelete by remember { mutableStateOf<WorkoutPlanEntry?>(null) }

        var showDeleteFoodDialog by remember { mutableStateOf(false) }
        var foodToDelete by remember { mutableStateOf<MealEntry?>(null) }

        val weeks = Strings.weeks
        val filteredExercises = exercises.filter { it.weekIndex == selectedWeekIndex }
        val usedWeekIndices = exercises.map { it.weekIndex }.distinct().sorted()

        // დღევანდელი ვარჯიშები (Today ტაბისთვის)
        val currentWeekIndex = remember(usedWeekIndices) { WeekUtils.currentWeekIndex(usedWeekIndices) }
        val todayExercises = exercises.filter { it.dayOfWeek == todayDayOfWeek && it.weekIndex == currentWeekIndex }

        // "Workout Day / Rest Day" რეჯიმისთვის: კვირაში დაგეგმილი ვარჯიშის დღეების რაოდენობა vs სამიზნე
        val actualWorkoutDays = exercises
            .filter { it.weekIndex == currentWeekIndex }
            .map { it.dayOfWeek }
            .distinct()
            .size
        val targetWorkoutDays = NutritionConfig.getTargetWorkoutDays(sharedPref)
        val isWorkoutDayToday = NutritionConfig.isWorkoutDay(actualWorkoutDays, targetWorkoutDays, todayExercises.isNotEmpty())

        LaunchedEffect(nutritionMode) {
            currentSelectedDayForFood = if (nutritionMode == NutritionConfig.MODE_WORKOUT_REST) {
                if (isWorkoutDayToday) NutritionConfig.WORKOUT_DAY_INDEX else NutritionConfig.REST_DAY_INDEX
            } else {
                todayDayOfWeek
            }
        }

        Scaffold(
            containerColor = Color.Black,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingExercise = WorkoutPlanEntry(
                                exerciseName = "",
                                exerciseWeight = 0.0,
                                sets = 0,
                                reps = 0,
                                muscleGroup = "",
                                date = System.currentTimeMillis(),
                                dayOfWeek = currentSelectedDay,
                                weekIndex = selectedWeekIndex,
                                comment = "",
                                imageUri = null
                            )
                            showSheet = true
                        } else {
                            if (nutrition.isEmpty()) {
                                showNutritionModeChoice = true
                            } else {
                                editingMealEntry = null
                                showFoodDialog = true
                            }
                        }
                    },
                    containerColor = Color(0xFFD4FF33),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(0.dp)
                    .padding(horizontal = 8.dp)
            ) {
                LaunchedEffect(usedWeekIndices) {
                    if (usedWeekIndices.isNotEmpty()) {
                        if (!weekIndexInitialized) {
                            selectedWeekIndex = WeekUtils.currentWeekIndex(usedWeekIndices)
                            weekIndexInitialized = true
                        } else if (selectedWeekIndex !in usedWeekIndices) {
                            selectedWeekIndex = usedWeekIndices.first()
                        }
                    }
                }

                Header(title = Strings.plan, subtitle = Strings.getToday)
                PlanTabSwitcher(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

                if (selectedTab == 0 && usedWeekIndices.size > 1) {
                    WeekSelector(
                        weeks = weeks,
                        usedWeekIndices = usedWeekIndices,
                        selectedWeekIndex = selectedWeekIndex,
                        onWeekSelected = { selectedWeekIndex = it }
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (selectedTab == 0) {
                        GroupedExerciseContent(
                            items = filteredExercises,
                            selectedDay = currentSelectedDay,
                            onDayChange = { currentSelectedDay = it },
                            onEditClick = { exercise ->
                                editingExercise = exercise
                                showSheet = true
                            },
                            onDeleteClick = { exercise ->
                                itemToDelete = exercise
                                showDeleteDialog = true
                            }
                        )
                    } else {
                        NutritionPlanContent(
                            items = nutrition,
                            selectedDay = currentSelectedDayForFood,
                            onDayChange = { currentSelectedDayForFood = it },
                            onEditClick = { food ->
                                editingMealEntry = food
                                showFoodDialog = true
                            },
                            onDeleteClick = { food ->
                                foodToDelete = food
                                showDeleteFoodDialog = true
                            },
                            todayExercises = todayExercises,
                            sharedPref = sharedPref,
                            nutritionMode = nutritionMode,
                            onDeleteAllClick = { showDeleteNutritionConfirm = true }
                        )
                    }
                }
            }

            // ვარჯიშის წაშლის დიალოგი
            if (showDeleteDialog && itemToDelete != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false; itemToDelete = null },
                    containerColor = Color(0xFF1A1A1A),
                    title = { Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold) },
                    text = { Text(Strings.areYouSure, color = Color.Gray) },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showDeleteDialog = false; itemToDelete = null },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3C)),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.cancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                            Button(
                                onClick = {
                                    itemToDelete?.let { workoutViewModel.deleteExercise(it) }
                                    showDeleteDialog = false
                                    itemToDelete = null
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                        }
                    }
                )
            }

            // საკვების წაშლის დიალოგი
            if (showDeleteFoodDialog && foodToDelete != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteFoodDialog = false; foodToDelete = null },
                    containerColor = Color(0xFF1A1A1A),
                    title = { Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold) },
                    text = { Text(Strings.areYouSure, color = Color.Gray) },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showDeleteFoodDialog = false; foodToDelete = null },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3C)),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.cancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                            Button(
                                onClick = {
                                    foodToDelete?.let { catalogViewModel.deleteFood(it) }
                                    showDeleteFoodDialog = false
                                    foodToDelete = null
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                        }
                    }
                )
            }

            // ვარჯიშის რედაქტირება
            if (showSheet && editingExercise != null) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    sheetState = sheetState,
                    containerColor = Color(0xFF1A1A1A)
                ) {
                    EditExerciseContent(
                        isNew = editingExercise!!.id == 0L,
                        exercise = editingExercise!!,
                        weeks = weeks,
                        selectedWeekIndex = selectedWeekIndex,
                        existingExercises = exercises,
                        onDismiss = { showSheet = false },
                        onSave = { updatedEx ->
                            workoutViewModel.addWorkouts(
                                existing = if (editingExercise!!.id == 0L) null else editingExercise,
                                date = updatedEx.date,
                                weekIndex = updatedEx.weekIndex,
                                exerciseName = updatedEx.exerciseName,
                                actualWeight = updatedEx.exerciseWeight,
                                actualSets = updatedEx.sets,
                                actualReps = updatedEx.reps,
                                muscleGroup = updatedEx.muscleGroup,
                                comment = updatedEx.comment,
                                imageUri = updatedEx.imageUri,
                                dayIndex = updatedEx.dayOfWeek
                            )
                            showSheet = false
                            editingExercise = null
                        },
                        onDelete = {
                            itemToDelete = editingExercise
                            showDeleteDialog = true
                            showSheet = false
                        }
                    )
                }
            }

            // საკვების დამატება/რედაქტირება
            if (showFoodDialog) {
                ModalBottomSheet(
                    onDismissRequest = { showFoodDialog = false },
                    containerColor = Color(0xFF1A1A1A)
                ) {
                    FoodInputDialog(
                        existingEntry = editingMealEntry,
                        currentDayIndex = currentSelectedDayForFood,
                        onDismiss = { showFoodDialog = false },
                        onSave = { entry ->
                            if (editingMealEntry == null) catalogViewModel.addFood(entry)
                            else catalogViewModel.updateFood(entry)
                            showFoodDialog = false
                        },
                        onDelete = {
                            editingMealEntry?.let { catalogViewModel.deleteFood(it) }
                            showFoodDialog = false
                        }
                    )
                }
            }

            // კვების გეგმის სრულად წაშლის დიალოგი (გრძელი დაჭერა სელექტორზე)
            if (showDeleteNutritionConfirm) {
                AlertDialog(
                    onDismissRequest = { showDeleteNutritionConfirm = false },
                    containerColor = Color(0xFF1A1A1A),
                    title = { Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold) },
                    text = { Text(Strings.areYouSure, color = Color.Gray) },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showDeleteNutritionConfirm = false },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3C)),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.cancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                            Button(
                                onClick = {
                                    catalogViewModel.deleteAllFood()
                                    showDeleteNutritionConfirm = false
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                        }
                    }
                )
            }

            // კვების გეგმის ორგანიზების მეთოდის არჩევა (პირველი დამატებისას)
            if (showNutritionModeChoice) {
                NutritionModeChoiceDialog(
                    onDismiss = { showNutritionModeChoice = false },
                    onSelect = { mode, targetDays ->
                        NutritionConfig.setMode(sharedPref, mode)
                        if (mode == NutritionConfig.MODE_WORKOUT_REST) {
                            NutritionConfig.setTargetWorkoutDays(sharedPref, targetDays)
                        }
                        nutritionMode = mode
                        showNutritionModeChoice = false
                        editingMealEntry = null
                        showFoodDialog = true
                    }
                )
            }
        }
    }

    // კვების გეგმის ორგანიზების მეთოდის არჩევის დიალოგი
    @Composable
    fun NutritionModeChoiceDialog(
        onDismiss: () -> Unit,
        onSelect: (mode: String, targetWorkoutDays: Int) -> Unit
    ) {
        var showTargetInput by remember { mutableStateOf(false) }
        var targetWorkoutDaysText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF1A1A1A),
            title = {
                Text(Strings.nutritionOrganizeTitle, color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                if (!showTargetInput) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSelect(NutritionConfig.MODE_BY_DAY, 0) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(Strings.byDayMethod, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showTargetInput = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(Strings.workoutRestMethod, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(Strings.targetWorkoutDaysLabel, color = Color.Gray, fontSize = 13.sp)
                        OutlinedTextField(
                            value = targetWorkoutDaysText,
                            onValueChange = { if (it.all { c -> c.isDigit() }) targetWorkoutDaysText = it },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                }
            },
            confirmButton = {
                if (showTargetInput) {
                    Button(
                        onClick = {
                            onSelect(NutritionConfig.MODE_WORKOUT_REST, targetWorkoutDaysText.toIntOrNull() ?: 0)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(Strings.confirm, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(Strings.cancel, color = Color.Gray)
                }
            }
        )
    }

    // კვირის სელექტორი
    @Composable
    fun WeekSelector(
        weeks: List<String>,
        usedWeekIndices: List<Int>, // ← მხოლოდ გამოყენებული
        selectedWeekIndex: Int,
        onWeekSelected: (Int) -> Unit
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(usedWeekIndices) { index ->
                val isSelected = index == selectedWeekIndex
                Text(
                    text = weeks.getOrElse(index) { "კვირა ${index + 1}" },
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A))
                        .clickable { onWeekSelected(index) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    color = if (isSelected) Color.Black else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // კუნთის ჯგუფით დაჯგუფებული ვარჯიშების სია
    @Composable
    fun GroupedExerciseContent(
        items: List<WorkoutPlanEntry>,
        selectedDay: Int,
        onDayChange: (Int) -> Unit,
        onEditClick: (WorkoutPlanEntry) -> Unit,
        onDeleteClick: (WorkoutPlanEntry) -> Unit
    ) {
        val filteredItems = items.filter { it.dayOfWeek == selectedDay }
        val grouped = filteredItems.groupBy { getMuscleGroupDisplayName(it.muscleGroup) }

        Column(modifier = Modifier.fillMaxSize()) {
            DayPicker(selectedDay = selectedDay, onDaySelected = onDayChange)

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(Strings.emptyList, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    grouped.forEach { (group, exercises) ->
                        item {
                            Text(
                                text = group.ifBlank { "—" },
                                color = Color(0xFFD4FF33),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }

                        items(exercises, key = { it.id }) { exercise ->
                            ExerciseItem(
                                exercise = exercise,
                                onEdit = { onEditClick(exercise) },
                                onDelete = { onDeleteClick(exercise) }
                            )
                        }
                        item {
                            HorizontalDivider(
                                color = Color(0xFF2A2A2A),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // EditExerciseContent განახლებული
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun EditExerciseContent(
        viewModel: CatalogViewModel = viewModel(),
        exercise: WorkoutPlanEntry,
        isNew: Boolean = false,
        weeks: List<String>,
        selectedWeekIndex: Int,
        existingExercises: List<WorkoutPlanEntry>,
        onDismiss: () -> Unit,
        onSave: (WorkoutPlanEntry) -> Unit,
        onDelete: () -> Unit
    ) {
        val context = LocalContext.current
        var expanded by remember { mutableStateOf(false) }
        val workoutList by viewModel.workoutNames.collectAsState(initial = emptyList())

        var exerciseName by remember { mutableStateOf(exercise.exerciseName) }
        var muscleGroup by remember { mutableStateOf(exercise.muscleGroup) }
        var actualSets by remember { mutableStateOf(if (exercise.sets == 0) "" else exercise.sets.toString()) }
        var actualReps by remember { mutableStateOf(if (exercise.reps == 0) "" else exercise.reps.toString()) }
        var actualWeight by remember { mutableStateOf(if (exercise.exerciseWeight == 0.0) "" else exercise.exerciseWeight.toString()) }
        var comment by remember { mutableStateOf(exercise.comment) }
        var imageUri by remember { mutableStateOf(exercise.imageUri) }


        var selectedWeek by remember { mutableIntStateOf(exercise.weekIndex.takeIf { it != 0 } ?: selectedWeekIndex) }
        var selectedDay by remember { mutableIntStateOf(exercise.dayOfWeek) }

        var nameError by remember { mutableStateOf(false) }
        var setsError by remember { mutableStateOf(false) }
        var repsError by remember { mutableStateOf(false) }
        var weightError by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isNew) Strings.addWorkout else Strings.editWorkout,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            // კვირის არჩევანი — იმალება თუ 1 კვირაა
            if (weeks.size > 1) {
                Text(Strings.selectWeek, color = Color.Gray, fontSize = 14.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    weeks.forEachIndexed { index, week ->
                        val isSelected = selectedWeek == index
                        SuggestionChip(
                            onClick = { selectedWeek = index },
                            label = { Text(week) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A),
                                labelColor = if (isSelected) Color.Black else Color.White
                            ),
                            border = null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // დღის არჩევანი
            Text(Strings.selectDay, color = Color.Gray, fontSize = 14.sp)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Strings.dayOfWeek.forEachIndexed { index, day ->
                    val isSelected = selectedDay == index
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedDay = index },
                        label = { Text(day) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFD4FF33),
                            selectedLabelColor = Color.Black,
                            labelColor = Color.White,
                            containerColor = Color(0xFF1A1A1A)
                        ),
                        border = null
                    )
                }
            }

            // ვარჯიშის სახელი — searchable dropdown
            val filteredWorkouts = remember(workoutList, exerciseName) {
                if (exerciseName.isBlank()) workoutList
                else workoutList.filter { it.name.contains(exerciseName, ignoreCase = true) }
            }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it; expanded = true; nameError = false },
                    label = { Text(Strings.workoutName) },
                    isError = nameError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    trailingIcon = {
                        if (exerciseName.isNotEmpty()) {
                            IconButton(onClick = { exerciseName = ""; muscleGroup = ""; expanded = false }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                            }
                        } else {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                if (filteredWorkouts.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color(0xFF1A1A1A))
                    ) {
                        val grouped = filteredWorkouts.groupBy { getMuscleGroupDisplayName(it.muscleGroup) }
                        grouped.forEach { (group, items) ->
                            if (group.isNotBlank()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = group,
                                            color = Color(0xFFD4FF33),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    onClick = {},
                                    enabled = false
                                )
                                HorizontalDivider(color = Color(0xFF2A2A2A))
                            }
                            items.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.name, color = Color.White) },
                                    onClick = {
                                        exerciseName = item.name
                                        muscleGroup = item.muscleGroup
                                        imageUri = item.imageUri
                                        comment = item.comment
                                        nameError = false
                                        expanded = false
                                    },
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // კუნთის ჯგუფი (read-only)
            OutlinedTextField(
                value = getMuscleGroupDisplayName(muscleGroup),
                onValueChange = {},
                label = { Text(Strings.muscleGroupLabel, color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.White,
                    disabledLabelColor = Color.Gray,
                    disabledBorderColor = Color(0xFF555555)
                )
            )

            // სეტები, რეპები, წონა
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = actualSets,
                    onValueChange = { if (it.all { c -> c.isDigit() }) { actualSets = it; setsError = false } },
                    label = { Text(Strings.sets) },
                    isError = setsError,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = actualReps,
                    onValueChange = { if (it.all { c -> c.isDigit() }) { actualReps = it; repsError = false } },
                    label = { Text(Strings.reps) },
                    isError = repsError,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = actualWeight,
                    onValueChange = {
                        if (it.all { c -> c.isDigit() || c == '.' } && it.count { c -> c == '.' } <= 1) {
                            actualWeight = it; weightError = false
                        }
                    },
                    label = { Text(Strings.kg) },
                    isError = weightError,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isNew) {
                    Button(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f).height(50.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Text(
                            Strings.delete,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = Strings.fontFamily
                        )
                    }
                }

                Button(
                    onClick = {
                        nameError = exerciseName.isBlank()
                        setsError = actualSets.isBlank()
                        repsError = actualReps.isBlank()
                        weightError = actualWeight.isBlank()

                        if (!nameError && !setsError && !repsError && !weightError) {
                            val isDuplicate = existingExercises.any {
                                it.id != exercise.id &&
                                    it.weekIndex == selectedWeek &&
                                    it.dayOfWeek == selectedDay &&
                                    it.exerciseName.equals(exerciseName, ignoreCase = true)
                            }

                            if (isDuplicate) {
                                Toast.makeText(context, Strings.exerciseAlreadyExists, Toast.LENGTH_SHORT).show()
                            } else {
                                onSave(
                                    exercise.copy(
                                        exerciseName = exerciseName,
                                        sets = actualSets.toIntOrNull() ?: 0,
                                        reps = actualReps.toIntOrNull() ?: 0,
                                        exerciseWeight = actualWeight.toDoubleOrNull() ?: 0.0,
                                        weekIndex = selectedWeek,
                                        dayOfWeek = selectedDay,
                                        muscleGroup = muscleGroup,
                                        comment = comment,       // ← დაამატე
                                        imageUri = imageUri      // ← დაამატე
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(
                        Strings.save,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = Strings.fontFamily
                    )
                }
            }
        }
    }


    // ახალი Composable დაამატე:
    @Composable
    fun NutritionPlanContent(
        items: List<MealEntry>,
        selectedDay: Int,
        onDayChange: (Int) -> Unit,
        onEditClick: (MealEntry) -> Unit,
        onDeleteClick: (MealEntry) -> Unit,
        todayExercises: List<WorkoutPlanEntry> = emptyList(),
        sharedPref: android.content.SharedPreferences? = null,
        nutritionMode: String = NutritionConfig.MODE_BY_DAY,
        onDeleteAllClick: () -> Unit = {}
    ) {
        val filteredItems = items.filter { it.dayIndex == selectedDay }

        val grouped = filteredItems
            .groupBy { entry ->
                val index = entry.eatingTime.toIntOrNull()
                if (index != null && index >= 0 && index < Strings.timeOfDay.size) {
                    Strings.timeOfDay[index]
                } else entry.eatingTime
            }
            .filter { it.key.isNotBlank() }
            .toList()
            .sortedBy { (time, _) -> Strings.timeOfDay.indexOf(time).let { if (it < 0) Int.MAX_VALUE else it } }

        val totalCalories = filteredItems.sumOf { it.totalCalories }
        val totalProtein = filteredItems.sumOf { it.protein }
        val totalFat = filteredItems.sumOf { it.fat }
        val totalCarbs = filteredItems.sumOf { it.carbs }

        // სამიზნე კალორიები SharedPreferences-დან: "Workout Day / Rest Day" რეჯიმში
        // ირჩევა WorkoutRestPicker-ში მონიშნული კატეგორიის მიხედვით (workoutDayLabel -> target_workout,
        // restDayLabel -> target_rest), სხვა შემთხვევაში - დღევანდელი ვარჯიშის არსებობით
        val hasWorkout = if (nutritionMode == NutritionConfig.MODE_WORKOUT_REST) {
            selectedDay == NutritionConfig.WORKOUT_DAY_INDEX
        } else {
            todayExercises.isNotEmpty()
        }
        val targetCalories = sharedPref?.let {
            val key = if (hasWorkout) "target_workout" else "target_rest"
            it.getString(key, "0")?.toDoubleOrNull()?.toInt() ?: 0
        } ?: 0

        val caloriesColor = when {
            targetCalories <= 0 -> Color.White
            totalCalories > targetCalories -> Color.Red
            else -> Color(0xFF4CAF50)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            if (items.isNotEmpty()) {
                if (nutritionMode == NutritionConfig.MODE_WORKOUT_REST) {
                    WorkoutRestPicker(selectedCategory = selectedDay, onCategorySelected = onDayChange, onLongPress = onDeleteAllClick)
                } else {
                    DayPicker(selectedDay = selectedDay, onDaySelected = onDayChange, onLongPress = onDeleteAllClick)
                }
            }

            if (grouped.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = Strings.emptyList, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 2.dp)
                ) {
                    grouped.forEach { (time, entries) ->
                        item {
                            Text(
                                text = time,
                                color = Color(0xFFD4FF33),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                        items(entries, key = { it.id }) { food ->
                            FoodItemItem(
                                food = food,
                                onEdit = { onEditClick(food) },
                                onDelete = { onDeleteClick(food) }
                            )
                        }
                        item {
                            HorizontalDivider(
                                color = Color(0xFF2A2A2A),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // ჯამური კალორიები და მაკროები — ქვედა ბოლოში
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MacroMiniInfo(Strings.totalMacroLabels[0], totalProtein, Color(0xFFD4FF33))
                    MacroMiniInfo(Strings.totalMacroLabels[1], totalFat, Color.Magenta)
                    MacroMiniInfo(Strings.totalMacroLabels[2], totalCarbs, Color.Cyan)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            Strings.foodToTalCalories,
                            color = Color.Yellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = formatValue(totalCalories),
                                color = caloriesColor,
                                fontSize = 16.sp
                            )
                            if (targetCalories > 0) {
                                Text(
                                    text = " / $targetCalories",
                                    color = Color.Gray,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ExerciseItem(
        exercise: WorkoutPlanEntry,
        onEdit: () -> Unit,
        onDelete: () -> Unit,
    ) {
        var showFullImage by remember { mutableStateOf(false) }

        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.EndToStart -> {
                        // მარცხნივ გადასვა - წაშლა
                        onDelete()
                        false // false რომ ელემენტი ეგრევე არ გაქრეს ეკრანიდან ვიზუალურად, სანამ ბაზა არ წაშლის
                    }
                    SwipeToDismissBoxValue.StartToEnd -> {
                        onEdit()
                        // მარჯვნივ გადასვა - რედაქტირება

                        false
                    }
                    else -> false
                }
            }
        )

        SwipeToDismissBox(
            state = dismissState,
            modifier = Modifier.padding(vertical = 0.dp),
            backgroundContent = {
                SwipeBackground(dismissState)
            }
        ) {
            // შენი ორიგინალი Surface აქ მოდის
            Surface(
                modifier = Modifier.fillMaxWidth().clickable {},
                color = Color(0xFF121212),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // მარცხენა: სურათი + სახელი + კომენტარი
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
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
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (exercise.comment.isNotBlank()) {
                                Text(
                                    text = exercise.comment,
                                    color = Color.Gray.copy(alpha = 0.7f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    // მარჯვენა: მისვლა / გამეორება / წონა
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Strings.sets, color = Color(0xFFD4FF33), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${exercise.sets}", color = Color.White, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Strings.reps, color = Color.Magenta, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${exercise.reps}", color = Color.White, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(Strings.kg, color = Color.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${exercise.exerciseWeight}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (showFullImage && exercise.imageUri != null) {
            FullImageDialog(imageUri = exercise.imageUri, onDismiss = { showFullImage = false })
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SwipeBackground(dismissState: SwipeToDismissBoxState) {
        val direction = dismissState.dismissDirection
        val color = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Color(0xFFD4FF33) // რედაქტირება (მწვანე/ყვითელი)
            SwipeToDismissBoxValue.EndToStart -> Color.Red // წაშლა
            else -> Color.Transparent
        }

        val alignment = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
            SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
            else -> Alignment.Center
        }

        val icon = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Edit
            SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
            else -> null
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(color)
                .padding(horizontal = 20.dp),
            contentAlignment = alignment
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (direction == SwipeToDismissBoxValue.StartToEnd) Color.Black else Color.White
                )
            }
        }
    }


    // ჩვეულებრივი დაჭერა + 3 წამის გრძელი დაჭერის ჯესტი
    fun Modifier.clickableWithLongPress(onClick: () -> Unit, onLongPress: () -> Unit): Modifier =
        this.pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    val released = withTimeoutOrNull(3000L) { tryAwaitRelease() }
                    if (released == null) {
                        onLongPress()
                    }
                },
                onTap = { onClick() }
            )
        }

    @Composable
    fun DayPicker(selectedDay: Int, onDaySelected: (Int) -> Unit, onLongPress: () -> Unit = {}) {

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(Strings.dayOfWeek) { index, day ->
                val isSelected = selectedDay == index

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A))
                        .clickableWithLongPress(
                            onClick = { onDaySelected(index) },
                            onLongPress = onLongPress
                        )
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

    // ვარჯიშის დღე / დასვენების დღე სელექტორი
    @Composable
    fun WorkoutRestPicker(selectedCategory: Int, onCategorySelected: (Int) -> Unit, onLongPress: () -> Unit = {}) {
        val options = listOf(
            NutritionConfig.WORKOUT_DAY_INDEX to Strings.workoutDayLabel,
            NutritionConfig.REST_DAY_INDEX to Strings.restDayLabel
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (index, label) ->
                val isSelected = selectedCategory == index

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A))
                        .clickableWithLongPress(
                            onClick = { onCategorySelected(index) },
                            onLongPress = onLongPress
                        )
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.Black else Color.Gray,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    @Composable
    fun PlanTabSwitcher(selectedTab: Int, onTabSelected: (Int) -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(43.dp)
                .background(Color(0xFF1A1A1A), RoundedCornerShape(100.dp))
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
                            RoundedCornerShape(100.dp)
                        )
                        .clickable { onTabSelected(index) },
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
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun FoodItemItem(
        food: MealEntry,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ) {
        var showFullImage by remember { mutableStateOf(false) }

        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.EndToStart -> { onDelete(); false }
                    SwipeToDismissBoxValue.StartToEnd -> { onEdit(); false }
                    else -> false
                }
            }
        )

        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                val direction = dismissState.dismissDirection
                val color = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Color(0xFFD4FF33)
                    SwipeToDismissBoxValue.EndToStart -> Color.Red
                    else -> Color.Transparent
                }
                val alignment = if (direction == SwipeToDismissBoxValue.StartToEnd)
                    Alignment.CenterStart else Alignment.CenterEnd
                val icon = if (direction == SwipeToDismissBoxValue.StartToEnd)
                    Icons.Default.Edit else Icons.Default.Delete

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(color)
                        .padding(horizontal = 20.dp),
                    contentAlignment = alignment
                ) {
                    if (direction != SwipeToDismissBoxValue.Settled) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (direction == SwipeToDismissBoxValue.StartToEnd)
                                Color.Black else Color.White
                        )
                    }
                }
            }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 0.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // ფოტო — კლიკზე სრულ ზომაში
                            if (food.imageUri != null) {
                                AsyncImage(
                                    model = food.imageUri,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { showFullImage = true },
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Column {
                                Text(
                                    food.foodName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (food.quantity > 0) "${food.quantity} ${Strings.piece}"
                                    else "${food.grams} ${Strings.gr}",
                                    color = Color.Gray,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MacroMiniInfo(Strings.protein, food.protein, Color(0xFFD4FF33), Modifier.width(44.dp))
                            MacroMiniInfo(Strings.fat, food.fat, Color.Magenta, Modifier.width(44.dp))
                            MacroMiniInfo(Strings.carbs, food.carbs, Color.Cyan, Modifier.width(44.dp))
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = Color(0xFF2A2A2A)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.macrosCalories,
                            color = Color.Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                formatValue(food.protein * 4),
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(44.dp)
                            )
                            Text(
                                formatValue(food.fat * 9),
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(44.dp)
                            )
                            Text(
                                formatValue(food.carbs * 4),
                                color = Color.White,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(44.dp)
                            )
                        }
                    }
                }
            }
        }

        // ფოტოს სრული ზომა
        if (showFullImage && food.imageUri != null) {
            FullImageDialog(imageUri = food.imageUri, onDismiss = { showFullImage = false })
        }
    }

    @Composable
    fun MacroMiniInfo(label: String, value: Double, color: Color, modifier: Modifier = Modifier) {
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(formatValue(value), color = Color.White, fontSize = 16.sp)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun FoodInputDialog(
        viewModel: CatalogViewModel = viewModel(),
        existingEntry: MealEntry?,
        currentDayIndex: Int = 0,
        onDismiss: () -> Unit,
        onSave: (MealEntry) -> Unit,
        onDelete: () -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }
        val foodList by viewModel.foodNames.collectAsState(initial = emptyList())

        var name by remember { mutableStateOf(existingEntry?.foodName ?: "") }
        var quantity by remember { mutableStateOf(existingEntry?.quantity?.takeIf { it > 0 }?.toString() ?: "") }
        var grams by remember { mutableStateOf(existingEntry?.grams?.takeIf { it > 0 }?.toString() ?: "") }
        var protein by remember { mutableStateOf(existingEntry?.protein?.toString() ?: "") }
        var fat by remember { mutableStateOf(existingEntry?.fat?.toString() ?: "") }
        var carbs by remember { mutableStateOf(existingEntry?.carbs?.toString() ?: "") }
        var imageUri by remember { mutableStateOf(existingEntry?.imageUri) }

        var productNameError by remember { mutableStateOf(false) }
        var eatingTimeError by remember { mutableStateOf(false) }
        var measurementError by remember { mutableStateOf(false) }

        var timeExpanded by remember { mutableStateOf(false) }

        // eatingTime index-დან ენის მიხედვით სახელის გადაყვანა
        var selectedTime by remember {
            mutableStateOf(
                existingEntry?.eatingTime?.toIntOrNull()?.let {
                    Strings.timeOfDay.getOrNull(it)
                } ?: existingEntry?.eatingTime ?: ""
            )
        }

        // ენის შეცვლისას selectedTime განახლება
        LaunchedEffect(LanguageConfig.currentLanguage) {
            val index = existingEntry?.eatingTime?.toIntOrNull()
            if (index != null) {
                selectedTime = Strings.timeOfDay.getOrNull(index) ?: selectedTime
            }
        }

        var baseProduct by remember {
            mutableStateOf(
                if (existingEntry != null)
                    foodList.find { it.name == existingEntry.foodName }
                else null
            )
        }

        LaunchedEffect(foodList, existingEntry) {
            if (existingEntry != null && baseProduct == null) {
                baseProduct = foodList.find { it.name == existingEntry.foodName }
                // macro-ები არ განახლდეს — ბაზის მონაცემები დარჩეს
            }
        }

        val useGrams = baseProduct?.let { it.weight > 0 } ?: true
        val useQuantity = baseProduct?.let { it.weight <= 0 && it.quantity > 0 } ?: false

        fun updateMacros(inputGrams: String, inputQuantity: String) {
            val base = baseProduct ?: return
            val g = inputGrams.toDoubleOrNull() ?: 0.0
            val q = inputQuantity.toIntOrNull() ?: 0

            if (base.weight > 0 && g > 0) {
                protein = "%.1f".format((base.protein / base.weight) * g)
                fat = "%.1f".format((base.fat / base.weight) * g)
                carbs = "%.1f".format((base.carbs / base.weight) * g)
            } else if (base.quantity > 0 && q > 0) {
                protein = "%.1f".format((base.protein / base.quantity) * q)
                fat = "%.1f".format((base.fat / base.quantity) * q)
                carbs = "%.1f".format((base.carbs / base.quantity) * q)
            }
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF1C1C1E),
            title = {
                Column {
                    Text(
                        text = Strings.nutritionEdit,
                        color = Color.White,
                        fontFamily = Strings.fontFamily,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(style = SpanStyle(color = Color.Red)) { append("* ") }
                            withStyle(style = SpanStyle(color = Color.White)) { append(Strings.required) }
                        },
                        fontFamily = Strings.fontFamily,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    // 1. პროდუქტის არჩევა — searchable
                    val filteredFoods = remember(foodList, name) {
                        if (name.isBlank()) foodList
                        else foodList.filter { it.name.contains(name, ignoreCase = true) }
                    }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; expanded = true; productNameError = false },
                            label = {
                                Text(buildAnnotatedString {
                                    append(Strings.nutritionProductName)
                                    withStyle(style = SpanStyle(color = Color.Red)) { append(" *") }
                                })
                            },
                            isError = productNameError,
                            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                            trailingIcon = {
                                if (name.isNotEmpty()) {
                                    IconButton(onClick = { name = ""; baseProduct = null; expanded = false }) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                                    }
                                } else {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        if (filteredFoods.isNotEmpty()) {
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(Color(0xFF1A1A1A))
                            ) {
                                filteredFoods.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item.name, color = Color.White) },
                                        onClick = {
                                            name = item.name
                                            baseProduct = item
                                            imageUri = item.imageUri
                                            productNameError = false
                                            grams = ""
                                            quantity = ""
                                            protein = "%.1f".format(item.protein)
                                            fat = "%.1f".format(item.fat)
                                            carbs = "%.1f".format(item.carbs)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 2. კვების დრო
                    ExposedDropdownMenuBox(
                        expanded = timeExpanded,
                        onExpandedChange = { timeExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedTime,
                            onValueChange = { selectedTime = it; eatingTimeError = false },
                            label = {
                                Text(buildAnnotatedString {
                                    append(Strings.eatingTime)
                                    withStyle(style = SpanStyle(color = Color.Red)) { append(" *") }
                                })
                            },
                            isError = eatingTimeError,
                            modifier = Modifier.fillMaxWidth().menuAnchor(
                                type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                enabled = true
                            ),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = timeExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            readOnly = true
                        )
                        ExposedDropdownMenu(
                            expanded = timeExpanded,
                            onDismissRequest = { timeExpanded = false },
                            modifier = Modifier.background(Color(0xFF1A1A1A))
                        ) {
                            Strings.timeOfDay.forEachIndexed { index, item ->
                                DropdownMenuItem(
                                    text = { Text(item, color = Color.White) },
                                    onClick = {
                                        selectedTime = item
                                        eatingTimeError = false
                                        timeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 3. გრამი და რაოდენობა
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grams,
                            onValueChange = {
                                grams = it
                                measurementError = false
                                if (baseProduct != null) updateMacros(it, quantity)
                            },
                            label = {
                                Text(buildAnnotatedString {
                                    append(Strings.grams)
                                    if (useGrams) {
                                        withStyle(style = SpanStyle(color = Color.Red)) { append(" *") }
                                    }
                                })
                            },
                            isError = measurementError && useGrams,
                            modifier = Modifier.weight(1f),
                            enabled = useGrams,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.Gray,
                                disabledLabelColor = Color.Gray
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )

                        OutlinedTextField(
                            value = quantity,
                            onValueChange = {
                                quantity = it
                                measurementError = false
                                if (baseProduct != null) updateMacros(grams, it)
                            },
                            label = {
                                Text(buildAnnotatedString {
                                    append(Strings.quantity)
                                    if (useQuantity) {
                                        withStyle(style = SpanStyle(color = Color.Red)) { append(" *") }
                                    }
                                })
                            },
                            isError = measurementError && useQuantity,
                            modifier = Modifier.weight(1f),
                            enabled = useQuantity,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.Gray,
                                disabledLabelColor = Color.Gray
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    // 4. მაკროები
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        MacroField(label = Strings.protein, value = protein, modifier = Modifier.weight(1f))
                        MacroField(label = Strings.fat, value = fat, modifier = Modifier.weight(1f))
                        MacroField(label = Strings.carbs, value = carbs, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (existingEntry != null && existingEntry.id.toLong() != 0L) {
                        Button(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f).height(50.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                        }
                    }

                    Button(
                        onClick = {
                            productNameError = name.isBlank()
                            eatingTimeError = selectedTime.isBlank()
                            measurementError = (useGrams && grams.isBlank()) ||
                                    (useQuantity && quantity.isBlank())

                            if (!productNameError && !eatingTimeError && !measurementError) {
                                // index შენახვა
                                val timeIndex = Strings.timeOfDay.indexOf(selectedTime)
                                    .takeIf { it >= 0 } ?: 0

                                val totalCal = (protein.toDoubleOrNull() ?: 0.0) * 4 +
                                        (fat.toDoubleOrNull() ?: 0.0) * 9 +
                                        (carbs.toDoubleOrNull() ?: 0.0) * 4

                                val entry = MealEntry(
                                    id = existingEntry?.id ?: 0,
                                    dayIndex = existingEntry?.dayIndex ?: currentDayIndex,
                                    foodName = name,
                                    eatingTime = timeIndex.toString(),
                                    quantity = quantity.toIntOrNull() ?: 0,
                                    grams = grams.toDoubleOrNull() ?: 0.0,
                                    protein = protein.toDoubleOrNull() ?: 0.0,
                                    fat = fat.toDoubleOrNull() ?: 0.0,
                                    carbs = carbs.toDoubleOrNull() ?: 0.0,
                                    imageUri = imageUri,
                                    totalCalories = totalCal
                                )
                                onSave(entry)
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Text(Strings.save, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                    }
                }
            }
        )
    }

    @Composable
    fun MacroField(label: String, value: String, modifier: Modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = { },
            label = { Text(label, style = MaterialTheme.typography.bodySmall) },
            modifier = modifier,
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.White,
                disabledLabelColor = Color.Gray,
                disabledBorderColor = Color(0xFF555555)
            )
        )
    }