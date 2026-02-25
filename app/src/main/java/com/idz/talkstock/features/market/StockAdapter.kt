package com.idz.talkstock.features.market

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.databinding.ItemStockBinding
import com.idz.talkstock.model.StockSymbol

class StockAdapter(var symbols: List<StockSymbol>) : RecyclerView.Adapter<StockAdapter.StockViewHolder>() {

    var listener: OnStockClickListener? = null

    interface OnStockClickListener {
        fun onStockClick(symbol: StockSymbol)
    }

    class StockViewHolder(private val binding: ItemStockBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(symbol: StockSymbol) {
            binding.stockSymbol.text = symbol.displaySymbol ?: symbol.symbol ?: ""
            binding.stockName.text = symbol.description ?: ""
            binding.stockType.text = symbol.type ?: ""
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StockViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        holder.bind(symbols[position])
        holder.itemView.setOnClickListener {
            listener?.onStockClick(symbols[position])
        }
    }

    override fun getItemCount(): Int = symbols.size
}
