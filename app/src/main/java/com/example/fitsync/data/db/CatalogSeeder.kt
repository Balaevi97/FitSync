package com.example.fitsync.data.db

import android.content.Context
import com.example.fitsync.data.db.dao.WorkoutDao

/**
 * წინასწარ ჩაშენებული ვარჯიშების ([ExerciseSeed]) სინქრონიზაცია ლოკალურ ბაზასთან.
 *
 * იძახება აპლიკაციის ყოველ გაშვებაზე ([com.example.fitsync.WorkoutApplication]).
 * ინახავს ბოლოს ჩაწერილი პარტიის ვერსიას `user_prefs`-ში და ამატებს მხოლოდ იმ
 * ვარჯიშებს, რომლებიც ამ ვერსიის შემდეგ დაემატა. ამიტომ:
 *  - fresh install → ჩაიწერება ყველა ვარჯიში;
 *  - განახლება ახალი პარტიით → ჩაიწერება მხოლოდ ახალი, ძველი და მომხმარებლის
 *    შეყვანილი მონაცემები ხელუხლებელი რჩება;
 *  - უცვლელი ვერსია → არაფერი კეთდება (მხოლოდ ერთი int-ის წაკითხვა).
 *
 * მომხმარებლის მიერ წაშლილი pre-installed ვარჯიში უკან **არ** ბრუნდება, რადგან
 * ის პარტია უკვე დამუშავებულადაა მონიშნული.
 */
object CatalogSeeder {

    private const val PREFS_NAME = "user_prefs"
    private const val KEY_SEED_VERSION = "catalog_seed_version"

    @Volatile
    private var synced = false

    suspend fun sync(context: Context, dao: WorkoutDao) {
        if (synced) return
        synced = true

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val installedVersion = prefs.getInt(KEY_SEED_VERSION, 0)
        if (installedVersion >= ExerciseSeed.CURRENT_VERSION) return

        ExerciseSeed.exercisesAddedAfter(installedVersion).forEach { exercise ->
            dao.insertWorkoutList(exercise)
        }

        prefs.edit().putInt(KEY_SEED_VERSION, ExerciseSeed.CURRENT_VERSION).apply()
    }
}
