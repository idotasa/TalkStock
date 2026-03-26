package com.idz.talkstock.features.auth

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.idz.talkstock.data.repository.UserRepository
import com.idz.talkstock.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var binding: FragmentRegisterBinding? = null
    private var selectedAvatarBitmap: Bitmap? = null

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri == null) return@registerForActivityResult
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(requireContext().contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
                }
                selectedAvatarBitmap = bitmap
                binding?.avatarPreview?.setImageBitmap(bitmap)
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentRegisterBinding.inflate(layoutInflater, container, false)

        setupListeners()

        return binding?.root
    }

    private fun setupListeners() {
        binding?.pickAvatarButton?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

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

            UserRepository.shared.signUp(email, password, name, selectedAvatarBitmap) { success ->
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

    override fun onDestroyView() {
        super.onDestroyView()
        selectedAvatarBitmap = null
        binding = null
    }
}
