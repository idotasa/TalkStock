package com.idz.talkstock.features.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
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
            onLikeClick = { post -> viewModel.toggleLike(post) },
            onCommentClick = { post ->
                val bottomSheet = CommentsBottomSheetFragment.newInstance(post.id)
                bottomSheet.show(childFragmentManager, "CommentsBottomSheet")
            },
            onDeleteClick = { post -> viewModel.deletePost(post) },
            onEditClick = { post ->
                val bundle = Bundle().apply {
                    putString(com.idz.talkstock.features.post.EditPostFragment.ARG_POST_ID, post.id)
                    putString(com.idz.talkstock.features.post.EditPostFragment.ARG_POST_TEXT, post.content)
                    putString(com.idz.talkstock.features.post.EditPostFragment.ARG_POST_TICKER, post.stockSymbol)
                    putString(com.idz.talkstock.features.post.EditPostFragment.ARG_POST_IMAGE, post.imageUrl)
                }
                findNavController().navigate(
                    R.id.action_feedFragment_to_editPostFragment,
                    bundle
                )
            }
        )

        binding?.recyclerView?.apply {
            val linearLayoutManager = LinearLayoutManager(context)
            layoutManager = linearLayoutManager
            adapter = this@FeedFragment.adapter
            setHasFixedSize(true)

            // Staggered loading: request more posts when scrolled near the bottom
            addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
                override fun onScrolled(
                    recyclerView: androidx.recyclerview.widget.RecyclerView,
                    dx: Int,
                    dy: Int
                ) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (dy > 0) { // Scrolling down
                        val visibleItemCount = linearLayoutManager.childCount
                        val totalItemCount = linearLayoutManager.itemCount
                        val pastVisibleItems = linearLayoutManager.findFirstVisibleItemPosition()

                        if ((visibleItemCount + pastVisibleItems) >= totalItemCount - 5) {
                            viewModel.loadMore()
                        }
                    }
                }
            })
        }

        binding?.swipeRefresh?.setOnRefreshListener {
            viewModel.refreshPosts()
        }
    }

    // ===== Filter Chips =====

    private fun setupFilters() {
        binding?.chipStock?.setOnClickListener { showStockBottomSheet() }
        binding?.chipTime?.setOnClickListener { showTimePopupMenu(it) }
        binding?.chipUser?.setOnClickListener { showUserBottomSheet() }

        binding?.chipClearAll?.setOnClickListener {
            viewModel.clearAllFilters()
        }

        binding?.btnClearFilters?.setOnClickListener {
            viewModel.clearAllFilters()
        }

        // Observe filter UI state to sync chip appearance
        viewModel.filterUiState.observe(viewLifecycleOwner) { state ->
            // Stock chip
            binding?.chipStock?.text = state.stockSymbol ?: "Stock"
            binding?.chipStock?.isChecked = state.stockSymbol != null

            // Time chip
            binding?.chipTime?.isChecked = state.timeRange != TimeRange.ALL_TIME
            binding?.chipTime?.text = when (state.timeRange) {
                TimeRange.TODAY -> "Today"
                TimeRange.THIS_WEEK -> "This Week"
                TimeRange.THIS_MONTH -> "This Month"
                TimeRange.ALL_TIME -> "Time"
            }

            // User chip
            binding?.chipUser?.text = state.userName ?: "User"
            binding?.chipUser?.isChecked = state.userId != null

            // Clear All chip visibility
            binding?.chipClearAll?.isVisible = state.hasActiveFilters
        }
    }

    // ---- Stock Filter (Material 3 Bottom Sheet) ----

    private fun showStockBottomSheet() {
        val stocks = viewModel.availableStocks.value
        if (stocks.isNullOrEmpty()) {
            Toast.makeText(context, "No stocks in current posts", Toast.LENGTH_SHORT).show()
            binding?.chipStock?.isChecked = false
            return
        }

        val dialog = BottomSheetDialog(requireContext())
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_filter_list, null)

        sheetView.findViewById<TextView>(R.id.tvBottomSheetTitle).text = "Filter by Stock"
        val radioGroup = sheetView.findViewById<RadioGroup>(R.id.radioGroup)

        val currentSelection = viewModel.selectedStockSymbol.value

        // "All Stocks" option
        addRadioButton(radioGroup, "All Stocks", currentSelection == null) {
            viewModel.setStockFilter(null)
            dialog.dismiss()
        }

        // Stock options
        stocks.forEach { symbol ->
            addRadioButton(radioGroup, symbol, currentSelection == symbol) {
                viewModel.setStockFilter(symbol)
                dialog.dismiss()
            }
        }

        dialog.setContentView(sheetView)
        dialog.show()
    }

    // ---- Time Filter (Material Popup Menu) ----

    private fun showTimePopupMenu(anchor: View) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.menu.add(0, 0, 0, "All Time")
        popup.menu.add(0, 1, 1, "Today")
        popup.menu.add(0, 2, 2, "This Week")
        popup.menu.add(0, 3, 3, "This Month")

        popup.menu.setGroupCheckable(0, true, true)
        val checkedId = when (viewModel.selectedTimeRange.value) {
            TimeRange.ALL_TIME -> 0
            TimeRange.TODAY -> 1
            TimeRange.THIS_WEEK -> 2
            TimeRange.THIS_MONTH -> 3
        }
        popup.menu.findItem(checkedId)?.isChecked = true

        popup.setOnMenuItemClickListener { item ->
            val range = when (item.itemId) {
                1 -> TimeRange.TODAY
                2 -> TimeRange.THIS_WEEK
                3 -> TimeRange.THIS_MONTH
                else -> TimeRange.ALL_TIME
            }
            viewModel.setTimeRangeFilter(range)
            true
        }
        popup.show()
    }

    // ---- User Filter (Material 3 Bottom Sheet) ----

    private fun showUserBottomSheet() {
        val users = viewModel.availableUsers.value
        if (users.isNullOrEmpty()) {
            Toast.makeText(context, "No users in current posts", Toast.LENGTH_SHORT).show()
            binding?.chipUser?.isChecked = false
            return
        }

        val dialog = BottomSheetDialog(requireContext())
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_filter_list, null)

        sheetView.findViewById<TextView>(R.id.tvBottomSheetTitle).text = "Filter by User"
        val radioGroup = sheetView.findViewById<RadioGroup>(R.id.radioGroup)

        val currentSelection = viewModel.selectedUserId.value

        // "All Users" option
        addRadioButton(radioGroup, "All Users", currentSelection == null) {
            viewModel.setUserFilter(null, null)
            dialog.dismiss()
        }

        // User options
        users.forEach { (uid, name) ->
            addRadioButton(radioGroup, name, currentSelection == uid) {
                viewModel.setUserFilter(uid, name)
                dialog.dismiss()
            }
        }

        dialog.setContentView(sheetView)
        dialog.show()
    }

    // ===== Helpers =====

    private fun addRadioButton(
        group: RadioGroup,
        label: String,
        isChecked: Boolean,
        onClick: () -> Unit
    ) {
        val rb = RadioButton(requireContext()).apply {
            text = label
            this.isChecked = isChecked
            id = View.generateViewId()
            val verticalPad = (12 * resources.displayMetrics.density).toInt()
            val horizontalPad = (4 * resources.displayMetrics.density).toInt()
            setPadding(horizontalPad, verticalPad, horizontalPad, verticalPad)
            textSize = 16f
            setOnClickListener { onClick() }
        }
        group.addView(rb)
    }

    // ===== Observe ViewModel =====

    private fun observeViewModel() {
        // Activate these LiveData so .value is populated when chips are clicked
        viewModel.availableStocks.observe(viewLifecycleOwner) { }
        viewModel.availableUsers.observe(viewLifecycleOwner) { }

        viewModel.posts.observe(viewLifecycleOwner) { posts ->
            adapter?.submitList(posts)

            val isEmpty = posts.isEmpty()
            val isLoading = viewModel.isRefreshing.value == true
            val hasFilters = viewModel.filterUiState.value?.hasActiveFilters == true

            binding?.recyclerView?.isVisible = !isEmpty
            binding?.layoutEmptyState?.isVisible = isEmpty && !isLoading
            binding?.btnClearFilters?.isVisible = isEmpty && !isLoading && hasFilters
            binding?.progressLoading?.isVisible = isEmpty && isLoading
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
