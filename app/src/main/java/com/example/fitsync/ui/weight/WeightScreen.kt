    package com.example.fitsync.ui.weight

    import android.content.Context
    import android.widget.Toast
    import androidx.compose.foundation.background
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
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.lazy.LazyRow
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.HorizontalDivider
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.Text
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
    import com.example.fitsync.Header
    import com.example.fitsync.data.db.entry.WeightEntry
    import com.example.fitsync.data.model.WeightViewModel
    import com.example.fitsync.util.Strings
    import java.time.LocalDate
    import java.time.format.DateTimeFormatter

    @Composable
    fun WeightScreen(viewModel: WeightViewModel = viewModel()) {
        val history by viewModel.weightHistory.collectAsState(initial = emptyList())
        val context = LocalContext.current
        var weightInput by remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current

        val sharedPref = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }

        // მონაცემების წამოღება მეხსიერებიდან ჩართვისას
        var ageInput by remember { mutableStateOf(sharedPref.getString("age", "") ?: "") }
        var heightInput by remember { mutableStateOf(sharedPref.getString("height", "") ?: "") }

        val installDate = remember(context) {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            java.time.Instant.ofEpochMilli(info.firstInstallTime)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        }

        // 1. მთავარი Column სკროლის გარეშე - ეს აჩერებს Header-ს ადგილზე
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus() // აქ ვეუბნებით, რომ ფოკუსი მოხსნას ყველაფერს
                    })
                }
                .background(Color.Black)
                .padding(horizontal = 5.dp) // პადინგი აქ დარჩეს
        ) {
            // ჰედერი იქნება გაყინული (Static)
            Header(title = Strings.weight, subtitle = Strings.getToday)

            // 2. მხოლოდ ეს Column იქნება სკროლადი
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()) // მხოლოდ აქ რჩება სკროლი
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                WeightInputCard(
                    currentWeight = history.firstOrNull()?.weight ?: 0.0,
                    inputValue = weightInput,
                    onValueChange = { weightInput = it },
                    onSave = {
                        if (weightInput.isNotEmpty()) {
                            viewModel.saveWeight(weightInput.toDoubleOrNull() ?: 0.0)
                            weightInput = ""
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                MetabolismCard(
                    currentWeight = history.firstOrNull()?.weight ?: 0.0,
                    ageInput = ageInput,
                    heightInput = heightInput,
                    onAgeChange = { ageInput = it },
                    onHeightChange = { heightInput = it },
                    onSave = {
                        // შენახვის ლოგიკა მუდმივ მეხსიერებაში
                        sharedPref.edit().apply {
                            putString("age", ageInput)
                            putString("height", heightInput)
                            apply()
                        }
                        // შეგიძლია Toast-იც გამოაჩინო
                        Toast.makeText(context, "მონაცემები შენახულია", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                DynamicsCard(history = history, installDate = installDate)

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    Strings.history,
                    color = Color.Cyan,
                    style = MaterialTheme.typography.titleLarge
                )

                history.forEach { entry ->
                    HistoryRow(entry, history)
                }

                // მნიშვნელოვანია: დატოვე ადგილი ბოლოში, რომ ბოტტომ ბარმა არ გადაფაროს სია
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    @Composable
    fun MetabolismCard(
        currentWeight: Double,
        ageInput: String,
        heightInput: String,
        onAgeChange: (String) -> Unit,
        onHeightChange: (String) -> Unit,
        onSave: () -> Unit
    ) {
        val age = ageInput.toIntOrNull() ?: 0
        val height = heightInput.toDoubleOrNull() ?: 0.0

        val bmr = if (currentWeight > 0 && height > 0 && age > 0) {
            (10 * currentWeight) + (6.25 * height) - (5 * age) + 5
        } else 0.0

        val tef = bmr * 0.115
        val tdeeActive = (bmr * 1.45) + tef
        val tdeeRest = (bmr * 1.1) + tef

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
                    // წონის ველი - გათიშული (Disabled)
                    SmallInput(
                        value = if(currentWeight > 0) currentWeight.toString() else "",
                        onValueChange = {}, // არაფერს აკეთებს
                        label = Strings.kg,
                        modifier = Modifier.weight(1f),
                        enabled = false // აი აქ ითიშება
                    )

                    SmallInput(
                        value = ageInput,
                        onValueChange = onAgeChange,
                        label = Strings.age,
                        modifier = Modifier.weight(1f)
                    )

                    SmallInput(
                        value = heightInput,
                        onValueChange = onHeightChange,
                        label = Strings.height,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF00)),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.width(60.dp).height(55.dp),
                        enabled = age > 0 && height > 0,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(Strings.save, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetabolismInfoItem("BMR", "${bmr.toInt()}")
                    MetabolismInfoItem(Strings.tdeeRest, "${tdeeRest.toInt()}")
                    MetabolismInfoItem(Strings.tdeeWorkout, "${tdeeActive.toInt()}")
                }
            }
        }
    }

    // დაამატე enabled პარამეტრი შენს SmallInput-შიც
    @Composable
    fun SmallInput(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier,
        enabled: Boolean = true // default-ად ჩართულია
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontSize = 10.sp) },
            modifier = modifier,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(color = if (enabled) Color.White else Color.Gray, fontSize = 14.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp)
        )
    }

    @Composable
    fun SmallInput(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontSize = 10.sp, color = Color.Gray) },
            modifier = modifier,
            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }

    @Composable
    fun MetabolismInfoItem(label: String, value: String) {
        Column {
            Text(label, color = Color(0xFFD4FF00), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 14.sp)
        }
    }

    @Composable
    fun DynamicsCard(history: List<WeightEntry>, installDate: LocalDate) {
        var selectedTab by remember { mutableIntStateOf(0) } // 0: დღე, 1: კვირა, 2: თვე
        val tabs = listOf(Strings.day, Strings.week, Strings.month)


        Card(
            modifier = Modifier.fillMaxWidth().height(280.dp),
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

                    // ტაბების გადამრთველი
                    Row(modifier = Modifier.background(Color.Black, RoundedCornerShape(100.dp)).padding(2.dp)) {
                        tabs.forEachIndexed { index, title ->
                            Text(
                                text = title,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(if (selectedTab == index) Color(0xFFD4FF00) else Color.Transparent)
                                    .clickable { selectedTab = index }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                color = if (selectedTab == index) Color.Black else Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (history.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(Strings.noData, color = Color.Gray)
                    }
                } else {
                    // სკროლადი ჩარტი
                    WeightBarChart(history, selectedTab, installDate)
                }
            }
        }
    }

    @Composable
    fun WeightInputCard(currentWeight: Double, inputValue: String, onValueChange: (String) -> Unit, onSave: () -> Unit) {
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
                        textStyle = TextStyle(color = Color.White,
                                textAlign = TextAlign.Center,
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,),
                        placeholder = {Text("$currentWeight",
                            modifier = Modifier.fillMaxWidth(),
                            style = TextStyle(
                                color = Color.Gray.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center,
                                fontSize = MaterialTheme.typography.titleLarge.fontSize
                            )
                            ) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4FF00)),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.width(120.dp).height( 60.dp),
                        contentPadding = PaddingValues(0.dp),
                        enabled = inputValue.isNotEmpty()
                    ) {
                        Text(Strings.save, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    @Composable
    fun HistoryRow(entry: WeightEntry, weightHistory: List<WeightEntry>) {
        val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
        val dateString = entry.date.format(formatter)

        // ვიღებთ წინა ჩანაწერს (თუ არსებობს), რომ შევადაროთ მატებაა თუ კლება
        // თუ სიაში ეს ბოლო ელემენტია, წინა არ იარსებებს
        val currentIndex = weightHistory.indexOf(entry)
        val previousWeight = if (currentIndex < weightHistory.size - 1) {
            weightHistory[currentIndex + 1].weight
        } else {
            entry.weight // თუ პირველივე ჩანაწერია, თავის თავს ვადარებთ
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(dateString, color = Color.Gray)

            // ფერის ლოგიკა:
            // თუ წონა მოვიმატეთ წინა ჩანაწერთან შედარებით - წითელი
            // თუ დავიკელით - მწვანე (ან პირიქით, გააჩნია მიზანს)
            val textColor = when {
                entry.weight > previousWeight -> Color.Red
                entry.weight < previousWeight -> Color.Green // შენი აპლიკაციის მწვანე/ყვითელი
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

    @Composable
    fun AverageWeightCard(viewModel: WeightViewModel = viewModel()): String {
        val history by viewModel.weightHistory.collectAsState(initial = emptyList())

        val average = if (history.isEmpty()) 0.00
        else history.map { it.weight }.average()

        return "%.2f".format(average)
    }

    @Composable
    fun WeightBarChart(history: List<WeightEntry>, periodType: Int, installDate: LocalDate) {
        // აქ უნდა მოხდეს მონაცემების დაჯგუფება პერიოდის მიხედვით
        // მაგალითად: დღეების მიხედვით ბოლო 7 ჩანაწერი
        val displayData = remember(history, periodType) {
            // ლოგიკა: history-ს გაფილტვრა/დაჯგუფება
            history.take(20).reversed() // დროებითი მაგალითი
        }

        LazyRow(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            reverseLayout = true // რომ უახლესი მარჯვნივ იყოს
        ) {
            items(displayData) { entry ->
                Column(
                    modifier = Modifier.width(45.dp).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // წონის ციფრი სვეტის თავზე
                    Text("${entry.weight}", color = Color.White, fontSize = 10.sp)

                    // სვეტი
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(0.7f * (entry.weight.toFloat() / 150f)) // პროპორციული სიმაღლე
                            .width(20.dp)
                            .background(Color(0xFFD4FF00), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    )

                    // თარიღი ქვემოთ
                    Text(
                        text = entry.date.dayOfMonth.toString(),
                        color = Color.Gray,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }