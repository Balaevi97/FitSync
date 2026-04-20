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
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.fitsync.TodayHeader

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
                    CatalogItemCard(
                        name = (item as? FoodList)?.name ?: (item as? WorkoutList)?.name ?: "",
                        imageUri = (item as? FoodList)?.imageUri ?: (item as? WorkoutList)?.imageUri,
                        onEdit = {
                            itemToEdit = item
                            showEditDialog = true
                        },
                        onDelete = {
                            itemToDelete = item
                            showDeleteConfirmation = true
                        },
                        onImageClick = {
                            fullScreenImageUri = (item as? FoodList)?.imageUri ?: (item as? WorkoutList)?.imageUri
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
                onSave = { name, uri ->
                    if (selectedTab == 0) {
                        viewModel.saveWorkoutName(itemToEdit as? WorkoutList, name, uri)
                    } else {
                        viewModel.saveFoodName(itemToEdit as? FoodList, name, uri)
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

@Composable
fun CatalogItemCard(name: String, imageUri: String?, onEdit: () -> Unit, onDelete: () -> Unit, onImageClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .clickable(onClick = onImageClick)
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
            Text(name, color = Color.White, modifier = Modifier.weight(1f))
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = null, tint = Color.Gray) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) }
        }
    }
}

@Composable
fun CatalogEditDialog(
    existingItem: Any?,
    selectedTab: Int,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    var name by remember { mutableStateOf(if (existingItem is FoodList) existingItem.name else (existingItem as? WorkoutList)?.name ?: "") }
    val context = LocalContext.current

    var selectedImageUri by remember {
        mutableStateOf(if (existingItem is FoodList) existingItem.imageUri else (existingItem as? WorkoutList)?.imageUri)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                selectedImageUri = it.toString()
            }
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        title = { val title = when {
            existingItem == null && selectedTab == 0 -> Strings.addWorkout
            existingItem == null && selectedTab == 1 -> Strings.nutritionAdd
            existingItem != null && selectedTab == 0 -> Strings.editWorkout
            else -> Strings.nutritionEdit
        }
            Text(title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Strings.fontFamily,
                        color = Color.White)
                },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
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
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.LightGray)
                            Text(Strings.addImage, color = Color.LightGray)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(Strings.name) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedImageUri) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF33))
            ) {
                Text(Strings.save, color = Color.Black)
            }
        }
    )
}