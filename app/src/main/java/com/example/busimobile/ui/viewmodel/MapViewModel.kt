package com.example.busimobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.busimobile.data.model.BusRoute
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.data.model.StopMetadata
import com.example.busimobile.data.repository.BusRouteRepository
import com.example.busimobile.data.repository.BusStopRepository
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MapViewModel : ViewModel() {

    private val busStopRepository = BusStopRepository()
    private val busRouteRepository = BusRouteRepository()

    private val _busStops = MutableStateFlow<Resource<List<BusStop>>>(Resource.Loading())
    val busStops: StateFlow<Resource<List<BusStop>>> = _busStops.asStateFlow()

    private val _selectedStop = MutableStateFlow<BusStop?>(null)
    val selectedStop: StateFlow<BusStop?> = _selectedStop.asStateFlow()

    private val _stopMetadata = MutableStateFlow<Resource<StopMetadata>>(Resource.Loading())
    val stopMetadata: StateFlow<Resource<StopMetadata>> = _stopMetadata.asStateFlow()

    private val _routes = MutableStateFlow<Resource<List<BusRoute>>>(Resource.Loading())
    val routes: StateFlow<Resource<List<BusRoute>>> = _routes.asStateFlow()

    private val _selectedRoute = MutableStateFlow<Resource<BusRoute>>(Resource.Loading())
    val selectedRoute: StateFlow<Resource<BusRoute>> = _selectedRoute.asStateFlow()

    private val _routeStations = MutableStateFlow<Resource<List<BusStop>>>(Resource.Loading())
    val routeStations: StateFlow<Resource<List<BusStop>>> = _routeStations.asStateFlow()

    fun loadBusStops() {
        busStopRepository.getAllStops()
            .onEach { _busStops.value = it }
            .launchIn(viewModelScope)
    }

    fun loadNearbyStops(latitude: Double, longitude: Double, radius: Int = 500) {
        busStopRepository.getNearbyStops(latitude, longitude, radius)
            .onEach { _busStops.value = it }
            .launchIn(viewModelScope)
    }

    fun loadStopDetails(stopId: Long) {
        busStopRepository.getStopById(stopId)
            .onEach { _stopMetadata.value = it }
            .launchIn(viewModelScope)
    }

    fun loadRoutes() {
        busRouteRepository.getAllRoutes()
            .onEach { _routes.value = it }
            .launchIn(viewModelScope)
    }

    fun loadRouteDetails(lineId: Long) {
        busRouteRepository.getRouteByLineId(lineId)
            .onEach { _selectedRoute.value = it }
            .launchIn(viewModelScope)

        loadRouteStations(lineId)
    }

    fun loadRouteStations(lineId: Long) {
        busRouteRepository.getStationsForRoute(lineId)
            .onEach { _routeStations.value = it }
            .launchIn(viewModelScope)
    }
}
