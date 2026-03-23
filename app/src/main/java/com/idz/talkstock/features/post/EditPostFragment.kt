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
        val a = requireArguments()
        binding?.postTextInput?.setText(a.getString(ARG_POST_TEXT).orEmpty())
        binding?.tickerInput?.setText(a.getString(ARG_POST_TICKER).orEmpty())
    }

    private fun setupListeners() {
        binding?.submitButton?.setOnClickListener {
            val text = binding?.postTextInput?.text.toString()
            val ticker = binding?.tickerInput?.text.toString().ifEmpty { null }

            if (text.isNotEmpty()) {
                val postId = requireArguments().getString(ARG_POST_ID) ?: return@setOnClickListener
                viewModel.updatePost(postId, text, ticker, null)
            }
        }
    }

    private companion object {
        const val ARG_POST_ID = "postId"
        const val ARG_POST_TEXT = "postText"
        const val ARG_POST_TICKER = "postTicker"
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
