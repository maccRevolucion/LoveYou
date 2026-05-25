package com.macc.loveyou.ui.features.heart

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class HeartViewModel @Inject constructor() : ViewModel() {

    sealed class HeartEvent {
        object Explode : HeartEvent()
        object Reset : HeartEvent()
    }

    private val _event = MutableSharedFlow<HeartEvent>()
    val event: SharedFlow<HeartEvent> = _event.asSharedFlow()

    private val _tapCount = MutableStateFlow(0)
    val tapCount: StateFlow<Int> = _tapCount.asStateFlow()

    fun onHeartTapped() {
        val count = _tapCount.value + 1
        _tapCount.value = count
        if (count > 10) {
            _tapCount.value = 0
            viewModelScope.launch {
                _event.emit(HeartEvent.Explode)
            }
        }
    }

    fun onHeartReady() {
        viewModelScope.launch {
            _event.emit(HeartEvent.Reset)
        }
    }
}