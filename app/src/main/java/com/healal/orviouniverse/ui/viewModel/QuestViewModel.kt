package com.healal.orviouniverse.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healal.orviouniverse.data.model.Quest
import com.healal.orviouniverse.data.repository.QuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestViewModel @Inject constructor(
    private val repository: QuestRepository
) : ViewModel() {
    private val _allQuests = MutableStateFlow<List<Quest>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")

    val filteredQuests =
        combine(_allQuests, _searchQuery, _selectedCategory) { quests, query, category ->
            quests.filter { quest ->
                val matchesSearch = quest.title.contains(query, ignoreCase = true)
                val matchesCategory =
                    category == "All" || quest.category.equals(category, ignoreCase = true)
                matchesSearch && matchesCategory
            }.sortedByDescending { it.id }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        observeQuests()
    }

    private fun observeQuests() {
        viewModelScope.launch {
            repository.getQuests().collect { snapshot ->
                _allQuests.value = snapshot.toObjects(Quest::class.java)
            }
        }
    }

    fun addQuest(quest: Quest) {
        viewModelScope.launch { repository.addQuest(quest) }
    }

    fun updateQuest(quest: Quest) {
        viewModelScope.launch { repository.updateQuest(quest) }
    }

    fun toggleQuestCompletion(quest: Quest) {
        if (!quest.isCompleted) {
            val updatedQuest = quest.copy(isCompleted = true)
            viewModelScope.launch {
                repository.updateQuest(updatedQuest)
            }
        }
    }

    fun deleteQuest(quest: Quest) {
        viewModelScope.launch { repository.deleteQuest(quest.id) }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }
}