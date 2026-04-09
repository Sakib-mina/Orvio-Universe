package com.healal.orviouniverse.ui.views.dashboard

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.graphics.Path
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.healal.orviouniverse.R
import com.healal.orviouniverse.core.Nodes
import com.healal.orviouniverse.databinding.FragmentHomeBinding
import com.healal.orviouniverse.databinding.LayoutInventorySheetBinding
import com.healal.orviouniverse.ui.adapter.InventoryAdapter
import com.healal.orviouniverse.data.model.InventoryItem
import com.healal.orviouniverse.ui.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val authViewModel: AuthViewModel by viewModels()

    // Safety: Listener handles
    private var userDataListener: ListenerRegistration? = null

    // Animators
    private var floatingAnimator: ObjectAnimator? = null
    private var shadowAnimator: ValueAnimator? = null
    private var sunAnimator: ObjectAnimator? = null
    private var cloud1Animator: ValueAnimator? = null
    private var cloud2Animator: ValueAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Environmental Setup
        startFloatingAnimation()
        setupInfiniteRotation()
        loadPlacedBuildings()
        startAtmosphereAnimations()
        observeUserData()

        // 2. Click Logic
        binding.islandBase.setOnClickListener {
            showInventoryBottomSheet()
        }

        binding.btnQuickShop.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_storeFragment)
        }

        binding.btnQuickProfile.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
        }
    }

    private fun observeUserData() {
        val userId = auth.currentUser?.uid ?: return

        // Observe StateFlow from ViewModel
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.userCoins.collect { coins ->
                    _binding?.tvHomeTotalCoins?.text = coins.toString()
                }
            }
        }

        // Realtime Profile Observer (Fixed Crash Point)
        userDataListener = db.collection(Nodes.USER).document(userId)
            .addSnapshotListener { snapshot, _ ->
                _binding?.let { b ->
                    if (snapshot != null && snapshot.exists()) {
                        val name = snapshot.getString("name") ?: "Orvio User"
                        b.tvUserName.text = name
                    }
                }
            }
    }

    private fun loadPlacedBuildings() {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Nodes.USER).document(userId).collection("inventory")
            .whereEqualTo("isPlaced", true)
            .get()
            .addOnSuccessListener { documents ->
                _binding?.let { b ->
                    b.universeContainer.removeAllViews()
                    b.universeContainer.addView(b.islandShadow)
                    b.universeContainer.addView(b.islandBase)

                    for (doc in documents) {
                        val resId = doc.getLong("imageRes")?.toInt() ?: R.drawable.img_island_3d
                        val posX = doc.getDouble("positionX")?.toFloat() ?: 100f
                        val posY = doc.getDouble("positionY")?.toFloat() ?: 100f
                        renderBuilding(resId, posX, posY, doc.id, isNewPlacement = false)
                    }
                }
            }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun renderBuilding(
        resId: Int,
        x: Float,
        y: Float,
        docId: String,
        isNewPlacement: Boolean
    ) {
        val currentContext = context ?: return
        val buildingView = ImageView(currentContext)
        buildingView.setImageResource(resId)

        val sdpSize = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._60sdp)
        val params = FrameLayout.LayoutParams(sdpSize, sdpSize)

        buildingView.layoutParams = params
        buildingView.x = x
        buildingView.y = y
        buildingView.elevation = 25f

        buildingView.setOnLongClickListener {
            showDeleteConfirmation(docId, buildingView)
            true
        }

        buildingView.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(150).start()
                    v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                }

                MotionEvent.ACTION_MOVE -> {
                    v.x = event.rawX - (v.width / 2)
                    v.y = event.rawY - (v.height * 2)
                }

                MotionEvent.ACTION_UP -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                    updatePositionInFirestore(docId, v.x, v.y)
                }
            }
            false
        }

        binding.universeContainer.addView(buildingView)

        if (isNewPlacement) {
            buildingView.alpha = 0f
            buildingView.scaleX = 0f
            buildingView.scaleY = 0f
            buildingView.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(600)
                .setInterpolator(OvershootInterpolator())
                .start()
        }
    }

    private fun showInventoryBottomSheet() {
        val userId = auth.currentUser?.uid ?: return
        val dialog = BottomSheetDialog(requireContext())
        val sheetBinding = LayoutInventorySheetBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        db.collection(Nodes.USER).document(userId).collection("inventory")
            .whereEqualTo("isPlaced", false)
            .get()
            .addOnSuccessListener { documents ->
                _binding?.let {
                    if (documents.isEmpty) {
                        Toast.makeText(
                            context,
                            "No items in inventory. Visit Shop!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val items = documents.map { doc ->
                            InventoryItem(
                                doc.id,
                                doc.getString("itemName") ?: "",
                                doc.getLong("imageRes")?.toInt() ?: 0
                            )
                        }
                        sheetBinding.rvInventoryItems.layoutManager =
                            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                        sheetBinding.rvInventoryItems.adapter =
                            InventoryAdapter(items) { selected ->
                                confirmPlacement(selected.docId, selected.resId)
                                dialog.dismiss()
                            }
                    }
                }
            }
        dialog.show()
    }

    private fun confirmPlacement(docId: String, resId: Int) {
        val userId = auth.currentUser?.uid ?: return
        val defX = 200f
        val defY = 200f
        db.collection(Nodes.USER).document(userId).collection("inventory").document(docId)
            .update(mapOf("isPlaced" to true, "positionX" to defX, "positionY" to defY))
            .addOnSuccessListener {
                _binding?.let { renderBuilding(resId, defX, defY, docId, true) }
            }
    }

    private fun showDeleteConfirmation(docId: String, view: View) {
        android.app.AlertDialog.Builder(context)
            .setTitle("Return to Inventory")
            .setMessage("Do you want to remove this from the island?")
            .setPositiveButton("Remove") { _, _ -> removeFromIsland(docId, view) }
            .setNegativeButton("Cancel", null).show()
    }

    private fun removeFromIsland(docId: String, view: View) {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Nodes.USER).document(userId).collection("inventory").document(docId)
            .update("isPlaced", false)
            .addOnSuccessListener {
                _binding?.let { b ->
                    view.animate().alpha(0f).scaleX(0f).scaleY(0f).setDuration(400)
                        .withEndAction { b.universeContainer.removeView(view) }.start()
                }
            }
    }

    private fun updatePositionInFirestore(docId: String, x: Float, y: Float) {
        val userId = auth.currentUser?.uid ?: return
        db.collection(Nodes.USER).document(userId).collection("inventory").document(docId)
            .update("positionX", x, "positionY", y)
    }


    private fun startAtmosphereAnimations() {
        sunAnimator = ObjectAnimator.ofFloat(binding.ivSun, "scaleX", 1f, 1.15f).apply {
            duration = 3500; repeatMode = ValueAnimator.REVERSE; repeatCount =
            ValueAnimator.INFINITE
            addUpdateListener { _binding?.let { b -> b.ivSun.scaleY = it.animatedValue as Float } }
            start()
        }

        binding.ivCloud1.post {
            val screenWidth = resources.displayMetrics.widthPixels.toFloat()
            cloud1Animator = ValueAnimator.ofFloat(-600f, screenWidth + 600f).apply {
                duration = 30000; repeatCount = ValueAnimator.INFINITE; interpolator =
                LinearInterpolator()
                addUpdateListener { _binding?.ivCloud1?.translationX = it.animatedValue as Float }
                start()
            }
        }

        binding.ivCloud2.post {
            val screenWidth = resources.displayMetrics.widthPixels.toFloat()
            cloud2Animator = ValueAnimator.ofFloat(screenWidth + 600f, -600f).apply {
                duration = 45000; repeatCount = ValueAnimator.INFINITE; interpolator =
                LinearInterpolator()
                addUpdateListener { _binding?.ivCloud2?.translationX = it.animatedValue as Float }
                start()
            }
        }
    }

    private fun startFloatingAnimation() {
        floatingAnimator =
            ObjectAnimator.ofFloat(binding.universeContainer, "translationY", 0f, -35f).apply {
                duration = 3200; repeatMode = ValueAnimator.REVERSE; repeatCount =
                ValueAnimator.INFINITE
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }

        shadowAnimator = ValueAnimator.ofFloat(0.18f, 0.08f).apply {
            duration = 3200; repeatMode = ValueAnimator.REVERSE; repeatCount =
            ValueAnimator.INFINITE
            addUpdateListener { animator ->
                _binding?.let { b ->
                    b.islandShadow.alpha = animator.animatedValue as Float
                    b.islandShadow.scaleX = 1f - (animator.animatedFraction * 0.15f)
                }
            }
            start()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupInfiniteRotation() {
        binding.universeContainer.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_MOVE) {
                val offsetX = (event.x - v.width / 2f) / (v.width / 2f)
                _binding?.islandBase?.rotationY = offsetX * 12f
            } else if (event.action == MotionEvent.ACTION_UP) {
                _binding?.islandBase?.animate()?.rotationY(0f)?.setDuration(600)?.start()
            }
            true
        }
    }

    override fun onDestroyView() {
        // Stop Firestore Listeners
        userDataListener?.remove()
        userDataListener = null

        floatingAnimator?.cancel()
        shadowAnimator?.cancel()
        sunAnimator?.cancel()
        cloud1Animator?.cancel()
        cloud2Animator?.cancel()

        super.onDestroyView()
        _binding = null
    }
}