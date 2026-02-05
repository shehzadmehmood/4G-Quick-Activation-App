package com.example.fourgactivator.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fourgactivator.data.SimEntry
import com.example.fourgactivator.databinding.ItemSimHistoryBinding

class HistoryAdapter : ListAdapter<SimEntry, HistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSimHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemSimHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SimEntry) {
            binding.tvDate.text = "${item.dateString} ${item.timeString}"
            binding.tvDetails.text = "${item.carrierName} - ${item.phoneNumber}"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<SimEntry>() {
        override fun areItemsTheSame(oldItem: SimEntry, newItem: SimEntry) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: SimEntry, newItem: SimEntry) = oldItem == newItem
    }
}
