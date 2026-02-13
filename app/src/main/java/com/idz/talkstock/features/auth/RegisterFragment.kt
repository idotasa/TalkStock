package com.idz.talkstock.features.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var binding: FragmentRegisterBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentRegisterBinding.inflate(layoutInflater, container, false)

        setupListeners()

        return binding?.root
    }

    private fun setupListeners() {
        binding?.registerButton?.setOnClickListener {
            val name = binding?.nameEditText?.text.toString().trim()
            val email = binding?.emailEditText?.text.toString().trim()
            val password = binding?.passwordEditText?.text.toString()

            binding?.errorTextView?.visibility = View.GONE

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("All fields are required")
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError("Invalid email format")
                return@setOnClickListener
            }

            if (password.length < 6) {
                showError("Password must be at least 6 characters")
                return@setOnClickListener
            }

            binding?.progressBar?.visibility = View.VISIBLE
            binding?.registerButton?.isEnabled = false

            UserRepository.shared.signUp(email, password, name, null) { success ->
                activity?.runOnUiThread {
                    binding?.progressBar?.visibility = View.GONE
                    binding?.registerButton?.isEnabled = true

                    if (success) {
                        activity?.onBackPressedDispatcher?.onBackPressed()
                    } else {
                        showError("Registration failed. Please try again.")
                    }
                }
            }
        }
    }

    private fun showError(message: String) {
        binding?.errorTextView?.text = message
        binding?.errorTextView?.visibility = View.VISIBLE
    }
}
