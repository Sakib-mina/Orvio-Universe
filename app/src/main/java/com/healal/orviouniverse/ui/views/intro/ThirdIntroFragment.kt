package com.healal.orviouniverse.ui.views.intro

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.healal.orviouniverse.R
import com.healal.orviouniverse.databinding.FragmentThirdIntroBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ThirdIntroFragment : Fragment() {
    private lateinit var binding: FragmentThirdIntroBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentThirdIntroBinding.inflate(inflater, container, false)

        clickListener()

        return binding.root
    }
    private fun clickListener() {
        binding.apply {
            btnNext.setOnClickListener { findNavController().navigate(R.id.action_thirdIntroFragment_to_signUpFragment) }
        }
    }
}