package com.example.busimobile.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.busimobile.R
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.databinding.FragmentStopsListBinding
import com.example.busimobile.ui.adapter.StopsAdapter
import com.example.busimobile.ui.viewmodel.MapViewModel
import com.example.busimobile.util.PreferencesManager
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StopsListFragment : Fragment() {

    private var _binding: FragmentStopsListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MapViewModel by viewModels()
    private lateinit var stopsAdapter: StopsAdapter
    private lateinit var preferencesManager: PreferencesManager

    private var allStops: List<BusStop> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStopsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferencesManager = PreferencesManager.getInstance(requireContext())

        setupRecyclerView()
        setupSearch()
        observeViewModel()

        viewModel.loadBusStops()
    }

    private fun setupRecyclerView() {
        stopsAdapter = StopsAdapter(
            onStopClick = { stop ->
                navigateToStopDetail(stop)
            },
            onFavoriteClick = { stop ->
                val isNowFavorite = preferencesManager.toggleFavoriteStop(stop.id)
                val message = if (isNowFavorite) {
                    getString(R.string.added_to_favorites)
                } else {
                    getString(R.string.removed_from_favorites)
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                isNowFavorite
            },
            isFavorite = { stopId ->
                preferencesManager.isStopFavorite(stopId)
            }
        )

        binding.recyclerViewStops.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = stopsAdapter
        }
    }

    private fun setupSearch() {
        binding.editTextSearch.addTextChangedListener { editable ->
            val query = editable?.toString()?.lowercase() ?: ""
            if (query.isEmpty()) {
                stopsAdapter.submitList(allStops)
            } else {
                val filtered = allStops.filter { stop ->
                    stop.name.lowercase().contains(query) ||
                    (stop.number?.lowercase()?.contains(query) == true)
                }
                stopsAdapter.submitList(filtered)
            }
            updateEmptyState(stopsAdapter.currentList.isEmpty())
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.busStops.collectLatest { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.recyclerViewStops.visibility = View.GONE
                            binding.layoutEmpty.visibility = View.GONE
                        }
                        is Resource.Success -> {
                            binding.progressBar.visibility = View.GONE
                            allStops = resource.data ?: emptyList()
                            stopsAdapter.submitList(allStops)
                            binding.recyclerViewStops.visibility = View.VISIBLE
                            updateEmptyState(allStops.isEmpty())
                        }
                        is Resource.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.recyclerViewStops.visibility = View.GONE
                            binding.layoutEmpty.visibility = View.VISIBLE
                            Toast.makeText(context, resource.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.layoutEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewStops.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun navigateToStopDetail(stop: BusStop) {
        val bundle = bundleOf(
            "stopId" to stop.id,
            "stopName" to stop.name
        )
        findNavController().navigate(R.id.action_stopsListFragment_to_stopDetailFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
