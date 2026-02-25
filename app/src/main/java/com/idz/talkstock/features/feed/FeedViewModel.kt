package com.idz.talkstock.features.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.idz.talkstock.data.repository.PostsRepository
import com.idz.talkstock.model.Post

class FeedViewModel : ViewModel() {

    val posts: LiveData<MutableList<Post>> = PostsRepository.shared.getAllPosts()

    fun refreshPosts() {
        PostsRepository.shared.refreshPosts()
    }
}
