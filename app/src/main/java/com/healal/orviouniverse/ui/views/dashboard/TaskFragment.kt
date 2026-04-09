package com.healal.orviouniverse.ui.views.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.healal.orviouniverse.R
import com.healal.orviouniverse.data.model.Quest
import com.healal.orviouniverse.databinding.DialogAddTaskBinding
import com.healal.orviouniverse.databinding.FragmentTaskBinding
import com.healal.orviouniverse.ui.adapter.QuestAdapter
import com.healal.orviouniverse.ui.viewModel.QuestViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TaskFragment : Fragment() {
    private var _binding: FragmentTaskBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuestViewModel by viewModels()
    private lateinit var questAdapter: QuestAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        playEntranceAnimations()

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        questAdapter = QuestAdapter(
            onComplete = { quest ->
                viewModel.toggleQuestCompletion(quest)
            },
            onEdit = { quest -> showQuestDialog(quest) },
            onDelete = { quest -> showDeleteConfirm(quest) }
        )

        binding.rvTasks.apply {
            adapter = questAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)

            val resId = R.anim.layout_animation_fall_down
            if (resId != 0) {
                val animation = AnimationUtils.loadLayoutAnimation(context, resId)
                layoutAnimation = animation
            }
        }
    }

    private fun setupListeners() {
        binding.etSearch.addTextChangedListener { text ->
            viewModel.setSearchQuery(text.toString().trim())
        }

        binding.btnAddTask.setOnClickListener {
            it.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                showQuestDialog(null)
            }.start()
        }

        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val chipId = checkedIds.firstOrNull()
            if (chipId != null) {
                val chip = group.findViewById<Chip>(chipId)
                val category = chip.text.toString()

                chip.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).withEndAction {
                    chip.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                }.start()

                viewModel.setCategory(category)
            } else {
                viewModel.setCategory("All")
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.filteredQuests.collectLatest { quests ->
                    handleEmptyState(quests.isEmpty())

                    questAdapter.submitList(quests) {
                        if (quests.isNotEmpty() && binding.etSearch.text.isNullOrEmpty()) {
                            binding.rvTasks.smoothScrollToPosition(0)
                        }
                    }
                }
            }
        }
    }

    private fun handleEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.rvTasks.visibility = View.GONE
            binding.lytEmpty.apply {
                visibility = View.VISIBLE
                alpha = 0f
                translationY = 50f
                animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setInterpolator(android.view.animation.DecelerateInterpolator())
                    .start()
            }
        } else {
            binding.rvTasks.visibility = View.VISIBLE
            binding.lytEmpty.visibility = View.GONE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun showQuestDialog(quest: Quest?) {
        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)

        val dialog = MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.attributes?.windowAnimations = R.style.DialogAnimation

        if (quest != null) {

            dialogBinding.tvDialogTitle.text = "Update Your Quest"
            dialogBinding.etTaskName.setText(quest.title)
            dialogBinding.btnCreate.text = "Save Changes"

            for (i in 0 until dialogBinding.dialogChipGroup.childCount) {
                val chip = dialogBinding.dialogChipGroup.getChildAt(i) as Chip
                if (chip.text.toString().equals(quest.category, ignoreCase = true)) {
                    chip.isChecked = true
                    break
                }
            }
        }

        dialogBinding.btnCreate.setOnClickListener {
            val title = dialogBinding.etTaskName.text.toString().trim()
            val chipId = dialogBinding.dialogChipGroup.checkedChipId
            val category = if (chipId != -1) {
                dialogBinding.dialogChipGroup.findViewById<Chip>(chipId).text.toString()
            } else "Personal"

            if (title.isNotEmpty()) {
                if (quest == null) {
                    viewModel.addQuest(Quest(title = title, category = category))
                } else {
                    viewModel.updateQuest(quest.copy(title = title, category = category))
                }
                dialog.dismiss()
            } else {
                dialogBinding.etTaskName.error = "Title cannot be empty"
                dialogBinding.etTaskName.startAnimation(
                    AnimationUtils.loadAnimation(
                        context,
                        R.anim.shake
                    )
                )
            }
        }

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun showDeleteConfirm(quest: Quest) {
        MaterialAlertDialogBuilder(requireContext(), R.style.CustomDeleteDialog)
            .setTitle("Abandon Quest?")
            .setMessage("This action will remove '${quest.title}' from your log forever.")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteQuest(quest) }
            .setNegativeButton("Keep it", null)
            .show()
    }

    private fun playEntranceAnimations() {
        val animation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.item_animation_fall_down)
        binding.headerText.startAnimation(animation)

        binding.searchCard.translationY = 100f
        binding.searchCard.alpha = 0f
        binding.searchCard.animate().translationY(0f).alpha(1f).setDuration(500).setStartDelay(200)
            .start()

        binding.chipScroll.alpha = 0f
        binding.chipScroll.animate().alpha(1f).setDuration(500).setStartDelay(400).start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}