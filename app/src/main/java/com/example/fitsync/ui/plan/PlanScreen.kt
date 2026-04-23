    package com.example.fitsync.ui.plan

    import FoodEntry
    import NutritionViewModel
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
    import androidx.compose.ui.text.SpanStyle
    import androidx.compose.ui.text.buildAnnotatedString
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.withStyle
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.example.fitsync.Header
    import com.example.fitsync.data.model.WorkoutEntry
    import kotlin.text.isBlank
    import kotlin.text.toDoubleOrNull

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PlanScreen(
        exercises: SnapshotStateList<WorkoutEntry>,
        nutrition: SnapshotStateList<FoodEntry>,
        nutritionViewModel: NutritionViewModel = viewModel()
    ) {
        var selectedTab by remember { mutableIntStateOf(0) }
        var showSheet by remember { mutableStateOf(false) }
        var editingExercise by remember { mutableStateOf<WorkoutEntry?>(null) }
        var currentSelectedDay by remember { mutableIntStateOf(0) }

        var showFoodDialog by remember { mutableStateOf(false) }
        var editingFoodEntry by remember { mutableStateOf<FoodEntry?>(null) }
        var currentSelectedDayForFood by remember { mutableIntStateOf(0) }

        Scaffold(
            containerColor = Color.Black,
            floatingActionButton = {
                Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.End
            ) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingExercise = WorkoutEntry(exerciseName = "", actualWeight = 0.00, actualSets = 0, actualReps = 0, muscleGroup = "",
                                                date = System.currentTimeMillis(), dayIndex = currentSelectedDay, isCompleted = false)
                            showSheet = true
                        } else {
                            editingFoodEntry = null
                            showFoodDialog = true
                        }
                    },
                    containerColor = Color(0xFFD4FF33),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                }
            }
            }
        ) { padding ->
            Column(modifier = Modifier.padding(horizontal = 5.dp)) {

                Header(
                    title = Strings.plan,
                    subtitle = Strings.getToday
                )

                PlanTabSwitcher(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                if (selectedTab == 0) {

                    PlanContent(
                        items = exercises,
                        selectedDay = currentSelectedDay,
                        onDayChange = { currentSelectedDay = it },
                        onEditClick = { exercise ->
                            editingExercise = exercise
                            showSheet = true
                        },
                        getDayIndex = { it.dayIndex },
                        itemContent = { exercise, onEdit ->
                            ExerciseItem(exercise = exercise, onEditClick = onEdit)
                        }
                    )
                } else {
                    // კვებისთვის
                    PlanContent(
                        items = nutrition,
                        selectedDay = currentSelectedDayForFood,
                        onDayChange = { currentSelectedDayForFood = it },
                        onEditClick = { food ->
                            editingFoodEntry = food
                            showFoodDialog = true
                        },
                        getDayIndex = { it.dayIndex },
                        itemContent = { food, onEdit ->
                            FoodItemItem(food = food, onEdit = onEdit)
                        }
                    )
                }
            }

            if (showSheet && editingExercise != null) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    containerColor = Color(0xFF1A1A1A)
                ) {
                    EditExerciseContent(
                        isNew = editingExercise!!.Id == 0L,
                        exercise = editingExercise!!,
                        onDismiss = { showSheet = false },
                        onSave = {
                            if (editingExercise!!.Id == 0L) {
                                val newEx = editingExercise!!.copy(
                                    Id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                                        .toLong()
                                )
                                exercises.add(newEx)
                            } else {
                                val index = exercises.indexOfFirst { it.Id == editingExercise!!.Id }
                                if (index != -1) {
                                    exercises[index] = editingExercise!!.copy()
                                }
                                if (index != -1) exercises[index] = editingExercise!!.copy()
                            }
                            showSheet = false
                            editingExercise = null
                        },
                        onDelete = {
                            exercises.removeIf { it.Id == editingExercise!!.Id }
                            showSheet = false
                        }
                    )
                }
            }

            if (showFoodDialog) {
                ModalBottomSheet(
                    onDismissRequest = { showFoodDialog = false },
                    containerColor = Color(0xFF1A1A1A)
                ) {
                    FoodInputDialog(
                        existingEntry = editingFoodEntry,
                        onDismiss = { showFoodDialog = false },
                        onSave = { entry ->
                            if (editingFoodEntry == null) {
                                nutrition.add(entry)
                            } else {
                                val index = nutrition.indexOfFirst { it.id == entry.id }

                                if (index != -1) {
                                    nutrition[index] = entry
                                }
                            }
                            showFoodDialog = false
                        },
                        onDelete = {
                            editingFoodEntry?.let { nutritionViewModel.deleteFood(it) }
                            showFoodDialog = false
                        }
                    )
                }
            }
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

    @Composable
    fun WorkoutPlanContent(exercises: List<WorkoutEntry>, selectedDay: Int, onDayChange: (Int) -> Unit, onEditClick: (WorkoutEntry) -> Unit) {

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
    fun NutritionPlanContent(nutrition: List<FoodEntry>, selectedDay: Int,  onDayChange: (Int) -> Unit, onEditClick: (FoodEntry) -> Unit) {

        val filteredFood = nutrition.filter { it.dayIndex == selectedDay }

        Column(modifier = Modifier.fillMaxSize()) {
            DayPicker(selectedDay = selectedDay, onDaySelected = { onDayChange(it) })

            if (filteredFood.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(Strings.emptyList, color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredFood.size) { index ->
                        FoodItemItem(food = filteredFood[index], onEdit = { onEditClick(filteredFood[index]) })
                    }
                }
            }
        }
    }

    @Composable
    fun ExerciseItem(exercise: WorkoutEntry, onEditClick: () -> Unit) {
        Surface(
            modifier = Modifier.fillMaxWidth()
                        .clickable{ onEditClick() },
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
                        text = "${exercise.actualSets} " + Strings.sets + " • ${exercise.actualSets} " + Strings.reps + "  ${exercise.actualWeight} " + Strings.kg,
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

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun EditExerciseContent(
        viewModel: NutritionViewModel = viewModel(),
        exercise: WorkoutEntry,
        isNew: Boolean = false,
        onDismiss: () -> Unit,
        onSave: () -> Unit,
        onDelete: () -> Unit
    ) {
        var expanded by remember { mutableStateOf(false) }
        val workoutList by viewModel.workoutNames.collectAsState(initial = emptyList())

        var exerciseName by remember { mutableStateOf(exercise.exerciseName) }
        var actualSets by remember { mutableStateOf(if (exercise.actualSets == 0) "" else exercise.actualSets.toString()) }
        var actualReps by remember { mutableStateOf(if (exercise.actualReps == 0) "" else exercise.actualReps.toString()) }
        var actualWeight by remember { mutableStateOf(if (exercise.actualWeight == 0.0) "" else exercise.actualWeight.toString()) }
        var nameError by remember { mutableStateOf(false) }
        var setsError by remember { mutableStateOf(false) }
        var repsError by remember { mutableStateOf(false) }
        var weightError by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(if (isNew) Strings.addWorkout else Strings.editWorkout, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it
                        nameError = false },
                    label = { Text(Strings.workoutName) },
                    isError = nameError,
                    supportingText = {
                        if (nameError) Text(Strings.nameError, color = Color.Red)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        ),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    readOnly = true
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = actualSets,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) actualSets = newValue
                        setsError = false
                    },
                    label = { Text(Strings.sets) },
                    isError = setsError,
                    supportingText = {
                        if (setsError) Text(Strings.nameError, color = Color.Red)
                    },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = actualReps,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() }) actualReps = newValue
                        repsError = false
                    },
                    label = { Text(Strings.reps) },
                    isError = repsError,
                    supportingText = {
                        if (repsError) Text(Strings.nameError, color = Color.Red)
                    },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = actualWeight,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() || it == '.' } && newValue.count { it == '.' } <= 1) {
                            actualWeight = newValue
                        }
                        weightError = false
                    },
                    label = { Text(Strings.kg) },
                    isError = weightError,
                    supportingText = {
                        if (weightError) Text(Strings.nameError, color = Color.Red)
                    },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            Button(
                onClick = {
                    nameError = exerciseName.isBlank()
                    setsError = actualSets.isBlank()
                    repsError = actualReps.isBlank()
                    weightError = actualWeight.isBlank()

                    if (!nameError && !setsError && !repsError && !weightError) {
                        exercise.exerciseName = exerciseName
                        exercise.actualSets = actualSets.toIntOrNull() ?: 0
                        exercise.actualReps = actualReps.toIntOrNull() ?: 0
                        exercise.actualWeight = actualWeight.toDoubleOrNull() ?: 0.0
                        onSave()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                shape = RoundedCornerShape(12.dp)
            )  {
                Text(Strings.save, color = Color.Black, fontWeight = FontWeight.Bold)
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
        food: FoodEntry,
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
                        text = if (food.quantity > 0) " ${food.quantity} ${Strings.piece} | ${food.grams} ${Strings.gr}"
                        else "${food.grams} ${Strings.gr}",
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
        viewModel: NutritionViewModel = viewModel(),
        existingEntry: FoodEntry?,
        onDismiss: () -> Unit,
        onSave: (FoodEntry) -> Unit,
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
        var gramsError by remember { mutableStateOf(false) }
        var proteinError by remember { mutableStateOf(false) }
        var fatError by remember { mutableStateOf(false) }
        var carbsError by remember { mutableStateOf(false) }

        var timeExpanded by remember { mutableStateOf(false) }
        var selectedTime by remember { mutableStateOf(existingEntry?.eatingTime ?: "") }


        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF1C1C1E),
            title = { Column {
                Text(
                    text = Strings.nutritionEdit,
                    color = Color.White,
                    fontFamily = Strings.fontFamily,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = Color.Red)) {
                            append("* ")
                        }
                        withStyle(style = SpanStyle(color = Color.White)) {
                            append(Strings.required)
                        }
                    },
                    fontFamily = Strings.fontFamily,
                    style = MaterialTheme.typography.bodySmall
                )
            }
                    },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it
                                productNameError = false },
                            label = {
                                Text(
                                    text = buildAnnotatedString {
                                        append(Strings.nutritionProductName)
                                        withStyle(style = SpanStyle(color = Color.Red)) {
                                            append(" *")
                                        }
                                    }
                                )
                            },
                            isError = productNameError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(
                                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                    enabled = true
                                ),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            readOnly = true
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
                                        productNameError = false
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = timeExpanded,
                        onExpandedChange = { timeExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedTime,
                            onValueChange = { selectedTime = it
                                eatingTimeError = false },
                            label = {
                                Text(
                                    text = buildAnnotatedString {
                                        append(Strings.eatingTime)
                                        withStyle(style = SpanStyle(color = Color.Red)) {
                                            append(" *")
                                        }
                                    }
                                )
                            },
                            isError = eatingTimeError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(  value = quantity,
                                            onValueChange = { quantity = it },
                                            label = { Text(Strings.quantity, style = MaterialTheme.typography.bodySmall) },
                                            modifier = Modifier.weight(1f))
                        OutlinedTextField(  value = grams,
                                            onValueChange = { grams = it
                                                            gramsError = false },
                                            label = {
                                                Text(
                                                    style = MaterialTheme.typography.bodySmall,
                                                    text = buildAnnotatedString {
                                                        append(Strings.grams)
                                                        withStyle(style = SpanStyle(color = Color.Red)) {
                                                            append(" *")
                                                        }
                                                    }
                                                )
                                            },
                                            isError = gramsError,
                                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(  value = protein,
                                            onValueChange = { protein = it
                                                            proteinError = false},
                                            label = {
                                                Text(
                                                    style = MaterialTheme.typography.bodySmall,
                                                    text = buildAnnotatedString {
                                                        append(Strings.protein)
                                                        withStyle(style = SpanStyle(color = Color.Red)) {
                                                            append(" *")
                                                        }
                                                    }
                                                )
                                            },
                                            isError = proteinError,
                                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(  value = fat,
                                            onValueChange = { fat = it
                                                            fatError = false},
                                            label = {
                                                Text(
                                                    style = MaterialTheme.typography.bodySmall,
                                                    text = buildAnnotatedString {
                                                        append(Strings.fat)
                                                        withStyle(style = SpanStyle(color = Color.Red)) {
                                                            append(" *")
                                                        }
                                                    }
                                                )
                                            },
                                            isError = fatError,
                                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number
                            )                    )
                        OutlinedTextField(  value = carbs,
                                            onValueChange = { carbs = it
                                                            carbsError = false},
                                            label = {
                                                Text(
                                                    style = MaterialTheme.typography.bodySmall,
                                                    text = buildAnnotatedString {
                                                        append(Strings.carbs)
                                                        withStyle(style = SpanStyle(color = Color.Red)) {
                                                            append(" *")
                                                        }
                                                    }
                                                )
                                            },
                                            isError = carbsError,
                                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)                    )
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
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(Strings.cancel, color = Color.Black, fontSize = 12.sp, maxLines = 1)
                    }

                    if (existingEntry != null && existingEntry.id.toLong() != 0L) {
                        Button(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(100.dp)
                        ) {
                            Text(Strings.delete, color = Color.White, fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = {
                            productNameError = name.isBlank()
                            gramsError = grams.isBlank()
                            eatingTimeError = selectedTime.isBlank()
                            proteinError = protein.isBlank()
                            fatError = fat.isBlank()
                            carbsError = carbs.isBlank()

                            if (!productNameError && !eatingTimeError && !gramsError &&
                                !proteinError && !fatError && !carbsError) {

                                val entry = FoodEntry(
                                    id = 0,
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
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33)),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(Strings.save, color = Color.Black, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        )
    }