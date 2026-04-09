package com.healal.orviouniverse.ui.views.dashboard

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.healal.orviouniverse.R
import com.healal.orviouniverse.core.Nodes
import com.healal.orviouniverse.databinding.FragmentProfileBinding
import com.healal.orviouniverse.ui.host.MainActivity
import com.healal.orviouniverse.ui.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by viewModels()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var profileListener: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Data Observation
        observeProfileData()

        // 2. Button Click Listeners
        setupClickListeners()
    }

    @SuppressLint("DefaultLocale")
    private fun observeProfileData() {
        val userId = auth.currentUser?.uid ?: return

        // Observe Coins (Realtime from ViewModel/Flow)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.userCoins.collect { coins ->
                    _binding?.tvTotalCoins?.text = String.format("%, d", coins)
                }
            }
        }

        // Observe Name and Email from Firestore
        profileListener = db.collection(Nodes.USER).document(userId)
            .addSnapshotListener { snapshot, _ ->
                _binding?.let { b ->
                    if (snapshot != null && snapshot.exists()) {
                        b.tvProfileName.text = snapshot.getString("name") ?: "Orvio User"
                        b.tvProfileEmail.text = snapshot.getString("email") ?: auth.currentUser?.email
                    }
                }
            }
    }

    private fun setupClickListeners() {
        // Privacy Policy
        binding.btnPrivacyPolicy.setOnClickListener {
            openUrl("https://sites.google.com/view/orvio-universe-privacy-policy/home")
        }

        // Terms and Conditions
        binding.btnTerms.setOnClickListener {
            openUrl("https://sites.google.com/view/orvio-universe-terms-and-cnn/home")
        }

        // Help & Support (Email support)
        binding.btnHelp.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_helpAndSupportFragment)
        }

        // About Us
        binding.btnAboutUs.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_aboutUsFragment)
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                auth.signOut()
                // Navigate back to Login/Auth screen
                val intent = Intent(requireContext(), MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        startActivity(intent)
    }

    override fun onDestroyView() {
        profileListener?.remove()
        profileListener = null
        super.onDestroyView()
        _binding = null
    }
}