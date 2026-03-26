package com.idz.talkstock.features.profile

import android.net.Uri
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentProfileBinding
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.utils.AvatarImagePreload
import com.idz.talkstock.utils.extensions.loadLocalAvatarPreview
import com.idz.talkstock.utils.extensions.loadRemoteImage

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val vm: ProfileViewModel by viewModels()

    private lateinit var adapter: ProfileUsersAdapter
    private var avatarRefreshNeeded: Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        // Recycler
        adapter = ProfileUsersAdapter(emptyList()) { item ->
            vm.toggleFollow(item)
        }
        binding.rvSuggestedUsers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSuggestedUsers.adapter = adapter

        // Search
        binding.etSearch.addTextChangedListener { text ->
            vm.onSearchChanged(text?.toString().orEmpty())
        }

        // Edit profile
        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }

        // 3 dots menu
        binding.btnLogout.setOnClickListener { v ->
            val wrapper = ContextThemeWrapper(requireContext(), R.style.SmallPopupMenu)
            val popup = PopupMenu(wrapper, v)

            popup.menu.add("Logout").setOnMenuItemClickListener {
                vm.signOut()
                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
                true
            }
            popup.show()
        }

        // Observers
        vm.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        val argsUserId = arguments?.getString("userId")
        val isOwnProfile = argsUserId == null || argsUserId == UserRepository.shared.getCurrentUserId()
        binding.btnEditProfile.visibility = if (isOwnProfile) View.VISIBLE else View.GONE

        vm.me.observe(viewLifecycleOwner) { user ->
            if (user == null) return@observe

            binding.tvDisplayName.text = user.displayName
            binding.tvBio.text = user.email
            val doRefresh = avatarRefreshNeeded
            avatarRefreshNeeded = false
            binding.ivAvatar.loadRemoteImage(
                user.avatarUrl,
                showPlaceholder = false,
                forceRefresh = doRefresh
            )
            AvatarImagePreload.preload(requireContext().applicationContext, user.avatarUrl)
        }

        vm.suggested.observe(viewLifecycleOwner) { items ->
            adapter.submit(items)
        }

        vm.followingCountUi.observe(viewLifecycleOwner) { c ->
            binding.tvFollowingCount.text = c.toString()
        }

        vm.postsCountUi.observe(viewLifecycleOwner) { c ->
            binding.tvPostsCount.text = c.toString()
        }

        vm.followersCountUi.observe(viewLifecycleOwner) { c ->
            binding.tvFollowersCount.text = c.toString()
        }

        // After saving in EditProfileFragment, request a forced refresh (same URL can still change bytes).
        parentFragmentManager.setFragmentResultListener(
            EditProfileFragment.RESULT_AVATAR_UPDATED,
            viewLifecycleOwner
        ) { _, bundle ->
            avatarRefreshNeeded = true
            bundle.getString(EditProfileFragment.KEY_PREVIEW_URI)?.let { uriStr ->
                binding.ivAvatar.loadLocalAvatarPreview(Uri.parse(uriStr))
            }
            vm.loadMyProfile()
        }

        vm.loadProfile(argsUserId)
        vm.startFollowingLive()
        vm.loadSuggestedUsers()
    }

    override fun onResume() {
        super.onResume()
        vm.loadProfile(arguments?.getString("userId"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}