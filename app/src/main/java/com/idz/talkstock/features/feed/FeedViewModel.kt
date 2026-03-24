package com.idz.talkstock.features.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.StockQuoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

data class PostUi(
    val post: Post,
    val quote: StockQuoteEntity? = null,
    val performance: Double? = null
)

enum class FeedFilter { ALL, FOLLOWING }

class FeedViewModel : ViewModel() {

    private val repository = PostsRepository.shared
    private val currentUserId: String? = UserRepository.shared.getCurrentUserId()

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    // Current filter mode
    private val _filter = MutableLiveData(FeedFilter.FOLLOWING)
    val filter: LiveData<FeedFilter> = _filter

    // Following IDs (fetched once, cached)
    private val _followingIds = MutableLiveData<Set<String>>(emptySet())

    init {
        loadFollowingIds()
    }

    // Reactive posts: switches data source when filter or followingIds change
    val posts: LiveData<List<PostUi>> = _filter.switchMap { currentFilter ->
        when (currentFilter) {
            FeedFilter.ALL -> {
                repository.getAllPosts()
                    .enrichWithQuotes()
                    .asLiveData()
            }
            FeedFilter.FOLLOWING -> {
                _followingIds.switchMap { followingIds ->
                    val feedIds = buildFeedIds(followingIds)
                    repository.getPostsByOwners(feedIds)
                        .enrichWithQuotes()
                        .asLiveData()
                }
            }
        }
    }

    fun setFilter(newFilter: FeedFilter) {
        if (_filter.value != newFilter) {
            _filter.value = newFilter
        }
    }

    fun refreshPosts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _error.value = null
            try {
                repository.refreshPostsFromRemote()
                loadFollowingIds() // Refresh following list too
            } catch (e: Exception) {
                _error.value = "Failed to refresh posts"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    suspend fun getStockData(symbol: String): StockQuoteEntity? {
        return repository.getStockData(symbol)
    }

    fun getStockQuoteFlow(symbol: String): Flow<StockQuoteEntity?> {
        return repository.getStockQuoteFlow(symbol)
    }

    fun refreshStockPrice(symbol: String) {
        viewModelScope.launch {
            repository.getStockData(symbol)
        }
    }

    fun toggleLike(post: Post) {
        val uid = currentUserId ?: return
        repository.toggleLike(post, uid)
    }

    fun addComment(postId: String, text: String) {
        val uid = currentUserId ?: return
        repository.addComment(postId, uid, text)
    }

    fun deletePost(post: Post) {
        repository.deletePost(post) {
            // Deleted successfully
        }
    }

    // --- Private helpers ---

    private fun loadFollowingIds() {
        UserRepository.shared.getFollowingIds { ids ->
            _followingIds.postValue(ids)
        }
    }

    private fun buildFeedIds(followingIds: Set<String>): List<String> {
        val ids = followingIds.toMutableSet()
        currentUserId?.let { ids.add(it) } // Always include "me"
        return ids.toList()
    }

    /**
     * Extension: combines a post Flow with stock quotes to produce enriched PostUi list.
     */
    private fun Flow<List<Post>>.enrichWithQuotes(): Flow<List<PostUi>> {
        return this.combine(repository.getAllQuotesFlow()) { posts, quotes ->
            val quoteMap = quotes.associateBy { it.symbol }
            posts.map { post ->
                val currentQuote = post.stockSymbol?.let { quoteMap[it] }
                val perf = if (post.priceAtCreation != null && currentQuote != null) {
                    ((currentQuote.price - post.priceAtCreation) / post.priceAtCreation) * 100
                } else null

                PostUi(post, currentQuote, perf)
            }
        }
    }
}
