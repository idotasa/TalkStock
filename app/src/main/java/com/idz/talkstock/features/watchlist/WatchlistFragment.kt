package com.idz.talkstock.features.watchlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.databinding.FragmentWatchlistBinding

class WatchlistFragment : Fragment() {

    private var binding: FragmentWatchlistBinding? = null
    private val viewModel: WatchlistViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentWatchlistBinding.inflate(layoutInflater, container, false)
        setupRecyclerView()
        observeViewModel()
        return binding?.root
    }

    private fun setupRecyclerView() {
        binding?.recyclerView?.layoutManager = LinearLayoutManager(context)
        binding?.recyclerView?.setHasFixedSize(true)
    }

    private fun observeViewModel() {
        viewModel.watchlist.observe(viewLifecycleOwner) {
            // TODO: Update adapter with watchlist items
        }
    }
}
