package com.idz.talkstock.features.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.idz.talkstock.databinding.FragmentEditProfileBinding

class EditProfileFragment : Fragment() {

    private var binding: FragmentEditProfileBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditProfileBinding.inflate(layoutInflater, container, false)

        setupListeners()

        return binding?.root
    }

    private fun setupListeners() {
        binding?.saveButton?.setOnClickListener {
            // TODO: Save updated profile
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
    }
}
