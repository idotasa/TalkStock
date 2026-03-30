package com.idz.talkstock.features.feed

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.Comment
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.StockQuoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch

data class PostUi(
    val post: Post,
    val quote: StockQuoteEntity? = null,
    val performance: Double? = null,
    val resolvedAvatarUrl: String? = null,
    val commentAvatars: Map<String, String?> = emptyMap()
)

data class CommentUi(
    val comment: Comment,
    val resolvedAvatarUrl: String?
)

enum class TimeRange { ALL_TIME, TODAY, THIS_WEEK, THIS_MONTH }

data class FilterUiState(
    val stockSymbol: String?,
    val timeRange: TimeRange,
    val userId: String?,
    val userName: String?,
    val hasActiveFilters: Boolean
)

enum class FeedFilter { ALL, FOLLOWING }

class FeedViewModel : ViewModel() {

    private val repository = PostsRepository.shared
    val currentUserId: String? = UserRepository.shared.getCurrentUserId()

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    // Data-source toggle
    private val _feedSource = MutableStateFlow(FeedFilter.FOLLOWING)

    // Following IDs
    private val _followingIds = MutableStateFlow<Set<String>>(emptySet())

    // Staggered loading limit
    private val _limit = MutableStateFlow(10)

    // --- Three filter StateFlows ---
    private val _selectedStockSymbol = MutableStateFlow<String?>(null)
    val selectedStockSymbol: StateFlow<String?> = _selectedStockSymbol.asStateFlow()

    private val _selectedTimeRange = MutableStateFlow(TimeRange.ALL_TIME)
    val selectedTimeRange: StateFlow<TimeRange> = _selectedTimeRange.asStateFlow()

    private val _selectedUserId = MutableStateFlow<String?>(null)
    val selectedUserId: StateFlow<String?> = _selectedUserId.asStateFlow()

    private val _selectedUserName = MutableStateFlow<String?>(null)

    private var followingRegistration: ListenerRegistration? = null

    init {
        repository.startRealtimeSync()
        startListeningFollowingIds()
    }

    // ---- Unfiltered posts (shared across subscribers) ----
    private val unfilteredPostsFlow: Flow<List<PostUi>> = combine(
        _feedSource, _followingIds, _limit
    ) { source, followingIds, limit ->
        Triple(source, followingIds, limit)
    }.flatMapLatest { (source, followingIds, limit) ->
        when (source) {
            FeedFilter.ALL -> repository.getAllPosts(limit)
            FeedFilter.FOLLOWING -> {
                val feedIds = buildFeedIds(followingIds)
                repository.getPostsByOwners(feedIds, limit)
            }
        }.enrichWithQuotes()
         .enrichWithUserAvatars()
    }.shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    fun loadMore() {
        _limit.value += 10
    }

    // ---- Combined filter snapshot (uses only 2-param combine) ----
    private val combinedFilters = combine(
        _selectedStockSymbol, _selectedTimeRange
    ) { stock, time ->
        stock to time
    }.combine(_selectedUserId) { (stock, time), userId ->
        Triple(stock, time, userId)
    }

    // ---- Filtered posts ----
    val posts: LiveData<List<PostUi>> = combine(
        unfilteredPostsFlow, combinedFilters
    ) { posts, (stock, time, userId) ->
        applyFilters(posts, stock, time, userId)
    }
        .flowOn(Dispatchers.Default)
        .asLiveData()

    // ---- Available filter options ----
    val availableStocks: LiveData<List<String>> = unfilteredPostsFlow
        .map { list ->
            list.mapNotNull { it.post.stockSymbol }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
        }
        .flowOn(Dispatchers.Default)
        .asLiveData()

    val availableUsers: LiveData<List<Pair<String, String>>> = unfilteredPostsFlow
        .map { list ->
            val seen = mutableSetOf<String>()
            val result = mutableListOf<Pair<String, String>>()
            val myId = currentUserId
            if (myId != null && list.any { it.post.ownerId == myId }) {
                result.add(myId to "Me")
                seen.add(myId)
            }
            list.forEach { pui ->
                val oid = pui.post.ownerId
                if (oid !in seen) {
                    seen.add(oid)
                    result.add(oid to pui.post.userName)
                }
            }
            result
        }
        .flowOn(Dispatchers.Default)
        .asLiveData()

    // ---- Filter UI state (single observation point for Fragment) ----
    val filterUiState: LiveData<FilterUiState> = combine(
        _selectedStockSymbol, _selectedTimeRange
    ) { stock, time ->
        stock to time
    }.combine(
        combine(_selectedUserId, _selectedUserName) { id, name -> id to name }
    ) { (stock, time), (userId, userName) ->
        FilterUiState(
            stockSymbol = stock,
            timeRange = time,
            userId = userId,
            userName = userName,
            hasActiveFilters = stock != null || time != TimeRange.ALL_TIME || userId != null
        )
    }.asLiveData()

    // ---- Filter setters ----
    fun setStockFilter(symbol: String?) {
        _selectedStockSymbol.value = symbol
    }

    fun setTimeRangeFilter(range: TimeRange) {
        _selectedTimeRange.value = range
    }

    fun setUserFilter(userId: String?, userName: String? = null) {
        _selectedUserId.value = userId
        _selectedUserName.value = userName
    }

    fun clearAllFilters() {
        _selectedStockSymbol.value = null
        _selectedTimeRange.value = TimeRange.ALL_TIME
        _selectedUserId.value = null
        _selectedUserName.value = null
    }

    // ---- Data-source toggle ----
    fun setFeedSource(source: FeedFilter) {
        if (_feedSource.value != source) {
            _feedSource.value = source
        }
    }

    fun refreshPosts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _error.value = null
            try {
                repository.refreshPostsFromRemote()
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
        repository.deletePost(post) { }
    }

    override fun onCleared() {
        super.onCleared()
        followingRegistration?.remove()
        UserRepository.shared.stopObservingUsers()
    }

    // --- Private helpers ---

    private fun startListeningFollowingIds() {
        followingRegistration?.remove()
        followingRegistration = UserRepository.shared.listenFollowingIds(
            onUpdate = { ids -> _followingIds.value = ids },
            onError = { e -> Log.e("FeedViewModel", "Following listener error", e) }
        )
    }

    private fun buildFeedIds(followingIds: Set<String>): List<String> {
        val ids = followingIds.toMutableSet()
        currentUserId?.let { ids.add(it) }
        return ids.toList()
    }

    private fun applyFilters(
        posts: List<PostUi>,
        stockSymbol: String?,
        timeRange: TimeRange,
        userId: String?
    ): List<PostUi> {
        var result = posts

        if (stockSymbol != null) {
            result = result.filter { it.post.stockSymbol == stockSymbol }
        }

        if (timeRange != TimeRange.ALL_TIME) {
            val now = System.currentTimeMillis()
            val cutoff = when (timeRange) {
                TimeRange.TODAY -> now - 24L * 60 * 60 * 1000
                TimeRange.THIS_WEEK -> now - 7L * 24 * 60 * 60 * 1000
                TimeRange.THIS_MONTH -> now - 30L * 24 * 60 * 60 * 1000
                TimeRange.ALL_TIME -> 0L
            }
            result = result.filter { it.post.timestamp >= cutoff }
        }

        if (userId != null) {
            result = result.filter { it.post.ownerId == userId }
        }

        return result
    }

    private fun Flow<List<Post>>.enrichWithQuotes(): Flow<List<PostUi>> {
        return this.combine(repository.getAllQuotesFlow()) { posts, quotes ->
            val quoteMap = quotes.associateBy { it.symbol }
            posts.map { post ->
                val currentQuote = post.stockSymbol?.let { quoteMap[it] }
                val perf = if (post.priceAtCreation != null && post.priceAtCreation != 0.0 && currentQuote != null) {
                    ((currentQuote.price - post.priceAtCreation) / post.priceAtCreation) * 100
                } else null
                PostUi(post, currentQuote, perf)
            }
        }
    }

    /**
     * Resolves live avatars for post owners and comment authors from the User table.
     * Firestore snapshot listener keeps Room up-to-date so avatar changes propagate
     * in real time without extra network calls on each bind.
     */
    private fun Flow<List<PostUi>>.enrichWithUserAvatars(): Flow<List<PostUi>> {
        return this.flatMapLatest { posts ->
            val userIds = mutableSetOf<String>()
            posts.forEach { postUi ->
                userIds.add(postUi.post.ownerId)
                postUi.post.comments.forEach { userIds.add(it.ownerId) }
            }

            if (userIds.isEmpty()) return@flatMapLatest flowOf(posts)

            UserRepository.shared.observeUsersRemote(userIds)
            viewModelScope.launch(Dispatchers.IO) {
                UserRepository.shared.ensureUsersLoaded(userIds)
            }

            UserRepository.shared.getUsersByIdsFlow(userIds.toList()).map { users ->
                val userMap = users.associateBy { it.id }
                posts.map { postUi ->
                    val owner = userMap[postUi.post.ownerId]
                    val commentAvatarMap = postUi.post.comments.associate { c ->
                        c.ownerId to (userMap[c.ownerId]?.avatarUrl ?: c.userProfileImage)
                    }
                    postUi.copy(
                        resolvedAvatarUrl = owner?.avatarUrl ?: postUi.post.userProfileImage,
                        commentAvatars = commentAvatarMap
                    )
                }
            }
        }
    }
}
