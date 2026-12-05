package com.kastik.apps.core.blockstore.datasource

class FakeAuthenticationBackupDataSource : AuthenticationBackupDataSource {

    var backupToken: String? = null

    var getCount = 0
        private set

    var setCount = 0
        private set

    var clearCount = 0
        private set

    override suspend fun getAboardAccessToken(): String? {
        getCount++
        return backupToken
    }

    override suspend fun setAboardAccessToken(accessToken: String) {
        setCount++
        backupToken = accessToken
    }

    override suspend fun clearAuthenticationData() {
        clearCount++
        backupToken = null
    }
}
