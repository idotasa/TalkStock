package com.idz.talkstock.features.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.idz.talkstock.dao.AppLocalDB
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.model.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    val posts: Flow<PagingData<Post>> = Pager(
        config = PagingConfig(pageSize = 15, enablePlaceholders = false),
        pagingSourceFactory = { AppLocalDB.db.postDao.pagingSource() }
    ).flow.cachedIn(viewModelScope)

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    fun refreshPosts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                PostsRepository.shared.refreshPostsFromRemote()
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
