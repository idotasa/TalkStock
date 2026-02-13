package com.idz.talkstock.features.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.idz.talkstock.databinding.FragmentEditPostBinding

class EditPostFragment : Fragment() {

    private var binding: FragmentEditPostBinding? = null
    private val viewModel: AddEditPostViewModel by viewModels()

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
        // TODO: Use SafeArgs to get post ID and pre-fill fields
        arguments?.let { args ->
            val postId = EditPostFragmentArgs.fromBundle(args).postId
            val postText = EditPostFragmentArgs.fromBundle(args).postText
            val postTicker = EditPostFragmentArgs.fromBundle(args).postTicker

            binding?.postTextInput?.setText(postText)
            binding?.tickerInput?.setText(postTicker)
        }
    }

    private fun setupListeners() {
        binding?.submitButton?.setOnClickListener {
            val text = binding?.postTextInput?.text.toString()
            val ticker = binding?.tickerInput?.text.toString().ifEmpty { null }

            arguments?.let { args ->
                val postId = EditPostFragmentArgs.fromBundle(args).postId

                if (text.isNotEmpty()) {
                    viewModel.updatePost(postId, text, ticker, null)
                }
            }
        }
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
