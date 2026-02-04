package com.example.busimobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.busimobile.data.model.RecentDelay
import com.example.busimobile.data.repository.DelayRepository
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class HomeViewModel : ViewModel() {

    private val delayRepository = DelayRepository()

    private val _recentDelays = MutableStateFlow<Resource<List<RecentDelay>>>(Resource.Loading())
    val recentDelays: StateFlow<Resource<List<RecentDelay>>> = _recentDelays.asStateFlow()

    fun loadRecentDelays() {
        delayRepository.getRecentDelays()
            .onEach { _recentDelays.value = it }
            .launchIn(viewModelScope)
    }
}
