package com.example.busimobile.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.busimobile.R
import com.example.busimobile.databinding.FragmentHomeBinding
import com.example.busimobile.ui.adapter.RecentDelaysAdapter
import com.example.busimobile.ui.viewmodel.HomeViewModel
import com.example.busimobile.util.Resource
import com.squareup.picasso.Picasso
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var delaysAdapter: RecentDelaysAdapter
    private var easterEggTaps = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadHeroImage()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        viewModel.loadRecentDelays()
    }

    private fun setupRecyclerView() {
        delaysAdapter = RecentDelaysAdapter()
        binding.recyclerViewDelays.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = delaysAdapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recentDelays.collectLatest { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBarDelays.visibility = View.VISIBLE
                            binding.recyclerViewDelays.visibility = View.GONE
                            binding.layoutNoDelays.visibility = View.GONE
                        }
                        is Resource.Success -> {
                            binding.progressBarDelays.visibility = View.GONE
                            val delays = resource.data
                            if (!delays.isNullOrEmpty()) {
                                delaysAdapter.submitList(delays.take(5)) // Show max 5 recent delays
                                binding.recyclerViewDelays.visibility = View.VISIBLE
                                binding.layoutNoDelays.visibility = View.GONE
                            } else {
                                binding.recyclerViewDelays.visibility = View.GONE
                                binding.layoutNoDelays.visibility = View.VISIBLE
                            }
                        }
                        is Resource.Error -> {
                            binding.progressBarDelays.visibility = View.GONE
                            binding.recyclerViewDelays.visibility = View.GONE
                            binding.layoutNoDelays.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    private fun loadHeroImage() {
        Picasso.get()
            .load(HERO_IMAGE_URL)
            .placeholder(R.drawable.hero_placeholder)
            .error(R.drawable.hero_placeholder)
            .into(binding.imageViewHero)
    }

    private fun setupClickListeners() {
        binding.buttonExploreMap.setOnClickListener {
            findNavController().navigate(R.id.mapFragment)
        }

        binding.buttonViewStops.setOnClickListener {
            findNavController().navigate(R.id.stopsListFragment)
        }

        binding.cardMap.setOnClickListener {
            findNavController().navigate(R.id.mapFragment)
        }

        binding.cardSchedule.setOnClickListener {
            findNavController().navigate(R.id.stopsListFragment)
        }

        binding.cardDelays.setOnClickListener {
            findNavController().navigate(R.id.stopsListFragment)
        }

        binding.cardFavorites.setOnClickListener {
            findNavController().navigate(R.id.favoritesFragment)
        }

        binding.imageViewHero.setOnClickListener {
            easterEggTaps++
            if (easterEggTaps == 7) {
                val inflater = LayoutInflater.from(context)
                val layout = inflater.inflate(
                    R.layout.toast_easter_egg,
                    binding.root,
                    false
                )

                val toast = Toast(context)
                toast.duration = Toast.LENGTH_SHORT
                toast.view = layout
                toast.show()
                easterEggTaps = 0
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val HERO_IMAGE_URL = "https://ik.imagekit.io/144wa514n/MARPROM_-_Linija_4-min.png"
    }
}
