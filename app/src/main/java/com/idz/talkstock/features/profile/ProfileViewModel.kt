package com.idz.talkstock.features.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.model.Post
import com.idz.talkstock.model.User
import com.google.firebase.firestore.ListenerRegistration


class ProfileViewModel : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _me = MutableLiveData<User?>()
    val me: LiveData<User?> = _me

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private var followingListener: ListenerRegistration? = null
    private var followersListener: ListenerRegistration? = null

    private var postsSource: LiveData<MutableList<Post>>? = null
    private var postsObserver: Observer<MutableList<Post>>? = null
    private var countsUid: String? = null

    private val _followingCountUi = MutableLiveData(0)
    val followingCountUi: LiveData<Int> = _followingCountUi

    private val _followersCountUi = MutableLiveData(0)
    val followersCountUi: LiveData<Int> = _followersCountUi

    private val _postsCountUi = MutableLiveData(0)
    val postsCountUi: LiveData<Int> = _postsCountUi

    private val _suggested = MutableLiveData<List<ProfileUsersAdapter.UserUi>>(emptyList())
    val suggested: LiveData<List<ProfileUsersAdapter.UserUi>> = _suggested

    private var allUsers: List<User> = emptyList()
    private var followingIds: Set<String> = emptySet()
    private var query: String = ""

    fun loadMyProfile() = loadProfile(null)

    fun loadProfile(userId: String? = null) {
        val uid = userId ?: UserRepository.shared.getCurrentUserId()
        if (uid == null) {
            _me.value = null
            _error.value = "User not found"
            return
        }

        if (countsUid != uid) {
            startCountsListening(uid)
            countsUid = uid
        }

        _isLoading.value = true
        UserRepository.shared.getUserById(uid) { user ->
            _me.postValue(user)
            _isLoading.postValue(false)
            if (user == null) _error.postValue("Failed to load profile")
        }
    }

    fun startFollowingLive() {
        followingListener?.remove()

        followingListener = UserRepository.shared.listenFollowingIds(
            onUpdate = { ids ->
                followingIds = ids
                _followingCountUi.postValue(ids.size)
                publishSuggested()
            },
            onError = { e ->
                _error.postValue(e.message)
            }
        )
    }

    // call this when opening the screen
    fun loadSuggestedUsers() {
        _isLoading.value = true

        UserRepository.shared.getSuggestedUsers { users ->
            allUsers = users

            UserRepository.shared.getFollowingIds { ids ->
                followingIds = ids
                _isLoading.postValue(false)
                publishSuggested()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        followingListener?.remove()
        followersListener?.remove()
        postsSource?.let { src ->
            postsObserver?.let { obs -> src.removeObserver(obs) }
        }
        postsSource = null
        postsObserver = null
    }

    fun onSearchChanged(text: String) {
        query = text.trim()
        publishSuggested()
    }

    fun toggleFollow(item: ProfileUsersAdapter.UserUi) {
        val targetId = item.user.id
        val shouldFollow = !item.isFollowing

        UserRepository.shared.toggleFollow(targetId, shouldFollow) { ok ->
            if (!ok) _error.postValue("Failed to update follow")
        }
    }

    private fun publishSuggested() {
        val filtered = if (query.isBlank()) {
            allUsers
        } else {
            val q = query.lowercase()
            allUsers.filter {
                it.displayName.lowercase().contains(q) || it.email.lowercase().contains(q)
            }
        }

        _suggested.postValue(
            filtered.map { u ->
                ProfileUsersAdapter.UserUi(u, isFollowing = followingIds.contains(u.id))
            }
        )

        _followingCountUi.postValue(followingIds.size)
    }

    fun signOut() {
        UserRepository.shared.signOut()
    }

    private fun startCountsListening(uid: String) {
        // Followers count for the profile user (users/{uid}/followers)
        followersListener?.remove()
        followersListener = UserRepository.shared.listenFollowersIds(
            userId = uid,
            onUpdate = { followerIds ->
                _followersCountUi.postValue(followerIds.size)
            },
            onError = { e ->
                _error.postValue(e.message)
            }
        )

        // Posts count from Room (posts where ownerId == uid)
        postsSource?.let { src ->
            postsObserver?.let { obs -> src.removeObserver(obs) }
        }
        postsSource = PostsRepository.shared.getPostsByUserId(uid)
        val observer = Observer<MutableList<Post>> { posts ->
            _postsCountUi.postValue(posts.size)
        }
        postsObserver = observer
        postsSource?.observeForever(observer)
    }
}