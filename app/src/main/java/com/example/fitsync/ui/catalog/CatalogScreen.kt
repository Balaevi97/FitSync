package com.example.fitsync.ui.catalog

import FoodList
import NutritionViewModel
import WorkoutList
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.fitsync.TodayHeader
import kotlinx.coroutines.delay

@Composable
fun CatalogScreen(viewModel: NutritionViewModel = viewModel()) {
    var fullScreenImageUri by remember { mutableStateOf<String?>(null) }

    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<Any?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val foodNames by viewModel.foodNames.collectAsState(initial = emptyList())
    val workoutNames by viewModel.workoutNames.collectAsState(initial = emptyList())

    var showEditDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<Any?>(null) }

    Scaffold(
        containerColor = Color.Black,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    itemToEdit = null
                    showEditDialog = true
                },
                containerColor = Color(0xFFD4FF33)
            ) { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black) }
        }
    ) { padding ->

        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            TodayHeader(
                title = Strings.catalogHead,
                subtitle = Strings.getToday
            )

            PlanTabSwitcher(selectedTab = selectedTab, onTabSelected = { selectedTab = it })

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val currentList = if (selectedTab == 0) workoutNames else foodNames
                items(currentList) { item ->
                    val foodItem = item as? FoodList
                    val workoutItem = item as? WorkoutList

                    CatalogItemCard(
                        name = foodItem?.name ?: workoutItem?.name ?: "",
                        imageUri = foodItem?.imageUri ?: workoutItem?.imageUri,
                        protein = foodItem?.protein ?: 0.0,
                        carbs = foodItem?.carbs ?: 0.0,
                        fat = foodItem?.fat ?: 0.0,
                        weight = foodItem?.weight ?: 0.0,      // გადაეცი წონა
                        quantity = foodItem?.quantity ?: 0,  // გადაეცი რაოდენობა
                        onEdit = {
                            itemToEdit = item
                            showEditDialog = true
                        },
                        onDelete = {
                            itemToDelete = item
                            showDeleteConfirmation = true
                        },
                        onImageClick = {
                            fullScreenImageUri = foodItem?.imageUri ?: workoutItem?.imageUri
                        }
                    )
                }
            }
        }

        if (showEditDialog) {
            CatalogEditDialog(
                existingItem = itemToEdit,
                selectedTab = selectedTab,
                onDismiss = { showEditDialog = false },
                onSave = { name, uri, protein, carbs, fat, weight, quantity ->
                    val cal = protein * 4 + carbs * 4 + fat * 9
                    if (selectedTab == 0) {
                        viewModel.saveWorkoutName(itemToEdit as? WorkoutList, name, uri)
                    } else {
                        viewModel.saveFoodName(
                            itemToEdit as? FoodList,
                            name, uri, protein, carbs, fat,
                            weight, quantity.toInt(), cal
                        )
                    }
                    showEditDialog = false
                }
            )
        }

        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                containerColor = Color(0xFF1C1C1E),
                text = {
                    Text(Strings.areTouSure, color = Color.Gray)
                },
                confirmButton = {
                    Button(
                        onClick = {

                            itemToDelete?.let { item ->
                                if (item is FoodList) viewModel.deleteFoodName(item)
                                else if (item is WorkoutList) viewModel.deleteWorkoutName(item)
                            }
                            showDeleteConfirmation = false
                            itemToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text(Strings.delete, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text(Strings.cancel, color = Color.Gray)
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
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onImageClick: () -> Unit
) {
    val calories = protein * 4 + carbs * 4 + fat * 9

    // 1. გამოიყენე confirmValueChange უკან დასაბრუნებლად (Snap-back)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onEdit()
                    false // false ნიშნავს: "ნუ გააქრობ ბარათს, დააბრუნე საწყის პოზიციაზე"
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    false // false ნიშნავს: "ნუ გააქრობ ბარათს, დააბრუნე საწყის პოზიციაზე"
                }
                else -> false
            }
        }
    )

    // LaunchedEffect აღარ გვჭირდება reset-ისთვის, რადგან confirmValueChange = false ამას აკეთებს

    SwipeToDismissBox(
        state = dismissState,
        // ჩავრთოთ ორივე მხარეს გასრიალება
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Color(0xFFD4FF33) // რედაქტირება
                SwipeToDismissBoxValue.EndToStart -> Color.Red // წაშლა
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
    calories: Double,
    onImageClick: () -> Unit
) {
    // Box გვეხმარება ელემენტების კუთხეებში განთავსებაში
    Box(modifier = Modifier.fillMaxWidth()) {

        // 1. ძირითადი კონტენტი (ფოტო, სახელი, გაზომვები)
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = name,
                    color = Color.White,
                    modifier = Modifier.weight(1f).padding(end = 110.dp), // ადგილი მაკროებისთვის
                    fontWeight = FontWeight.Bold
                )
            }

            val measurementText = buildString {
                if (quantity > 0) append("$quantity pcs")
                if (weight > 0 && quantity > 0) append(" | ")
                if (weight > 0) append("${weight.toInt()} g")
            }

            if (measurementText.isNotEmpty()) {
                Text(
                    text = measurementText,
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 74.dp)
                )
            }
        }

        // 2. მაკროები (P, F, C) - ზედა მარჯვენა კუთხე
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (protein > 0) MacroMiniInfo("P", protein, Color(0xFFD4FF33))
            if (fat > 0) MacroMiniInfo("F", fat, Color.Magenta)
            if (carbs > 0) MacroMiniInfo("C", carbs, Color.Cyan)
        }

        // 3. კალორიები - ქვედა მარჯვენა კუთხე
        if (calories > 0) {
            Text(
                text = "${calories.toInt()} kcal",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 12.dp, end = 12.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogEditDialog(
    existingItem: Any?,
    selectedTab: Int,
    onDismiss: () -> Unit,
    onSave: (String, String?, Double, Double, Double, Double, Double) -> Unit
) {
    // მონაცემების ინიციალიზაცია
    var name by remember { mutableStateOf(if (existingItem is FoodList) existingItem.name else (existingItem as? WorkoutList)?.name ?: "") }
    var protein by remember { mutableStateOf(if (existingItem is FoodList) existingItem.protein.toString() else "") }
    var carbs by remember { mutableStateOf(if (existingItem is FoodList) existingItem.carbs.toString() else "") }
    var fat by remember { mutableStateOf(if (existingItem is FoodList) existingItem.fat.toString() else "") }
    var weight by remember { mutableStateOf(if (existingItem is FoodList) existingItem.weight.toString() else "") }
    var quantity by remember { mutableStateOf(if (existingItem is FoodList) existingItem.quantity.toString() else "") }
    var selectedImageUri by remember { mutableStateOf(if (existingItem is FoodList) existingItem.imageUri else (existingItem as? WorkoutList)?.imageUri) }

    var nameError by remember { mutableStateOf(false) }
    var macroError by remember { mutableStateOf(false) }
    var measurementError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                selectedImageUri = it.toString()
            }
        }
    )

    // სათაურის ლოგიკა
    val dialogTitle = when (selectedTab) {
        0 -> if (existingItem == null) Strings.addWorkout else Strings.editWorkout
        else -> if (existingItem == null) Strings.nutritionAdd else Strings.nutritionEdit
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        title = {
            Text(
                text = dialogTitle,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // ფოტოს ატვირთვა
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.DarkGray)
                        .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(model = selectedImageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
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
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                if (selectedTab == 1) {
                    // წონა და რაოდენობა
                    Text("მიუთითეთ ერთ-ერთი მაინც *", color = if (measurementError) Color.Red else Color.Gray, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it; measurementError = false },
                            label = { Text(Strings.grams) },
                            isError = measurementError,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it; measurementError = false },
                            label = { Text(Strings.quantity) },
                            isError = measurementError,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                        )
                    }

                    // მაკროები - აქ განვაახლეთ ლოგიკა
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = protein,
                            onValueChange = { protein = it; macroError = false },
                            label = { Text("P*", fontSize = 10.sp) },
                            isError = macroError,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = carbs,
                            onValueChange = { carbs = it; macroError = false },
                            label = { Text("C*", fontSize = 10.sp) },
                            isError = macroError,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = fat,
                            onValueChange = { fat = it; macroError = false },
                            label = { Text("F*", fontSize = 10.sp) },
                            isError = macroError,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = protein.toDoubleOrNull() ?: 0.0
                    val c = carbs.toDoubleOrNull() ?: 0.0
                    val f = fat.toDoubleOrNull() ?: 0.0
                    val w = weight.toDoubleOrNull() ?: 0.0
                    val q = quantity.toDoubleOrNull() ?: 0.0

                    nameError = name.isBlank()
                    if (selectedTab == 1) {
                        macroError = protein.isBlank() || carbs.isBlank() || fat.isBlank()
                        measurementError = weight.isBlank() && quantity.isBlank()
                    }

                    if (!nameError && (selectedTab == 0 || (!macroError && !measurementError))) {
                        onSave(name, selectedImageUri, p, c, f, w, q)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33))
            ) {
                Text(Strings.save, color = Color.Black)
            }
        }
    )
}

@Composable
fun MacroMiniInfo(label: String, value: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text("${value.toInt()}", color = Color.White, fontSize = 12.sp)
    }
}