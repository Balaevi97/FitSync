package com.example.fitsync.util

import androidx.compose.ui.text.font.FontFamily
    import java.text.SimpleDateFormat
    import java.util.Date
    import java.util.Locale

    object Strings {
        val appTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "რა გვაქვს დღეს" else "What's Today"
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
        val catalog: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კატალ." else "Catalog"

        val catalogHead: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კატალოგი" else "Catalog"

        val statisticsHeader: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სტატისტიკა" else "Statistics"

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
        val addWorkout: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ვარჯიშის დამატება" else "Add Workout"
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

        val weekA: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კვირა A" else "Week A"

        val weekB: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კვირა B" else "Week B"

        val day: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დღე" else "Day"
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

        val dynamics: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დინამიკა" else "Dynamics"

        val noData: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "მონაცემი არ არის" else "There in not any data"

        val history: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ისტორია" else "History"

        val todayWeight: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დღევანდელი წონა" else "Today's Weight"

        val totalWorkouts: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ჯამური ვარჯიში" else "Total Workouts"

        val days: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დღე" else "Days"

        val thisWeek: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ამ კვირაში" else "This Week"

        val thisMont: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ამ თვეში" else "This Month"

        val averageWeight: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "საშუალო წონა" else "Average Weights"

        val maxSeries: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "მაქს. სერია" else "Max. Series"

        val completion: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "შესრულების %" else "Completion %"

        val startDate: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დაწყ. თარ." else "Start Date"

        val piece: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ც." else "P."

        val gr: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "გრ." else "gr."

        val grams: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "გრამი" else "Grams"

        val nutritionAdd: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "პროდუქტის დამატება" else "Add Nutrition"
        val nutritionEdit: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "პროდუქტის რედაქტირება" else "Edit Nutrition"

        val nutritionProductName: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "პროდუქტის სახელი" else "Product Name"

        val quantity: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "რაოდ." else "Quantity"

        val protein: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ცილა" else "Protein"

        val fat: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ცხიმი" else "Fat"

        val carbs: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ნახშ." else "Carbs"

        val nameError: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სავალდებულოა" else "Required"

        val areYouSure: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ნამდვილად გსურთ წაშლა? ამ მოქმედების დაბრუნება შეუძლებელია." else "Are you sure you want to delete? This action cannot be undone."

        val close: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დახურვა" else "Close"

        val add: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დამატება" else "Add"

        val name: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დასახელება" else "Name"

        val required: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სავალდებულოა" else "Required"

        val eatingTime: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კვების დრო" else "Eating Time"

        val timeOfDay: List<String>
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
                listOf("საუზმე", "სადილი", "სამხარი","ვახშამი")
            } else {
                listOf("Breakfast", "Lunch", "Afternoon Snack", "Dinner")
            }

        val calories: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კკალ" else "kcal"

        val selectNecessary: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "მიუთითეთ ერთ-ერთი მაინც *" else "Please select at least one"

        val foodToTalCalories: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "საკვების ჯამური კალორიები" else "Food Total Calories"

        val pcs: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ცალი" else "pcs"

        val tdeeWorkout: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "TDEE (ვარჯიში)" else "TDEE (Workout)"

        val tdeeRest: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "TDEE (დასვენება)" else "TDEE (Rest Day)"

        val TDEE: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დღიური ენერგიის ჯამური დანახარჯი" else "TDEE (Total Daily Energy Expenditure)"

        val age: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ასაკი (წელი)" else "Age (Year)"

        val height: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სიმაღლე (სმ)" else "Height (cm)"

        val achievementsLog: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ვარჯიშებს ჩაწერ, მიღწევები გაიხსნება!" else "Log workouts to unlock achievements!"

        val selectWeek: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "აირჩიე კვირა" else "Select Week"

        val selectDay: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "აირჩიე დღე" else "Select Day"
    }