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

        val fontFamily = FontFamily.Serif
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
        val emptyList: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სია ცარიელია. დააჭირე + ღილაკს" else "List is empty. Tap + button to add"
        val addToEmptyList: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "სია ცარიელია. გეგმა გვერდზე დაამატე კვება" else "List is empty. Add food on Plan page"
        val restDay: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დასვენების დღეა. კარგად ისვენე! 🛋️" else "Rest Day. Enjoy your day! 🛋️"

        val month: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "თვე" else "Month"

        val weeks: List<String>
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
                listOf("კვირა 1", "კვირა 2", "კვირა 3", "კვირა 4")
            } else {
                listOf("Week 1", "Week 2", "Week 3", "Week 4")
            }

        val week: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კვირა" else "Week"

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

        val totalVolume: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ჯამური წონა" else "Total Volume"

        val completion: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "შესრულების %" else "Completion %"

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

        // ჯამური მაკროელემენტების სახელები (გეგმის გვერდის ქვედა ბარისთვის)
        val totalMacroLabels: List<String>
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
                listOf("ჯამური ცილა", "ჯამური ცხიმი", "ჯამური ნახშ.")
            } else {
                listOf("Total Protein", "Total Fat", "Total Carbs")
            }

        // TodayScreen-ზე ყველა ვარჯიშის დასრულებისას გამოსაჩენი წარწერა
        val allExercisesDone: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "შესანიშნავია! ყველა ვარჯიში დასრულებულია 🎉" else "Great job! All exercises done 🎉"

        val areYouSure: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ნამდვილად გსურთ წაშლა? ამ მოქმედების დაბრუნება შეუძლებელია." else "Are you sure you want to delete? This action cannot be undone."

        val exerciseAlreadyExists: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ეს ვარჯიში უკვე დამატებულია ამ დღეს" else "This exercise is already added for this day"

        val close: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "დახურვა" else "Close"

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
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ჯამური კალორიები" else "Total Calories"

        val macrosCalories: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "მაკროს კალორიები " else "Macro calories "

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

        val selectWeek: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "აირჩიე კვირა" else "Select Week"

        val selectDay: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "აირჩიე დღე" else "Select Day"

        private val muscleGroupKa = listOf("ბიცეფსი", "ტრიცეფსი", "მკერდი", "ზურგი", "მუცელი", "ფეხი/წვივი", "მაჯა/წინამკლავი", "მხარი", "კისერი", "ტრაპეცია", "კარდიო")
        private val muscleGroupEn = listOf("Biceps", "Triceps", "Chest", "Back", "Abs", "Legs/Calf", "Wrist/Forearms", "Shoulders", "Neck", "Trapezius", "Cardio")

        val muscleGroup: List<String>
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) muscleGroupKa else muscleGroupEn

        val comment: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კომენტარი" else "Comment"
        val muscleGroupLabel: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "კუნთის ჯგუფი" else "Muscle Group"

        val allMuscleGroups: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ყველა" else "All"

        val water: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "წყალი" else "Water"

        val litre: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "ლ" else "L"

        val waterReminderTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) "💧 წყლის შეხსენება" else "💧 Water Reminder"

        fun waterReminderMessage(time: String, amount: String): String =
            if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "უკვე $time საათია — დალიე $amount ლ წყალი?"
            else
                "It's already $time — have you had ${amount}L of water?"

        val monthNames: List<String>
            get() {
                val locale = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN) {
                    androidx.core.os.LocaleListCompat.forLanguageTags("ka-GE").get(0)!!
                } else {
                    Locale.ENGLISH
                }
                return (1..12).map { monthNum ->
                    java.time.Month.of(monthNum)
                        .getDisplayName(java.time.format.TextStyle.SHORT, locale)
                        .replaceFirstChar { it.uppercase() }
                }
            }

        val caloricDeficit: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "კალორიული დეფიციტი" else "Caloric Deficit"

        val targetRest: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "სამიზნე (დასვენება)" else "Target (Rest)"

        val targetWorkout: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "სამიზნე (ვარჯიში)" else "Target (Workout)"

        // ენის არჩევის დიალოგი (აპლიკაციის პირველივე გაშვებისას)
        const val chooseLanguageTitle: String = "აირჩიეთ ენა / Choose your language"
        const val georgianLanguageName: String = "ქართული"
        const val englishLanguageName: String = "English"

        // საკუთარი წყლის შეხსენების განრიგი (წონის გვერდი)
        val customWaterScheduleTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "წყლის შეხსენების განრიგი" else "Water Reminder Schedule"

        val customWaterScheduleEnable: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "შეხსენებების მიღება" else "Get reminders"

        val addTime: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "+ დროის დამატება" else "+ Add time"

        val noCustomTimes: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "დაამატე საათი, როცა გინდა შეხსენება" else "Add a time to get reminders"

        // კვების გეგმის ორგანიზების მეთოდის არჩევა (პირველი დამატებისას)
        val nutritionOrganizeTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "როგორ ორგანიზება გვინდა კვების გეგმა?" else "How should the nutrition plan be organized?"

        val byDayMethod: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "დღეების მიხედვით" else "By Day"

        val workoutRestMethod: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "ვარჯიშის დღე / დასვენების დღე" else "Workout Day / Rest Day"

        val workoutDayLabel: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "ვარჯიშის დღე" else "Workout Day"

        val restDayLabel: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "დასვენების დღე" else "Rest Day"

        val targetWorkoutDaysLabel: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "სამიზნე ვარჯიშების რაოდენობა კვირაში" else "Target number of workouts per week"

        val confirm: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "დადასტურება" else "Confirm"

        // სტატისტიკის გვერდის სექციების სათაურები
        val workoutFrequencyTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "ვარჯიშის სიხშირე" else "WORKOUT FREQUENCY"

        val muscleGroupsTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "კუნთის ჯგუფი" else "MUSCLE GROUPS"

        val achievementsTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "მიღწევები" else "ACHIEVEMENTS"

        val noWorkoutsLoggedYet: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "ვარჯიში ჯერ არ გაქვს ჩაწერილი" else "No workouts logged yet"

        // მიღწევები (Achievements)
        val achievementFirstStepTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "პირველი ნაბიჯი" else "First Step"

        val achievementFirstStepDesc: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "პირველი ვარჯიში ჩაწერე" else "Logged your first workout"

        val achievementWeekWarriorTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "კვირის მეომარი" else "Week Warrior"

        val achievementWeekWarriorDesc: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "7 დღე ზედიზედ ვარჯიში" else "7-day workout streak"

        val achievementConsistencyTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "მუდმივობა" else "Consistency"

        val achievementConsistencyDesc: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "30 სხვადასხვა დღე ვარჯიში" else "Worked out 30 different days"

        val achievementDedicationTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "დედიკაცია" else "Dedication"

        val achievementDedicationDesc: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "100 სხვადასხვა დღე ვარჯიში" else "Worked out 100 different days"

        val achievementWeightTrackerTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "წონის ტრეკერი" else "Weight Tracker"

        val achievementWeightTrackerDesc: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "10-ჯერ წონა ჩაწერე" else "Logged weight 10 times"

        val achievementMarathonRunnerTitle: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "მარათონელი" else "Marathon Runner"

        val achievementMarathonRunnerDesc: String
            get() = if (LanguageConfig.currentLanguage == AppLanguage.GEORGIAN)
                "30-დღიანი სერია" else "30-day streak"

        // muscleGroup სტრინგიდან display სახელი
        fun getMuscleGroupDisplayName(stored: String): String {
            val index = muscleGroupKa.indexOf(stored).takeIf { it >= 0 } ?: muscleGroupEn.indexOf(stored)
            return if (index >= 0) muscleGroup.getOrElse(index) { stored } else stored
        }

        // ნაჩვენები (მიმდინარე ენის) კუნთის ჯგუფის სახელიდან ენისგან დამოუკიდებელი (En) საკვანძო მნიშვნელობა
        fun toCanonicalMuscleGroup(displayed: String): String {
            val index = muscleGroup.indexOf(displayed)
            return if (index >= 0) muscleGroupEn[index] else displayed
        }

        // რიცხვის ფორმატირება: მთელ რიცხვებს ვაჩვენებთ მთელ რიცხვად, ათწილადებს - ათწილადად
        fun formatValue(value: Double): String {
            return if (value == value.toLong().toDouble()) value.toLong().toString()
            else "%.2f".format(value).trimEnd('0').trimEnd('.')
        }

    }