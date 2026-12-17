package com.vedic.clock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.clock.calc.AstronomicalEngine
import com.vedic.clock.calc.Panchang
import com.vedic.clock.calc.PanchangState
import com.vedic.clock.calc.VedicTimeCalculator
import com.vedic.clock.calc.VedicTimeState
import com.vedic.clock.data.Loka
import com.vedic.clock.data.Lokas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

/** One-shot UI events (snackbar/toast) the ViewModel wants the UI to show. */
sealed class VedicClockEvent {
    data class LokaChanged(val loka: Loka) : VedicClockEvent()
}

class VedicClockViewModel : ViewModel() {

    private val _selectedLoka = MutableStateFlow(Lokas.default)
    val selectedLoka: StateFlow<Loka> = _selectedLoka.asStateFlow()

    private val _vedicTimeState = MutableStateFlow(
        VedicTimeCalculator.calculate(msSinceMidnight(), Lokas.default.multiplier)
    )
    val vedicTimeState: StateFlow<VedicTimeState> = _vedicTimeState.asStateFlow()

    private val _panchangState = MutableStateFlow(Panchang.calculate(AstronomicalEngine.nowJd()))
    val panchangState: StateFlow<PanchangState> = _panchangState.asStateFlow()

    private val _events = MutableStateFlow<VedicClockEvent?>(null)
    val events: StateFlow<VedicClockEvent?> = _events.asStateFlow()

    /**
     * Simulated ms-since-midnight, which can run faster/slower than real
     * wall-clock time depending on the selected Loka's multiplier. Starts
     * anchored to the real current time.
     */
    private var simulatedMsSinceMidnight: Long = msSinceMidnight()
    private var lastTickRealMs: Long = System.currentTimeMillis()
    private var ticksSincePanchangRefresh = 0

    init {
        startTicking()
    }

    private fun msSinceMidnight(): Long {
        val cal = Calendar.getInstance(TimeZone.getDefault())
        val midnight = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis - midnight.timeInMillis
    }

    private fun startTicking() {
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(100)
                tick()
            }
        }
    }

    private fun tick() {
        val nowReal = System.currentTimeMillis()
        val realElapsed = (nowReal - lastTickRealMs).coerceAtLeast(0L)
        lastTickRealMs = nowReal

        val multiplier = _selectedLoka.value.multiplier
        val simulatedElapsed = (realElapsed * multiplier).toLong()
        simulatedMsSinceMidnight += simulatedElapsed

        _vedicTimeState.value = VedicTimeCalculator.calculate(simulatedMsSinceMidnight, multiplier)

        // Panchang (Sun/Moon longitude based) only needs to be recomputed
        // roughly once per second — recomputing every 100ms would be wasted
        // work since it changes imperceptibly on that timescale.
        ticksSincePanchangRefresh++
        if (ticksSincePanchangRefresh >= 10) {
            ticksSincePanchangRefresh = 0
            _panchangState.value = Panchang.calculate(AstronomicalEngine.nowJd())
        }
    }

    fun selectLoka(loka: Loka) {
        if (loka.id == _selectedLoka.value.id) return
        _selectedLoka.value = loka
        _events.value = VedicClockEvent.LokaChanged(loka)
    }

    fun consumeEvent() {
        _events.value = null
    }
}
