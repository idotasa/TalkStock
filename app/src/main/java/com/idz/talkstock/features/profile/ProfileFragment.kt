package com.idz.talkstock.features.profile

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
import com.squareup.picasso.Picasso

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val vm: ProfileViewModel by viewModels()

    private lateinit var adapter: ProfileUsersAdapter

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

            if (!user.avatarUrl.isNullOrBlank()) {
                Picasso.get().load(user.avatarUrl).fit().centerCrop().into(binding.ivAvatar)
            } else {
                binding.ivAvatar.setImageResource(android.R.drawable.sym_def_app_icon)
            }

            vm.followingCountUi.observe(viewLifecycleOwner) { c ->
                binding.tvFollowingCount.text = c.toString()
            }

        }

        vm.suggested.observe(viewLifecycleOwner) { items ->
            adapter.submit(items)
        }

        vm.followingCountUi.observe(viewLifecycleOwner) { c ->
            binding.tvFollowingCount.text = c.toString()
        }

        // Load data
        vm.loadProfile(argsUserId)
        vm.startFollowingLive()
        vm.loadSuggestedUsers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}