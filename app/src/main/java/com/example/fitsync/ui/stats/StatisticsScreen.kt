
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fitsync.TodayHeader
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitsync.installationDate
import com.example.fitsync.ui.weight.AverageWeightCard


@Composable
fun StatisticsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        
        TodayHeader(
            title = Strings.statisticsHeader,
            subtitle = Strings.getToday
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 6 საინფორმაციო ბარათი (Grid)
        StatsGrid()

        Spacer(modifier = Modifier.height(32.dp))

        // ვარჯიშის სიხშირე (გრაფიკის სექცია)
        SectionHeader(if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ვარჯიშის სიხშირე" else "WORKOUT FREQUENCY")

        Spacer(modifier = Modifier.height(16.dp))

        // გრაფიკის Placeholder
        ChartPlaceholder()

        Spacer(modifier = Modifier.height(32.dp))

        // მიღწევები
        SectionHeader(if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "მიღწევები" else "ACHIEVEMENTS")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "ვარჯიშებს ჩაწერ, მიღწევები გაიხსნება!"
            else "Log workouts to unlock achievements!",
            color = Color.Gray,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(100.dp)) // ქვედა მენიუსთვის ადგილი
    }
}

@Composable
fun StatsGrid(viewModel: WeightViewModel = viewModel()) {
    val history by viewModel.weightHistory.collectAsState(initial = emptyList())
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsCard(Strings.totalWorkouts, "", Strings.days + "\n" + Strings.startDate + ": " + installationDate(), Modifier.weight(1f))
            StatsCard(Strings.thisWeek, "", Strings.days, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsCard(Strings.thisMont, "", Strings.days, Modifier.weight(1f))
            StatsCard(Strings.averageWeight, AverageWeightCard(), Strings.kg, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatsCard(Strings.maxSeries, "", Strings.days, Modifier.weight(1f))
            StatsCard(Strings.completion, "", "%", Modifier.weight(1f))
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )
}

@Composable
fun ChartPlaceholder() {
    // აქ მოდის ის დიდი ბარათი, სადაც გრაფიკი იქნება
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            // გრაფიკის ხაზების იმიტაცია (placeholder)
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val dates = listOf("16/2", "23/2", "2/3", "9/3", "16/3", "23/3", "30/3", "6/4")
                dates.forEach { date ->
                    Text(date, color = Color.DarkGray, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun StatsCard(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),

        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = Color(0xFFD4FF00), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(unit, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
    }
}