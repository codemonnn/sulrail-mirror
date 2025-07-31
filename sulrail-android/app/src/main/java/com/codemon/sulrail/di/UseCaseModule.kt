package com.codemon.sulrail.di

import com.codemon.sulrail.domain.repository.AuthRepository
import com.codemon.sulrail.domain.usecase.LoginUseCase
import com.codemon.sulrail.domain.usecase.ReissueTokenUseCase
import com.codemon.sulrail.domain.usecase.SignOutUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideLoginUseCase(
        authRepository: AuthRepository
    ): LoginUseCase = LoginUseCase(authRepository)

    @Provides
    @Singleton
    fun provideSignOutUseCase(
        authRepository: AuthRepository
    ): SignOutUseCase = SignOutUseCase(authRepository)

    @Provides
    @Singleton
    fun provideReissueTokenUseCase(
        authRepository: AuthRepository
    ): ReissueTokenUseCase = ReissueTokenUseCase(authRepository)
}