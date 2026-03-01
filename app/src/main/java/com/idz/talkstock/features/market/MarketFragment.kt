package com.idz.talkstock.features.market
/*
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.databinding.FragmentMarketBinding

class MarketFragment : Fragment() {

    private var binding: FragmentMarketBinding? = null
    private val viewModel: StockViewModel by viewModels()
    private var adapter: StockAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMarketBinding.inflate(layoutInflater, container, false)
        setupRecyclerView()
        setupSearch()
        observeViewModel()
        return binding?.root
    }

    private fun setupRecyclerView() {
        binding?.recyclerView?.layoutManager = LinearLayoutManager(context)
        adapter = StockAdapter(emptyList())
        binding?.recyclerView?.adapter = adapter
    }

    private fun setupSearch() {
        binding?.searchButton?.setOnClickListener {
            val query = binding?.searchInput?.text.toString().trim()
            if (query.isNotEmpty()) {
                viewModel.searchStocks(query)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            adapter?.symbols = results
            adapter?.notifyDataSetChanged()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding?.progressBar?.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
*/