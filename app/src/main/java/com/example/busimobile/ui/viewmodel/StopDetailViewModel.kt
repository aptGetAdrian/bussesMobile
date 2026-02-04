package com.example.busimobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.busimobile.data.model.BusRoute
import com.example.busimobile.data.model.DelayEntry
import com.example.busimobile.data.model.StopMetadata
import com.example.busimobile.data.repository.BusRouteRepository
import com.example.busimobile.data.repository.BusStopRepository
import com.example.busimobile.data.repository.DelayRepository
import com.example.busimobile.util.Resource
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class StopDetailViewModel : ViewModel() {

    private val busStopRepository = BusStopRepository()
    private val busRouteRepository = BusRouteRepository()
    private val delayRepository = DelayRepository()

    private val _stopMetadata = MutableStateFlow<Resource<StopMetadata>>(Resource.Loading())
    val stopMetadata: StateFlow<Resource<StopMetadata>> = _stopMetadata.asStateFlow()

    private val _lineDelays = MutableStateFlow<Map<String, Int>>(emptyMap())
    val lineDelays: StateFlow<Map<String, Int>> = _lineDelays.asStateFlow()

    private var routes: List<BusRoute> = emptyList()

    fun loadStopDetails(stopId: Long) {
        viewModelScope.launch {
            _stopMetadata.value = Resource.Loading()

            val routesResult = busRouteRepository.getAllRoutes().first { it !is Resource.Loading }
            if (routesResult is Resource.Success) {
                routes = routesResult.data ?: emptyList()
            }

            busStopRepository.getStopById(stopId)
                .onEach { result ->
                    _stopMetadata.value = result
                    if (result is Resource.Success && result.data != null) {
                        loadDelaysForLines(result.data.departures.map { it.line }.distinct())
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    private fun loadDelaysForLines(lineCodes: List<String>) {
        viewModelScope.launch {
            val delayMap = mutableMapOf<String, Int>()

            val deferredDelays = lineCodes.mapNotNull { lineCode ->
                val lineId = findLineIdByCode(lineCode)
                if (lineId != null) {
                    async {
                        val result = delayRepository.getRecentDelaysForLine(lineId)
                            .first { it !is Resource.Loading }
                        if (result is Resource.Success && !result.data.isNullOrEmpty()) {
                            lineCode to calculateAverageDelay(result.data)
                        } else {
                            null
                        }
                    }
                } else {
                    null
                }
            }

            deferredDelays.awaitAll().filterNotNull().forEach { (lineCode, avgDelay) ->
                delayMap[lineCode] = avgDelay
            }

            _lineDelays.value = delayMap
        }
    }

    private fun findLineIdByCode(lineCode: String): Long? {
        return routes.find { route ->
            route.name == lineCode ||
            route.name.startsWith("$lineCode ") ||
            route.name.startsWith("$lineCode-") ||
            route.name.contains("$lineCode ")
        }?.lineId
    }

    private fun calculateAverageDelay(delays: List<DelayEntry>): Int {
        if (delays.isEmpty()) return 0
        return delays.map { it.delayMinutes }.average().toInt()
    }
}
