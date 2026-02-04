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
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.databinding.FragmentFavoritesBinding
import com.example.busimobile.ui.adapter.StopsAdapter
import com.example.busimobile.ui.viewmodel.MapViewModel
import com.example.busimobile.util.PreferencesManager
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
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
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferencesManager = PreferencesManager.getInstance(requireContext())

        setupRecyclerView()
        observeViewModel()

        viewModel.loadBusStops()
    }

    override fun onResume() {
        super.onResume()
        updateFavoritesList()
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

                if (!isNowFavorite) {
                    updateFavoritesList()
                }

                isNowFavorite
            },
            isFavorite = { stopId ->
                preferencesManager.isStopFavorite(stopId)
            }
        )

        binding.recyclerViewFavorites.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = stopsAdapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.busStops.collectLatest { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                        }
                        is Resource.Success -> {
                            allStops = resource.data ?: emptyList()
                            updateFavoritesList()
                        }
                        is Resource.Error -> {
                            Toast.makeText(context, resource.message, Toast.LENGTH_LONG).show()
                            updateEmptyState(true)
                        }
                    }
                }
            }
        }
    }

    private fun updateFavoritesList() {
        val favoriteIds = preferencesManager.getFavoriteStopIds()
        val favoriteStops = allStops.filter { stop -> favoriteIds.contains(stop.id) }
        stopsAdapter.submitList(favoriteStops)
        updateEmptyState(favoriteStops.isEmpty())
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.layoutEmptyFavorites.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewFavorites.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun navigateToStopDetail(stop: BusStop) {
        val bundle = bundleOf(
            "stopId" to stop.id,
            "stopName" to stop.name
        )
        findNavController().navigate(R.id.action_favoritesFragment_to_stopDetailFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
