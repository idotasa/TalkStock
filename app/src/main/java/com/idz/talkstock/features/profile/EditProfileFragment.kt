package com.idz.talkstock.features.profile

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.idz.talkstock.R
import com.idz.talkstock.databinding.FragmentEditProfileBinding
import com.idz.talkstock.utils.extensions.loadRemoteImage
import java.io.File

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {
    companion object {
        const val RESULT_AVATAR_UPDATED = "profile_avatar_updated"
        /** Local file URI so Profile can show the new photo immediately after save (async upload continues). */
        const val KEY_PREVIEW_URI = "preview_uri"
    }

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val vm: EditProfileViewModel by viewModels()

    private var pickedAvatarBitmap: Bitmap? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult

        val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(requireContext().contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
        }

        pickedAvatarBitmap = bmp
        binding.ivAvatar.setImageBitmap(bmp)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditProfileBinding.bind(view)

        binding.btnPickImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            vm.save(
                displayName = binding.etDisplayName.text?.toString().orEmpty(),
                avatarBitmap = pickedAvatarBitmap
            )
        }

        vm.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !loading
        }

        vm.me.observe(viewLifecycleOwner) { user ->
            if (user == null) return@observe
            binding.etDisplayName.setText(user.displayName)

            if (pickedAvatarBitmap == null && !user.avatarUrl.isNullOrBlank()) {
                binding.ivAvatar.loadRemoteImage(
                    user.avatarUrl,
                    showPlaceholder = false,
                    forceRefresh = false
                )
            }
        }

        vm.saved.observe(viewLifecycleOwner) { saved ->
            if (!saved) return@observe
            Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show()
            parentFragmentManager.setFragmentResult(
                RESULT_AVATAR_UPDATED,
                Bundle().apply {
                    putBoolean("updated", true)
                    pickedAvatarBitmap?.let { bmp ->
                        val f = File(requireContext().cacheDir, "avatar_return_preview.jpg")
                        f.outputStream().use { out ->
                            bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        }
                        putString(KEY_PREVIEW_URI, Uri.fromFile(f).toString())
                    }
                }
            )
            findNavController().popBackStack()
        }

        vm.error.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        vm.loadMe()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}