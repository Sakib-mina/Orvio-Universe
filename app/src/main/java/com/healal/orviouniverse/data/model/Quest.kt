package com.healal.orviouniverse.data.model

data class Quest(
    val id: String = "",
    val title: String = "",
    val category: String = "All",
    @field:JvmField
    val isCompleted: Boolean = false,
    val userId: String = ""
)