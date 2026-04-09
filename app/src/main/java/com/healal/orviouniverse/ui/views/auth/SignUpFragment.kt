@file:Suppress("DEPRECATION")

package com.healal.orviouniverse.ui.views.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.healal.orviouniverse.R
import com.healal.orviouniverse.core.Resource
import com.healal.orviouniverse.data.model.UserRegister
import com.healal.orviouniverse.databinding.FragmentSignUpBinding
import com.healal.orviouniverse.ui.host.DashboardActivity
import com.healal.orviouniverse.ui.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
@AndroidEntryPoint
class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var googleSignInClient: GoogleSignInClient

    // Google Sign-In Launcher
    private val googleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            viewModel.signInWithGoogle(account.idToken!!)
        } catch (e: ApiException) {
            handleLoading(false)
            Toast.makeText(requireContext(), "Google Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGoogleClient()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupGoogleClient() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
    }

    private fun setupClickListeners() {
        binding.apply {
            // Email/Password Registration
            btnSignUp.setOnClickListener {
                val name = etFullName.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val password = etPassword.text.toString().trim()

                if (validateInput(name, email, password)) {
                    viewModel.registerUser(UserRegister("", name, email, password))
                }
            }

            // Google Sign-In
            btnGoogle.setOnClickListener {
                googleSignInClient.signOut().addOnCompleteListener {
                    googleLauncher.launch(googleSignInClient.signInIntent)
                }
            }

            // Guest Login
            btnGuest.setOnClickListener {
                viewModel.loginAsGuest()
            }

            tvLoginRedirect.setOnClickListener {
                findNavController().navigate(R.id.action_signUpFragment_to_loginFragment)
            }
        }
    }

    private fun validateInput(name: String, email: String, pass: String): Boolean {
        return when {
            name.isEmpty() -> { toast("Enter Full Name"); false }
            email.isEmpty() -> { toast("Enter Email"); false }
            pass.length < 6 -> { toast("Password must be 6+ chars"); false }
            else -> true
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collect { resource ->
                    handleLoading(resource is Resource.Loading)

                    when (resource) {
                        is Resource.Success -> {
                            toast("Welcome to Orvio Universe!")
                            navigateToDashboard()
                        }
                        is Resource.Error -> {
                            toast(resource.message ?: "Authentication Failed")
                            viewModel.resetState()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun handleLoading(isLoading: Boolean) {
        binding.apply {
            progressBar.isVisible = isLoading

            btnSignUp.text = if (isLoading) "" else "Create Account"

            btnSignUp.isEnabled = !isLoading
            btnGoogle.isEnabled = !isLoading
            btnGuest.isEnabled = !isLoading
        }
    }

    private fun navigateToDashboard() {
        startActivity(Intent(requireContext(), DashboardActivity::class.java))
        requireActivity().finish()
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}