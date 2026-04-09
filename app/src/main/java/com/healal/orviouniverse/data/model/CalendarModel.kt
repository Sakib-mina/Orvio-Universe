package com.healal.orviouniverse.data.model

data class CalendarModel(
    val dayName: String,
    val dayNumber: String,
    val fullDate: String,
    var isSelected: Boolean = false
)