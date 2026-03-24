package com.idz.talkstock.features.watchlist.search

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.R
import com.idz.talkstock.data.networking.NetworkClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchStockDialogFragment : DialogFragment() {

    companion object {
        const val RESULT_KEY = "pick_stock_result"
        const val ARG_SYMBOL = "symbol"
        const val ARG_NAME = "name"
    }

    private var searchJob: Job? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_search_stock, null, false)

        val searchView = v.findViewById<SearchView>(R.id.searchView)
        val rv = v.findViewById<RecyclerView>(R.id.rvResults)
        val progress = v.findViewById<ProgressBar>(R.id.progress)
        val tvHint = v.findViewById<TextView>(R.id.tvHint)

        val adapter = StockSearchAdapter { picked ->
            parentFragmentManager.setFragmentResult(
                RESULT_KEY,
                bundleOf(ARG_SYMBOL to picked.symbol, ARG_NAME to picked.name)
            )
            dismiss()
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        fun setLoading(isLoading: Boolean) {
            progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        fun doSearch(q: String) {
            val query = q.trim()
            if (query.length < 2) {
                tvHint.visibility = View.VISIBLE
                adapter.submit(emptyList())
                setLoading(false)
                return
            }

            tvHint.visibility = View.GONE
            setLoading(true)

            lifecycleScope.launch {
                try {
                    val results = NetworkClient.fmpClient.searchName(
                        url = NetworkClient.stableSearchNameUrl(query)
                    )
                    val ui = results.mapNotNull { r ->
                        val sym = r.symbol?.trim()?.uppercase() ?: return@mapNotNull null
                        val name = r.name?.trim().orEmpty().ifBlank { sym }
                        StockSearchUiItem(sym, name)
                    }.distinctBy { it.symbol }

                    adapter.submit(ui)
                } catch (e: Exception) {
                    adapter.submit(emptyList())
                } finally {
                    setLoading(false)
                }
            }
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchJob?.cancel()
                doSearch(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val text = newText.orEmpty()
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(350) // debounce
                    doSearch(text)
                }
                return true
            }
        })

        // Force expand the SearchView so the text field is ready to type
        searchView.isIconified = false
        searchView.requestFocus()

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add Stock")
            .setView(v)
            .setNegativeButton("Cancel", null)
            .create()

        // Show the keyboard when the dialog appears
        dialog.setOnShowListener {
            searchView.requestFocus()
            val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                    as android.view.inputmethod.InputMethodManager
            imm.showSoftInput(searchView.findFocus(), android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
        }

        return dialog
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
    }
}