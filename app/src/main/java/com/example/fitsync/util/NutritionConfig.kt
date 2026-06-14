package com.example.fitsync.util

import android.content.SharedPreferences

/**
 * კვების გეგმის ორგანიზების რეჯიმი: დღეების მიხედვით ან ვარჯიშის/დასვენების დღის მიხედვით.
 */
object NutritionConfig {

    const val WORKOUT_DAY_INDEX = 100
    const val REST_DAY_INDEX = 101

    const val MODE_BY_DAY = "BY_DAY"
    const val MODE_WORKOUT_REST = "WORKOUT_REST"

    private const val KEY_MODE = "nutrition_mode"
    private const val KEY_TARGET_WORKOUT_DAYS = "target_workout_days"

    fun getMode(sharedPref: SharedPreferences?): String =
        sharedPref?.getString(KEY_MODE, MODE_BY_DAY) ?: MODE_BY_DAY

    fun setMode(sharedPref: SharedPreferences, mode: String) {
        sharedPref.edit().putString(KEY_MODE, mode).apply()
    }

    fun getTargetWorkoutDays(sharedPref: SharedPreferences?): Int =
        sharedPref?.getInt(KEY_TARGET_WORKOUT_DAYS, 0) ?: 0

    fun setTargetWorkoutDays(sharedPref: SharedPreferences, value: Int) {
        sharedPref.edit().putInt(KEY_TARGET_WORKOUT_DAYS, value).apply()
    }

    /**
     * "Workout Day / Rest Day" რეჯიმისთვის: თუ კვირაში დაგეგმილი ვარჯიშის დღეების რაოდენობა
     * ნაკლებია სამიზნეზე, მიჩნეულია, რომ ეს დასვენების დღეა (მიუხედავად დღევანდელი გეგმისა).
     * სხვა შემთხვევაში გამოიყენება დღევანდელი ვარჯიშის არსებობა.
     */
    fun isWorkoutDay(actualWorkoutDays: Int, targetWorkoutDays: Int, hasWorkoutToday: Boolean): Boolean {
        if (actualWorkoutDays < targetWorkoutDays) return false
        return hasWorkoutToday
    }
}
