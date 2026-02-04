package com.example.busimobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.busimobile.R
import com.example.busimobile.data.model.DepartureGroup
import com.example.busimobile.databinding.ItemLineScheduleBinding
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DepartureWithDelay(
    val departure: DepartureGroup,
    val avgDelayMinutes: Int? = null
)

class LineScheduleAdapter : ListAdapter<DepartureWithDelay, LineScheduleAdapter.LineScheduleViewHolder>(LineDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineScheduleViewHolder {
        val binding = ItemLineScheduleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LineScheduleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LineScheduleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LineScheduleViewHolder(
        private val binding: ItemLineScheduleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DepartureWithDelay) {
            val context = binding.root.context
            val departure = item.departure

            binding.textViewLineNumber.text = departure.line

            binding.textViewDirection.text = context.getString(R.string.direction_format, departure.direction)

            val countText = context.resources.getQuantityString(
                R.plurals.departures_count,
                departure.times.size,
                departure.times.size
            )
            binding.textViewDeparturesCount.text = countText

            if (item.avgDelayMinutes != null && item.avgDelayMinutes > 0) {
                binding.layoutDelayBadge.visibility = View.VISIBLE
                binding.textViewDelayBadge.text = context.getString(
                    R.string.average_delay_format,
                    item.avgDelayMinutes
                )
            } else {
                binding.layoutDelayBadge.visibility = View.GONE
            }

            binding.chipGroupTimes.removeAllViews()

            val currentTime = Calendar.getInstance()
            val currentHour = currentTime.get(Calendar.HOUR_OF_DAY)
            val currentMinute = currentTime.get(Calendar.MINUTE)
            val currentTimeMinutes = currentHour * 60 + currentMinute

            departure.times.forEach { timeString ->
                val chip = Chip(context).apply {
                    text = timeString
                    isClickable = false
                    isCheckable = false

                    val isPast = isTimePast(timeString, currentTimeMinutes)

                    if (isPast) {
                        // past times
                        setChipBackgroundColorResource(R.color.chip_past_background)
                        setTextColor(ContextCompat.getColor(context, R.color.chip_past_text))
                        alpha = 0.6f
                    } else {
                        // future times
                        setChipBackgroundColorResource(R.color.chip_future_background)
                        setTextColor(ContextCompat.getColor(context, R.color.chip_future_text))
                        alpha = 1.0f
                    }
                }
                binding.chipGroupTimes.addView(chip)
            }
        }

        private fun isTimePast(timeString: String, currentTimeMinutes: Int): Boolean {
            return try {
                val parts = timeString.split(":")
                if (parts.size == 2) {
                    val hour = parts[0].toInt()
                    val minute = parts[1].toInt()
                    val timeMinutes = hour * 60 + minute
                    timeMinutes < currentTimeMinutes
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }
    }

    private class LineDiffCallback : DiffUtil.ItemCallback<DepartureWithDelay>() {
        override fun areItemsTheSame(oldItem: DepartureWithDelay, newItem: DepartureWithDelay): Boolean {
            return oldItem.departure.line == newItem.departure.line &&
                   oldItem.departure.direction == newItem.departure.direction
        }

        override fun areContentsTheSame(oldItem: DepartureWithDelay, newItem: DepartureWithDelay): Boolean {
            return oldItem == newItem
        }
    }
}
