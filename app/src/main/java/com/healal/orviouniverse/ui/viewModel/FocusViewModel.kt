package com.healal.orviouniverse.ui.viewModel

import android.annotation.SuppressLint
import android.os.CountDownTimer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.repository.FocusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val repository: FocusRepository
) : ViewModel() {

    private val _timerText = MutableStateFlow("25:00")
    val timerText: StateFlow<String> = _timerText.asStateFlow()

    private val _progress = MutableStateFlow(1500)
    val progress: StateFlow<Int> = _progress.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _rewardState = MutableStateFlow<Resource<String>>(Resource.Idle)
    val rewardState: StateFlow<Resource<String>> = _rewardState.asStateFlow()

    private var countDownTimer: CountDownTimer? = null

    private val _totalCoins = MutableStateFlow(0L)
    val totalCoins: StateFlow<Long> = _totalCoins.asStateFlow()

    fun fetchUserCoins(uid: String) {
        viewModelScope.launch {
            repository.listenToUserCoins(uid).collect { coins ->
                _totalCoins.value = coins
            }
        }
    }

    fun startTimer(uid: String) {
        if (_isRunning.value) return

        _isRunning.value = true

        countDownTimer = object : CountDownTimer((_progress.value * 1000).toLong(), 1000) {
            @SuppressLint("DefaultLocale")
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = (millisUntilFinished / 1000).toInt()
                _progress.value = secondsRemaining

                val minutes = secondsRemaining / 60
                val seconds = secondsRemaining % 60
                _timerText.value = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                _isRunning.value = false
                _timerText.value = "00:00"
                claimReward(uid)
            }
        }.start()
    }

    fun pauseTimer() {
        countDownTimer?.cancel()
        _isRunning.value = false
    }

    fun resetTimer() {
        countDownTimer?.cancel()
        _isRunning.value = false
        _progress.value = 1500
        _timerText.value = "25:00"
    }

    private fun claimReward(uid: String) {

        if (_rewardState.value is Resource.Loading) return

        viewModelScope.launch {
            _rewardState.value = Resource.Loading()

            val result = repository.addFocusReward(uid)
            _rewardState.value = result

            if (result is Resource.Success) {
                resetTimer()
            }
        }
    }

    fun resetRewardState() {
        _rewardState.value = Resource.Idle
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimer?.cancel()
    }
}