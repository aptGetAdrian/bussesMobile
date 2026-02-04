package com.example.busimobile.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.busimobile.R
import com.example.busimobile.data.model.RecentDelay
import com.example.busimobile.databinding.ItemRecentDelayBinding
import java.text.SimpleDateFormat
import java.util.Locale

class RecentDelaysAdapter : ListAdapter<RecentDelay, RecentDelaysAdapter.DelayViewHolder>(DelayDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DelayViewHolder {
        val binding = ItemRecentDelayBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DelayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DelayViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DelayViewHolder(
        private val binding: ItemRecentDelayBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(delay: RecentDelay) {
            binding.textViewLineCode.text = delay.lineCode ?: delay.lineId.toString()

            binding.textViewStopName.text = delay.stopName ?: binding.root.context.getString(R.string.unknown_stop)

            val timeStr = formatTime(delay.date)
            val username = delay.getUsernameValue() ?: binding.root.context.getString(R.string.anonymous)
            binding.textViewInfo.text = "$username • $timeStr"

            val delayText = if (delay.delayMinutes > 0) {
                "+${delay.delayMinutes} min"
            } else {
                "${delay.delayMinutes} min"
            }
            binding.textViewDelayMinutes.text = delayText
        }

        private fun formatTime(dateString: String): String {
            return try {


                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                date?.let { outputFormat.format(it) } ?: dateString.takeLast(5)
            } catch (e: Exception) {


                dateString.takeLast(5)
            }
        }
    }

    private class DelayDiffCallback : DiffUtil.ItemCallback<RecentDelay>() {
        override fun areItemsTheSame(oldItem: RecentDelay, newItem: RecentDelay): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: RecentDelay, newItem: RecentDelay): Boolean {
            return oldItem == newItem
        }
    }
}
