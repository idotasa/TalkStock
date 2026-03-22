package com.idz.talkstock.features.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.databinding.ItemPostBinding
import com.idz.talkstock.model.Post
import com.idz.talkstock.utils.extensions.loadUrl

class PostPagingAdapter(
    private val onPostClick: (Post) -> Unit
) : PagingDataAdapter<Post, PostPagingAdapter.PostViewHolder>(PostDiff) {

    private object PostDiff : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Post, newItem: Post) = oldItem == newItem
    }

    class PostViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.postUserName.text = post.userName
            binding.postText.text = post.text
            binding.postTicker.text = post.stockTicker ?: ""

            post.userAvatarUrl?.let { binding.postUserAvatar.loadUrl(it) }

            post.imageUrl?.let { binding.postImage.loadUrl(it) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position) ?: return
        holder.bind(post)
        holder.itemView.setOnClickListener { onPostClick(post) }
    }
}
