package com.example.fitsync.ui.calendar


import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.fitsync.ui.components.Header
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import com.example.fitsync.ui.plan.WorkoutViewModel
import com.example.fitsync.util.Strings
import com.example.fitsync.util.WeekUtils

@Composable
fun CalendarScreen(allExercises: List<WorkoutPlanEntry>) {
    var isMonthView by remember { mutableStateOf(true) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 5.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Header(title = Strings.calendarHeader, subtitle = Strings.getToday)

        CalendarViewSwitcher(isMonthView) { isMonthView = it }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            if (isMonthView) {
                MonthCalendarView(selectedDate, onDateSelected = { selectedDate = it })
            } else {
                WeekCalendarView(selectedDate, onDateSelected = { selectedDate = it })
            }

            Spacer(modifier = Modifier.height(24.dp))

            WorkoutSummaryCard(selectedDate = selectedDate, allExercises = allExercises)

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
@Composable
fun MonthCalendarView(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val yearMonth = YearMonth.from(selectedDate)
    val daysInMonth = yearMonth.lengthOfMonth()

    val firstOfMonth = yearMonth.atDay(1)
    val firstDayOfWeek = firstOfMonth.dayOfWeek.value

    val daysBefore = firstDayOfWeek - 1
    val prevMonth = yearMonth.minusMonths(1)
    val daysInPrevMonth = prevMonth.lengthOfMonth()

    val totalCellsNeeded = daysBefore + daysInMonth
    val rowsNeeded = if (totalCellsNeeded % 7 == 0) totalCellsNeeded / 7 else (totalCellsNeeded / 7) + 1

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        CalendarNavigationHeader(yearMonth, selectedDate, onDateSelected)

        Spacer(modifier = Modifier.height(16.dp))

        WeekDaysHeader()

        Spacer(modifier = Modifier.height(8.dp))

        Column {
            for (row in 0 until rowsNeeded) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val index = row * 7 + col
                        val dateToShow: LocalDate
                        val isCurrentMonth: Boolean

                        when {
                            index < daysBefore -> {

                                dateToShow = prevMonth.atDay(daysInPrevMonth - daysBefore + index + 1)
                                isCurrentMonth = false
                            }
                            index < daysBefore + daysInMonth -> {

                                dateToShow = yearMonth.atDay(index - daysBefore + 1)
                                isCurrentMonth = true
                            }
                            else -> {

                                dateToShow = yearMonth.plusMonths(1).atDay(index - (daysBefore + daysInMonth) + 1)
                                isCurrentMonth = false
                            }
                        }
                        CalendarDayCell(
                            date = dateToShow,
                            isSelected = dateToShow == selectedDate,
                            isCurrentMonth = isCurrentMonth,
                            onDateSelected = onDateSelected,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    date: LocalDate,
    isSelected: Boolean,
    isCurrentMonth: Boolean,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFFD4FF33) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFFD4FF33) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onDateSelected(date) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            color = when {
                isSelected -> Color.Black
                isCurrentMonth -> Color.White
                else -> Color.DarkGray
            },
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
fun CalendarNavigationHeader(yearMonth: YearMonth, selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onDateSelected(selectedDate.minusMonths(1)) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Color.White)
        }
        Text(
            text = "${yearMonth.month.getDisplayName(TextStyle.FULL, Strings.getLocalDateForLanguage)} ${yearMonth.year}",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = { onDateSelected(selectedDate.plusMonths(1)) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
        }
    }
}

@Composable
fun WeekDaysHeader() {
    Row(modifier = Modifier.fillMaxWidth()) {
        Strings.dayOfWeek.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun WeekCalendarView(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {

    val firstDayOfWeek = selectedDate.minusDays((selectedDate.dayOfWeek.value - 1).toLong())

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        (0..6).forEach { dayOffset ->
            val date = firstDayOfWeek.plusDays(dayOffset.toLong())
            val isSelected = date == selectedDate

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFFD4FF33) else Color(0xFF1A1A1A))
                    .clickable { onDateSelected(date) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Strings.getLocalDateForLanguage),
                    color = if (isSelected) Color.Black else Color.Gray,
                    fontSize = 10.sp
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    color = if (isSelected) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun CalendarViewSwitcher(isMonthView: Boolean, onViewChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(43.dp)
            .background(Color(0xFF1A1A1A), RoundedCornerShape(100.dp))
            .padding(4.dp)
    ) {
        listOf(Strings.month, Strings.week).forEach { view ->
            val isSelected = (view == Strings.month && isMonthView) || (view == Strings.week && !isMonthView)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(100.dp))
                    .background(if (isSelected) Color(0xFFD4FF33) else Color.Transparent)
                    .clickable { onViewChange(view == Strings.month) },
                contentAlignment = Alignment.Center
            ) {
                Text(view,
                    color = if (isSelected) Color.Black else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = Strings.fontFamily)
            }
        }
    }
}

@Composable
fun WorkoutSummaryCard(
    selectedDate: LocalDate,
    allExercises: List<WorkoutPlanEntry>,
    workoutViewModel: WorkoutViewModel = viewModel()
) {
    val dayOfWeekIndex = (selectedDate.dayOfWeek.value - 1)

    val usedWeekIndices = remember(allExercises) { allExercises.map { it.weekIndex }.distinct() }
    val weekIndex = remember(usedWeekIndices, selectedDate) { WeekUtils.weekIndexForDate(usedWeekIndices, selectedDate) }

    val exercisesForDay = allExercises.filter { it.dayOfWeek == dayOfWeekIndex && it.weekIndex == weekIndex }

    val dayLogs by workoutViewModel.getLogsForDate(selectedDate)
        .collectAsState(initial = emptyList())

    val relevantLogs = dayLogs.filter { log -> exercisesForDay.any { it.exerciseName == log.exerciseName } }
    val completedCount = relevantLogs.count { it.isCompleted }
    val progress = if (exercisesForDay.isEmpty()) 0f
        else completedCount.toFloat() / exercisesForDay.size.toFloat()
    val progressPercent = (progress * 100).toInt()

    Surface(
        color = Color(0xFF121212),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFD4FF33))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("$progressPercent%", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = Color(0xFFD4FF33),
                trackColor = Color.DarkGray,
                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (exercisesForDay.isEmpty()) {
                Text(Strings.plannedExercises, color = Color.Gray, fontSize = 14.sp)
            } else {
                exercisesForDay.forEach { exercise ->
                    val log = relevantLogs.find { it.exerciseName == exercise.exerciseName }
                    WorkoutLogRow(
                        title = "${exercise.exerciseName} / ${exercise.muscleGroup}",
                        subtitle = Strings.planned + ": ${exercise.exerciseName} x ${exercise.reps}  •  ${exercise.exerciseWeight}" + Strings.kg,
                        isCompleted = log?.isCompleted ?: false
                    )
                }
            }
        }
    }
}

@Composable
fun WorkoutLogRow(title: String, subtitle: String, isCompleted: Boolean) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) Color(0xFFD4FF33) else Color.Transparent)
                    .border(2.dp, if (isCompleted) Color(0xFFD4FF33) else Color.Gray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(12.dp), tint = Color.Black)
                }
            }
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = subtitle,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(top = 8.dp),
            thickness = 1.dp,
            color = Color(0xFF1A1A1A)
        )
    }
}