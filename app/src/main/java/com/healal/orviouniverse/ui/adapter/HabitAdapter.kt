package com.healal.orviouniverse.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.healal.orviouniverse.R
import com.healal.orviouniverse.data.model.Habit
import com.healal.orviouniverse.databinding.ItemHabitBinding
import java.text.SimpleDateFormat
import java.util.*

class HabitAdapter(
    private val onHabitChecked: (Habit, Boolean) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : ListAdapter<Habit, HabitAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(private val binding: ItemHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(habit: Habit) {
            binding.apply {
                tvHabitName.text = habit.name
                ivHabitIcon.setImageResource(getIconResource(habit.iconType))

                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val isCompletedToday = habit.completedDays.contains(today)

                cbHabit.setOnCheckedChangeListener(null)
                setupInitialState(isCompletedToday)

                tvStreak.text = "${habit.streak} day streak"

                btnDelete.setOnClickListener {
                    onHabitDelete(habit)
                }

                cbHabit.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val incrementedStreak = habit.streak + 1
                        tvStreak.text = "$incrementedStreak day streak"
                        animateCompletion()
                    } else {
                        tvStreak.text = "${habit.streak} day streak"
                        ivDone.visibility = View.GONE
                        cbHabit.visibility = View.VISIBLE
                        cbHabit.alpha = 1f
                        cbHabit.scaleX = 1f
                        cbHabit.scaleY = 1f
                    }

                    onHabitChecked(habit, isChecked)
                }

                updateProgressDots(habit.completedDays)
            }
        }

        private fun setupInitialState(isCompleted: Boolean) {
            binding.apply {
                if (isCompleted) {
                    cbHabit.visibility = View.GONE
                    ivDone.visibility = View.VISIBLE
                    ivDone.scaleX = 1f
                    ivDone.scaleY = 1f
                } else {
                    cbHabit.visibility = View.VISIBLE
                    cbHabit.isChecked = false
                    ivDone.visibility = View.GONE
                }
            }
        }

        private fun animateCompletion() {
            binding.apply {
                cbHabit.animate()
                    .alpha(0f)
                    .scaleX(0f)
                    .scaleY(0f)
                    .setDuration(200)
                    .withEndAction {
                        cbHabit.visibility = View.GONE
                        cbHabit.alpha = 1f

                        ivDone.visibility = View.VISIBLE
                        ivDone.scaleX = 0f
                        ivDone.scaleY = 0f
                        ivDone.animate()
                            .scaleX(1.2f)
                            .scaleY(1.2f)
                            .setInterpolator(OvershootInterpolator())
                            .setDuration(400)
                            .withEndAction {
                                ivDone.animate().scaleX(1f).scaleY(1f).duration = 100
                            }
                            .start()
                    }
                    .start()
            }
        }

        private fun getIconResource(iconType: String): Int {
            return when (iconType.lowercase()) {
                "study" -> R.drawable.ic_study
                "meditation" -> R.drawable.ic_meditation
                "workout" -> R.drawable.ic_work
                "water" -> R.drawable.ic_water
                "reading" -> R.drawable.ic_reading
                "sleep" -> R.drawable.ic_sleep
                else -> R.drawable.ic_habit
            }
        }

        private fun updateProgressDots(completedDays: List<String>) {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val dotLayout = binding.layoutProgressDots

            for (i in 0 until dotLayout.childCount) {
                val dotView = dotLayout.getChildAt(i)
                val currentDate = sdf.format(calendar.time)

                if (completedDays.contains(currentDate)) {
                    dotView.setBackgroundResource(R.drawable.dot_active)
                } else {
                    dotView.setBackgroundResource(R.drawable.dot_inactive)
                }
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
    }

    class HabitDiffCallback : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean =
            oldItem == newItem
    }
}