import androidx.compose.ui.text.font.FontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Strings {
    val appTitle: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დღევანდელი ვარჯიში" else "Today's Workout"
    val today: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დღეს" else "Today"
    val plan: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "გეგმა" else "Plan"
    val calendar: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კალენდ." else "Calendar"
    val weight: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "წონა" else "Weight"
    val statistics: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სტატ." else "Stats"



    val fontFamily: FontFamily
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
            FontFamily.Serif
        } else {
            FontFamily.Serif
        }
    val getToday: String
        get() {
            val date = Date()
            val locale = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
                Locale.forLanguageTag("ka-GE")
            } else {
                Locale.ENGLISH
            }
            val formatter = SimpleDateFormat("EEE - dd/MM/yyyy", locale)
            return formatter.format(date)
        }
}