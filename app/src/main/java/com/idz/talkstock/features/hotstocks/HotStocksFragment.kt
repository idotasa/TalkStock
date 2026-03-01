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
            // TODO: כאן תעשה ניווט למסך פרטים עם SafeArgs
            Toast.makeText(requireContext(), "Clicked: $symbol", Toast.LENGTH_SHORT).show()
        }

        binding.recyclerHotStocks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHotStocks.adapter = adapter

        vm.state.observe(viewLifecycleOwner) { state ->
            android.util.Log.d("HotStocks", "State = $state")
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

        android.util.Log.d("HotStocks", "HotStocksFragment opened")
        vm.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}