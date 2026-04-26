package com.example.fitsync.ui.today

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.fitsync.Header

import java.time.LocalDate
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import com.example.fitsync.util.Strings

@Composable
fun TodayScreen(allExercises: List<WorkoutPlanEntry>) {
    val todayIndex = (LocalDate.now().dayOfWeek.value - 1)

    val todayExercises = allExercises.filter { it.dayOfWeek == todayIndex }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 5.dp)
    ) {
        Header(
            title = Strings.appTitle,
            subtitle = Strings.getToday
        )

        if (todayExercises.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                RestDayView()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(todayExercises) { exercise ->
                    TodayExerciseItem(exercise = exercise)
                }
            }
        }
    }
}

@Composable
fun TodayExerciseItem(exercise: WorkoutPlanEntry) {
    var isChecked by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isChecked = !isChecked },
        color = if (isChecked) Color(0xFF1A1A1A).copy(alpha = 0.6f) else Color(0xFF121212),
        shape = RoundedCornerShape(16.dp),
        border = if (isChecked) BorderStroke(1.dp, Color(0xFFD4FF33)) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isChecked) Color(0xFFD4FF33) else Color.Transparent)
                        .border(2.dp, if (isChecked) Color(0xFFD4FF33) else Color.Gray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isChecked) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = exercise.exerciseName,
                        color = if (isChecked) Color.Gray else Color.White,
                        fontWeight = FontWeight.Bold,
                        style = if (isChecked) MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        ) else MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "${exercise.sets} x ${exercise.reps} • ${exercise.muscleGroup}",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                text = "${exercise.sets} " + Strings.sets + " • ${exercise.reps} " + Strings.reps + "  ${exercise.exerciseWeight} " + Strings.kg,
                color = if (isChecked) Color.Gray else Color(0xFFD4FF33),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun RestDayView() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🛋️", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = Strings.today,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = Strings.restDay,
            color = Color.Gray,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}