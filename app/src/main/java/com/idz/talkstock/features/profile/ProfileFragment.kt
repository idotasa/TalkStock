package com.idz.talkstock.features.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentProfileBinding
import com.squareup.picasso.Picasso
import android.view.ContextThemeWrapper
import androidx.appcompat.widget.PopupMenu

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val vm: ProfileViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }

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

        vm.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        vm.me.observe(viewLifecycleOwner) { user ->
            if (user == null) return@observe

            binding.tvDisplayName.text = user.displayName
            binding.tvBio.text = user.email

            if (!user.avatarUrl.isNullOrBlank()) {
                Picasso.get()
                    .load(user.avatarUrl)
                    .fit()
                    .centerCrop()
                    .into(binding.ivAvatar)
            } else {
                binding.ivAvatar.setImageResource(android.R.drawable.sym_def_app_icon)
            }

            binding.tvPostsCount.text = "0"
            binding.tvFollowersCount.text = "0"
            binding.tvFollowingCount.text = "0"
        }

        vm.loadMyProfile()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}