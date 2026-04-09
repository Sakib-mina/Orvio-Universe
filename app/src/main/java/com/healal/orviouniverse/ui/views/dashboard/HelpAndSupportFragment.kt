package com.healal.orviouniverse.ui.views.dashboard

import android.content.Intent
import android.os.Bundle
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.healal.orviouniverse.databinding.FragmentHelpAndSupportBinding
import com.healal.orviouniverse.databinding.ItemFaqLayoutBinding
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.net.toUri

@AndroidEntryPoint
class HelpAndSupportFragment : Fragment() {

    private var _binding: FragmentHelpAndSupportBinding? = null
    private val binding get() = _binding!!

    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHelpAndSupportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // FAQ Data Load
        loadOrvioFaqs()

        // Click Listeners
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.cardEmailSupport.setOnClickListener { sendSupportEmail() }
    }

    private fun loadOrvioFaqs() {
        addFaqItem("How many free coins for new users?", "Every new voyager in Orvio Universe gets 50 coins free to start building their world!")
        addFaqItem("How to earn coins using Timer?", "Complete a full 25-minute Pomodoro timer session without interruptions to earn 100 coins instantly.")
        addFaqItem("What can I build with coins?", "You can buy various buildings like Tin Shed Houses, Modern Apartments, or trees from the Store to expand your Universe.")
        addFaqItem("Can I track my habits here?", "Yes! Use the Habit Tracker section to set daily goals. Staying consistent helps you grow your world faster.")
        addFaqItem("Is my progress synced?", "Absolutely. Your tasks, coins, and buildings are synced with your email account across all Android devices.")
        addFaqItem("Timer not giving coins?", "Ensure you complete the full 25 minutes. If coins don't show up, try restarting the app or contact our support.")
    }

    private fun addFaqItem(question: String, answer: String) {
        val faqBinding = ItemFaqLayoutBinding.inflate(layoutInflater, binding.faqContainer, false)

        faqBinding.faqQuestion.text = question
        faqBinding.faqAnswer.text = answer

        faqBinding.root.setOnClickListener {
            TransitionManager.beginDelayedTransition(binding.faqContainer, AutoTransition())

            if (faqBinding.faqAnswer.isVisible) {
                faqBinding.faqAnswer.visibility = View.GONE
                faqBinding.ivArrow.animate().rotation(0f).setDuration(300).start()
            } else {
                faqBinding.faqAnswer.visibility = View.VISIBLE
                faqBinding.ivArrow.animate().rotation(180f).setDuration(300).start()
            }
        }

        binding.faqContainer.addView(faqBinding.root)
    }

    private fun sendSupportEmail() {
        val userUid = auth.currentUser?.uid ?: "Guest"
        val supportEmail = "help.orvio@gmail.com"

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:$supportEmail".toUri()
            putExtra(Intent.EXTRA_SUBJECT, "Support Request - Orvio Universe")
            putExtra(Intent.EXTRA_TEXT, "\n\n--- Diagnostic Info ---\nUser ID: $userUid\n------------------------\n")
        }

        try {
            startActivity(Intent.createChooser(intent, "Contact via Email"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "No email app found!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}