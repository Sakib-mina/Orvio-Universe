package com.healal.orviouniverse.data.model

data class Habit(
    val id: String = "",
    val name: String = "",
    val streak: Int = 0,
    val iconType: String = "meditation",
    val completedDays: List<String> = emptyList(),
    val userId: String = ""
)