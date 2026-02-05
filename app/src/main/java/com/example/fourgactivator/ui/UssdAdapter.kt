package com.example.fourgactivator.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fourgactivator.data.UssdCode
import com.example.fourgactivator.databinding.ItemUssdCodeBinding

class UssdAdapter(private val onDeleteClick: (UssdCode) -> Unit) : ListAdapter<UssdCode, UssdAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUssdCodeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemUssdCodeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: UssdCode) {
            binding.tvCode.text = item.code
            binding.btnDelete.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<UssdCode>() {
        override fun areItemsTheSame(oldItem: UssdCode, newItem: UssdCode) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: UssdCode, newItem: UssdCode) = oldItem == newItem
    }
}
