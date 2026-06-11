package com.example.fitsync.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitsync.ui.components.Header
import com.example.fitsync.ui.components.installationDate
import com.example.fitsync.util.Strings
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel = viewModel()) {
    val logs by viewModel.allLogs.collectAsState(initial = emptyList())
    val weights by viewModel.weightHistory.collectAsState(initial = emptyList())

    val today = remember { LocalDate.now() }

    val completedLogs = remember(logs) { logs.filter { it.isCompleted } }

    val workoutDates = remember(completedLogs) {
        completedLogs
            .map { LocalDate.ofEpochDay(it.date / 86400000L) }
            .distinct()
            .sorted()
    }

    val totalDays = workoutDates.size

    val weekStart = remember(today) {
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val monthStart = remember(today) { today.withDayOfMonth(1) }

    val thisWeekDays = remember(workoutDates, weekStart) {
        workoutDates.count { !it.isBefore(weekStart) && !it.isAfter(today) }
    }
    val thisMonthDays = remember(workoutDates, monthStart) {
        workoutDates.count { !it.isBefore(monthStart) && !it.isAfter(today) }
    }

    val avgWeight = remember(weights) {
        if (weights.isEmpty()) "—"
        else "${"%.1f".format(weights.map { it.weight }.average())} ${Strings.kg}"
    }

    val bestStreak = remember(workoutDates) { computeBestStreak(workoutDates) }
    val currentStreak = remember(workoutDates) { computeCurrentStreak(workoutDates, today) }

    val completionPct = remember(logs) {
        if (logs.isEmpty()) 0 else (completedLogs.size * 100 / logs.size)
    }

    val installDate = installationDate()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Header(title = Strings.statisticsHeader, subtitle = Strings.getToday)

        // ─── Stats Grid ───────────────────────────────────────────
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(
                    label = Strings.totalWorkouts,
                    value = "$totalDays",
                    unit = Strings.days,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = Strings.thisWeek,
                    value = "$thisWeekDays",
                    unit = Strings.days,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(
                    label = Strings.thisMont,
                    value = "$thisMonthDays",
                    unit = Strings.days,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = Strings.averageWeight,
                    value = avgWeight,
                    unit = "",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard(
                    label = Strings.maxSeries,
                    value = "$bestStreak",
                    unit = Strings.days,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = Strings.completion,
                    value = "$completionPct",
                    unit = "%",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // current streak banner

        if (currentStreak > 1) {
            Spacer(modifier = Modifier.height(12.dp))
            StreakBanner(currentStreak)
        }

        // ─── Workout Frequency Chart ──────────────────────────────
        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle(if (Strings.plan == "გეგმა") "ვარჯიშის სიხშირე" else "WORKOUT FREQUENCY")
        Spacer(modifier = Modifier.height(12.dp))
        WorkoutFrequencyChart(workoutDates = workoutDates, today = today)

        // ─── Muscle Group Breakdown ───────────────────────────────
        if (completedLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle(if (Strings.plan == "გეგმა") "კუნთის ჯგუფი" else "MUSCLE GROUPS")
            Spacer(modifier = Modifier.height(12.dp))
            MuscleGroupBreakdown(completedLogs)
        }

        // ─── Achievements ─────────────────────────────────────────
        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle(if (Strings.plan == "გეგმა") "მიღწევები" else "ACHIEVEMENTS")
        Spacer(modifier = Modifier.height(12.dp))
        AchievementsSection(
            totalDays = totalDays,
            bestStreak = bestStreak,
            weightCount = weights.size,
            installDate = installDate
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ─── Streak computation ────────────────────────────────────────────────────

fun computeBestStreak(sortedDates: List<LocalDate>): Int {
    if (sortedDates.isEmpty()) return 0
    var best = 1
    var current = 1
    for (i in 1 until sortedDates.size) {
        if (ChronoUnit.DAYS.between(sortedDates[i - 1], sortedDates[i]) == 1L) {
            current++
            if (current > best) best = current
        } else {
            current = 1
        }
    }
    return best
}

fun computeCurrentStreak(sortedDates: List<LocalDate>, today: LocalDate): Int {
    if (sortedDates.isEmpty()) return 0
    var streak = 0
    var check = today
    for (date in sortedDates.reversed()) {
        if (date == check || date == check.minusDays(1)) {
            streak++
            check = date
        } else if (date.isBefore(check)) {
            break
        }
    }
    return streak
}

// ─── Section Title ─────────────────────────────────────────────────────────

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 1.sp
    )
}

// ─── Stat Card ─────────────────────────────────────────────────────────────

@Composable
fun StatCard(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(label, color = Color.Gray, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                value,
                color = Color(0xFFD4FF33),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 30.sp
            )
            if (unit.isNotBlank()) {
                Text(unit, color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

// ─── Streak Banner ─────────────────────────────────────────────────────────

@Composable
fun StreakBanner(streak: Int) {
    val label = if (Strings.plan == "გეგმა")
        "🔥 $streak-დღიანი სერია მიმდინარეობს!"
    else
        "🔥 $streak-day streak going!"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A00)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFFD4FF33),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

// ─── Workout Frequency Chart ───────────────────────────────────────────────

@Composable
fun WorkoutFrequencyChart(workoutDates: List<LocalDate>, today: LocalDate) {
    if (workoutDates.isEmpty()) {
        EmptyState(if (Strings.plan == "გეგმა") "ვარჯიში ჯერ არ გაქვს ჩაწერილი" else "No workouts logged yet")
        return
    }

    // Build weekly bars: each bar = count of workout days in that week
    val firstWeekStart = workoutDates.first()
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val currentWeekStart = today
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekCount = ChronoUnit.WEEKS.between(firstWeekStart, currentWeekStart).toInt() + 1

    data class WeekBar(val label: String, val count: Int, val isCurrentWeek: Boolean)

    val bars = (0 until weekCount).map { i ->
        val wStart = firstWeekStart.plusWeeks(i.toLong())
        val wEnd = wStart.plusDays(6)
        val count = workoutDates.count { !it.isBefore(wStart) && !it.isAfter(wEnd) }
        WeekBar(
            label = "${wStart.dayOfMonth}/${wStart.monthValue}",
            count = count,
            isCurrentWeek = wStart == currentWeekStart
        )
    }

    val maxCount = bars.maxOf { it.count }.coerceAtLeast(1)
    val listState = rememberLazyListState()

    LaunchedEffect(bars) {
        if (bars.isNotEmpty()) listState.scrollToItem((bars.size - 1).coerceAtLeast(0))
    }

    Card(
        modifier = Modifier.fillMaxWidth().height(180.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
        shape = RoundedCornerShape(14.dp)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            state = listState
        ) {
            items(bars) { bar ->
                val fraction = bar.count.toFloat() / maxCount.toFloat()
                val animated by animateFloatAsState(
                    targetValue = fraction.coerceAtLeast(if (bar.count > 0) 0.05f else 0f),
                    animationSpec = tween(600),
                    label = "bar"
                )
                Column(
                    modifier = Modifier.width(40.dp).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (bar.count > 0) {
                        Text(
                            "${bar.count}",
                            color = if (bar.isCurrentWeek) Color(0xFFD4FF33) else Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .fillMaxHeight(animated)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                when {
                                    bar.count == 0 -> Color(0xFF2A2A2C)
                                    bar.isCurrentWeek -> Color(0xFFD4FF33)
                                    else -> Color(0xFF3A3A3C)
                                }
                            )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        bar.label,
                        color = if (bar.isCurrentWeek) Color(0xFFD4FF33) else Color.Gray,
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ─── Muscle Group Breakdown ────────────────────────────────────────────────

@Composable
fun MuscleGroupBreakdown(completedLogs: List<com.example.fitsync.data.db.entry.WorkoutLogEntry>) {
    val grouped = completedLogs
        .groupBy { Strings.getMuscleGroupDisplayName(it.muscleGroup) }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }

    val total = grouped.sumOf { it.value }.coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            grouped.forEach { (muscle, count) ->
                val fraction = count.toFloat() / total.toFloat()
                val animated by animateFloatAsState(
                    targetValue = fraction,
                    animationSpec = tween(600),
                    label = "muscle_$muscle"
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        muscle,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.width(100.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFF2A2A2C))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animated)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color(0xFFD4FF33))
                        )
                    }
                    Text(
                        "$count",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(28.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

// ─── Achievements ─────────────────────────────────────────────────────────

data class Achievement(
    val emoji: String,
    val titleKa: String,
    val titleEn: String,
    val descKa: String,
    val descEn: String,
    val unlocked: Boolean
)

@Composable
fun AchievementsSection(
    totalDays: Int,
    bestStreak: Int,
    weightCount: Int,
    installDate: String
) {
    val isGeo = Strings.plan == "გეგმა"

    val achievements = listOf(
        Achievement("🏃", "პირველი ნაბიჯი", "First Step",
            "პირველი ვარჯიში ჩაწერე", "Logged your first workout",
            totalDays >= 1),
        Achievement("🔥", "კვირის მეომარი", "Week Warrior",
            "7 დღე ზედიზედ ვარჯიში", "7-day workout streak",
            bestStreak >= 7),
        Achievement("💪", "მუდმივობა", "Consistency",
            "30 სხვადასხვა დღე ვარჯიში", "Worked out 30 different days",
            totalDays >= 30),
        Achievement("🦾", "დედიკაცია", "Dedication",
            "100 სხვადასხვა დღე ვარჯიში", "Worked out 100 different days",
            totalDays >= 100),
        Achievement("⚖️", "წონის ტრეკერი", "Weight Tracker",
            "10-ჯერ წონა ჩაწერე", "Logged weight 10 times",
            weightCount >= 10),
        Achievement("🏆", "მარათონელი", "Marathon Runner",
            "30-დღიანი სერია", "30-day streak",
            bestStreak >= 30)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        achievements.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { achievement ->
                    AchievementCard(achievement = achievement, isGeo = isGeo, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement, isGeo: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (achievement.unlocked) Color(0xFF1A1A00) else Color(0xFF1C1C1E)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(achievement.emoji, fontSize = 24.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                if (isGeo) achievement.titleKa else achievement.titleEn,
                color = if (achievement.unlocked) Color(0xFFD4FF33) else Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                if (isGeo) achievement.descKa else achievement.descEn,
                color = if (achievement.unlocked) Color.White else Color(0xFF444444),
                fontSize = 10.sp,
                lineHeight = 13.sp
            )
        }
    }
}

// ─── Empty State ───────────────────────────────────────────────────────────

@Composable
fun EmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1C1C1E)),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}