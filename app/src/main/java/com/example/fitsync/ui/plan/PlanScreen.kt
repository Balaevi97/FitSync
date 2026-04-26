    package com.example.fitsync.ui.plan

    import MealEntry
    import WorkoutViewModel
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.horizontalScroll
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
    import androidx.compose.material.icons.filled.Delete
    import androidx.compose.material.icons.filled.Edit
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
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.SpanStyle
    import androidx.compose.ui.text.buildAnnotatedString
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.withStyle
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.example.fitsync.Header
    import com.example.fitsync.data.db.entry.WorkoutPlanEntry
    import com.example.fitsync.data.model.CatalogViewModel
    import com.example.fitsync.util.Strings
    import kotlin.text.isBlank
    import kotlin.text.toDoubleOrNull

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PlanScreen(
        exercises: SnapshotStateList<WorkoutPlanEntry>,
        nutrition: SnapshotStateList<MealEntry>,
        nutritionViewModel: CatalogViewModel = viewModel(),
        workoutViewModel: WorkoutViewModel = viewModel()
    ) {

        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val context = LocalContext.current

        // 1. ინსტალაციის თარიღის გამოთვლა
        val installDate = remember(context) {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            java.time.Instant.ofEpochMilli(info.firstInstallTime)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        }

        // 2. მიმდინარე ციკლის კვირის გამოთვლა (0 - კვირა A, 1 - კვირა B)
        val currentAutoWeek = remember(installDate) {
            val weeksSinceInstall = java.time.temporal.ChronoUnit.WEEKS.between(installDate, java.time.LocalDate.now())
            (weeksSinceInstall % 2).toInt()
        }

        // State-ები
        var selectedTab by remember { mutableIntStateOf(0) }
        var selectedWeekForPlan by remember { mutableIntStateOf(currentAutoWeek) }

        var showSheet by remember { mutableStateOf(false) }
        var editingExercise by remember { mutableStateOf<WorkoutPlanEntry?>(null) }
        var currentSelectedDay by remember { mutableIntStateOf(0) }

        var showFoodDialog by remember { mutableStateOf(false) }
        var editingMealEntry by remember { mutableStateOf<MealEntry?>(null) }
        var currentSelectedDayForFood by remember { mutableIntStateOf(0) }

        // წაშლის დიალოგის State-ები
        var showDeleteDialog by remember { mutableStateOf(false) }
        var itemToDelete by remember { mutableStateOf<WorkoutPlanEntry?>(null) }


        Scaffold(
            containerColor = Color.Black,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingExercise = WorkoutPlanEntry(
                                exerciseName = "",
                                exerciseWeight = 0.00,
                                sets = 0,
                                reps = 0,
                                muscleGroup = "",
                                date = System.currentTimeMillis(),
                                dayOfWeek = currentSelectedDay,
                                weekIndex = selectedWeekForPlan
                            )
                            showSheet = true
                        } else {
                            editingMealEntry = null
                            showFoodDialog = true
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

                Header(
                    title = Strings.plan,
                    subtitle = Strings.getToday
                )

                PlanTabSwitcher(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

                if (selectedTab == 0) {
                    WeekSelector(
                        selectedWeek = selectedWeekForPlan,
                        onWeekSelected = { selectedWeekForPlan = it }
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    if (selectedTab == 0) {
                        val filteredExercises = exercises.filter { it.weekIndex == selectedWeekForPlan }

                        PlanContent(
                            items = filteredExercises,
                            selectedDay = currentSelectedDay,
                            onDayChange = { currentSelectedDay = it },
                            onEditClick = { exercise ->
                                editingExercise = exercise
                                showSheet = true
                            },
                            getDayIndex = { it.dayOfWeek },
                            itemContent = { exercise, onEdit ->
                                ExerciseItem(
                                    exercise = exercise,
                                    onEdit = onEdit,
                                    onDelete = {
                                        itemToDelete = exercise
                                        showDeleteDialog = true
                                    }
                                )
                            }
                        )
                    } else {
                        NutritionPlanContent(  // ← PlanContent-ის ნაცვლად
                            items = nutrition,
                            selectedDay = currentSelectedDayForFood,
                            onDayChange = { currentSelectedDayForFood = it },
                            onEditClick = { food ->
                                editingMealEntry = food
                                showFoodDialog = true
                            }
                        )
                    }
                }
            }

            // წაშლის დასტურის დიალოგი
            if (showDeleteDialog && itemToDelete != null) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                        itemToDelete = null
                    },
                    containerColor = Color(0xFF1A1A1A),
                    title = {
                        Text(text = "წაშლა", color = Color.White, fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Text(text = Strings.areYouSure, color = Color.Gray)
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                exercises.removeIf { it.id == itemToDelete!!.id }
                                showDeleteDialog = false
                                itemToDelete = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red, // ღილაკის ფონი
                               // contentColor = Color.Red          // ტექსტისა და აიქონის ფერი
                            )
                        ) {
                            Text(Strings.delete, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                itemToDelete = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Gray, // ღილაკის ფონი
                              //  contentColor = Color.Gray          // ტექსტისა და აიქონის ფერი
                            )
                        ) {
                            Text(Strings.cancel, color = Color.White)
                        }
                    }
                )
            }

            // ModalBottomSheet ლოგიკა
            if (showSheet && editingExercise != null) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    sheetState = sheetState,
                    containerColor = Color(0xFF1A1A1A)
                ) {
                    EditExerciseContent(
                        isNew = editingExercise!!.id == 0L,
                        exercise = editingExercise!!,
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
                                dayIndex = updatedEx.dayOfWeek)
                            if (editingExercise!!.id == 0L) {
                                val newExWithId = updatedEx.copy(id = System.currentTimeMillis())
                                exercises.add(newExWithId)
//                                val newExWithId = updatedEx.copy(Id = System.currentTimeMillis())
                               // exercises.add(newExWithId)
//                                workoutViewModel.addWorkouts(newExWithId)
                            } else {
                                val index = exercises.indexOfFirst { it.id == updatedEx.id }
                                if (index != -1) {
                                    exercises[index] = updatedEx
                                }
                            }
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

            // Food Dialog
            if (showFoodDialog) {
                ModalBottomSheet(
                    onDismissRequest = { showFoodDialog = false },
                    containerColor = Color(0xFF1A1A1A)
                ) {
                    FoodInputDialog(
                        existingEntry = editingMealEntry,
                        currentDayIndex = currentSelectedDayForFood,  // ← დაამატე
                        onDismiss = { showFoodDialog = false },
                        onSave = { entry ->
                            if (editingMealEntry == null) nutrition.add(entry)
                            else {
                                val index = nutrition.indexOfFirst { it.id == entry.id }
                                if (index != -1) nutrition[index] = entry
                            }
                            showFoodDialog = false
                        },
                        onDelete = {
                            editingMealEntry?.let { nutritionViewModel.deleteFood(it) }
                            showFoodDialog = false
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun WeekSelector(selectedWeek: Int, onWeekSelected: (Int) -> Unit) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            listOf(Strings.weekA, Strings.weekB).forEachIndexed { index, title ->
                val isSelected = selectedWeek == index
                Text(
                    text = title,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A))
                        .clickable { onWeekSelected(index) }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    color = if (isSelected) Color.Black else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    @Composable
    fun <T> PlanContent(
    items: List<T>,
    selectedDay: Int,
    onDayChange: (Int) -> Unit,
    onEditClick: (T) -> Unit,
    getDayIndex: (T) -> Int,
    itemContent: @Composable (item: T, onEdit: () -> Unit) -> Unit
    ) {

        val filteredItems = items.filter { getDayIndex(it) == selectedDay }

        Column(modifier = Modifier.fillMaxSize()) {
            DayPicker(selectedDay = selectedDay, onDaySelected = onDayChange)

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = Strings.emptyList, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredItems.size) { index ->
                        val item = filteredItems[index]
                        itemContent(item) { onEditClick(item) }
                    }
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
    ) {
        val filteredItems = items.filter { it.dayIndex == selectedDay }

        // დავაჯგუფოთ eatingTime-ის მიხედვით
        val grouped = filteredItems
            .groupBy { it.eatingTime }
            .filter { it.key.isNotBlank() }

        Column(modifier = Modifier.fillMaxSize()) {
            DayPicker(selectedDay = selectedDay, onDaySelected = onDayChange)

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
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    grouped.forEach { (time, entries) ->
                        // ჯგუფის სათაური
                        item {
                            Text(
                                text = time,
                                color = Color(0xFFD4FF33),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                        // ჯგუფის ელემენტები
                        items(entries.size) { index ->
                            FoodItemItem(
                                food = entries[index],
                                onEdit = { onEditClick(entries[index]) }
                            )
                        }
                        // გამყოფი ხაზი ჯგუფებს შორის
                        item {
                            HorizontalDivider(
                                color = Color(0xFF2A2A2A),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                    }
                }

//                if (isFood && calories > 0) {
//                    Spacer(modifier = Modifier.height(8.dp))
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = Strings.foodToTalCalories,
//                            fontFamily = Strings.fontFamily,
//                            color = Color(0xFFD4FF33),
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Bold
//                        )
//                        Text(
//                            text = "${formatValue(calories)} ${Strings.calories}",
//                            color = Color(0xFFD4FF33),
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Bold
//                        )
//                    }
//                }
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
            modifier = Modifier.padding(vertical = 4.dp),
            backgroundContent = {
                SwipeBackground(dismissState)
            }
        ) {
            // შენი ორიგინალი Surface აქ მოდის
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {},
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
                            text = "${exercise.exerciseName} / ${exercise.muscleGroup}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${exercise.sets} ${Strings.sets} • ${exercise.reps} ${Strings.reps} • ${exercise.exerciseWeight} ${Strings.kg}",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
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

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun EditExerciseContent(
        viewModel: CatalogViewModel = viewModel(),
        exercise: WorkoutPlanEntry,
        isNew: Boolean = false,
        onDismiss: () -> Unit,
        onSave: (WorkoutPlanEntry) -> Unit,
        onDelete: () -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }
        val workoutList by viewModel.workoutNames.collectAsState(initial = emptyList())

        // მონაცემების State
        var exerciseName by remember { mutableStateOf(exercise.exerciseName) }
        var actualSets by remember { mutableStateOf(if (exercise.sets == 0) "" else exercise.sets.toString()) }
        var actualReps by remember { mutableStateOf(if (exercise.reps == 0) "" else exercise.reps.toString()) }
        var actualWeight by remember { mutableStateOf(if (exercise.exerciseWeight == 0.0) "" else exercise.exerciseWeight.toString()) }

        // ახალი: კვირის და დღის State
        var selectedWeek by remember { mutableIntStateOf(exercise.weekIndex) }
        var selectedDay by remember { mutableIntStateOf(exercise.dayOfWeek) }

        // Error State-ები
        var nameError by remember { mutableStateOf(false) }
        var setsError by remember { mutableStateOf(false) }
        var repsError by remember { mutableStateOf(false) }
        var weightError by remember { mutableStateOf(false) }

        //val daysOfWeek = listOf("ორშ", "სამ", "ოთხ", "ხუთ", "პარ", "შაბ", "კვი")

        Column(
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 0.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                text = if (isNew) Strings.addWorkout else Strings.editWorkout,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            // --- კვირის არჩევანი ---
            Text(Strings.selectWeek, color = Color.Gray, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Strings.weekA, Strings.weekB).forEachIndexed { index, title ->
                    val isSelected = selectedWeek == index
                    SuggestionChip(
                        onClick = { selectedWeek = index },
                        label = { Text(title) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A),
                            labelColor = if (isSelected) Color.Black else Color.White
                        ),
                        border = null,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // --- დღის არჩევანი ---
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

            // --- ვარჯიშის სახელი (Dropdown) ---
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it; nameError = false },
                    label = { Text(Strings.workoutName) },
                    isError = nameError,
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF1A1A1A))
                ) {
                    workoutList.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.name, color = Color.White) },
                            onClick = {
                                exerciseName = item.name
                                nameError = false
                                expanded = false
                            }
                        )
                    }
                }
            }

            // --- სეტები, რეპები, წონა ---
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = actualSets,
                    onValueChange = { if (it.all { c -> c.isDigit() }) { actualSets = it; setsError = false } },
                    label = { Text(Strings.sets) },
                    isError = setsError,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = actualReps,
                    onValueChange = { if (it.all { c -> c.isDigit() }) { actualReps = it; repsError = false } },
                    label = { Text(Strings.reps) },
                    isError = repsError,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = actualWeight,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' } && it.count { c -> c == '.' } <= 1) { actualWeight = it; weightError = false } },
                    label = { Text(Strings.kg) },
                    isError = weightError,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            Spacer( modifier = Modifier.height(10.dp))

            // --- შენახვის ღილაკი ---
            Button(
                onClick = {
                    nameError = exerciseName.isBlank()
                    setsError = actualSets.isBlank()
                    repsError = actualReps.isBlank()
                    weightError = actualWeight.isBlank()

                    if (!nameError && !setsError && !repsError && !weightError) {
                        // მნიშვნელობების გადაცემა მოდელზე
                        val updatedExercise = exercise.copy(
                            exerciseName = exerciseName,
                            sets = actualSets.toIntOrNull() ?: 0,
                            reps = actualReps.toIntOrNull() ?: 0,
                            exerciseWeight = actualWeight.toDoubleOrNull() ?: 0.0,
                            weekIndex = selectedWeek,
                            dayOfWeek = selectedDay
                        )

                        onSave(updatedExercise)
                    }

                },

                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(Strings.save,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 25.sp,
                    fontFamily = Strings.fontFamily)
            }

            // წაშლის ღილაკი (მხოლოდ რედაქტირებისას)
            if (!isNew) {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.delete, color = Color.Red)
                }
            }
        }
    }


    @Composable
    fun DayPicker(selectedDay: Int, onDaySelected: (Int) -> Unit) {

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
    fun PlanTabSwitcher(selectedTab: Int, onTabSelected: (Int) -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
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

    @Composable
    fun FoodItemItem(
        food: MealEntry,
        onEdit: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable { onEdit() },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(food.foodName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        text = if (food.quantity > 0) {
                            " ${food.quantity} ${Strings.piece}"
                        } else run {
                            "${food.grams} ${Strings.gr}"
                        },
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MacroMiniInfo(Strings.protein, food.protein, Color(0xFFD4FF33))
                        Text(
                            text = (food.protein * 4).toString(),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MacroMiniInfo(Strings.fat, food.fat, Color.Magenta)
                        Text(
                            text = (food.fat * 9).toString(),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MacroMiniInfo(Strings.carbs, food.carbs, Color.Cyan)
                        Text(
                            text = (food.carbs * 4).toString(),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun MacroMiniInfo(label: String, value: Double, color: Color) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("${value.toInt()}", color = Color.White, fontSize = 12.sp)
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
        var quantity by remember { mutableStateOf(existingEntry?.quantity?.toString() ?: "") }
        var grams by remember { mutableStateOf(existingEntry?.grams?.toString() ?: "") }
        var protein by remember { mutableStateOf(existingEntry?.protein?.toString() ?: "") }
        var fat by remember { mutableStateOf(existingEntry?.fat?.toString() ?: "") }
        var carbs by remember { mutableStateOf(existingEntry?.carbs?.toString() ?: "") }

        var productNameError by remember { mutableStateOf(false) }
        var eatingTimeError by remember { mutableStateOf(false) }
        var measurementError by remember { mutableStateOf(false) }

        var timeExpanded by remember { mutableStateOf(false) }
        var selectedTime by remember { mutableStateOf(existingEntry?.eatingTime ?: "") }

        // რედაქტირებისას baseProduct-ს ვპოულობთ სახელით
        var baseProduct by remember {
            mutableStateOf(
                if (existingEntry != null)
                    foodList.find { it.name == existingEntry.foodName }
                else null
            )
        }

        // baseProduct-ის პოვნა რედაქტირებისას (foodList-ი async-ად იტვირთება)
        LaunchedEffect(foodList, existingEntry) {
            if (existingEntry != null && baseProduct == null) {
                baseProduct = foodList.find { it.name == existingEntry.foodName }
            }
        }

        // გრამი თუ რაოდენობა უნდა მივუთითოთ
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

                    // 1. პროდუქტის არჩევა
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { },
                            label = {
                                Text(buildAnnotatedString {
                                    append(Strings.nutritionProductName)
                                    withStyle(style = SpanStyle(color = Color.Red)) { append(" *") }
                                })
                            },
                            isError = productNameError,
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color(0xFF1A1A1A))
                        ) {
                            foodList.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.name, color = Color.White) },
                                    onClick = {
                                        name = item.name
                                        baseProduct = item
                                        productNameError = false
                                        // გრამი და რაოდენობა ავტომატურად არ შეივსოს
                                        grams = ""
                                        quantity = ""
                                        // macro-ები default მნიშვნელობებით
                                        protein = "%.1f".format(item.protein)
                                        fat = "%.1f".format(item.fat)
                                        carbs = "%.1f".format(item.carbs)
                                        expanded = false
                                    }
                                )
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
                            Strings.timeOfDay.forEach { item ->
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
                        // გრამი
                        OutlinedTextField(
                            value = grams,
                            onValueChange = {
                                grams = it
                                measurementError = false
                                updateMacros(it, quantity)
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
                            // enabled: გრამი ჩართულია თუ useGrams ან baseProduct null-ია
                            enabled = useGrams,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                disabledTextColor = Color.Gray,
                                disabledLabelColor = Color.Gray
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )

                        // რაოდენობა
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = {
                                quantity = it
                                measurementError = false
                                updateMacros(grams, it)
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
                            // enabled: რაოდენობა ჩართულია მხოლოდ useQuantity-ზე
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

                    // 4. მაკროები (readOnly)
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
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(Strings.cancel, color = Color.Black, fontSize = 12.sp, maxLines = 1)
                    }

                    if (existingEntry != null && existingEntry.id.toLong() != 0L) {
                        Button(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(100.dp)
                        ) {
                            Text(Strings.delete, color = Color.White, fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = {
                            productNameError = name.isBlank()
                            eatingTimeError = selectedTime.isBlank()
                            measurementError = (useGrams && grams.isBlank()) ||
                                    (useQuantity && quantity.isBlank())

                            if (!productNameError && !eatingTimeError && !measurementError) {
                                val entry = MealEntry(
                                    id = existingEntry?.id ?: 0,
                                    dayIndex = existingEntry?.dayIndex ?: currentDayIndex,  // ← შეცვალე
                                    foodName = name,
                                    eatingTime = selectedTime,
                                    quantity = quantity.toIntOrNull() ?: 0,
                                    grams = grams.toDoubleOrNull() ?: 0.0,
                                    protein = protein.toDoubleOrNull() ?: 0.0,
                                    fat = fat.toDoubleOrNull() ?: 0.0,
                                    carbs = carbs.toDoubleOrNull() ?: 0.0
                                )
                                onSave(entry)
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(Strings.save, color = Color.Black, fontSize = 12.sp, maxLines = 1)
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
            enabled = false,  // ← enabled=false უფრო надежно-ა readOnly-ზე
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.White,
                disabledLabelColor = Color.Gray,
                disabledBorderColor = Color(0xFF555555)
            )
        )
    }