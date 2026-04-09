package com.healal.orviouniverse.ui.views.dashboard

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.healal.orviouniverse.databinding.FragmentAboutUsBinding
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri

@AndroidEntryPoint
class AboutUsFragment : Fragment() {
    private var _binding: FragmentAboutUsBinding? = null
    private val binding get() = _binding!!

    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutUsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setDynamicInfo()
        setupClickListeners()
    }

    @SuppressLint("SetTextI18n")
    private fun setDynamicInfo() {
        try {
            val packageInfo =
                requireContext().packageManager.getPackageInfo(requireContext().packageName, 0)
            val version = packageInfo.versionName
            binding.tvVersion.text = "Version $version"
        } catch (e: Exception) {
            binding.tvVersion.text = "Version 1.0.0"
        }

        val email = "help.orvio@gmail.com"
        val spannableEmail = SpannableString(email)
        spannableEmail.setSpan(UnderlineSpan(), 0, email.length, 0)
        binding.tvEmailLink.text = spannableEmail
    }

    private fun setupClickListeners() {
        binding.apply {
            btnBack.setOnClickListener {
                findNavController().popBackStack()
            }

            tvEmailLink.setOnClickListener {
                sendSupportEmail()
            }
        }
    }

    private fun sendSupportEmail() {
        val userUid = auth.currentUser?.uid ?: "Guest_User"
        val appVersion = binding.tvVersion.text.toString()

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:help.orvio@gmail.com".toUri()
            putExtra(Intent.EXTRA_SUBJECT, "PocketUniverse Support Request")
            putExtra(
                Intent.EXTRA_TEXT, """
                
                --- Diagnostic Info ---
                User ID: $userUid
                $appVersion
                ------------------------
                Please describe your issue below:
                
            """.trimIndent()
            )
        }

        try {
            startActivity(Intent.createChooser(intent, "Send Email via..."))
        } catch (e: Exception) {
            Toast.makeText(context, "No email apps found!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}