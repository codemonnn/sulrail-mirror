package com.codemon.sulrail.di

import com.codemon.sulrail.domain.repository.AuthRepository
import com.codemon.sulrail.domain.repository.ChecklistRepository
import com.codemon.sulrail.domain.repository.MateRepository
import com.codemon.sulrail.domain.repository.RegionRepository
import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.repository.TrainRepository
import com.codemon.sulrail.domain.repository.UserRepository
import com.codemon.sulrail.domain.usecase.auth.LoginUseCase
import com.codemon.sulrail.domain.usecase.auth.ReissueTokenUseCase
import com.codemon.sulrail.domain.usecase.auth.SignOutUseCase
import com.codemon.sulrail.domain.usecase.mate.CreateBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.DeleteBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.GetMateRecruitmentListUseCase
import com.codemon.sulrail.domain.usecase.member.RegisterFcmTokenUseCase
import com.codemon.sulrail.domain.usecase.region.GetRegionsUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreateScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreateAiScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreateMateScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.DeleteScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleDetailUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetScheduleGuestUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetSchedulesUseCase
import com.codemon.sulrail.domain.usecase.schedule.GetTravelChecklistUseCase
import com.codemon.sulrail.domain.usecase.schedule.UpdateChecklistItemUseCase
import com.codemon.sulrail.domain.usecase.train.GetTrainStationsUseCase
import com.codemon.sulrail.domain.usecase.profile.GetUserInfoUseCase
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
    fun provideGetTravelChecklistUseCase(
        checklistRepository: ChecklistRepository
    ): GetTravelChecklistUseCase = GetTravelChecklistUseCase(checklistRepository)

    @Provides
    @Singleton
    fun provideUpdateChecklistItemUseCase(
        checklistRepository: ChecklistRepository
    ): UpdateChecklistItemUseCase = UpdateChecklistItemUseCase(checklistRepository)

    @Provides
    @Singleton
    fun provideCreateScheduleUseCase(
        scheduleRepository: ScheduleRepository
    ): CreateScheduleUseCase = CreateScheduleUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideCreateAiScheduleUseCase(
        scheduleRepository: ScheduleRepository
    ): CreateAiScheduleUseCase = CreateAiScheduleUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideGetSchedulesUseCase(
        scheduleRepository: ScheduleRepository
    ): GetSchedulesUseCase = GetSchedulesUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideDeleteScheduleUseCase(
        scheduleRepository: ScheduleRepository
    ): DeleteScheduleUseCase = DeleteScheduleUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideGetScheduleDetailUseCase(
        scheduleRepository: ScheduleRepository
    ): GetScheduleDetailUseCase = GetScheduleDetailUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideCreateMateScheduleUseCase(
        scheduleRepository: ScheduleRepository
    ): CreateMateScheduleUseCase = CreateMateScheduleUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideGetScheduleGuestUseCase(
        scheduleRepository: ScheduleRepository
    ): GetScheduleGuestUseCase = GetScheduleGuestUseCase(scheduleRepository)

    @Provides
    @Singleton
    fun provideGetMateRecruitmentListUseCase(
        mateRepository: MateRepository
    ): GetMateRecruitmentListUseCase = GetMateRecruitmentListUseCase(mateRepository)

    @Provides
    @Singleton
    fun provideCreateBookmarkUseCase(
        mateRepository: MateRepository
    ): CreateBookmarkUseCase = CreateBookmarkUseCase(mateRepository)

    @Provides
    @Singleton
    fun provideDeleteBookmarkUseCase(
        mateRepository: MateRepository
    ): DeleteBookmarkUseCase = DeleteBookmarkUseCase(mateRepository)

    @Provides
    @Singleton
    fun provideGetRegionsUseCase(
        regionRepository: RegionRepository
    ): GetRegionsUseCase = GetRegionsUseCase(regionRepository)

    @Provides
    @Singleton
    fun provideRegisterFcmTokenUseCase(
        userRepository: UserRepository
    ): RegisterFcmTokenUseCase = RegisterFcmTokenUseCase(userRepository)

    @Provides
    @Singleton
    fun provideGetUserInfoUseCase(
        userRepository: UserRepository
    ): GetUserInfoUseCase = GetUserInfoUseCase(userRepository)

}