package com.idz.talkstock.features.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.R
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.databinding.FragmentFeedBinding

class FeedFragment : Fragment() {

    private var binding: FragmentFeedBinding? = null
    private val viewModel: FeedViewModel by viewModels()
    private var adapter: PostsAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFilters()
        observeViewModel()
        
        if (viewModel.posts.value.isNullOrEmpty()) {
            viewModel.refreshPosts()
        }
    }

    private fun setupRecyclerView() {
        adapter = PostsAdapter(
            lifecycleOwner = viewLifecycleOwner,
            viewModel = viewModel,
            currentUserId = UserRepository.shared.getCurrentUserId(),
            onLikeClick = { post ->
                viewModel.toggleLike(post)
            },
            onCommentClick = { post ->
                val bottomSheet = CommentsBottomSheetFragment.newInstance(post.id)
                bottomSheet.show(childFragmentManager, "CommentsBottomSheet")
            },
            onDeleteClick = { post ->
                viewModel.deletePost(post)
            }
        )

        binding?.recyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@FeedFragment.adapter
            setHasFixedSize(true)
        }

        binding?.swipeRefresh?.setOnRefreshListener {
            viewModel.refreshPosts()
        }
    }

    private fun setupFilters() {
        binding?.filterChipGroup?.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipStock -> {
                }
                R.id.chipTime -> {
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.posts.observe(viewLifecycleOwner) { posts ->
            adapter?.submitList(posts)
            binding?.progressLoading?.isVisible = posts.isEmpty() && viewModel.isRefreshing.value == true
        }

        viewModel.isRefreshing.observe(viewLifecycleOwner) { isRefreshing ->
            binding?.swipeRefresh?.isRefreshing = isRefreshing
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
