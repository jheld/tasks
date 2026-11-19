package org.tasks.billing

import org.tasks.auth.HeldPurchaseClaim
import org.tasks.auth.PurchaseClaim

class FakeStripePurchases :
    StripeCheckouts,
    PurchaseClaim {
    override suspend fun prices(): List<BillingOption>? =
        listOf(
            BillingOption(
                priceId = "monthly_01",
                sku = "monthly_01",
                amountCents = 100,
                currency = "USD",
                interval = "month",
                entitles = false,
            ),
            BillingOption(
                priceId = "annual_01",
                sku = "annual_01",
                amountCents = 100,
                currency = "USD",
                interval = "year",
                entitles = false,
            ),
        )

    override suspend fun createCheckout(price: BillingOption?): StripeCheckout = StripeCheckout.Collected(StripeRestoreOutcome.Restored)

    override suspend fun changePlan(price: BillingOption): StripeChange = StripeChange.Changed(entitles = false)

    override suspend fun hasStripeCustomer(): Boolean = true

    override suspend fun coveredElsewhere(): ForeignCoverage = ForeignCoverage()

    override suspend fun currentPlan(refresh: Boolean): StripePlan? =
        StripePlan(
            sku = "monthly_01",
            terms =
                PurchaseTerms(
                    status = "active",
                    trialEnd = null,
                    expires = null,
                    cancelAtPeriodEnd = false,
                    creditCents = null,
                    creditCurrency = null,
                ),
            covered = true,
        )

    override suspend fun collectCheckout(code: String): StripeCollection = StripeCollection.Collected(StripeRestoreOutcome.Restored)

    override suspend fun claimHeldPurchase(
        username: String,
        token: String,
    ): HeldPurchaseClaim = HeldPurchaseClaim.Claimed
}