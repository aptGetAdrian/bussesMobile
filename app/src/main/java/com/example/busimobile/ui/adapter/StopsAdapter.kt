package com.example.busimobile.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.busimobile.R
import com.example.busimobile.data.model.BusStop
import com.example.busimobile.databinding.ItemStopBinding

class StopsAdapter(
    private val onStopClick: (BusStop) -> Unit,
    private val onFavoriteClick: (BusStop) -> Boolean,
    private val isFavorite: (Long) -> Boolean
) : ListAdapter<BusStop, StopsAdapter.StopViewHolder>(StopDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StopViewHolder {
        val binding = ItemStopBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StopViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StopViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StopViewHolder(
        private val binding: ItemStopBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(stop: BusStop) {
            binding.textViewStopName.text = stop.name
            binding.textViewStopLines.text = stop.number?.let { "Št. postaje: $it" } ?: ""

            updateFavoriteIcon(isFavorite(stop.id))

            binding.root.setOnClickListener {
                onStopClick(stop)
            }

            binding.imageViewFavorite.setOnClickListener {
                val newFavoriteState = onFavoriteClick(stop)

                val pulseAnimation = AnimationUtils.loadAnimation(binding.root.context, R.anim.pulse)
                binding.imageViewFavorite.startAnimation(pulseAnimation)

                updateFavoriteIcon(newFavoriteState)
            }
        }

        private fun updateFavoriteIcon(isFavorite: Boolean) {
            binding.imageViewFavorite.setImageResource(
                if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )
        }
    }

    private class StopDiffCallback : DiffUtil.ItemCallback<BusStop>() {
        override fun areItemsTheSame(oldItem: BusStop, newItem: BusStop): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: BusStop, newItem: BusStop): Boolean {
            return oldItem == newItem
        }
    }
}
