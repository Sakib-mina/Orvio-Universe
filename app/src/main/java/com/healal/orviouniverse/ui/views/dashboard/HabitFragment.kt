package com.healal.orviouniverse.ui.views.dashboard

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.model.Habit
import com.healal.orviouniverse.databinding.DialogAddHabitBinding
import com.healal.orviouniverse.databinding.FragmentHabitBinding
import com.healal.orviouniverse.ui.adapter.HabitAdapter
import com.healal.orviouniverse.ui.viewModel.HabitViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.toColorInt
import androidx.navigation.fragment.findNavController
import com.healal.orviouniverse.R
import com.healal.orviouniverse.data.model.CalendarModel
import com.healal.orviouniverse.ui.adapter.CalendarAdapter
import java.util.Calendar

@AndroidEntryPoint
class HabitFragment : Fragment() {
    private var _binding: FragmentHabitBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HabitViewModel by viewModels()
    private lateinit var adapter: HabitAdapter
    private lateinit var calendarAdapter: CalendarAdapter
    private var selectedCategory = "study"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentHabitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupUI()
        observeViewModel()
        setupCalendar()
        clickListener()
    }

    private fun clickListener() {
        binding.apply {
            ivGraph.setOnClickListener { findNavController().navigate(R.id.action_habitFragment_to_statisticsFragment) }
        }
    }

    private fun setupUI() {
        binding.tvDate.text = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())
        binding.btnAddHabit.setOnClickListener { showAddHabitDialog() }
    }

    private fun setupRecyclerView() {
        adapter = HabitAdapter(
            onHabitChecked = { habit, isChecked ->
                viewModel.toggleHabit(habit, isChecked)
            },
            onHabitDelete = { habit ->
                showDeleteConfirmation(habit)
            }
        )

        binding.rvHabits.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@HabitFragment.adapter
            itemAnimator = null
        }
    }

    private fun showDeleteConfirmation(habit: Habit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteHabit(habit.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    viewModel.habits.collect { res ->
                        when (res) {
                            is Resource.Success -> {
                                adapter.submitList(res.data)
                                binding.lytEmpty.visibility =
                                    if (res.data.isNullOrEmpty()) View.VISIBLE else View.GONE
                            }

                            is Resource.Error -> {
                                Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                            }

                            else -> Unit
                        }
                    }
                }

                launch {
                    viewModel.deleteStatus.collect { res ->
                        when (res) {
                            is Resource.Success -> {
                                Toast.makeText(
                                    context,
                                    "Habit deleted successfully",
                                    Toast.LENGTH_SHORT
                                ).show()
                                viewModel.resetStatus()
                            }

                            is Resource.Error -> {
                                Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                            }

                            else -> Unit
                        }
                    }
                }

                launch {
                    viewModel.addHabitStatus.collect { res ->
                        if (res is Resource.Success) {
                            Toast.makeText(context, "New habit added!", Toast.LENGTH_SHORT).show()
                            viewModel.resetStatus()
                        }
                    }
                }
            }
        }
    }

    private fun showAddHabitDialog() {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogAddHabitBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        selectedCategory = "study"

        val categoryMap = mapOf(
            dialogBinding.catStudy to "study",
            dialogBinding.catMeditation to "meditation",
            dialogBinding.catWorkout to "workout",
            dialogBinding.catWater to "water",
            dialogBinding.catReading to "reading",
            dialogBinding.catSleep to "sleep"
        )

        categoryMap.forEach { (card, type) ->
            card.setOnClickListener {
                selectedCategory = type
                updateCategoryUI(card, categoryMap.keys.toList())
            }
        }

        dialogBinding.apply {
            btnClose.setOnClickListener { dialog.dismiss() }

            btnCreateHabit.setOnClickListener {
                val name = etHabitName.text.toString().trim()
                if (name.isNotEmpty()) {
                    viewModel.createHabit(name, selectedCategory)
                    dialog.dismiss()
                } else {
                    etHabitName.error = "Please enter habit name"
                }
            }
        }
        dialog.show()
    }

    private fun updateCategoryUI(selected: MaterialCardView, allCards: List<MaterialCardView>) {
        allCards.forEach { card ->
            if (card == selected) {
                card.setCardBackgroundColor("#F0EFFF".toColorInt())
                card.strokeWidth = 4
                card.strokeColor = "#5851DB".toColorInt()
                (card.getChildAt(0) as? TextView)?.setTextColor("#5851DB".toColorInt())
            } else {
                card.setCardBackgroundColor("#F3F4F6".toColorInt())
                card.strokeWidth = 0
                (card.getChildAt(0) as? TextView)?.setTextColor("#4B5563".toColorInt())
            }
        }
    }

    private fun setupCalendar() {
        calendarAdapter = CalendarAdapter { selectedDate ->
            Toast.makeText(requireContext(), selectedDate.dayNumber, Toast.LENGTH_SHORT).show()
        }
        binding.rvCalendarStrip.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = calendarAdapter
        }

        generateCalendarData()
    }

    private fun generateCalendarData() {
        val calendarList = mutableListOf<CalendarModel>()
        val calendar = Calendar.getInstance()

        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val dateFormat = SimpleDateFormat("d", Locale.getDefault())
        val fullDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        fullDateFormat.format(Date())

        for (i in 0 until 7) {
            val dateString = fullDateFormat.format(calendar.time)

            calendarList.add(
                CalendarModel(
                    dayName = dayFormat.format(calendar.time).uppercase(),
                    dayNumber = dateFormat.format(calendar.time),
                    fullDate = dateString,
                    isSelected = (i == 0)
                )
            )
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        calendarAdapter.submitList(calendarList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}