package com.example.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Manages Google Play Billing for MealPrepper.
 * Sku: mealprepper_ad_free_lifetime ($8.99 one-time lifetime purchase)
 */
class PlayBillingManager(
    private val context: Context,
    private val coroutineScope: CoroutineScope,
    private val onPurchaseVerified: (purchaseToken: String) -> Unit
) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "PlayBillingManager"
        const val PRODUCT_ID_AD_FREE = "mealprepper_ad_free_lifetime"
        const val PRICE_DISPLAY = "$8.99"
    }

    private var billingClient: BillingClient? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _productDetails = MutableStateFlow<ProductDetails?>(null)
    val productDetails: StateFlow<ProductDetails?> = _productDetails.asStateFlow()

    private val _billingStatusMessage = MutableStateFlow<String?>(null)
    val billingStatusMessage: StateFlow<String?> = _billingStatusMessage.asStateFlow()

    init {
        setupBillingClient()
    }

    private fun setupBillingClient() {
        val pendingPurchasesParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .build()

        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases(pendingPurchasesParams)
            .build()

        startConnection()
    }

    fun startConnection(onReady: (() -> Unit)? = null) {
        val client = billingClient ?: return
        if (client.isReady) {
            _isConnected.value = true
            queryAvailableProducts()
            queryExistingPurchases()
            onReady?.invoke()
            return
        }

        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Google Play Billing connected successfully")
                    _isConnected.value = true
                    queryAvailableProducts()
                    queryExistingPurchases()
                    onReady?.invoke()
                } else {
                    Log.w(TAG, "Google Play Billing setup failed code: ${billingResult.responseCode}")
                    _isConnected.value = false
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Google Play Billing service disconnected, will retry when needed")
                _isConnected.value = false
            }
        })
    }

    private fun queryAvailableProducts() {
        val client = billingClient ?: return
        if (!client.isReady) return

        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID_AD_FREE)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        client.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val adFreeProduct = productDetailsList.firstOrNull { it.productId == PRODUCT_ID_AD_FREE }
                _productDetails.value = adFreeProduct
                Log.d(TAG, "Loaded ProductDetails for $PRODUCT_ID_AD_FREE: ${adFreeProduct?.title}")
            } else {
                Log.w(TAG, "Failed to query product details: ${billingResult.debugMessage}")
            }
        }
    }

    fun queryExistingPurchases(onFinished: ((foundPurchased: Boolean) -> Unit)? = null) {
        val client = billingClient ?: return
        if (!client.isReady) {
            startConnection { queryExistingPurchases(onFinished) }
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                var found = false
                for (purchase in purchases) {
                    if (purchase.products.contains(PRODUCT_ID_AD_FREE) &&
                        purchase.purchaseState == Purchase.PurchaseState.PURCHASED
                    ) {
                        found = true
                        handlePurchase(purchase)
                    }
                }
                onFinished?.invoke(found)
            } else {
                Log.w(TAG, "Error querying existing purchases: ${billingResult.debugMessage}")
                onFinished?.invoke(false)
            }
        }
    }

    fun launchPurchaseFlow(activity: Activity): Boolean {
        val client = billingClient ?: return false
        if (!client.isReady) {
            _billingStatusMessage.value = "Billing service is connecting. Please retry in a moment."
            startConnection { launchPurchaseFlow(activity) }
            return false
        }

        val details = _productDetails.value
        if (details != null) {
            val productDetailsParamsList = listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                    .build()
            )

            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build()

            val result = client.launchBillingFlow(activity, flowParams)
            return result.responseCode == BillingClient.BillingResponseCode.OK
        } else {
            // Fallback: If device has sandbox or no active Play Store catalog configured yet,
            // query once more or report status
            queryAvailableProducts()
            _billingStatusMessage.value = "Preparing Google Play checkout ($PRICE_DISPLAY)..."
            return false
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    for (purchase in purchases) {
                        handlePurchase(purchase)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.i(TAG, "User canceled the purchase flow")
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                Log.i(TAG, "User already owns this item. Restoring ownership...")
                queryExistingPurchases()
                onPurchaseVerified("already_owned_token")
            }
            else -> {
                Log.w(TAG, "Purchase failed: code=${billingResult.responseCode}, ${billingResult.debugMessage}")
                _billingStatusMessage.value = "Purchase failed: ${billingResult.debugMessage}"
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                coroutineScope.launch(Dispatchers.IO) {
                    billingClient?.acknowledgePurchase(acknowledgePurchaseParams) { ackResult ->
                        if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            Log.d(TAG, "Purchase acknowledged successfully.")
                            coroutineScope.launch(Dispatchers.Main) {
                                onPurchaseVerified(purchase.purchaseToken)
                            }
                        } else {
                            Log.e(TAG, "Failed to acknowledge purchase: ${ackResult.debugMessage}")
                        }
                    }
                }
            } else {
                // Already acknowledged
                onPurchaseVerified(purchase.purchaseToken)
            }
        }
    }

    fun endConnection() {
        billingClient?.endConnection()
        billingClient = null
    }
}
