package com.idz.talkstock.features.hotstocks

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.R
import com.idz.talkstock.data.repository.HotStocksRepository
import com.idz.talkstock.databinding.FragmentHotStocksBinding
import com.idz.talkstock.features.stockdetails.StockDetailsBottomSheet

class HotStocksFragment : Fragment(R.layout.fragment_hot_stocks) {

    private var _binding: FragmentHotStocksBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: HotStocksViewModel
    private lateinit var adapter: HotStocksAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHotStocksBinding.bind(view)

        val repo = HotStocksRepository()
        vm = ViewModelProvider(this, HotStocksVmFactory(repo))[HotStocksViewModel::class.java]

        adapter = HotStocksAdapter { symbol ->
            val item = (vm.state.value as? HotStocksState.Ready)?.items?.find { it.symbol == symbol }
            if (item != null) {
                val sheet = StockDetailsBottomSheet.newInstance(
                    symbol = item.symbol,
                    company = item.name,
                    isInWatchlist = false,
                    priceText = String.format("$%.2f", item.price),
                    changeText = "--",
                    percentText = String.format("%+.2f%%", item.percentChange),
                    isUp = item.percentChange >= 0
                )
                sheet.show(childFragmentManager, "StockDetails")
            }
        }

        binding.recyclerHotStocks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHotStocks.adapter = adapter

        vm.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                HotStocksState.Loading -> {
                    binding.progressHotStocks.visibility = View.VISIBLE
                }
                is HotStocksState.Ready -> {
                    binding.progressHotStocks.visibility = View.GONE
                    adapter.submitList(state.items)

                    if (state.items.isEmpty()) {
                        Toast.makeText(requireContext(), "Loaded but list is empty", Toast.LENGTH_SHORT).show()
                    }
                }
                is HotStocksState.Error -> {
                    binding.progressHotStocks.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        vm.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}