package com.healal.orviouniverse.ui.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView
import com.healal.orviouniverse.data.model.CalendarModel
import com.healal.orviouniverse.databinding.ItemCalendarDayBinding

@Suppress("DEPRECATION")
class CalendarAdapter(private val onDateSelected: (CalendarModel) -> Unit) :
    RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    private var list = mutableListOf<CalendarModel>()
    private var selectedPosition = -1

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<CalendarModel>) {
        list = newList.toMutableList()
        selectedPosition = list.indexOfFirst { it.isSelected }
        notifyDataSetChanged()
    }

    inner class CalendarViewHolder(private val binding: ItemCalendarDayBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(model: CalendarModel, position: Int) {
            binding.apply {
                tvDayName.text = model.dayName
                tvDayNumber.text = model.dayNumber

                if (position == selectedPosition) {
                    dayCard.setCardBackgroundColor("#5851DB".toColorInt())
                    tvDayNumber.setTextColor(Color.WHITE)
                    tvDayName.setTextColor("#5851DB".toColorInt())
                } else {
                    dayCard.setCardBackgroundColor("#F8F9FF".toColorInt())
                    tvDayNumber.setTextColor("#2E3A59".toColorInt())
                    tvDayName.setTextColor("#A1A4B2".toColorInt())
                }

                root.setOnClickListener {
                    val previousPosition = selectedPosition
                    selectedPosition = adapterPosition

                    notifyItemChanged(previousPosition)
                    notifyItemChanged(selectedPosition)

                    onDateSelected(model)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val binding =
            ItemCalendarDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CalendarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        holder.bind(list[position], position)
    }

    override fun getItemCount(): Int = list.size
}