package com.idz.talkstock.features.post

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.idz.talkstock.databinding.FragmentAddPostBinding
import com.idz.talkstock.features.watchlist.search.SearchStockDialogFragment
import com.squareup.picasso.Picasso

class AddPostFragment : Fragment() {

    private var binding: FragmentAddPostBinding? = null
    private val viewModel: AddEditPostViewModel by viewModels()

    private var selectedBitmap: Bitmap? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            binding?.postImagePreview?.setImageURI(it)
            binding?.postImagePreview?.visibility = View.VISIBLE
            binding?.imageUploadPlaceholder?.visibility = View.GONE
            binding?.removeImageButton?.visibility = View.VISIBLE
            
            try {
                selectedBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(requireContext().contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    MediaStore.Images.Media.getBitmap(requireContext().contentResolver, it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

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
        binding?.cancelButton?.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }

        binding?.imageUploadContainer?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding?.removeImageButton?.setOnClickListener {
            selectedBitmap = null
            binding?.postImagePreview?.setImageDrawable(null)
            binding?.postImagePreview?.visibility = View.GONE
            binding?.removeImageButton?.visibility = View.GONE
            binding?.imageUploadPlaceholder?.visibility = View.VISIBLE
        }

        binding?.tickerInput?.setOnClickListener {
            SearchStockDialogFragment().show(parentFragmentManager, "SearchStockDialog")
        }

        parentFragmentManager.setFragmentResultListener(
            SearchStockDialogFragment.RESULT_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val symbol = bundle.getString(SearchStockDialogFragment.ARG_SYMBOL).orEmpty()
            if (symbol.isNotBlank()) {
                binding?.tickerInput?.setText(symbol)
                binding?.tickerLayout?.error = null
            }
        }

        binding?.publishButton?.setOnClickListener {
            val text = binding?.postTextInput?.text.toString().trim()
            val ticker = binding?.tickerInput?.text.toString().trim().ifEmpty { null }

            if (text.isEmpty() && selectedBitmap == null) {
                Toast.makeText(context, "Please add some text or an image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (ticker == null) {
                binding?.tickerLayout?.error = "Ticker is required"
                return@setOnClickListener
            }

            binding?.tickerLayout?.error = null
            viewModel.savePost(text, ticker, selectedBitmap)
        }
    }

    private fun observeViewModel() {
        viewModel.userProfile.observe(viewLifecycleOwner) { user ->
            binding?.userName?.text = user?.displayName ?: "User"
            user?.avatarUrl?.let { url ->
                if (url.isNotEmpty()) {
                    Picasso.get().load(url).into(binding?.userAvatar)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding?.progressBar?.visibility = if (loading) View.VISIBLE else View.GONE
            binding?.publishButton?.isEnabled = !loading
            binding?.cancelButton?.isEnabled = !loading
            binding?.imageUploadContainer?.isEnabled = !loading
        }

        viewModel.postSaved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                activity?.onBackPressedDispatcher?.onBackPressed()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}
