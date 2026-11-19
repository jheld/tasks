package org.tasks.billing

import org.tasks.analytics.Analytics
import org.tasks.auth.HeldPurchaseClaim
import org.tasks.caldav.CaldavClientFactory
import org.tasks.caldav.TasksAccountDataRepository
import org.tasks.data.dao.CaldavDao
import org.tasks.preferences.TasksPreferences

actual class FakeStripePurchases(
    client: StripeClient,
    entitlement: PurchaseEntitlement,
    caldavDao: CaldavDao,
    clientFactory: CaldavClientFactory?,
    accountData: TasksAccountDataRepository,
    tasksPreferences: TasksPreferences,
    logOnboarding: (String) -> Unit = {},
    analytics: Analytics? = null,
) : StripePurchases(
        client = client,
        entitlement = entitlement,
        caldavDao = caldavDao,
        clientFactory = clientFactory,
        accountData = accountData,
        tasksPreferences = tasksPreferences,
        logOnboarding = logOnboarding,
        analytics = analytics,
    ) {
    actual override suspend fun prices(): List<BillingOption>? =
        listOf(
            BillingOption("monthly_01", "monthly_01", 100, "USD", "month", false),
            BillingOption("annual_01", "annual_01", 100, "USD", "year", false),
        )

    actual override suspend fun createCheckout(price: BillingOption?): StripeCheckout =
        StripeCheckout.Collected(StripeRestoreOutcome.Restored)

    actual override suspend fun changePlan(price: BillingOption): StripeChange = StripeChange.Changed(entitles = false)

    actual override suspend fun hasStripeCustomer(): Boolean = true

    actual override suspend fun coveredElsewhere(): ForeignCoverage = ForeignCoverage()

    actual override suspend fun currentPlan(refresh: Boolean): StripePlan? =
        StripePlan(
            sku = "monthly_01",
            terms = PurchaseTerms("active", null, null, false, null, null),
            covered = true,
        )

    actual override suspend fun collectCheckout(code: String): StripeCollection = StripeCollection.Collected(StripeRestoreOutcome.Restored)

    actual override suspend fun claimHeldPurchase(
        username: String,
        token: String,
    ): HeldPurchaseClaim = HeldPurchaseClaim.Claimed
}
