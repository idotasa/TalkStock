package com.idz.talkstock.features.watchlist.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.R

data class StockSearchUiItem(
    val symbol: String,
    val name: String
)

class StockSearchAdapter(
    private val onClick: (StockSearchUiItem) -> Unit
) : RecyclerView.Adapter<StockSearchAdapter.VH>() {

    private val items = mutableListOf<StockSearchUiItem>()

    fun submit(list: List<StockSearchUiItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_search_stock, parent, false)
        return VH(v, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    class VH(itemView: View, private val onClick: (StockSearchUiItem) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val tvSymbol = itemView.findViewById<TextView>(R.id.tvSymbol)
        private val tvName = itemView.findViewById<TextView>(R.id.tvName)

        fun bind(item: StockSearchUiItem) {
            tvSymbol.text = item.symbol
            tvName.text = item.name
            itemView.setOnClickListener { onClick(item) }
        }
    }
}