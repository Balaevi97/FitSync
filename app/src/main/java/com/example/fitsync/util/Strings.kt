import androidx.compose.ui.text.font.FontFamily
import java.text.SimpleDateFormat
import java.time.Month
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
    val calendarHeader: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კალენდარი" else "Calendar"
    val weight: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "წონა" else "Weight"
    val statistics: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სტატ." else "Stats"

    val fontFamily: FontFamily = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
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

    val workout: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ვარჯიში" else "Workout"
    val nutrition: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კვება" else "Nutrition"

    val cancel: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "გაუქმება" else "Cancel"

    val delete: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "წაშლა" else "Delete"
    val save: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "შენახვა" else "Save"
    val kg: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კგ" else "Kg"
    val sets: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "მისვლა" else "Sets"
    val workoutName: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სახელი / კუნთი" else "Workout Name / Muscle Group"
    val editWorkout: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ვარჯიშის რედაქტირება" else "Edit Workout"
    val reps: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "გამეორ." else "Reps"
    val edit: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "რედაქტ." else "Edit"
    val emptyList: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სია ცარიელია. დააჭირე + ღილაკს" else "List is empty. Tap + button to add"
    val restDay: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დასვენების დღეა. კარგად ისვენე! 🛋️" else "Rest Day. Enjoy your day! 🛋️"

    val month: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "თვე" else "Month"
    val week: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კვირა" else "Week"
    val plannedExercises: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ამ დღეს ვარჯიში არ გაქვს დაგეგმილი" else "There are no exercises planned for this day"
    val planned: String
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დაგეგმილი" else "Planned"

    val getLocalDateForLanguage: Locale
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) Locale.forLanguageTag("ka") else Locale.forLanguageTag("en")

    val dayOfWeek: List<String>
        get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
        listOf("ორშ", "სამ", "ოთხ", "ხუთ", "პარ", "შაბ", "კვი")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
}