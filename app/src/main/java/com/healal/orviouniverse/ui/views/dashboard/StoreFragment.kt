package com.healal.orviouniverse.ui.views.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.healal.orviouniverse.R
import com.healal.orviouniverse.core.Nodes
import com.healal.orviouniverse.data.model.StoreItem
import com.healal.orviouniverse.databinding.FragmentStoreBinding
import com.healal.orviouniverse.ui.adapter.StoreAdapter
import com.healal.orviouniverse.ui.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StoreFragment : Fragment() {

    private var _binding: FragmentStoreBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModels()
    private val db = FirebaseFirestore.getInstance()
    private var progressDialog: BottomSheetDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Initial Setup
        setupRecyclerView()
        observeUserData()
    }

    private fun observeUserData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.userCoins.collect { coins ->
                    // Crash preventer: Use _binding?.
                    _binding?.let { b ->
                        b.tvStoreCoins.text = coins.toString()
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        val itemList = listOf(
            StoreItem(1, "Tin Shed House", 450, R.drawable.building1, "Building"),
            StoreItem(2, "Modern Apartment", 5500, R.drawable.modern_apartment, "Building"),
            StoreItem(3, "Mango Tree", 350, R.drawable.mango_tree, "Tree"),
            StoreItem(4, "Village Mosque", 3000, R.drawable.village_mosque_img, "Building"),
            StoreItem(5, "Coconut Grove", 300, R.drawable.coconut_tree, "Tree"),
            StoreItem(6, "Brick Factory", 4500, R.drawable.brick_factory, "Building"),
        )

        binding.rvStoreItems.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = StoreAdapter(itemList) { item ->
                showPurchaseConfirmation(item)
            }
            setHasFixedSize(true)
        }
    }

    private fun showPurchaseConfirmation(item: StoreItem) {
        android.app.AlertDialog.Builder(context)
            .setTitle("Confirm Purchase")
            .setMessage("Do you want to buy ${item.name} for ${item.price} coins?")
            .setPositiveButton("Buy") { _, _ -> handlePurchase(item) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handlePurchase(item: StoreItem) {
        val userId = authViewModel.getCurrentUser()?.uid ?: return
        val userRef = db.collection(Nodes.USER).document(userId)

        showLoading(true)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentCoins = snapshot.getLong("coins") ?: 0L

            if (currentCoins >= item.price) {
                transaction.update(userRef, "coins", FieldValue.increment(-item.price.toLong()))

                val inventoryRef = userRef.collection("inventory").document()
                val purchaseData = hashMapOf(
                    "itemId" to item.id,
                    "itemName" to item.name,
                    "imageRes" to item.imageRes,
                    "isPlaced" to false,
                    "type" to item.type,
                    "purchaseTime" to FieldValue.serverTimestamp(),
                    "positionX" to 200.0,
                    "positionY" to 200.0
                )
                transaction.set(inventoryRef, purchaseData)
            } else {
                throw FirebaseFirestoreException("No Balance", FirebaseFirestoreException.Code.ABORTED)
            }
        }.addOnSuccessListener {
            if (_binding != null) {
                showLoading(false)
                Toast.makeText(context, "Successfully purchased ${item.name}!", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { e ->
            if (_binding != null) {
                showLoading(false)
                if (e is FirebaseFirestoreException && e.message?.contains("No Balance") == true) {
                    Toast.makeText(context, "Not enough coins!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Purchase failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        // Context check to prevent window leaks
        if (!isAdded || isDetached) return

        if (isLoading) {
            if (progressDialog == null) {
                progressDialog = BottomSheetDialog(requireContext()).apply {
                    setContentView(R.layout.layout_loading_dialog)
                    setCancelable(false)
                }
            }
            progressDialog?.show()
        } else {
            progressDialog?.let {
                if (it.isShowing) it.dismiss()
            }
        }
    }

    override fun onDestroyView() {
        // Window Leak preventer
        progressDialog?.let {
            if (it.isShowing) it.dismiss()
        }
        progressDialog = null
        super.onDestroyView()
        _binding = null
    }
}