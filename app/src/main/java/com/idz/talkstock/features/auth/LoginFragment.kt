package com.idz.talkstock.features.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.Navigation
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var binding: FragmentLoginBinding? = null
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(layoutInflater, container, false)

        setupListeners()
        observeViewModel()
        viewModel.checkAutoLogin()

        return binding?.root
    }

    private fun setupListeners() {
        binding?.loginButton?.setOnClickListener {
            val email = binding?.emailEditText?.text.toString()
            val password = binding?.passwordEditText?.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.signIn(email, password)
            }
        }

        binding?.registerLink?.setOnClickListener {
            view?.let {
                Navigation.findNavController(it).navigate(R.id.action_loginFragment_to_registerFragment)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isLoggedIn.observe(viewLifecycleOwner) { loggedIn ->
            if (loggedIn) {
                view?.let {
                    Navigation.findNavController(it).navigate(R.id.action_loginFragment_to_feedFragment)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding?.progressBar?.visibility = if (loading) View.VISIBLE else View.GONE
            binding?.loginButton?.isEnabled = !loading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                binding?.errorTextView?.text = it
                binding?.errorTextView?.visibility = View.VISIBLE
            }
        }
    }
}
