package com.idz.talkstock.features.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentEditPostBinding
import com.idz.talkstock.utils.extensions.loadRemoteImage
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap
import android.provider.MediaStore

class EditPostFragment : Fragment() {

    private var binding: FragmentEditPostBinding? = null
    private val viewModel: AddEditPostViewModel by viewModels()
    private var selectedImageBitmap: android.graphics.Bitmap? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val bitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
            selectedImageBitmap = bitmap
            binding?.postImagePreview?.setImageBitmap(bitmap)
            binding?.postImagePreview?.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditPostBinding.inflate(layoutInflater, container, false)

        setupListeners()
        observeViewModel()
        loadPostData()

        return binding?.root
    }

    private fun loadPostData() {
        val a = requireArguments()
        binding?.postTextInput?.setText(a.getString(ARG_POST_TEXT).orEmpty())
        binding?.tickerLayout?.visibility = View.GONE // As requested, text only for description/photo (ignoring ticker update per request)
        
        val imageUrl = a.getString(ARG_POST_IMAGE)
        if (!imageUrl.isNullOrEmpty()) {
            binding?.postImagePreview?.visibility = View.VISIBLE
            binding?.postImagePreview?.loadRemoteImage(imageUrl)
        }
    }

    private fun setupListeners() {
        binding?.selectImageButton?.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding?.submitButton?.setOnClickListener {
            val text = binding?.postTextInput?.text.toString()
            val ticker = requireArguments().getString(ARG_POST_TICKER) // Keep original

            if (text.isNotEmpty()) {
                val postId = requireArguments().getString(ARG_POST_ID) ?: return@setOnClickListener
                viewModel.updatePost(postId, text, ticker, selectedImageBitmap)
            }
        }
    }

    companion object {
        const val ARG_POST_ID = "postId"
        const val ARG_POST_TEXT = "postText"
        const val ARG_POST_TICKER = "postTicker"
        const val ARG_POST_IMAGE = "postImage"
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding?.progressBar?.visibility = if (loading) View.VISIBLE else View.GONE
            binding?.submitButton?.isEnabled = !loading
        }

        viewModel.postSaved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                activity?.onBackPressedDispatcher?.onBackPressed()
            }
        }
    }
}
