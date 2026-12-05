package com.kastik.apps.core.network.datasource

import com.kastik.apps.core.network.api.FakeAboardApiClient
import com.kastik.apps.core.network.model.response.ProfileDto

class FakeProfileRemoteDataSource : ProfileRemoteDataSource {

    var profileOverride: ProfileDto? = null
    var exceptionToThrow: Exception? = null

    // Runs before the response, e.g. to simulate the authenticator refreshing the token mid-call.
    var onGetProfile: (suspend () -> Unit)? = null
    private val fakeAboardApiClient = FakeAboardApiClient()

    override suspend fun getProfile(): ProfileDto {
        onGetProfile?.invoke()
        exceptionToThrow?.let { exception -> throw exception }
        return profileOverride ?: fakeAboardApiClient.getCurrentUser()
    }
}
