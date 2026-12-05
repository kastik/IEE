package com.kastik.apps

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.kastik.apps.core.common.di.ApplicationScope
import com.kastik.apps.core.dev.tools.DevTools
import com.kastik.apps.core.domain.usecases.RestoreSessionUseCase
import com.kastik.apps.core.domain.usecases.TriggerSignOutOnStatusChangeUseCase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltAndroidApp
class IeeApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory

    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    @Inject lateinit var devTools: DevTools

    @Inject lateinit var triggerSignOutOnStatusChangeUseCase: TriggerSignOutOnStatusChangeUseCase

    @Inject lateinit var restoreSessionUseCase: RestoreSessionUseCase

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()

        devTools.setupStrictMode()
        devTools.setupLeakCanary()

        applicationScope.launch {
            triggerSignOutOnStatusChangeUseCase()
        }

        applicationScope.launch {
            restoreSessionUseCase()
        }
    }
}
