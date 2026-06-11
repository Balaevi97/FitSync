package com.example.fitsync.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitsync.util.AppLanguage
import com.example.fitsync.util.LanguageConfig
import com.example.fitsync.util.Strings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun Header(
    title: String,
    subtitle: String = Strings.getToday,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = title,
                color = Color(0xFFD4FF33),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 20.sp,
                    fontFamily = Strings.fontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )
            Text(
                text = subtitle,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Surface(
            shape = RoundedCornerShape(100.dp),
            color = Color(0xFF1A1A1A)
        ) {
            Row(modifier = Modifier.padding(1.dp)) {
                LanguageButton(
                    text = "ქარ",
                    isSelected = LanguageConfig.currentLanguage == AppLanguage.GEORGIAN,
                    onClick = { LanguageConfig.setLanguage(context, AppLanguage.GEORGIAN) }
                )
                LanguageButton(
                    text = "ENG",
                    isSelected = LanguageConfig.currentLanguage == AppLanguage.ENGLISH,
                    onClick = { LanguageConfig.setLanguage(context, AppLanguage.ENGLISH) }
                )
            }
        }
    }
}

@Composable
fun LanguageButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (isSelected) Color(0xFFD4FF33) else Color.Transparent,
        onClick = onClick
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 15.dp),
            color = if (isSelected) Color.Black else Color.Gray,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun installationDate(): String {
    val context = LocalContext.current
    return remember {
        val info = context.packageManager
            .getPackageInfo(context.packageName, 0)
        Instant.ofEpochMilli(info.firstInstallTime)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
}