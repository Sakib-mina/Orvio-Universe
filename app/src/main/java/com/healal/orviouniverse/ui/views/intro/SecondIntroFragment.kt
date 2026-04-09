package com.healal.orviouniverse.ui.views.intro

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.healal.orviouniverse.R
import com.healal.orviouniverse.databinding.FragmentSecondIntroBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SecondIntroFragment : Fragment() {
    private lateinit var binding: FragmentSecondIntroBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSecondIntroBinding.inflate(inflater, container, false)

        clickListener()

        return binding.root
    }
    private fun clickListener() {
        binding.apply {
            btnNext.setOnClickListener { findNavController().navigate(R.id.action_secondIntroFragment_to_thirdIntroFragment) }
            btnSkip.setOnClickListener { findNavController().navigate(R.id.action_secondIntroFragment_to_signUpFragment) }
        }
    }
}