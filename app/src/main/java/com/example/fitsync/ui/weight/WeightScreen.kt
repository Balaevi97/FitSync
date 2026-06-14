    package com.example.fitsync.ui.weight

    import android.Manifest
    import android.app.TimePickerDialog
    import android.content.Context
    import android.widget.Toast
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.animation.core.animateFloatAsState
    import androidx.compose.animation.core.tween
    import androidx.compose.foundation.background
    import androidx.compose.foundation.border
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.gestures.detectTapGestures
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.PaddingValues
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxHeight
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.lazy.LazyRow
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.lazy.rememberLazyListState
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Check
    import androidx.compose.material.icons.filled.Delete
    import androidx.compose.material.icons.filled.Edit
    import androidx.compose.material3.AlertDialog
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.ExperimentalMaterial3Api
    import androidx.compose.material3.HorizontalDivider
    import androidx.compose.material3.Icon
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.OutlinedTextFieldDefaults
    import androidx.compose.material3.SwipeToDismissBox
    import androidx.compose.material3.SwipeToDismissBoxValue
    import androidx.compose.material3.Text
    import androidx.compose.material3.TextButton
    import androidx.compose.material3.rememberSwipeToDismissBoxState
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.key
    import androidx.compose.runtime.mutableIntStateOf
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.input.pointer.pointerInput
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.platform.LocalFocusManager
    import androidx.compose.ui.text.TextStyle
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.example.fitsync.ui.components.Header
    import com.example.fitsync.data.db.entry.WeightEntry
    import com.example.fitsync.util.LanguageConfig
    import com.example.fitsync.util.Strings
    import com.example.fitsync.util.WaterReminderScheduler
    import java.time.DayOfWeek
    import java.time.LocalDate
    import java.time.format.DateTimeFormatter
    import java.time.temporal.ChronoUnit
    import java.time.temporal.TemporalAdjusters
    import java.util.Calendar

    // ========================
    // HELPER: Auto-fill missing days
    // ========================
    // ViewModel-ში უნდა გქონდეს saveWeightForDate(date: LocalDate, weight: Double) ფუნქცია.
    // ეს ფუნქცია ამოწმებს ბოლო ჩანაწერიდან დღემდე გამოტოვებულ დღეებს
    // და ავტომატურად ამატებს ბოლო ცნობილ წონას.
    fun fillMissingDays(
        history: List<WeightEntry>,
        today: LocalDate,
        saveWeight: (LocalDate, Double) -> Unit
    ) {
        if (history.isEmpty()) return

        val lastEntry = history.first() // history დახარისხებულია თარიღის კლებადობით
        val lastDate = lastEntry.date
        val lastWeight = lastEntry.weight

        if (!lastDate.isBefore(today)) return

        var currentDate = lastDate.plusDays(1)
        while (!currentDate.isAfter(today)) {
            saveWeight(currentDate, lastWeight)
            currentDate = currentDate.plusDays(1)
        }
    }

    // ========================
    // MAIN SCREEN
    // ========================
    @Composable
    fun WeightScreen(viewModel: WeightViewModel = viewModel()) {
        val history by viewModel.weightHistory.collectAsState(initial = emptyList())
        val context = LocalContext.current
        var weightInput by remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current

        val sharedPref = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

        var ageInput by remember { mutableStateOf(sharedPref.getString("age", "") ?: "") }
        var heightInput by remember { mutableStateOf(sharedPref.getString("height", "") ?: "") }

        var ageError by remember { mutableStateOf(false) }
        var heightError by remember { mutableStateOf(false) }

        val today = remember { LocalDate.now() }

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

        LaunchedEffect(Unit) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }


        // Auto-fill: გამოტოვებული დღეების ავტომატური შევსება
        LaunchedEffect(history) {
            if (history.isNotEmpty()) {
                fillMissingDays(
                    history = history,
                    today = today,
                    saveWeight = { date, weight ->
                        viewModel.saveWeightForDate(date, weight)
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                }
                .background(Color.Black)
                .padding(horizontal = 5.dp)
        ) {
            Header(title = Strings.weight, subtitle = Strings.getToday)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                WeightInputCard(
                    currentWeight = history.firstOrNull()?.weight ?: 0.0,
                    inputValue = weightInput,
                    onValueChange = { weightInput = it },
                    ageError = ageError,
                    heightError = heightError,
                    onSave = {
                        val age = ageInput.toIntOrNull() ?: 0
                        val height = heightInput.toDoubleOrNull() ?: 0.0

                        ageError = age <= 0
                        heightError = height <= 0.0

                        if (ageError || heightError) {
                            Toast.makeText(context, "შეიყვანე ასაკი და სიმაღლე", Toast.LENGTH_SHORT).show()
                            return@WeightInputCard
                        }

                        if (weightInput.isNotEmpty()) {
                            val weight = weightInput.toDoubleOrNull() ?: 0.0
                            val waterLiters = weight * 0.033

                            viewModel.saveWeight(weight)
                            sharedPref.edit().apply {
                                putString("age", ageInput)
                                putString("height", heightInput)
                                putFloat("water_liters", waterLiters.toFloat())
                                apply()
                            }
                            WaterReminderScheduler.schedule(context)

                            weightInput = ""
                            Toast.makeText(context, "შენახულია", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                MetabolismCard(
                    currentWeight = history.firstOrNull()?.weight ?: 0.0,
                    ageInput = ageInput,
                    heightInput = heightInput,
                    onAgeChange = {
                        ageInput = it
                        ageError = false
                    },
                    onHeightChange = {
                        heightInput = it
                        heightError = false
                    },
                    ageError = ageError,
                    heightError = heightError
                )

                Spacer(modifier = Modifier.height(10.dp))

                CustomWaterScheduleCard()

                Spacer(modifier = Modifier.height(10.dp))

                DynamicsCard(history = history)

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    Strings.history,
                    color = Color.Cyan,
                    style = MaterialTheme.typography.titleLarge
                )

                history.forEach { entry ->
                    HistoryRow(entry, history)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // ========================
    // WEIGHT INPUT CARD
    // ========================
    @Composable
    fun WeightInputCard(
        currentWeight: Double,
        inputValue: String,
        onValueChange: (String) -> Unit,
        ageError: Boolean,
        heightError: Boolean,
        onSave: () -> Unit
    ) {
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
                        singleLine = true,
                        shape = RoundedCornerShape(100.dp),
                        textStyle = TextStyle(
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontSize = MaterialTheme.typography.titleLarge.fontSize
                        ),
                        placeholder = {
                            Text(
                                "$currentWeight",
                                modifier = Modifier.fillMaxWidth(),
                                style = TextStyle(
                                    color = Color.Gray.copy(alpha = 0.5f),
                                    textAlign = TextAlign.Center,
                                    fontSize = MaterialTheme.typography.titleLarge.fontSize
                                )
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF00)),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.width(120.dp).height(60.dp),
                        contentPadding = PaddingValues(0.dp),
                        enabled = inputValue.isNotEmpty()
                    ) {
                        Text(Strings.save, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // ========================
    // METABOLISM CARD
    // Save ღილაკი ამოღებულია. შენახვა WeightInputCard-ის ღილაკით ხდება.
    // წყლის ოდენობა (0.033 ლ/კგ) დამატებულია.
    // ========================
    @Composable
    fun MetabolismCard(
        currentWeight: Double,
        ageInput: String,
        heightInput: String,
        onAgeChange: (String) -> Unit,
        onHeightChange: (String) -> Unit,
        ageError: Boolean,
        heightError: Boolean
    ) {
        val context = LocalContext.current
        val sharedPref = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

        var deficitRest by remember {
            mutableStateOf(sharedPref.getString("deficit_rest", "") ?: "")
        }
        var deficitWorkout by remember {
            mutableStateOf(sharedPref.getString("deficit_workout", "") ?: "")
        }

        val age = ageInput.toIntOrNull() ?: 0
        val height = heightInput.toDoubleOrNull() ?: 0.0

        val bmr = if (currentWeight > 0 && height > 0 && age > 0) {
            (10 * currentWeight) + (6.25 * height) - (5 * age) + 5
        } else 0.0

        val tef = bmr * 0.115
        val tdeeActive = (bmr * 1.45) + tef
        val tdeeRest = (bmr * 1.1) + tef
        val waterLiters = if (currentWeight > 0) currentWeight * 0.033 else 0.0

        // სამიზნე კალორიები
    // targetRest და targetWorkout გამოთვლისას SharedPreferences-ში შეინახე
        val targetRest = if (tdeeRest > 0 && deficitRest.isNotBlank()) {
            val t = (tdeeRest - (deficitRest.toDoubleOrNull() ?: 0.0)).toInt()
            sharedPref.edit().putString("target_rest", t.toString()).apply()
            t
        } else 0

        val targetWorkout = if (tdeeActive > 0 && deficitWorkout.isNotBlank()) {
            val t = (tdeeActive - (deficitWorkout.toDoubleOrNull() ?: 0.0)).toInt()
            sharedPref.edit().putString("target_workout", t.toString()).apply()
            t
        } else 0

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(Strings.TDEE, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallInput(
                        value = if (currentWeight > 0) currentWeight.toString() else "",
                        onValueChange = {},
                        label = Strings.kg,
                        modifier = Modifier.weight(1f),
                        enabled = false,
                        isError = false
                    )
                    SmallInput(
                        value = ageInput,
                        onValueChange = onAgeChange,
                        label = Strings.age,
                        modifier = Modifier.weight(1f),
                        isError = ageError
                    )
                    SmallInput(
                        value = heightInput,
                        onValueChange = onHeightChange,
                        label = Strings.height,
                        modifier = Modifier.weight(1f),
                        isError = heightError
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // BMR / TDEE / წყალი
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetabolismInfoItem("BMR", "${bmr.toInt()}")
                    MetabolismInfoItem(Strings.tdeeRest, "${tdeeRest.toInt()}")
                    MetabolismInfoItem(Strings.tdeeWorkout, "${tdeeActive.toInt()}")
                    MetabolismInfoItem(
                        label = Strings.water,
                        value = if (waterLiters > 0) "${"%.1f".format(waterLiters)} ${Strings.litre}" else "—"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFF2A2A2A))
                Spacer(modifier = Modifier.height(16.dp))

                // კალორიული დეფიციტი
                Text(Strings.caloricDeficit, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmallInput(
                        value = deficitRest,
                        onValueChange = {
                            deficitRest = it
                            sharedPref.edit().putString("deficit_rest", it).apply()
                        },
                        label = Strings.tdeeRest,
                        modifier = Modifier.weight(1f)
                    )
                    SmallInput(
                        value = deficitWorkout,
                        onValueChange = {
                            deficitWorkout = it
                            sharedPref.edit().putString("deficit_workout", it).apply()
                        },
                        label = Strings.tdeeWorkout,
                        modifier = Modifier.weight(1f)
                    )
                }

                // სამიზნე კალორიები
                if (targetRest > 0 || targetWorkout > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (targetRest > 0) {
                            MetabolismInfoItem(Strings.targetRest, "$targetRest")
                        }
                        if (targetWorkout > 0) {
                            MetabolismInfoItem(Strings.targetWorkout, "$targetWorkout")
                        }
                    }
                }
            }
        }
    }

    // ========================
    // CUSTOM WATER REMINDER SCHEDULE CARD
    // ========================
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CustomWaterScheduleCard() {
        val context = LocalContext.current
        val sharedPref = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

        var remindersEnabled by remember {
            mutableStateOf(sharedPref.getBoolean("water_reminder_enabled", false))
        }
        var customTimes by remember {
            mutableStateOf(parseCustomTimes(sharedPref.getString("water_custom_times", "") ?: ""))
        }
        var timeIndexToDelete by remember { mutableStateOf<Int?>(null) }

        fun persist(enabled: Boolean, times: List<Pair<Int, Int>>) {
            sharedPref.edit()
                .putBoolean("water_reminder_enabled", enabled)
                .putString("water_custom_times", times.joinToString(",") { "%02d:%02d".format(it.first, it.second) })
                .apply()
            WaterReminderScheduler.schedule(context)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            remindersEnabled = !remindersEnabled
                            persist(remindersEnabled, customTimes)
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            Strings.customWaterScheduleTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(Strings.customWaterScheduleEnable, color = Color.Gray, fontSize = 11.sp)
                    }
                    ModernCheckbox(checked = remindersEnabled)
                }

                if (remindersEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))

                    if (customTimes.isEmpty()) {
                        Text(Strings.noCustomTimes, color = Color.Gray, fontSize = 12.sp)
                    } else {
                        customTimes.forEachIndexed { index, time ->
                            key(index) {
                                WaterTimeRow(
                                    time = time,
                                    onEdit = { hour, minute ->
                                        val updated = customTimes.toMutableList()
                                        updated[index] = hour to minute
                                        customTimes = updated
                                        persist(remindersEnabled, updated)
                                    },
                                    onDeleteRequest = { timeIndexToDelete = index }
                                )
                            }
                            HorizontalDivider(color = Color(0xFF2A2A2A))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val now = Calendar.getInstance()
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    val updated = (customTimes + (hour to minute))
                                        .sortedWith(compareBy({ it.first }, { it.second }))
                                    customTimes = updated
                                    persist(remindersEnabled, updated)
                                },
                                now.get(Calendar.HOUR_OF_DAY),
                                now.get(Calendar.MINUTE),
                                true
                            ).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A)),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Strings.addTime, color = Color(0xFFD4FF00), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (timeIndexToDelete != null) {
            AlertDialog(
                onDismissRequest = { timeIndexToDelete = null },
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
                            onClick = { timeIndexToDelete = null },
                            modifier = Modifier.weight(1f).height(50.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3A3C)),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Text(Strings.cancel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Strings.fontFamily)
                        }
                        Button(
                            onClick = {
                                val updated = customTimes.toMutableList()
                                updated.removeAt(timeIndexToDelete!!)
                                customTimes = updated
                                persist(remindersEnabled, updated)
                                timeIndexToDelete = null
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

    // ========================
    // WATER REMINDER TIME ROW (slide to edit / delete)
    // ========================
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun WaterTimeRow(
        time: Pair<Int, Int>,
        onEdit: (hour: Int, minute: Int) -> Unit,
        onDeleteRequest: () -> Unit
    ) {
        val context = LocalContext.current
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        TimePickerDialog(
                            context,
                            { _, hour, minute -> onEdit(hour, minute) },
                            time.first,
                            time.second,
                            true
                        ).show()
                        false
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        onDeleteRequest()
                        false
                    }
                    else -> false
                }
            }
        )

        SwipeToDismissBox(
            state = dismissState,
            modifier = Modifier.padding(vertical = 2.dp),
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
                        .clip(RoundedCornerShape(8.dp))
                        .background(color)
                        .padding(horizontal = 16.dp),
                    contentAlignment = alignment
                ) {
                    if (direction != SwipeToDismissBoxValue.Settled) {
                        Icon(imageVector = icon, contentDescription = null, tint = Color.Black)
                    }
                }
            },
            content = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1C1C1E))
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%02d:%02d".format(time.first, time.second),
                        color = Color(0xFFD4FF00),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    // ========================
    // MODERN CHECKBOX (TodayScreen-ის სტილით)
    // ========================
    @Composable
    fun ModernCheckbox(checked: Boolean) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) Color(0xFFD4FF33) else Color.Transparent)
                .border(2.dp, if (checked) Color(0xFFD4FF33) else Color.Gray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Black)
            }
        }
    }

    private fun parseCustomTimes(stored: String): List<Pair<Int, Int>> {
        if (stored.isBlank()) return emptyList()
        return stored.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull()
            val minute = parts.getOrNull(1)?.toIntOrNull()
            if (hour != null && minute != null) hour to minute else null
        }
    }

    // ========================
    // SMALL INPUT (განახლებული: isError + OutlinedTextFieldDefaults.colors)
    // ========================
    @Composable
    fun SmallInput(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier,
        enabled: Boolean = true,
        isError: Boolean = false
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = {
                Text(
                    label,
                    fontSize = 10.sp,
                    color = when {
                        isError -> Color.Red
                        else -> Color.Gray
                    }
                )
            },
            modifier = modifier,
            enabled = enabled,
            singleLine = true,
            isError = isError,
            textStyle = TextStyle(
                color = if (enabled) Color.White else Color.Gray,
                fontSize = 14.sp
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFD4FF00),
                unfocusedBorderColor = Color.Gray,
                errorBorderColor = Color.Red,
                errorLabelColor = Color.Red,
                disabledBorderColor = Color.DarkGray,
                disabledTextColor = Color.Gray
            )
        )
    }

    @Composable
    fun MetabolismInfoItem(label: String, value: String) {
        Column {
            Text(label, color = Color(0xFFD4FF00), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 14.sp)
        }
    }

    // ========================
    // DYNAMICS CARD
    // ========================
    @Composable
    fun DynamicsCard(history: List<WeightEntry>) {
        var selectedTab by remember { mutableIntStateOf(0) }
        val tabs = listOf(Strings.day, Strings.week, Strings.month)

        Card(
            modifier = Modifier.fillMaxWidth().height(300.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(Strings.dynamics, color = Color.White, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier
                            .background(Color.Black, RoundedCornerShape(100.dp))
                            .padding(2.dp)
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Text(
                                text = title,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(
                                        if (selectedTab == index) Color(0xFFD4FF00)
                                        else Color.Transparent
                                    )
                                    .clickable { selectedTab = index }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                color = if (selectedTab == index) Color.Black else Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (history.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(Strings.noData, color = Color.Gray)
                    }
                } else {
                    WeightBarChart(history = history, periodType = selectedTab)
                }
            }
        }
    }

    // ========================
    // CHART DATA MODEL
    // ========================
    data class ChartBar(val label: String, val weight: Double, val isToday: Boolean = false)

    // ========================
    // CHART DATA PREPARATION
    // 0 = დღე (ბოლო 7 დღე, თითო ჩანაწერი = 1 დღე)
    // 1 = კვირა (ბოლო 7 კვირა, თითო ჩანაწერი = კვირის საშუალო)
    // 2 = თვე (ბოლო 7 თვე, თითო ჩანაწერი = თვის საშუალო)
    // ========================
    fun prepareChartData(
        history: List<WeightEntry>,
        periodType: Int
    ): List<ChartBar> {
        if (history.isEmpty()) return emptyList()
        val today = LocalDate.now()

        return when (periodType) {
            0 -> { // ---- დღე: პირველი ჩანაწერიდან დღემდე ----
                // ინსტალაციის თარიღი კი არა, პირველი ჩანაწერის თარიღი
                val firstEntryDate = history.minByOrNull { it.date }?.date ?: today
                val dayCount = ChronoUnit.DAYS.between(firstEntryDate, today).toInt() + 1

                (0 until dayCount).map { daysFromFirst ->
                    val date = firstEntryDate.plusDays(daysFromFirst.toLong())
                    val entry = history.find { it.date == date }
                    ChartBar(
                        label = date.dayOfMonth.toString(),
                        weight = entry?.weight ?: 0.0,
                        isToday = date == today
                    )
                }
            }
            1 -> { // ---- კვირა: პირველი ჩანაწერის კვირიდან მიმდინარე კვირამდე ----
                val firstEntryDate = history.minByOrNull { it.date }?.date ?: today
                val firstWeekStart = firstEntryDate
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val currentWeekStart = today
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val weekCount = ChronoUnit.WEEKS.between(firstWeekStart, currentWeekStart).toInt() + 1

                (0 until weekCount).map { weeksFromFirst ->
                    val weekStart = firstWeekStart.plusWeeks(weeksFromFirst.toLong())
                    val weekEnd = weekStart.plusDays(6)

                    val weekEntries = history.filter {
                        !it.date.isBefore(weekStart) && !it.date.isAfter(weekEnd)
                    }
                    val avg = if (weekEntries.isNotEmpty())
                        weekEntries.map { it.weight }.average() else 0.0

                    ChartBar(
                        label = "${weekStart.dayOfMonth}/${weekStart.monthValue}",
                        weight = avg,
                        isToday = currentWeekStart == weekStart
                    )
                }
            }
            2 -> { // ---- თვე: პირველი ჩანაწერის თვიდან მიმდინარე თვემდე ----
                val firstEntryDate = history.minByOrNull { it.date }?.date ?: today
                val firstMonth = firstEntryDate.withDayOfMonth(1)
                val currentMonth = today.withDayOfMonth(1)
                val monthCount = ChronoUnit.MONTHS.between(firstMonth, currentMonth).toInt() + 1

                (0 until monthCount).map { monthsFromFirst ->
                    val monthStart = firstMonth.plusMonths(monthsFromFirst.toLong())
                    val monthEnd = monthStart.with(TemporalAdjusters.lastDayOfMonth())

                    val monthEntries = history.filter {
                        !it.date.isBefore(monthStart) && !it.date.isAfter(monthEnd)
                    }
                    val avg = if (monthEntries.isNotEmpty())
                        monthEntries.map { it.weight }.average() else 0.0

                    val monthAbbr = Strings.monthNames[monthStart.monthValue - 1]
                    ChartBar(
                        label = monthAbbr,
                        weight = avg,
                        isToday = currentMonth == monthStart
                    )
                }
            }
            else -> emptyList()
        }
    }

    // ========================
    // BEAUTIFUL BAR CHART (ანიმაციური, თანამედროვე)
    // ========================
    @Composable
    fun WeightBarChart(
        history: List<WeightEntry>,
        periodType: Int
    ) {
        val chartData = remember(history, periodType, LanguageConfig.currentLanguage) {
            prepareChartData(history, periodType)
        }

        val validData = chartData.filter { it.weight > 0 }
        if (validData.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(Strings.noData, color = Color.Gray, fontSize = 14.sp)
            }
            return
        }

        val maxWeight = validData.maxOf { it.weight }
        val minWeight = validData.minOf { it.weight }
        val chartMax = maxWeight + 3.0
        val chartMin = (minWeight - 3.0).coerceAtLeast(0.0)
        val range = (chartMax - chartMin).coerceAtLeast(1.0)
        val listState = rememberLazyListState()

        LaunchedEffect(chartData) {
            if (chartData.isNotEmpty()) {
                listState.scrollToItem((chartData.size - 1).coerceAtLeast(0))
            }
        }

        // სქროლადი — დღევანდელი ბარი მარჯვნივ
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            reverseLayout = false,
            state = listState
        ) {
            items(chartData) { bar ->
                val heightFraction = if (bar.weight > 0) {
                    ((bar.weight - chartMin) / range).coerceIn(0.05, 1.0).toFloat()
                } else 0.02f

                val animatedFraction by animateFloatAsState(
                    targetValue = heightFraction,
                    animationSpec = tween(durationMillis = 700),
                    label = "bar_${bar.label}"
                )

                Column(
                    modifier = Modifier
                        .width(45.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (bar.weight > 0) {
                        Text(
                            text = "${"%.1f".format(bar.weight)}",
                            color = if (bar.isToday) Color(0xFFD4FF00) else Color.White,
                            fontSize = 9.sp,
                            fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .fillMaxHeight(animatedFraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                when {
                                    bar.weight <= 0 -> Color(0xFF2A2A2C)
                                    bar.isToday -> Color(0xFFD4FF00)
                                    else -> Color(0xFF3A3A3C)
                                }
                            )
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = bar.label,
                        color = if (bar.isToday) Color(0xFFD4FF00) else Color.Gray,
                        fontSize = 9.sp,
                        fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }

    // ========================
    // HISTORY ROW
    // ========================
    @Composable
    fun HistoryRow(entry: WeightEntry, weightHistory: List<WeightEntry>) {
        val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
        val dateString = entry.date.format(formatter)

        val currentIndex = weightHistory.indexOf(entry)
        val previousWeight = if (currentIndex < weightHistory.size - 1) {
            weightHistory[currentIndex + 1].weight
        } else {
            entry.weight
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(dateString, color = Color.Gray)

            val textColor = when {
                entry.weight > previousWeight -> Color.Red
                entry.weight < previousWeight -> Color(0xFFD4FF00)
                else -> Color.White
            }

            Text(
                text = "${entry.weight} ${Strings.kg}",
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(color = Color.DarkGray, thickness = 0.5.dp)
    }
