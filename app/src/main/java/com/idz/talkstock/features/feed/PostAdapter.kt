package com.idz.talkstock.features.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.databinding.ItemPostBinding
import com.idz.talkstock.model.Post
import com.idz.talkstock.utils.extensions.loadUrl

interface OnPostClickListener {
    fun onPostClick(post: Post)
}

class PostAdapter(var posts: MutableList<Post>?) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    var listener: OnPostClickListener? = null

    class PostViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.postUserName.text = post.userName
            binding.postText.text = post.text
            binding.postTicker.text = post.stockTicker ?: ""

            post.userAvatarUrl?.let {
                binding.postUserAvatar.loadUrl(it)
            }

            post.imageUrl?.let {
                binding.postImage.loadUrl(it)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        posts?.get(position)?.let { post ->
            holder.bind(post)
            holder.itemView.setOnClickListener {
                listener?.onPostClick(post)
            }
        }
    }

    override fun getItemCount(): Int = posts?.size ?: 0
}
