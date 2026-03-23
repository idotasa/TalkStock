package com.idz.talkstock.features.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentFeedBinding
import com.idz.talkstock.model.Post
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FeedFragment : Fragment() {

    private var binding: FragmentFeedBinding? = null
    private val viewModel: FeedViewModel by viewModels()
    private var adapter: PostPagingAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFeedBinding.inflate(layoutInflater, container, false)
        setupRecyclerView()
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observePaging()
        observeRefresh()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPosts()
    }

    private fun setupRecyclerView() {
        val layout = LinearLayoutManager(context)
        binding?.recyclerView?.layoutManager = layout
        binding?.recyclerView?.setHasFixedSize(true)

        adapter = PostPagingAdapter { post ->
            navigateToEdit(post)
        }
        binding?.recyclerView?.adapter = adapter

        binding?.swipeRefresh?.setOnRefreshListener {
            viewModel.refreshPosts()
        }
    }

    private fun navigateToEdit(post: Post) {
        val bundle = Bundle().apply {
            putString(ARG_POST_ID, post.id)
            putString(ARG_POST_TEXT, post.text)
            putString(ARG_POST_TICKER, post.stockTicker)
        }
        findNavController().navigate(R.id.action_feedFragment_to_editPostFragment, bundle)
    }

    private companion object {
        const val ARG_POST_ID = "postId"
        const val ARG_POST_TEXT = "postText"
        const val ARG_POST_TICKER = "postTicker"
    }

    private fun observePaging() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val ad = adapter ?: return@repeatOnLifecycle
                launch {
                    viewModel.posts.collectLatest { pagingData ->
                        ad.submitData(viewLifecycleOwner.lifecycle, pagingData)
                    }
                }
                launch {
                    ad.loadStateFlow.collectLatest { state ->
                        val loadingInitial = state.refresh is LoadState.Loading && ad.itemCount == 0
                        binding?.progressLoading?.isVisible = loadingInitial
                    }
                }
            }
        }
    }

    private fun observeRefresh() {
        viewModel.isRefreshing.observe(viewLifecycleOwner) { loading ->
            binding?.swipeRefresh?.isRefreshing = loading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
