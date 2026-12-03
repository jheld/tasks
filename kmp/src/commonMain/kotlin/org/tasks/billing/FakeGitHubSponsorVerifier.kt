package org.tasks.billing

import org.tasks.auth.TasksServerEnvironment
import org.tasks.http.KtorClientFactory

class FakeGitHubSponsorVerifier(
    httpClientFactory: KtorClientFactory,
    serverEnvironment: TasksServerEnvironment,
    purchaseEntitlement: PurchaseEntitlement,
    json: kotlinx.serialization.json.Json,
) : GitHubSponsorVerifier(
        httpClientFactory = httpClientFactory,
        serverEnvironment = serverEnvironment,
        purchaseEntitlement = purchaseEntitlement,
        json = json,
    ) {
    override suspend fun verify(
        code: String,
        redirectUri: String,
    ): GitHubSponsorClient.VerifyResult = GitHubSponsorClient.VerifyResult.Success
}
