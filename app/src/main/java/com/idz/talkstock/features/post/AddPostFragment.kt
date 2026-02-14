package com.idz.talkstock.features.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.idz.talkstock.databinding.FragmentAddPostBinding

class AddPostFragment : Fragment() {

    private var binding: FragmentAddPostBinding? = null
    private val viewModel: AddEditPostViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddPostBinding.inflate(layoutInflater, container, false)

        setupListeners()
        observeViewModel()

        return binding?.root
    }

    private fun setupListeners() {
        binding?.submitButton?.setOnClickListener {
            val text = binding?.postTextInput?.text.toString()
            val ticker = binding?.tickerInput?.text.toString().ifEmpty { null }

            if (text.isNotEmpty()) {
                viewModel.savePost(text, ticker, null)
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
