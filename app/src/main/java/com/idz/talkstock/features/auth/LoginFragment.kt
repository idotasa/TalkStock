package com.idz.talkstock.features.auth

import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.Navigation
import com.idz.talkstock.R
import com.idz.talkstock.LoginFragmentDirections
import com.idz.talkstock.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var binding: FragmentLoginBinding? = null
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(layoutInflater, container, false)

        setupRegisterLink()
        setupListeners()
        observeViewModel()
        viewModel.checkAutoLogin()

        return binding?.root
    }

    private fun setupRegisterLink() {
        val fullText = "Don't have an account? Sign Up"
        val spannable = SpannableString(fullText)
        val start = fullText.indexOf("Sign Up")
        val end = start + "Sign Up".length

        context?.let { ctx ->
            spannable.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(ctx, R.color.primary_blue)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        spannable.setSpan(UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        binding?.registerLink?.text = spannable
    }

    private fun setupListeners() {
        binding?.loginButton?.setOnClickListener {
            val email = binding?.emailEditText?.text.toString().trim()
            val password = binding?.passwordEditText?.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.signIn(email, password)
            }
        }

        binding?.registerLink?.setOnClickListener {
            view?.let {
                Navigation.findNavController(it).navigate(LoginFragmentDirections.actionLoginFragmentToRegisterFragment())
            }
        }
    }

    private fun observeViewModel() {
        viewModel.isLoggedIn.observe(viewLifecycleOwner) { loggedIn ->
            if (loggedIn) {
                view?.let {
                    Navigation.findNavController(it).navigate(LoginFragmentDirections.actionLoginFragmentToFeedFragment())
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

