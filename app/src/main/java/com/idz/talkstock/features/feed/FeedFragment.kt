package com.idz.talkstock.features.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentFeedBinding
import com.idz.talkstock.model.Post

class FeedFragment : Fragment() {

    private var binding: FragmentFeedBinding? = null
    private val viewModel: FeedViewModel by viewModels()
    private var adapter: PostAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFeedBinding.inflate(layoutInflater, container, false)
        setupRecyclerView()
        return binding?.root
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }

    private fun setupRecyclerView() {
        val layout = LinearLayoutManager(context)
        binding?.recyclerView?.layoutManager = layout
        binding?.recyclerView?.setHasFixedSize(true)

        adapter = PostAdapter(viewModel.posts.value)
        adapter?.listener = object : OnPostClickListener {

            override fun onPostClick(post: Post) {
                // TODO: Navigate to post details or edit
            }
        }
        binding?.recyclerView?.adapter = adapter

        binding?.swipeRefresh?.setOnRefreshListener {
            binding?.swipeRefresh?.isRefreshing = true
            refreshData()
        }

        binding?.addPostFab?.setOnClickListener {
            view?.let {
                Navigation.findNavController(it).navigate(R.id.action_feedFragment_to_addPostFragment)
            }
        }

        observePosts()
    }

    private fun observePosts() {
        viewModel.posts.observe(viewLifecycleOwner) {
            adapter?.posts = it
            adapter?.notifyDataSetChanged()
            binding?.swipeRefresh?.isRefreshing = false
        }
    }

    private fun refreshData() {
        viewModel.refreshPosts()
    }
}
