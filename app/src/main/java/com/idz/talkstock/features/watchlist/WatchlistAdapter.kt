package com.idz.talkstock.features.watchlist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.R
import java.util.Locale
import kotlin.math.abs

class WatchlistAdapter(
    private val onClick: (WatchlistUiItem) -> Unit,
    private val onLongPressRemove: (String) -> Unit
) : RecyclerView.Adapter<WatchlistAdapter.VH>(), Filterable {

    private val itemsAll = mutableListOf<WatchlistUiItem>()
    private val itemsShown = mutableListOf<WatchlistUiItem>()

    fun submit(list: List<WatchlistUiItem>) {
        itemsAll.clear()
        itemsAll.addAll(list)

        itemsShown.clear()
        itemsShown.addAll(list)

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_watchlist_stock, parent, false)
        return VH(v, onClick, onLongPressRemove)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(itemsShown[position])
    override fun getItemCount(): Int = itemsShown.size

    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val q = constraint?.toString()?.trim()?.lowercase(Locale.getDefault()).orEmpty()

            val filtered = if (q.isBlank()) {
                itemsAll
            } else {
                itemsAll.filter { item ->
                    item.symbol.lowercase(Locale.getDefault()).contains(q) ||
                            item.companyName.lowercase(Locale.getDefault()).contains(q)
                }
            }

            return FilterResults().apply { values = filtered }
        }

        @Suppress("UNCHECKED_CAST")
        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            val list = (results?.values as? List<WatchlistUiItem>) ?: emptyList()
            itemsShown.clear()
            itemsShown.addAll(list)
            notifyDataSetChanged()
        }
    }

    class VH(
        itemView: View,
        private val onClick: (WatchlistUiItem) -> Unit,
        private val onLongPressRemove: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvLogo = itemView.findViewById<TextView>(R.id.tvLogo)
        private val tvSymbol = itemView.findViewById<TextView>(R.id.tvSymbol)
        private val tvCompany = itemView.findViewById<TextView>(R.id.tvCompany)
        private val tvPrice = itemView.findViewById<TextView>(R.id.tvPrice)
        private val tvChangeValue = itemView.findViewById<TextView>(R.id.tvChangeValue)
        private val tvChangePercent = itemView.findViewById<TextView>(R.id.tvChangePercent)

        fun bind(item: WatchlistUiItem) {
            // Texts
            tvSymbol.text = item.symbol
            tvCompany.text = item.companyName
            tvPrice.text = item.priceText
            tvChangeValue.text = item.changeText
            tvChangePercent.text = item.percentText

            // Logo circle: first letter + brand blue shade
            tvLogo.text = item.symbol.firstOrNull()?.toString() ?: "?"
            tvLogo.background?.mutate()?.setTint(pickLogoColor(item.symbol))

            // Up/Down colors
            val colorRes = if (item.isUp) R.color.stock_up else R.color.stock_down
            val color = ContextCompat.getColor(itemView.context, colorRes)
            tvChangeValue.setTextColor(color)
            tvChangePercent.setTextColor(color)

            // Fade if missing price
            val alpha = if (item.priceText != "--") 1f else 0.55f
            tvPrice.alpha = alpha
            tvChangeValue.alpha = alpha
            tvChangePercent.alpha = alpha

            // Click -> open details
            itemView.setOnClickListener { onClick(item) }

            // Long click -> remove
            itemView.setOnLongClickListener {
                onLongPressRemove(item.symbol)
                true
            }
        }

        private fun pickLogoColor(symbol: String): Int {
            val colors = intArrayOf(
                R.color.primary_blue,
                R.color.primary_blue_dark,
                R.color.primary_blue_light
            )
            val idx = abs(symbol.hashCode()) % colors.size
            return ContextCompat.getColor(itemView.context, colors[idx])
        }
    }
}
