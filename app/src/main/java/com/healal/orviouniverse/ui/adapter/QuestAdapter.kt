package com.healal.orviouniverse.ui.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.healal.orviouniverse.data.model.Quest
import com.healal.orviouniverse.databinding.ItemTaskBinding

class QuestAdapter(
    private val onComplete: (Quest) -> Unit,
    private val onEdit: (Quest) -> Unit,
    private val onDelete: (Quest) -> Unit
) : ListAdapter<Quest, QuestAdapter.QuestViewHolder>(QuestDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QuestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuestViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class QuestViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(quest: Quest) {
            binding.apply {

                tvTaskName.text = quest.title
                tvCategory.text = quest.category.uppercase()

                val categoryColor = when (quest.category.lowercase()) {
                    "work" -> "#5851DB"
                    "health" -> "#4CAF50"
                    "study" -> "#FF9800"
                    "social" -> "#03A9F4"
                    "personal" -> "#E91E63"
                    else -> "#2E3A59"
                }.toColorInt()
                viewCategoryIndicator.setBackgroundColor(categoryColor)

                handleUIState(quest)

                cbTask.setOnClickListener {
                    if (!quest.isCompleted) {
                        applyCompletionEffect()
                        onComplete(quest)
                    }
                }

                btnEdit.setOnClickListener { if (!quest.isCompleted) onEdit(quest) }
                btnDelete.setOnClickListener { onDelete(quest) }
            }
        }

        private fun handleUIState(quest: Quest) {
            binding.apply {
                if (quest.isCompleted) {
                    tvTaskName.paintFlags = tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    tvTaskName.setTextColor("#A1A4B2".toColorInt())
                    cbTask.visibility = View.GONE
                    ivDone.visibility = View.VISIBLE
                    btnEdit.visibility = View.GONE
                    cardRoot.setCardBackgroundColor("#F8F9FA".toColorInt())
                    cardRoot.alpha = 0.6f
                } else {

                    tvTaskName.paintFlags =
                        tvTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    tvTaskName.setTextColor("#2E3A59".toColorInt())
                    cbTask.visibility = View.VISIBLE
                    ivDone.visibility = View.GONE
                    cbTask.isChecked = false
                    btnEdit.visibility = View.VISIBLE
                    btnEdit.alpha = 1.0f
                    cardRoot.setCardBackgroundColor("#FFFFFF".toColorInt())
                    cardRoot.alpha = 1.0f
                }
            }
        }

        private fun applyCompletionEffect() {
            binding.apply {

                tvTaskName.paintFlags = tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvTaskName.setTextColor("#A1A4B2".toColorInt())

                cbTask.visibility = View.GONE
                ivDone.visibility = View.VISIBLE
                ivDone.alpha = 0f
                ivDone.scaleX = 0f
                ivDone.scaleY = 0f
                ivDone.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(300).start()


                cardRoot.animate().alpha(0.6f).setDuration(400).start()
                btnEdit.animate().alpha(0f).setDuration(200).withEndAction {
                    btnEdit.visibility = View.GONE
                }.start()
            }
        }
    }

    class QuestDiffCallback : DiffUtil.ItemCallback<Quest>() {
        override fun areItemsTheSame(oldItem: Quest, newItem: Quest) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Quest, newItem: Quest) = oldItem == newItem
    }
}