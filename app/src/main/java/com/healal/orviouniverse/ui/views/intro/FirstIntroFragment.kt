package com.healal.orviouniverse.ui.views.intro

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.healal.orviouniverse.R
import com.healal.orviouniverse.databinding.FragmentFirstIntroBinding
import com.healal.orviouniverse.ui.host.DashboardActivity
import com.healal.orviouniverse.ui.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class FirstIntroFragment : Fragment() {
    private lateinit var binding: FragmentFirstIntroBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentFirstIntroBinding.inflate(inflater, container, false)

        clickListener()

        viewLifecycleOwner.lifecycleScope.launch {
            if (viewModel.checkAutoLogin()) {
                navigateToDashboard()
            } else { }
        }
        return binding.root
    }

    private fun navigateToDashboard() {
        startActivity(Intent(requireContext(), DashboardActivity::class.java))
        requireActivity().finish()
    }

    private fun clickListener() {
        binding.apply {
            btnNext.setOnClickListener { findNavController().navigate(R.id.action_firstIntroFragment_to_secondIntroFragment) }
            btnSkip.setOnClickListener { findNavController().navigate(R.id.action_firstIntroFragment_to_signUpFragment) }
        }
    }
}