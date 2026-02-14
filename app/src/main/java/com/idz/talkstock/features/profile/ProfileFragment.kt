package com.idz.talkstock.features.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.Navigation
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentProfileBinding
import com.idz.talkstock.features.auth.AuthViewModel
import com.idz.talkstock.utils.extensions.loadUrl

class ProfileFragment : Fragment() {

    private var binding: FragmentProfileBinding? = null
    private val viewModel: ProfileViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(layoutInflater, container, false)

        setupListeners()
        observeViewModel()
        viewModel.loadCurrentUser()

        return binding?.root
    }

    private fun setupListeners() {
        binding?.editProfileButton?.setOnClickListener {
            view?.let {
                Navigation.findNavController(it).navigate(R.id.action_profileFragment_to_editProfileFragment)
            }
        }

        binding?.logoutButton?.setOnClickListener {
            authViewModel.signOut()
            view?.let {
                Navigation.findNavController(it).navigate(R.id.action_profileFragment_to_loginFragment)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding?.userName?.text = it.displayName
                binding?.userEmail?.text = it.email
                it.avatarUrl?.let { url ->
                    binding?.userAvatar?.loadUrl(url)
                }
            }
        }
    }
}
