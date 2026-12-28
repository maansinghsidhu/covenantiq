package com.northfield.covenantiq.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.covenantiq.data.preferences.UserPreferencesRepository
import com.northfield.covenantiq.domain.model.BillingUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingManager(
    context: Context,
    private val prefsRepo: UserPreferencesRepository,
) : PurchasesUpdatedListener {

    companion object {
        const val SKU_MONTHLY = "covenantiq_pro_monthly"
        const val SKU_YEARLY = "covenantiq_pro_yearly"
        const val SKU_LIFETIME = "covenantiq_pro_lifetime"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val mutableState = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = mutableState.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            scope.launch {
                queryCatalog()
                refreshPurchases()
            }
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        val ready = result.responseCode == BillingResponseCode.OK
                        mutableState.update { it.copy(isStoreConnected = ready) }
                        if (ready) {
                            scope.launch {
                                queryCatalog()
                                refreshPurchases()
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        mutableState.update { it.copy(isStoreConnected = false) }
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) return
        scope.launch {
            val subsResult = billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(ProductType.SUBS).build(),
            )
            val inAppResult = billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build(),
            )
            val allPurchases = subsResult.purchasesList + inAppResult.purchasesList
            handlePurchases(allPurchases)
        }
    }

    private suspend fun queryCatalog() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SKU_MONTHLY)
                        .setProductType(ProductType.SUBS)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SKU_YEARLY)
                        .setProductType(ProductType.SUBS)
                        .build(),
                ),
            )
            .build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SKU_LIFETIME)
                        .setProductType(ProductType.INAPP)
                        .build(),
                ),
            )
            .build()

        val subsDetails = billingClient.queryProductDetails(subsParams).productDetailsList.orEmpty()
        val inAppDetails = billingClient.queryProductDetails(inAppParams).productDetailsList.orEmpty()
        (subsDetails + inAppDetails).forEach { details ->
            productDetailsMap[details.productId] = details
        }

        val monthlyPrice = productDetailsMap[SKU_MONTHLY]
            ?.subscriptionOfferDetails?.firstOrNull()
            ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: "$4.99"
        val yearlyPrice = productDetailsMap[SKU_YEARLY]
            ?.subscriptionOfferDetails?.firstOrNull()
            ?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: "$29.99"
        val lifetimePrice = productDetailsMap[SKU_LIFETIME]
            ?.oneTimePurchaseOfferDetails?.formattedPrice ?: "$49.99"

        mutableState.update {
            it.copy(
                monthlyPrice = monthlyPrice,
                yearlyPrice = yearlyPrice,
                lifetimePrice = lifetimePrice,
            )
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (!billingClient.isReady || details == null) {
            mutableState.update {
                it.copy(statusMessage = "Play Store unavailable in offline preview")
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingResponseCode.OK -> {
                scope.launch { handlePurchases(purchases.orEmpty()) }
            }
            BillingResponseCode.USER_CANCELED -> {
                mutableState.update { it.copy(statusMessage = "Purchase cancelled") }
            }
            else -> {
                mutableState.update {
                    it.copy(statusMessage = billingResult.debugMessage.ifBlank { "Store check incomplete" })
                }
            }
        }
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        var hasActivePro = false
        var hasPending = false
        val validSkus = setOf(SKU_MONTHLY, SKU_YEARLY, SKU_LIFETIME)

        for (purchase in purchases) {
            if (purchase.products.none { it in validSkus }) continue
            val (active, pending) = resolvePurchaseState(purchase)
            if (active) hasActivePro = true
            if (pending) hasPending = true
        }

        prefsRepo.setBillingProActive(hasActivePro)
        mutableState.update {
            it.copy(
                isProActive = hasActivePro,
                isPendingPurchase = hasPending,
                statusMessage = when {
                    hasPending -> "Purchase pending payment confirmation"
                    hasActivePro -> "CovenantIQ Pro active"
                    else -> null
                },
            )
        }
    }

    private suspend fun resolvePurchaseState(purchase: Purchase): Pair<Boolean, Boolean> {
        return when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                val ok = if (purchase.isAcknowledged) {
                    true
                } else {
                    val ack = billingClient.acknowledgePurchase(
                        AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build(),
                    )
                    ack.responseCode == BillingResponseCode.OK
                }
                ok to false
            }
            Purchase.PurchaseState.PENDING -> false to true
            else -> false to false
        }
    }
}
