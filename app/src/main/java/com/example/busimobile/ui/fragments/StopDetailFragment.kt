package com.example.busimobile.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.busimobile.R
import com.example.busimobile.data.model.DepartureGroup
import com.example.busimobile.databinding.FragmentStopDetailBinding
import com.example.busimobile.ui.adapter.DepartureWithDelay
import com.example.busimobile.ui.adapter.LineScheduleAdapter
import com.example.busimobile.ui.viewmodel.StopDetailViewModel
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StopDetailFragment : Fragment() {

    private var _binding: FragmentStopDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StopDetailViewModel by viewModels()
    private lateinit var scheduleAdapter: LineScheduleAdapter

    private var stopId: Long = -1L
    private var stopName: String = ""
    private var currentDepartures: List<DepartureGroup> = emptyList()
    private var currentDelays: Map<String, Int> = emptyMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStopDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            stopId = it.getLong("stopId", -1L)
            stopName = it.getString("stopName", "")
        }

        setupUI()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        if (stopId != -1L) {
            viewModel.loadStopDetails(stopId)
        }
    }

    private fun setupUI() {
        binding.textViewStopName.text = stopName
    }

    private fun setupRecyclerView() {
        scheduleAdapter = LineScheduleAdapter()
        binding.recyclerViewSchedule.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = scheduleAdapter
        }
    }

    private fun setupClickListeners() {
        binding.buttonReportDelay.setOnClickListener {
            val bundle = bundleOf(
                "stopId" to stopId,
                "delayId" to -1L
            )
            findNavController().navigate(R.id.action_stopDetailFragment_to_addEditDelayFragment, bundle)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.stopMetadata.collectLatest { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                showLoading(true)
                            }
                            is Resource.Success -> {
                                showLoading(false)
                                val metadata = resource.data
                                if (metadata != null) {
                                    // Update header info
                                    binding.textViewStopName.text = metadata.name
                                    binding.textViewStopNumber.text = metadata.number?.let {
                                        getString(R.string.station_number_format, it)
                                    } ?: ""

                                    currentDepartures = metadata.departures
                                    updateScheduleList()
                                }
                            }
                            is Resource.Error -> {
                                showLoading(false)
                                binding.recyclerViewSchedule.visibility = View.GONE
                                binding.layoutEmpty.visibility = View.VISIBLE
                                Toast.makeText(context, resource.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }

                launch {
                    viewModel.lineDelays.collectLatest { delays ->
                        currentDelays = delays
                        updateScheduleList()
                    }
                }
            }
        }
    }

    private fun updateScheduleList() {
        if (currentDepartures.isNotEmpty()) {
            val departuresWithDelays = currentDepartures.map { departure ->
                DepartureWithDelay(
                    departure = departure,
                    avgDelayMinutes = currentDelays[departure.line]
                )
            }
            scheduleAdapter.submitList(departuresWithDelays)
            binding.recyclerViewSchedule.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
        } else {
            binding.recyclerViewSchedule.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.textViewLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.recyclerViewSchedule.visibility = View.GONE
            binding.layoutEmpty.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
