package org.tasks.billing

import kotlinx.coroutines.flow.flowOf

class FakeSubscriptionProvider : SubscriptionProvider {
    private val mockInfo =
        SubscriptionProvider.SubscriptionInfo(
            sku = "monthly_01",
            isMonthly = true,
            isTasksSubscription = false,
            provider = EntitlementProvider.STRIPE,
            terms =
                PurchaseTerms(
                    status = "active",
                    trialEnd = null,
                    expires = null,
                    cancelAtPeriodEnd = false,
                    creditCents = null,
                    creditCurrency = null,
                ),
        )

    override val subscription = flowOf(mockInfo)

    override val current: SubscriptionProvider.SubscriptionInfo? = mockInfo

    override suspend fun getFormattedPrice(sku: String): String? = "$1.00"

    override suspend fun awaitVerification(): Boolean = true

    override suspend fun checkTier(): Boolean = true

    override val googleTasksRequiresPro: Boolean = false
}
