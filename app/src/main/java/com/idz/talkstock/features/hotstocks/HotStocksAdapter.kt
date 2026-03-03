package com.idz.talkstock.features.hotstocks

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.*
import com.idz.talkstock.R
import com.idz.talkstock.databinding.ItemHotStockBinding
import com.idz.talkstock.model.HotStockItem
import kotlin.math.abs

class HotStocksAdapter(
    private val onClick: (String) -> Unit
) : ListAdapter<HotStockItem, HotStocksAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<HotStockItem>() {
        override fun areItemsTheSame(old: HotStockItem, new: HotStockItem) =
            old.symbol == new.symbol

        override fun areContentsTheSame(old: HotStockItem, new: HotStockItem) =
            old == new
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHotStockBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    class VH(
        private val binding: ItemHotStockBinding,
        private val onClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HotStockItem, rank: Int) {
            binding.tvRank.text = rank.toString()
            binding.tvSymbol.text = item.symbol
            binding.tvName.text = item.name
            binding.tvPrice.text =
                itemView.context.getString(R.string.price_format, item.price)

            val pct = item.percentChange
            val sign = if (pct >= 0) "+" else "-"

            binding.tvChangePct.text =
                itemView.context.getString(R.string.percent_format, sign, abs(pct))

            val colorRes = if (pct >= 0) {
                android.R.color.holo_green_dark
            } else {
                android.R.color.holo_red_dark
            }
            binding.tvChangePct.setTextColor(itemView.context.getColor(colorRes))

            binding.root.setOnClickListener {
                onClick(item.symbol)
            }
        }
    }
}