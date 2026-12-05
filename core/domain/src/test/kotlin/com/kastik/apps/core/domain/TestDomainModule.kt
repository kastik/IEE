package com.kastik.apps.core.domain

import com.kastik.apps.core.domain.usecases.RestoreSessionUseCaseTest
import com.kastik.apps.core.domain.usecases.SignInUseCaseTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    RestoreSessionUseCaseTest::class,
    SignInUseCaseTest::class,
)
class TestDomainModule
