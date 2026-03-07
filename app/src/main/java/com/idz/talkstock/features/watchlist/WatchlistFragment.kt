package com.idz.talkstock.features.watchlist

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.R
import com.idz.talkstock.features.watchlist.search.SearchStockDialogFragment

class WatchlistFragment : Fragment(R.layout.fragment_watchlist) {

    private val vm: WatchlistViewModel by viewModels()
    private lateinit var adapter: WatchlistAdapter

    private var currentQuery: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvWatchlist)
        val btnAdd = view.findViewById<Button>(R.id.btnAddStock)
        val btnSearch = view.findViewById<ImageButton>(R.id.btnSearch)
        val searchView = view.findViewById<SearchView>(R.id.searchView)

        adapter = WatchlistAdapter(
            onClick = { item ->
                val sheet = com.idz.talkstock.features.stockdetails.StockDetailsBottomSheet
                    .newInstance(
                        symbol = item.symbol,
                        company = item.companyName,
                        isInWatchlist = true,
                        priceText = item.priceText,
                        changeText = item.changeText,
                        percentText = item.percentText,
                        isUp = item.isUp
                    )
                sheet.show(parentFragmentManager, "StockDetails")
            },
            onLongPressRemove = { symbol ->
                vm.remove(symbol)
            }
        )

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        rv.addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))

        parentFragmentManager.setFragmentResultListener(
            SearchStockDialogFragment.RESULT_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val symbol = bundle.getString(SearchStockDialogFragment.ARG_SYMBOL).orEmpty()
            val name = bundle.getString(SearchStockDialogFragment.ARG_NAME).orEmpty()
            if (symbol.isNotBlank()) {
                vm.add(symbol, if (name.isBlank()) symbol else name)
            }
        }

        vm.items.observe(viewLifecycleOwner) { list ->
            adapter.submit(list)

            if (currentQuery.isNotBlank()) {
                adapter.filter.filter(currentQuery)
            }

            vm.refreshQuotes(list.map { it.symbol })
        }

        btnAdd.setOnClickListener {
            SearchStockDialogFragment().show(parentFragmentManager, "SearchStockDialog")
        }

        // --- SEARCH TOGGLE ---
        btnSearch.setOnClickListener {
            val isOpen = searchView.visibility == View.VISIBLE
            if (isOpen) {
                // close
                currentQuery = ""
                searchView.setQuery("", false)
                searchView.clearFocus()
                searchView.visibility = View.GONE
                adapter.filter.filter("")
            } else {
                // open
                searchView.visibility = View.VISIBLE
                searchView.requestFocus()
            }
        }

        // --- FILTER LISTENER ---
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = query.orEmpty()
                adapter.filter.filter(currentQuery)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                adapter.filter.filter(currentQuery)
                return true
            }
        })

        vm.initialSync()
    }
}