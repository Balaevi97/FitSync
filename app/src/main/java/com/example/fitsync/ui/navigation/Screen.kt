package com.example.fitsync.ui.navigation

import com.example.fitsync.R
import com.example.fitsync.util.Strings

sealed class Screen(val route: String, val icon: Int) {
    abstract val label: String
    object Today : Screen("today", R.drawable.ic_today){
        override val label: String get() = Strings.today
    }
    object Plan : Screen("plan",  R.drawable.ic_plan) {
        override val label: String get() = Strings.plan
    }
    object Calendar : Screen("calendar", R.drawable.ic_calendar){
        override val label: String get() = Strings.calendar
    }
    object Weight : Screen("weight", R.drawable.ic_weight){
        override val label: String get() = Strings.weight
    }
    object Stats : Screen("stats", R.drawable.ic_stats){
        override val label: String get() = Strings.statistics
    }
    object Catalog : Screen("catalog", R.drawable.ic_catalog) {
        override val label: String get() = Strings.catalog
    }

}