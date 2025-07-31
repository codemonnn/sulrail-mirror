package com.codemon.sulrail.di

import com.codemon.sulrail.domain.repository.AuthRepository
import com.codemon.sulrail.domain.repository.ChecklistRepository
import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.usecase.auth.LoginUseCase
import com.codemon.sulrail.domain.usecase.auth.ReissueTokenUseCase
import com.codemon.sulrail.domain.usecase.auth.SignOutUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetAiRecommendedCoursesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetCurrentSchedulesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetTravelChecklistUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdateChecklistItemUseCase
import com.codemon.sulrail.domain.usecase.AutoLoginUseCase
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

    @Provides
    @Singleton
    fun provideGetCurrentSchedulesUseCase(
        scheduleRepository: ScheduleRepository
    ): GetCurrentSchedulesUseCase = GetCurrentSchedulesUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideGetAiRecommendedCoursesUseCase(
        scheduleRepository: ScheduleRepository
    ): GetAiRecommendedCoursesUseCase = GetAiRecommendedCoursesUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideGetTravelChecklistUseCase(
        checklistRepository: ChecklistRepository
    ): GetTravelChecklistUseCase = GetTravelChecklistUseCase(checklistRepository)

    @Provides
    @Singleton
    fun provideUpdateChecklistItemUseCase(
        checklistRepository: ChecklistRepository
    ): UpdateChecklistItemUseCase = UpdateChecklistItemUseCase(checklistRepository)
}