package org.tasks.billing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class FakePlayPurchases :
    PlayPurchases(
        store =
            object : PlayPurchaseStore {
                override suspend fun load(): List<PlayPurchase> = emptyList()

                override suspend fun save(purchases: List<PlayPurchase>) = Unit
            },
        verifier =
            object : PlayPurchaseVerifier {
                override fun verify(purchase: PlayPurchase): Boolean = true
            },
    ) {
    private val mockPurchase =
        PlayPurchase(
            sku = "monthly_01",
            purchaseToken = "fake_token",
            originalJson = "{}",
            signature = "",
            isPurchased = true,
            isAcknowledged = true,
            isAutoRenewing = true,
        )

    private val mockVipPurchase =
        PlayPurchase(
            sku = PlayPurchase.SKU_VIP,
            purchaseToken = "fake_vip_token",
            originalJson = "{}",
            signature = "",
            isPurchased = true,
            isAcknowledged = true,
            isAutoRenewing = true,
        )

    private val _state =
        MutableStateFlow(
            State(
                purchases =
                    mapOf(
                        "monthly_01" to mockPurchase,
                        PlayPurchase.SKU_VIP to mockVipPurchase,
                    ),
            ),
        )

    override val state: StateFlow<State> = _state.asStateFlow()

    override val updates = _state.map { }

    override val subscription = _state.map { it.subscription }.distinctUntilChanged()

    override val hasPro: Boolean get() = true

    override val purchasedThemes: Boolean get() = true

    override val needingAcknowledgement: List<PlayPurchase> get() = emptyList()

    override suspend fun load() = Unit

    override suspend fun replaceAll(items: List<PlayPurchase>) = Unit

    override suspend fun add(items: List<PlayPurchase>): List<PlayPurchase> = items

    override fun get(sku: String): PlayPurchase? = _state.value.purchases[sku]
}