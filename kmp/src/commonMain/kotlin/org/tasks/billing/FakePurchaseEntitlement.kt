package org.tasks.billing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.tasks.auth.TasksServerEnvironment
import org.tasks.http.KtorClientFactory
import org.tasks.security.Encryption
import org.tasks.sync.SyncAdapters

class FakePurchaseEntitlement(
    dataDir: String,
    encryption: Encryption,
    httpClientFactory: KtorClientFactory,
    serverEnvironment: TasksServerEnvironment,
    scope: CoroutineScope,
    json: kotlinx.serialization.json.Json,
    syncAdapters: () -> SyncAdapters,
) : PurchaseEntitlement(
        dataDir = dataDir,
        encryption = encryption,
        httpClientFactory = httpClientFactory,
        serverEnvironment = serverEnvironment,
        scope = scope,
        json = json,
        syncAdapters = syncAdapters,
    ) {
    private val _hasPro = MutableStateFlow(true)
    override val hasPro: StateFlow<Boolean> = _hasPro.asStateFlow()

    private val _sku = MutableStateFlow("monthly_01")
    override val sku: StateFlow<String?> = _sku.asStateFlow()

    private val _formattedPrice = MutableStateFlow("$0.00")
    override val formattedPrice: StateFlow<String?> = _formattedPrice.asStateFlow()

    private val _terms =
        MutableStateFlow<PurchaseTerms?>(
            PurchaseTerms(
                status = "active",
                trialEnd = null,
                expires = null,
                cancelAtPeriodEnd = false,
                creditCents = null,
                creditCurrency = null,
            ),
        )
    override val terms: StateFlow<PurchaseTerms?> = _terms.asStateFlow()

    private val _provider = MutableStateFlow<EntitlementProvider?>(EntitlementProvider.STRIPE)
    override val provider: StateFlow<EntitlementProvider?> = _provider.asStateFlow()

    override suspend fun getJwt(): String? = "fake.jwt.token"

    override suspend fun heldReceipt(): HeldReceipt? =
        HeldReceipt(
            jwt = "fake.jwt.token",
            provider = EntitlementProvider.STRIPE,
            covers = true,
        )

    override fun initialize(): Job = CoroutineScope(Job()).launch { }

    override suspend fun restore(): Boolean = true

    override suspend fun checkTier(): Boolean = true

    override suspend fun awaitReady(): Boolean = true

    override suspend fun retryRefresh(): Boolean = true

    override suspend fun storeEntitlement(
        jwt: String,
        refreshToken: String?,
        sku: String?,
        formattedPrice: String?,
        provider: EntitlementProvider,
        terms: PurchaseTerms?,
        covered: Boolean,
    ): StoreResult {
        _sku.value = sku ?: "fake_pro"
        _formattedPrice.value = formattedPrice ?: "$0.00"
        _provider.value = provider
        _terms.value = terms
        return StoreResult.STORED
    }
}
