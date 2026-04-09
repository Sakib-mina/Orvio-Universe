package com.healal.orviouniverse.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.healal.orviouniverse.data.model.StoreItem
import com.healal.orviouniverse.databinding.ItemStoreCardBinding
import java.text.NumberFormat
import java.util.Locale

class StoreAdapter(
    private val items: List<StoreItem>,
    private val onBuyClick: (StoreItem) -> Unit
) : RecyclerView.Adapter<StoreAdapter.StoreViewHolder>() {

    inner class StoreViewHolder(val binding: ItemStoreCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoreViewHolder {
        val binding = ItemStoreCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StoreViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: StoreViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            tvItemName.text = item.name
            ivItemPreview.setImageResource(item.imageRes)

            val formattedPrice = NumberFormat.getNumberInstance(Locale.US).format(item.price)
            btnBuyItem.text = "$formattedPrice 🪙"

            btnBuyItem.setOnClickListener { onBuyClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size
}