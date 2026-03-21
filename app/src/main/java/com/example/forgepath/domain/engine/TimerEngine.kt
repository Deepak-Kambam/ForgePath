package com.example.forgepath.domain.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Timer engine for test time management.
 * Supports countdown and count-up modes.
 * Can be paused, resumed, and reset.
 */
class TimerEngine {

    private val _timeRemainingSeconds = MutableStateFlow(0L)
    val timeRemainingSeconds: StateFlow<Long> = _timeRemainingSeconds.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _isTimeUp = MutableStateFlow(false)
    val isTimeUp: StateFlow<Boolean> = _isTimeUp.asStateFlow()

    private var totalTimeSeconds = 0L
    private var mode: TimerMode = TimerMode.COUNT_DOWN

    /**
     * Start a countdown timer.
     */
    fun startCountdown(totalMinutes: Int) {
        totalTimeSeconds = totalMinutes * 60L
        _timeRemainingSeconds.value = totalTimeSeconds
        _elapsedSeconds.value = 0L
        _isTimeUp.value = false
        _isRunning.value = true
        mode = TimerMode.COUNT_DOWN
    }

    /**
     * Start a count-up timer (unlimited time).
     */
    fun startCountUp() {
        _elapsedSeconds.value = 0L
        _timeRemainingSeconds.value = Long.MAX_VALUE
        _isTimeUp.value = false
        _isRunning.value = true
        mode = TimerMode.COUNT_UP
    }

    /**
     * Called every second by the UI (via LaunchedEffect or coroutine).
     */
    fun tick() {
        if (!_isRunning.value) return

        _elapsedSeconds.value += 1

        when (mode) {
            TimerMode.COUNT_DOWN -> {
                _timeRemainingSeconds.value = (totalTimeSeconds - _elapsedSeconds.value).coerceAtLeast(0)
                if (_timeRemainingSeconds.value <= 0) {
                    _isTimeUp.value = true
                    _isRunning.value = false
                }
            }
            TimerMode.COUNT_UP -> {
                _timeRemainingSeconds.value = _elapsedSeconds.value
            }
        }
    }

    /**
     * Pause the timer.
     */
    fun pause() {
        _isRunning.value = false
    }

    /**
     * Resume the timer.
     */
    fun resume() {
        if (!_isTimeUp.value) {
            _isRunning.value = true
        }
    }

    /**
     * Reset the timer.
     */
    fun reset() {
        _isRunning.value = false
        _timeRemainingSeconds.value = 0L
        _elapsedSeconds.value = 0L
        _isTimeUp.value = false
    }

    /**
     * Get formatted time string (MM:SS).
     */
    fun getFormattedTimeRemaining(): String {
        val seconds = _timeRemainingSeconds.value
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", mins, secs)
    }

    /**
     * Get formatted elapsed time string.
     */
    fun getFormattedElapsedTime(): String {
        val seconds = _elapsedSeconds.value
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", mins, secs)
    }

    /**
     * Get progress percentage (for countdown mode).
     */
    fun getProgressPercent(): Float {
        return if (totalTimeSeconds > 0) {
            (_elapsedSeconds.value.toFloat() / totalTimeSeconds).coerceIn(0f, 1f)
        } else 0f
    }

    /**
     * Check if time is in warning zone (< 20% remaining).
     */
    fun isWarningZone(): Boolean {
        return mode == TimerMode.COUNT_DOWN && getProgressPercent() > 0.8f
    }

    /**
     * Check if time is in danger zone (< 10% remaining).
     */
    fun isDangerZone(): Boolean {
        return mode == TimerMode.COUNT_DOWN && getProgressPercent() > 0.9f
    }

    /**
     * Get per-question time tracking for current question.
     * Returns seconds spent on current question.
     */
    private var questionStartTime = 0L

    fun startQuestionTimer() {
        questionStartTime = _elapsedSeconds.value
    }

    fun getQuestionTime(): Int {
        return (_elapsedSeconds.value - questionStartTime).toInt()
    }
}

enum class TimerMode {
    COUNT_DOWN,
    COUNT_UP
}
