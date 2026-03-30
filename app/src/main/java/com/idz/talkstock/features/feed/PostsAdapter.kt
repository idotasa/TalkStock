package com.idz.talkstock.features.feed

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.R
import com.idz.talkstock.databinding.ItemPostBinding
import com.idz.talkstock.model.Post
import com.idz.talkstock.utils.extensions.loadRemoteImage
import java.text.DateFormat
import java.util.Date

class PostsAdapter(
    private val lifecycleOwner: LifecycleOwner,
    private val viewModel: FeedViewModel,
    private val currentUserId: String?,
    private val onLikeClick: (Post) -> Unit,
    private val onCommentClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit,
    private val onEditClick: (Post) -> Unit
) : ListAdapter<PostUi, PostsAdapter.PostViewHolder>(PostDiffCallback()) {

    inner class PostViewHolder(private val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(postUi: PostUi) {
            val post = postUi.post
            val quote = postUi.quote
            val performance = postUi.performance

            binding.tvUserName.text = post.userName
            binding.tvContent.text = post.content
            binding.tvTimestamp.text = formatTimestamp(post.timestamp)
            binding.tvLikeCount.text = post.likedBy.size.toString()
            binding.tvCommentCount.text = post.comments.size.toString()

            // Avatar — resolved from live User data; falls back to stored value
            binding.ivUserAvatar.loadRemoteImage(
                postUi.resolvedAvatarUrl ?: post.userProfileImage,
                placeholderRes = R.drawable.ic_profile_placeholder,
                showPlaceholder = true
            )

            // Post Image
            if (!post.imageUrl.isNullOrEmpty()) {
                binding.ivPostImage.visibility = View.VISIBLE
                binding.ivPostImage.loadRemoteImage(
                    post.imageUrl,
                    placeholderRes = R.drawable.ic_profile_placeholder,
                    showPlaceholder = false,
                    fitCenterCrop = false
                )
            } else {
                binding.ivPostImage.visibility = View.GONE
            }

            // "..." More options — only visible for post owner
            if (post.ownerId == currentUserId) {
                binding.btnMore.visibility = View.VISIBLE
                binding.btnMore.setOnClickListener { view ->
                    val popup = android.widget.PopupMenu(view.context, view)
                    popup.menu.add(0, 0, 0, "Edit")
                    val deleteTitle = android.text.SpannableString("Delete")
                    deleteTitle.setSpan(
                        android.text.style.ForegroundColorSpan(android.graphics.Color.RED),
                        0, deleteTitle.length, 0
                    )
                    popup.menu.add(0, 1, 1, deleteTitle)
                    
                    popup.setOnMenuItemClickListener {
                        when (it.itemId) {
                            0 -> {
                                onEditClick(post)
                                true
                            }
                            1 -> {
                                onDeleteClick(post)
                                true
                            }
                            else -> false
                        }
                    }
                    popup.show()
                }
            } else {
                binding.btnMore.visibility = View.GONE
            }

            // Stock Info — one value next to symbol
            if (!post.stockSymbol.isNullOrEmpty()) {
                binding.layoutStockTag.visibility = View.VISIBLE
                binding.tvStockSymbol.text = post.stockSymbol
                binding.tvPerformance.visibility = View.GONE

                if (performance != null) {
                    // Show performance since post creation
                    val isUp = performance > 0
                    val isFlat = performance == 0.0
                    
                    val colorRes = when {
                        isUp -> R.color.stock_green
                        isFlat -> R.color.gray
                        else -> R.color.stock_red
                    }
                    val bgRes = when {
                        isUp -> R.drawable.bg_stock_tag_up
                        isFlat -> R.drawable.bg_stock_tag_flat
                        else -> R.drawable.bg_stock_tag_down
                    }
                    val iconRes = when {
                        isUp -> R.drawable.ic_trending_up
                        isFlat -> R.drawable.ic_trending_flat
                        else -> R.drawable.ic_trending_down
                    }
                    
                    val color = ContextCompat.getColor(binding.root.context, colorRes)
                    val perfSign = if (performance > 0) "+" else ""

                    binding.layoutStockTag.setBackgroundResource(bgRes)
                    binding.ivStockIcon.setImageResource(iconRes)
                    binding.ivStockIcon.setColorFilter(color)
                    binding.tvStockSymbol.setTextColor(color)
                    binding.tvStockChange.setTextColor(color)
                    binding.tvStockChange.text = "$perfSign${String.format("%.1f", performance)}%"

                } else if (quote != null) {
                    // Fallback: live stock change
                    val isUp = quote.change > 0
                    val isFlat = quote.change == 0.0
                    
                    val colorRes = when {
                        isUp -> R.color.stock_green
                        isFlat -> R.color.gray
                        else -> R.color.stock_red
                    }
                    val bgRes = when {
                        isUp -> R.drawable.bg_stock_tag_up
                        isFlat -> R.drawable.bg_stock_tag_flat
                        else -> R.drawable.bg_stock_tag_down
                    }
                    val iconRes = when {
                        isUp -> R.drawable.ic_trending_up
                        isFlat -> R.drawable.ic_trending_flat
                        else -> R.drawable.ic_trending_down
                    }

                    val color = ContextCompat.getColor(binding.root.context, colorRes)
                    val sign = if (quote.change > 0) "+" else ""

                    binding.layoutStockTag.setBackgroundResource(bgRes)
                    binding.ivStockIcon.setImageResource(iconRes)
                    binding.ivStockIcon.setColorFilter(color)
                    binding.tvStockSymbol.setTextColor(color)
                    binding.tvStockChange.setTextColor(color)
                    binding.tvStockChange.text = "$sign${String.format("%.2f", quote.changePercent)}%"
                } else {
                    // Loading State
                    binding.layoutStockTag.setBackgroundResource(R.drawable.bg_stock_tag_flat)
                    val color = ContextCompat.getColor(binding.root.context, R.color.gray)
                    binding.ivStockIcon.setImageResource(R.drawable.ic_trending_flat)
                    binding.ivStockIcon.setColorFilter(color)
                    binding.tvStockSymbol.setTextColor(color)
                    binding.tvStockChange.setTextColor(color)
                    binding.tvStockChange.text = "..."
                }

                // Trigger refresh if needed
                viewModel.refreshStockPrice(post.stockSymbol)
            } else {
                binding.layoutStockTag.visibility = View.GONE
                binding.tvPerformance.visibility = View.GONE
            }

            // Interaction Bar
            val isLikedByMe = currentUserId != null && post.likedBy.contains(currentUserId)
            val likeIcon = if (isLikedByMe) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
            binding.btnLike.setImageResource(likeIcon)
            
            // Tint filled heart with primary branding or red, empty with gray
            val heartColor = if (isLikedByMe) R.color.error_red else R.color.text_secondary
            binding.btnLike.setColorFilter(ContextCompat.getColor(binding.root.context, heartColor))
            binding.tvLikeCount.setTextColor(ContextCompat.getColor(binding.root.context, heartColor))

            // Click Listeners (Use the full container for better touch target)
            binding.btnLikeContainer.setOnClickListener { onLikeClick(post) }
            binding.btnCommentContainer.setOnClickListener { onCommentClick(post) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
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

class PostDiffCallback : DiffUtil.ItemCallback<PostUi>() {
    override fun areItemsTheSame(oldItem: PostUi, newItem: PostUi): Boolean {
        return oldItem.post.id == newItem.post.id
    }

    override fun areContentsTheSame(oldItem: PostUi, newItem: PostUi): Boolean {
        return oldItem == newItem
    }
}
