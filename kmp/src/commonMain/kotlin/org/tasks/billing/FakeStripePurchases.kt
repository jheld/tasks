package org.tasks.billing

import org.tasks.auth.HeldPurchaseClaim
import org.tasks.auth.PurchaseClaim

expect class FakeStripePurchases : StripePurchases {
    override suspend fun prices(): List<BillingOption>?

    override suspend fun createCheckout(price: BillingOption?): StripeCheckout

    override suspend fun changePlan(price: BillingOption): StripeChange

    override suspend fun hasStripeCustomer(): Boolean

    override suspend fun coveredElsewhere(): ForeignCoverage

    override suspend fun currentPlan(refresh: Boolean): StripePlan?

    override suspend fun collectCheckout(code: String): StripeCollection

    override suspend fun claimHeldPurchase(
        username: String,
        token: String,
    ): HeldPurchaseClaim
}
