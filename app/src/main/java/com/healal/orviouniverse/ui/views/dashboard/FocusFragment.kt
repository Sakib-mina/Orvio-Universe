package com.healal.orviouniverse.ui.views.dashboard

import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.healal.orviouniverse.R
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.databinding.FragmentFocusBinding
import com.healal.orviouniverse.ui.viewModel.FocusViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import javax.inject.Inject

@AndroidEntryPoint
class FocusFragment : Fragment(R.layout.fragment_focus) {
    private lateinit var binding: FragmentFocusBinding
    private val viewModel: FocusViewModel by viewModels()

    @Inject
    lateinit var auth: FirebaseAuth

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentFocusBinding.bind(view)

        val uid = auth.currentUser?.uid ?: return

        viewModel.fetchUserCoins(uid)


        binding.btnPlayPause.setOnClickListener {
            it.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                if (viewModel.isRunning.value) viewModel.pauseTimer() else viewModel.startTimer(uid)
            }.start()
        }

        binding.btnReset.setOnClickListener {
            it.animate().rotationBy(-180f).setDuration(300).start()
            viewModel.resetTimer()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.totalCoins.collectLatest { coins ->
                val formattedCoins = NumberFormat.getInstance().format(coins)

                if (binding.tvTotalCoins.text != formattedCoins) {
                    binding.tvTotalCoins.text = formattedCoins
                    animateCoinUpdate()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.timerText.collectLatest { time ->
                binding.tvTimer.text = time
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.progress.collectLatest { seconds ->
                binding.progressBar.setProgress(seconds, true)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isRunning.collectLatest { isRunning ->
                val icon = if (isRunning) R.drawable.ic_pause else R.drawable.ic_play
                binding.ivPlayPause.setImageResource(icon)

                binding.ivPlayPause.alpha = 0f
                binding.ivPlayPause.animate().alpha(1f).scaleX(1.1f).scaleY(1.1f).setDuration(200)
                    .withEndAction {
                        binding.ivPlayPause.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                    }.start()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.rewardState.collectLatest { resource ->
                when (resource) {
                    is Resource.Loading -> binding.btnPlayPause.isEnabled = false
                    is Resource.Success -> {
                        binding.btnPlayPause.isEnabled = true
                        showSuccessDialog(resource.data)
                        viewModel.resetRewardState()
                    }
                    is Resource.Error -> {
                        binding.btnPlayPause.isEnabled = true
                        Toast.makeText(context, resource.message, Toast.LENGTH_SHORT).show()
                        viewModel.resetRewardState()
                    }
                    is Resource.Idle -> binding.btnPlayPause.isEnabled = true
                }
            }
        }
    }

    private fun animateCoinUpdate() {
        binding.coinBalanceCard.animate()
            .scaleX(1.15f)
            .scaleY(1.15f)
            .setDuration(200)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                binding.coinBalanceCard.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .start()
            }.start()
    }

    private fun showSuccessDialog(message: String?) {
        Toast.makeText(context, "🎉 $message", Toast.LENGTH_LONG).show()
    }
}