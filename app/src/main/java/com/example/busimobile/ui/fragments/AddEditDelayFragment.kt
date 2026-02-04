package com.example.busimobile.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.busimobile.R
import com.example.busimobile.data.model.BusRoute
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.data.model.CreateDelayRequest
import com.example.busimobile.data.repository.BusRouteRepository
import com.example.busimobile.data.repository.BusStopRepository
import com.example.busimobile.data.repository.DelayRepository
import com.example.busimobile.databinding.FragmentAddEditDelayBinding
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AddEditDelayFragment : Fragment() {

    private var _binding: FragmentAddEditDelayBinding? = null
    private val binding get() = _binding!!

    private val busStopRepository = BusStopRepository()
    private val busRouteRepository = BusRouteRepository()
    private val delayRepository = DelayRepository()

    private var stations: List<BusStop> = emptyList()
    private var routes: List<BusRoute> = emptyList()

    private var selectedStation: BusStop? = null
    private var selectedRoute: BusRoute? = null

    private var preselectedStopId: Long = -1L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditDelayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            preselectedStopId = it.getLong("stopId", -1L)
        }

        setupSlider()
        setupClickListeners()
        loadData()
    }

    private fun setupSlider() {
        binding.sliderDelayMinutes.value = 5f
        updateDelayValueText(5)

        binding.sliderDelayMinutes.addOnChangeListener { _, value, _ ->
            updateDelayValueText(value.toInt())
        }

        binding.checkBoxDidNotArrive.setOnCheckedChangeListener { _, isChecked ->
            binding.sliderDelayMinutes.isEnabled = !isChecked
            if (isChecked) {
                binding.textViewDelayValue.text = getString(R.string.did_not_arrive)
            } else {
                updateDelayValueText(binding.sliderDelayMinutes.value.toInt())
            }
        }
    }

    private fun updateDelayValueText(minutes: Int) {
        binding.textViewDelayValue.text = getString(R.string.delay_minutes_format, minutes)
    }

    private fun setupClickListeners() {
        binding.buttonCancel.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonSave.setOnClickListener {
            saveDelay()
        }
    }

    private fun loadData() {
        showLoading(true)

        viewLifecycleOwner.lifecycleScope.launch {
            // Load stations and routes in parallel
            val stationsResult = busStopRepository.getAllStops().first { it !is Resource.Loading }
            val routesResult = busRouteRepository.getAllRoutes().first { it !is Resource.Loading }

            showLoading(false)

            when (stationsResult) {
                is Resource.Success -> {
                    stations = stationsResult.data ?: emptyList()
                    setupStationsDropdown()
                }
                is Resource.Error -> {
                    Toast.makeText(context, stationsResult.message, Toast.LENGTH_SHORT).show()
                }
                is Resource.Loading -> {}
            }

            when (routesResult) {
                is Resource.Success -> {
                    routes = routesResult.data ?: emptyList()
                    setupRoutesDropdown()
                }
                is Resource.Error -> {
                    Toast.makeText(context, routesResult.message, Toast.LENGTH_SHORT).show()
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun setupStationsDropdown() {
        val stationNames = stations.map { it.name }
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            stationNames
        )
        binding.autoCompleteStop.setAdapter(adapter)

        binding.autoCompleteStop.setOnItemClickListener { _, _, position, _ ->
            selectedStation = stations[position]
        }

        if (preselectedStopId != -1L) {
            val preselectedStation = stations.find { it.id == preselectedStopId }
            preselectedStation?.let {
                selectedStation = it
                binding.autoCompleteStop.setText(it.name, false)
            }
        }
    }

    private fun setupRoutesDropdown() {
        val routeNames = routes.map { it.name }
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            routeNames
        )
        binding.autoCompleteLine.setAdapter(adapter)

        binding.autoCompleteLine.setOnItemClickListener { _, _, position, _ ->
            selectedRoute = routes[position]
        }
    }

    private fun saveDelay() {
        if (selectedStation == null) {
            Toast.makeText(context, getString(R.string.please_select_stop), Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedRoute == null) {
            Toast.makeText(context, getString(R.string.please_select_line), Toast.LENGTH_SHORT).show()
            return
        }

        val didNotArrive = binding.checkBoxDidNotArrive.isChecked
        val delayMinutes = if (didNotArrive) {
            -1
        } else {
            binding.sliderDelayMinutes.value.toInt()
        }

        val request = CreateDelayRequest(
            lineId = selectedRoute!!.lineId,
            stopId = selectedStation!!.id,
            delayMinutes = delayMinutes,
            didNotArrive = didNotArrive
        )

        showLoading(true)
        binding.buttonSave.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val result = delayRepository.createDelay(request).first { it !is Resource.Loading }
            when (result) {
                is Resource.Success -> {
                    Toast.makeText(context, getString(R.string.delay_saved), Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    showLoading(false)
                    binding.buttonSave.isEnabled = true
                    Toast.makeText(
                        context,
                        "${getString(R.string.error_saving_delay)}: ${result.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
