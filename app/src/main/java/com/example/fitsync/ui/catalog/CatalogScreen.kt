    package com.example.fitsync.ui.catalog

    import com.example.fitsync.data.db.entry.WorkoutListEntry
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.PickVisualMediaRequest
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.Canvas
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.animation.AnimatedVisibility
    import androidx.compose.animation.expandVertically
    import androidx.compose.animation.shrinkVertically
    import androidx.compose.foundation.horizontalScroll
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Add
    import androidx.compose.material.icons.filled.AddAPhoto
    import androidx.compose.material.icons.filled.Close
    import androidx.compose.material.icons.filled.Delete
    import androidx.compose.material.icons.filled.Edit
    import androidx.compose.material.icons.filled.Search
    import androidx.compose.material3.*
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableIntStateOf
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.foundation.gestures.detectTapGestures
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.rememberCoroutineScope
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.focus.FocusRequester
    import androidx.compose.ui.focus.focusRequester
    import androidx.compose.ui.input.pointer.pointerInput
    import androidx.compose.ui.platform.LocalFocusManager
    import androidx.compose.ui.text.input.ImeAction
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.geometry.Offset
    import androidx.compose.ui.graphics.StrokeCap
    import androidx.compose.ui.semantics.contentDescription
    import androidx.compose.ui.semantics.semantics
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import coil.compose.AsyncImage
    import com.example.fitsync.ui.components.Header
    import com.example.fitsync.data.db.entry.FoodListEntry
    import com.example.fitsync.ui.plan.WorkoutViewModel
    import com.example.fitsync.util.ImageStorage
    import com.example.fitsync.util.Strings
    import com.example.fitsync.util.Strings.formatValue
    import com.example.fitsync.util.Strings.getMuscleGroupDisplayName
    import kotlinx.coroutines.Dispatchers
    import kotlinx.coroutines.launch
    import kotlinx.coroutines.withContext

    @Composable
    fun CatalogScreen(viewModel: CatalogViewModel = viewModel()) {
        val workoutViewModel: WorkoutViewModel = viewModel()
        var fullScreenImageUri by remember { mutableStateOf<String?>(null) }

        var showDeleteConfirmation by remember { mutableStateOf(false) }
        var itemToDelete by remember { mutableStateOf<Any?>(null) }
        var selectedTab by remember { mutableIntStateOf(0) }
        val foodNames by viewModel.foodNames.collectAsState(initial = emptyList())
        val workoutNames by viewModel.workoutNames.collectAsState(initial = emptyList())

        var searchQuery by remember { mutableStateOf("") }
        var showSearch by remember { mutableStateOf(false) }
        var selectedMuscleGroupFilter by remember { mutableStateOf<String?>(null) }
        var showEditDialog by remember { mutableStateOf(false) }
        var itemToEdit by remember { mutableStateOf<Any?>(null) }

        Scaffold(
            containerColor = Color.Black,
            floatingActionButton = {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) {
                                searchQuery = ""
                                selectedMuscleGroupFilter = null
                            }
                        },
                        containerColor = Color(0xFF2A2A2A),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = null,
                            tint = if (showSearch) Color.Red else Color(0xFFD4FF33)
                        )
                    }
                    FloatingActionButton(
                        onClick = { itemToEdit = null; showEditDialog = true },
                        containerColor = Color(0xFFD4FF33),
                        shape = CircleShape
                    ) { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black) }
                }
            }
        ) { padding ->
            val focusManager = LocalFocusManager.current

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
                    .padding(horizontal = 5.dp)
            ) {
                Header(
                    title = Strings.catalogHead,
                    subtitle = Strings.getToday
                )

                PlanTabSwitcher(selectedTab = selectedTab,
                                onTabSelected = {
                                    selectedTab = it
                                    searchQuery = ""
                                    showSearch = false
                                    selectedMuscleGroupFilter = null
                                    itemToEdit = null
                                }
                )

                AnimatedVisibility(
                    visible = showSearch,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    val focusRequester = remember { FocusRequester() }
                    LaunchedEffect(Unit) { focusRequester.requestFocus() }

                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        CatalogSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = if (selectedTab == 0) Strings.workoutName else Strings.nutritionProductName,
                            focusRequester = focusRequester
                        )

                        if (selectedTab == 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedMuscleGroupFilter == null,
                                    onClick = { selectedMuscleGroupFilter = null },
                                    label = { Text(Strings.allMuscleGroups) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFD4FF33),
                                        selectedLabelColor = Color.Black,
                                        labelColor = Color.White,
                                        containerColor = Color(0xFF1A1A1A)
                                    ),
                                    border = null
                                )
                                Strings.muscleGroup.forEach { muscle ->
                                    val canonical = Strings.toCanonicalMuscleGroup(muscle)
                                    FilterChip(
                                        selected = selectedMuscleGroupFilter == canonical,
                                        onClick = {
                                            selectedMuscleGroupFilter =
                                                if (selectedMuscleGroupFilter == canonical) null else canonical
                                        },
                                        label = { Text(muscle) },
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
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    contentPadding = PaddingValues(top = 0.dp, bottom = 80.dp)
                ) {
                    val filteredWorkouts = workoutNames.filter {
                        it.name.contains(searchQuery, ignoreCase = true) &&
                            (selectedMuscleGroupFilter == null || it.muscleGroup == selectedMuscleGroupFilter)
                    }
                    val filteredFoods = foodNames.filter {
                        it.name.contains(searchQuery, ignoreCase = true)
                    }

                    if (selectedTab == 0) {
                        // ვარჯიში — კუნთის ჯგუფით დაჯგუფება
                        val grouped = filteredWorkouts
                            .groupBy { getMuscleGroupDisplayName(it.muscleGroup) }

                        grouped.forEach { (group, items) ->
                            item {
                                Text(
                                    text = group.ifBlank { "—" },
                                    color = Color(0xFFD4FF33),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                )
                            }
                            items(items, key = { it.hashCode() }) { item ->
                                CatalogItemCard(
                                    name = item.name,
                                    imageUri = item.imageUri,
                                    comment = item.comment,
                                    isFood = false,
                                    onEdit = { itemToEdit = item; showEditDialog = true },
                                    onDelete = { itemToDelete = item; showDeleteConfirmation = true },
                                    onImageClick = { fullScreenImageUri = item.imageUri }
                                )
                            }
                            item {
                                HorizontalDivider(
                                    color = Color(0xFF2A2A2A),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    } else {
                        // საკვები — ჩვეულებრივი სია
                        items(filteredFoods, key = { it.hashCode() }) { item ->
                            CatalogItemCard(
                                name = item.name,
                                imageUri = item.imageUri,
                                protein = item.protein,
                                carbs = item.carbs,
                                fat = item.fat,
                                weight = item.weight,
                                quantity = item.quantity,
                                isFood = true,
                                onEdit = { itemToEdit = item; showEditDialog = true },
                                onDelete = { itemToDelete = item; showDeleteConfirmation = true },
                                onImageClick = { fullScreenImageUri = item.imageUri }
                            )
                        }
                    }
                }
            }

            if (showEditDialog) {
                CatalogEditDialog(
                    existingItem = itemToEdit,
                    selectedTab = selectedTab,
                    onDismiss = { showEditDialog = false
                                itemToEdit = null},
                    onSave = { name, uri, protein, carbs, fat, weight, quantity, comment, muscleGroup ->
                        val cal = protein * 4 + carbs * 4 + fat * 9
                        if (selectedTab == 0) {
                            val oldName = (itemToEdit as? WorkoutListEntry)?.name ?: ""
                            viewModel.saveWorkoutName(itemToEdit as? WorkoutListEntry, name, uri, comment, muscleGroup)
                            workoutViewModel.updateExercisesByName(oldName, name, muscleGroup, comment, uri)
                        } else {
                            viewModel.saveFoodName(
                                itemToEdit as? FoodListEntry,
                                name, uri, protein, carbs, fat,
                                weight, quantity.toInt(), cal
                            )
                        }
                        showEditDialog = false
                        itemToEdit = null
                    }
                )
            }

            if (showDeleteConfirmation) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmation = false },
                    containerColor = Color(0xFF1C1C1E),
                    text = {
                        Text(Strings.areYouSure, color = Color.Gray)
                    },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showDeleteConfirmation = false },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3C)),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(Strings.cancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                            }
                            Button(
                                onClick = {
                                    itemToDelete?.let { item ->
                                        if (item is FoodListEntry) {
                                            viewModel.deleteFoodName(item)
                                        } else if (item is WorkoutListEntry) {
                                            viewModel.deleteWorkoutName(item)
                                            workoutViewModel.deleteExercisesByName(item.name)
                                        }
                                    }
                                    showDeleteConfirmation = false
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
            fullScreenImageUri?.let { uri ->
                AlertDialog(
                    onDismissRequest = { fullScreenImageUri = null },
                    containerColor = Color.Black,
                    text = {
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),
                            contentScale = ContentScale.Fit
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { fullScreenImageUri = null }) {
                            Text(Strings.close, color = Color.White)
                        }
                    }
                )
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
    fun CatalogItemCard(
        name: String,
        imageUri: String?,
        protein: Double = 0.0,
        carbs: Double = 0.0,
        fat: Double = 0.0,
        weight: Double = 0.0,
        quantity: Int = 0,
        muscleGroup: String = "",  // ← დაამატე
        comment: String = "",       // ← დაამატე
        isFood: Boolean,
        onEdit: () -> Unit,
        onDelete: () -> Unit,
        onImageClick: () -> Unit
    ) {
        val calories = protein * 4 + carbs * 4 + fat * 9

        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        onEdit()
                        false
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        onDelete()
                        false
                    }
                    else -> false
                }
            }
        )

        SwipeToDismissBox(
            state = dismissState,
            modifier = Modifier.padding(vertical = 3.dp),
            enableDismissFromStartToEnd = true,
            enableDismissFromEndToStart = true,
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
                        .padding(horizontal = 24.dp),
                    contentAlignment = alignment
                ) {
                    if (direction != SwipeToDismissBoxValue.Settled) {
                        Icon(imageVector = icon, contentDescription = null, tint = Color.Black)
                    }
                }
            },
            content = {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    CatalogItemContent(
                        name = name,
                        imageUri = imageUri,
                        protein = protein,
                        fat = fat,
                        carbs = carbs,
                        weight = weight,
                        quantity = quantity,
                        calories = calories,
                        isFood = isFood,
                        muscleGroup = muscleGroup,
                        comment = comment,
                        onImageClick = onImageClick
                    )
                }
            }
        )
    }

    @Composable
    fun CatalogItemContent(
        name: String,
        imageUri: String?,
        protein: Double,
        fat: Double,
        carbs: Double,
        weight: Double,
        quantity: Int,
        muscleGroup: String ,
        comment: String ,
        calories: Double,
        isFood: Boolean,
        onImageClick: () -> Unit
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // ფოტო
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray)
                            .clickable { onImageClick() }
                    ) {
                        if (imageUri != null) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(30.dp))

                    // სახელი და გაზომვები (pcs/g)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        if (isFood) {
                            val measurementText = buildString {
                                if (quantity > 0) append("$quantity " + Strings.pcs)
                                if (weight > 0 && quantity > 0) append(" | ")
                                if (weight > 0) append("${formatValue(weight)} " + Strings.gr)
                            }
                            if (measurementText.isNotEmpty()) {
                                Text(text = measurementText, color = Color.Gray, fontSize = 13.sp)
                            }
                        } else {
                            // კუნთის ჯგუფი
                            if (muscleGroup.isNotBlank()) {
                                Text(
                                    text = getMuscleGroupDisplayName(muscleGroup),
                                    color = Color(0xFFD4FF33),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // კომენტარი
                            if (comment.isNotBlank()) {
                                Text(
                                    text = comment,
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // მაკროები (P, F, C) - მხოლოდ კვებისთვის
                    if (isFood) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MacroMiniInfo(Strings.protein, protein, Color(0xFFD4FF33))
                            MacroMiniInfo(Strings.fat, fat, Color.Magenta)
                            MacroMiniInfo(Strings.carbs, carbs, Color.Cyan)
                        }
                    }
                }

                // ჯამური კალორიების სექცია - ბრუნდება ქვედა ხაზზე
                if (isFood && calories > 0) {
                    Spacer(modifier = Modifier.height(0.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.foodToTalCalories,
                            fontFamily = Strings.fontFamily,
                            color = Color.Yellow,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${formatValue(calories)} ${Strings.calories}",
                            color = Color(0xFFD4FF33),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CatalogEditDialog(
        existingItem: Any?,
        selectedTab: Int,
        onDismiss: () -> Unit,
        onSave: (String, String?, Double, Double, Double, Double, Double, comment: String, muscleGroup: String) -> Unit
    ) {
        var comment by remember(existingItem) {
            mutableStateOf((existingItem as? WorkoutListEntry)?.comment ?: "")
        }
        var muscleGroupExpanded by remember { mutableStateOf(false) }
        var selectedMuscleGroup by remember(existingItem) {
            mutableStateOf((existingItem as? WorkoutListEntry)?.muscleGroup ?: "")
        }
        var name by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.name else (existingItem as? WorkoutListEntry)?.name ?: "")
        }
        var protein by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.protein.toString() else "")
        }
        var carbs by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.carbs.toString() else "")
        }
        var fat by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.fat.toString() else "")
        }
        var weight by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.weight.toString() else "")
        }
        var quantity by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.quantity.toString() else "")
        }
        var selectedImageUri by remember(existingItem) {
            mutableStateOf(if (existingItem is FoodListEntry) existingItem.imageUri else (existingItem as? WorkoutListEntry)?.imageUri)
        }
        var showDeleteImageConfirm by remember { mutableStateOf(false) }

        var nameError by remember { mutableStateOf(false) }
        var muscleGroupError by remember { mutableStateOf(false) }
        var macroError by remember { mutableStateOf(false) }
        var measurementError by remember { mutableStateOf(false) }

        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        val photoPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
            onResult = { uri ->
                uri?.let { pickedUri ->
                    coroutineScope.launch {
                        val savedPath = withContext(Dispatchers.IO) {
                            ImageStorage.saveImageToInternalStorage(context, pickedUri)
                        }
                        if (savedPath != null) selectedImageUri = savedPath
                    }
                }
            }
        )

        val dialogTitle = if (selectedTab == 0) {
            if (existingItem == null) Strings.addWorkout else Strings.editWorkout
        } else {
            if (existingItem == null) Strings.nutritionAdd else Strings.nutritionEdit
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF1C1C1E),
            title = {
                Text(
                    text = dialogTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ფოტო
                    Box(
                        modifier = Modifier
                            .size(250.dp, 150.dp)
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.DarkGray)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedImageUri != null) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { showDeleteImageConfirm = true },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                            ) {
                                Canvas(modifier = Modifier
                                    .size(18.dp)
                                    .semantics { contentDescription = Strings.delete }
                                ) {
                                    val stroke = 3.dp.toPx()
                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, size.height),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(size.width, 0f),
                                        end = Offset(0f, size.height),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        } else {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.White)
                        }
                    }

                    // სახელი
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; nameError = false },
                        label = { Text("${Strings.name} *") },
                        isError = nameError,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFFD4FF33),
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    // ვარჯიშის ტაბი
                    if (selectedTab == 0) {
                        // კუნთის ჯგუფი
                        ExposedDropdownMenuBox(
                            expanded = muscleGroupExpanded,
                            onExpandedChange = { muscleGroupExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = getMuscleGroupDisplayName(selectedMuscleGroup),
                                onValueChange = { },
                                label = { Text("${Strings.muscleGroupLabel} *") },
                                isError = muscleGroupError,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = muscleGroupExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = muscleGroupExpanded,
                                onDismissRequest = { muscleGroupExpanded = false },
                                modifier = Modifier.background(Color(0xFF1A1A1A))
                            ) {
                                Strings.muscleGroup.forEach { muscle ->
                                    DropdownMenuItem(
                                        text = { Text(muscle, color = Color.White) },
                                        onClick = {
                                            selectedMuscleGroup = Strings.toCanonicalMuscleGroup(muscle)
                                            muscleGroupExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // კომენტარი
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            label = { Text(Strings.comment) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    // კვების ტაბი
                    if (selectedTab == 1) {
                        Text(
                            text = Strings.selectNecessary,
                            color = if (measurementError) Color.Red else Color.Gray,
                            fontSize = 12.sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = weight,
                                onValueChange = { weight = it; measurementError = false },
                                label = { Text(Strings.grams, fontSize = 11.sp) },
                                isError = measurementError,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            OutlinedTextField(
                                value = quantity,
                                onValueChange = { quantity = it; measurementError = false },
                                label = { Text(Strings.quantity, fontSize = 11.sp) },
                                isError = measurementError,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = protein,
                                onValueChange = { protein = it; macroError = false },
                                label = { Text(Strings.protein + " *", fontSize = 11.sp) },
                                isError = macroError,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            OutlinedTextField(
                                value = fat,
                                onValueChange = { fat = it; macroError = false },
                                label = { Text(Strings.fat + " *", fontSize = 11.sp) },
                                isError = macroError,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            OutlinedTextField(
                                value = carbs,
                                onValueChange = { carbs = it; macroError = false },
                                label = { Text(Strings.carbs + " *", fontSize = 11.sp) },
                                isError = macroError,
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val p = protein.replace(",", ".").toDoubleOrNull() ?: 0.0
                            val c = carbs.replace(",", ".").toDoubleOrNull() ?: 0.0
                            val f = fat.replace(",", ".").toDoubleOrNull() ?: 0.0
                            val w = weight.replace(",", ".").toDoubleOrNull() ?: 0.0
                            val q = quantity.replace(",", ".").toDoubleOrNull() ?: 0.0

                            nameError = name.isBlank()

                            val isValid = if (selectedTab == 0) {
                                // ვარჯიში
                                muscleGroupError = selectedMuscleGroup.isBlank()
                                !nameError && !muscleGroupError
                            } else {
                                // საკვები
                                macroError = protein.isBlank() || carbs.isBlank() || fat.isBlank()
                                measurementError = weight.isBlank() && quantity.isBlank()
                                !nameError && !macroError && !measurementError
                            }

                            if (isValid) {
                                onSave(name, selectedImageUri, p, c, f, w, q, comment, selectedMuscleGroup)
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

        if (showDeleteImageConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteImageConfirm = false },
                containerColor = Color(0xFF1A1A1A),
                title = { Text(Strings.delete, color = Color.White, fontWeight = FontWeight.Bold) },
                text = { Text(Strings.areYouSure, color = Color.Gray) },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showDeleteImageConfirm = false },
                            modifier = Modifier.weight(1f).height(50.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3C)),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Text(Strings.cancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                        }
                        Button(
                            onClick = {
                                selectedImageUri = null
                                showDeleteImageConfirm = false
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
    }

    @Composable
    fun CatalogSearchBar(
        query: String,
        onQueryChange: (String) -> Unit,
        placeholder: String,
        focusRequester: FocusRequester = remember { FocusRequester() }
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            singleLine = true,
            placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                    }
                }
            },
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD4FF33),
                unfocusedBorderColor = Color(0xFF2A2A2A),
                cursorColor = Color(0xFFD4FF33)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )
    }

    @Composable
    fun MacroMiniInfo(label: String, value: Double, color: Color) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(formatValue(value), color = Color.White, fontSize = 12.sp)
        }
    }