package com.healal.orviouniverse.ui.views.dashboard

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.android.billingclient.api.*
import com.healal.orviouniverse.databinding.FragmentShopBinding
import com.healal.orviouniverse.ui.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class ShopFragment : Fragment() {
    private var _binding: FragmentShopBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private lateinit var billingClient: BillingClient

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentShopBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBillingClient()
        observeData()
        setupClickListeners()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(requireContext())
            .setListener { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                    for (purchase in purchases) {
                        handlePurchase(purchase)
                    }
                } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
                    showToast("Purchase Cancelled")
                }
            }
            .enablePendingPurchases()
            .build()

        startBillingConnection()
    }

    private fun startBillingConnection() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryPurchases()
                }
            }
            override fun onBillingServiceDisconnected() {
                startBillingConnection()
            }
        })
    }

    private fun setupClickListeners() {
        binding.apply {
            card100.setOnClickListener { initiatePurchase("coins_100") }   // $0.51
            card250.setOnClickListener { initiatePurchase("coins_250") }   // $1.01
            card600.setOnClickListener { initiatePurchase("coins_600") }   // $2.01
            card1000.setOnClickListener { initiatePurchase("coins_1000") } // $3.01
            card1500.setOnClickListener { initiatePurchase("coins_1500") } // $4.01
            card2000.setOnClickListener { initiatePurchase("coins_2000") } // $5.01
            card3000.setOnClickListener { initiatePurchase("coins_3000") } // $6.01
            card4000.setOnClickListener { initiatePurchase("coins_4000") } // $7.01
            card5500.setOnClickListener { initiatePurchase("coins_5500") } // $8.01
            card7500.setOnClickListener { initiatePurchase("coins_7500") } // $9.01
            card10000.setOnClickListener { initiatePurchase("coins_10000") } // $10.01
        }
    }

    private fun initiatePurchase(productId: String) {
        if (!billingClient.isReady) {
            startBillingConnection()
            return
        }

        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetailsList[0])
                            .build()
                    ))
                    .build()
                billingClient.launchBillingFlow(requireActivity(), billingFlowParams)
            } else {
                showToast("Product not available in Play Store!")
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()

            billingClient.consumeAsync(consumeParams) { billingResult, _ ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val coinsToAdd = getCoinAmountFromId(purchase.products[0])

                        authViewModel.updateCoins(coinsToAdd)

                        withContext(Dispatchers.Main) {
                            showToast("🚀 $coinsToAdd Coins added to your Orvio wallet!")
                        }
                    }
                }
            }
        }
    }

    private fun queryPurchases() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { _, purchases ->
            for (purchase in purchases) {
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    handlePurchase(purchase)
                }
            }
        }
    }

    private fun getCoinAmountFromId(id: String): Int {
        return when (id) {
            "coins_100" -> 100
            "coins_250" -> 250
            "coins_600" -> 600
            "coins_1000" -> 1000
            "coins_1500" -> 1500
            "coins_2000" -> 2000
            "coins_3000" -> 3000
            "coins_4000" -> 4000
            "coins_5500" -> 5500
            "coins_7500" -> 7500
            "coins_10000" -> 10000
            else -> 0
        }
    }

    @SuppressLint("DefaultLocale")
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            authViewModel.userCoins.collectLatest { coins ->
                binding.tvTotalCoins.text = String.format("%,d", coins)
            }
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::billingClient.isInitialized) billingClient.endConnection()
        _binding = null
    }
}