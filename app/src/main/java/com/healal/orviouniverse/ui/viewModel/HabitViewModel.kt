package com.healal.orviouniverse.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.model.Habit
import com.healal.orviouniverse.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val _addHabitStatus = MutableStateFlow<Resource<Boolean>>(Resource.Idle)
    val addHabitStatus = _addHabitStatus.asStateFlow()

    private val _deleteStatus = MutableStateFlow<Resource<Boolean>>(Resource.Idle)
    val deleteStatus = _deleteStatus.asStateFlow()

    private val _habits = MutableStateFlow<Resource<List<Habit>>>(Resource.Idle)
    val habits = _habits.asStateFlow()

    init { fetchHabits() }

    fun fetchHabits() {
        viewModelScope.launch {
            repository.getHabits().collect { _habits.value = it }
        }
    }

    fun createHabit(name: String, icon: String) {
        viewModelScope.launch {
            repository.addHabit(Habit(name = name, iconType = icon)).collect { _addHabitStatus.value = it }
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId).collect { _deleteStatus.value = it }
        }
    }

    fun toggleHabit(habit: Habit, isChecked: Boolean) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val newList = habit.completedDays.toMutableList()
        var currentStreak = habit.streak

        if (isChecked) {
            if (!newList.contains(today)) {
                newList.add(today)
                currentStreak += 1
            }
        } else {
            if (newList.contains(today)) {
                newList.remove(today)
                currentStreak = if (currentStreak > 0) currentStreak - 1 else 0
            }
        }

        viewModelScope.launch {
            repository.toggleHabit(habit.id, newList, currentStreak)
        }
    }

    fun resetStatus() {
        _addHabitStatus.value = Resource.Idle
        _deleteStatus.value = Resource.Idle
    }
}