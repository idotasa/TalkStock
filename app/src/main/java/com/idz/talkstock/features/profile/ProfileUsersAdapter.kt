package com.idz.talkstock.features.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.View
import android.util.Log
import androidx.recyclerview.widget.RecyclerView
import com.idz.talkstock.databinding.RowProfileUserBinding
import com.idz.talkstock.model.User
import com.squareup.picasso.Picasso

class ProfileUsersAdapter(
    private var items: List<UserUi>,
    private val onFollowToggle: (UserUi) -> Unit
) : RecyclerView.Adapter<ProfileUsersAdapter.VH>() {

    data class UserUi(
        val user: User,
        val isFollowing: Boolean
    )

    class VH(val binding: RowProfileUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = RowProfileUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val b = holder.binding

        b.tvName.text = item.user.displayName
        b.tvHandle.text = "@${item.user.email.substringBefore("@")}"

        val url = item.user.avatarUrl
        if (!url.isNullOrBlank()) {
            Picasso.get().load(url).fit().centerCrop().into(b.ivAvatar)
        } else {
            b.ivAvatar.setImageResource(android.R.drawable.sym_def_app_icon)
        }

        if (item.isFollowing) {
            b.btnFollowFilled.visibility = View.GONE
            b.btnFollowOutlined.visibility = View.VISIBLE
        } else {
            b.btnFollowFilled.visibility = View.VISIBLE
            b.btnFollowOutlined.visibility = View.GONE
        }

        b.btnFollowFilled.setOnClickListener { onFollowToggle(item) }
        b.btnFollowOutlined.setOnClickListener { onFollowToggle(item) }
    }

    fun submit(newItems: List<UserUi>) {
        items = newItems
        notifyDataSetChanged()
    }
}