package com.idz.talkstock.features.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.R
import com.idz.talkstock.databinding.ItemCommentBinding
import com.idz.talkstock.utils.extensions.loadRemoteImage
import java.text.DateFormat
import java.util.Date

class CommentsAdapter : ListAdapter<CommentUi, CommentsAdapter.CommentViewHolder>(CommentUiDiffCallback()) {

    inner class CommentViewHolder(private val binding: ItemCommentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(commentUi: CommentUi) {
            val comment = commentUi.comment
            binding.tvCommentName.text = comment.userName
            binding.tvCommentContent.text = comment.content
            binding.tvCommentTime.text = formatTimestamp(comment.timestamp)

            binding.ivCommentAvatar.loadRemoteImage(
                commentUi.resolvedAvatarUrl ?: comment.userProfileImage,
                placeholderRes = R.drawable.ic_profile_placeholder,
                showPlaceholder = true
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private fun formatTimestamp(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        return when {
            diff < 60000 -> "Just now"
            diff < 3600000 -> "${diff / 60000}m ago"
            diff < 86400000 -> "${diff / 3600000}h ago"
            else -> DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(timestamp))
        }
    }
}

class CommentUiDiffCallback : DiffUtil.ItemCallback<CommentUi>() {
    override fun areItemsTheSame(oldItem: CommentUi, newItem: CommentUi): Boolean {
        return oldItem.comment.id == newItem.comment.id
    }

    override fun areContentsTheSame(oldItem: CommentUi, newItem: CommentUi): Boolean {
        return oldItem == newItem
    }
}
