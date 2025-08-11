package com.codemon.sulrail.di

import com.codemon.sulrail.data.repository.AuthRepositoryImpl
import com.codemon.sulrail.data.repository.ChecklistRepositoryImpl
import com.codemon.sulrail.data.repository.MateRepositoryImpl
import com.codemon.sulrail.data.repository.PlaceRepositoryImpl
import com.codemon.sulrail.data.repository.RegionRepositoryImpl
import com.codemon.sulrail.data.repository.ScheduleRepositoryImpl
import com.codemon.sulrail.data.repository.TrainRepositoryImpl
import com.codemon.sulrail.domain.repository.AuthRepository
import com.codemon.sulrail.data.repository.UserRepositoryImpl
import com.codemon.sulrail.domain.repository.ChatRepository
import com.codemon.sulrail.domain.repository.ChatRepositoryImpl
import com.codemon.sulrail.domain.repository.ChecklistRepository
import com.codemon.sulrail.domain.repository.MateRepository
import com.codemon.sulrail.domain.repository.PlaceRepository
import com.codemon.sulrail.domain.repository.RegionRepository
import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.domain.repository.TrainRepository
import com.codemon.sulrail.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(
        scheduleRepositoryImpl: ScheduleRepositoryImpl
    ): ScheduleRepository

    @Binds
    @Singleton
    abstract fun bindChecklistRepository(
        checklistRepositoryImpl: ChecklistRepositoryImpl
    ): ChecklistRepository

    @Binds
    @Singleton
    abstract fun bindMateRepository(
        mateRepositoryImpl: MateRepositoryImpl
    ): MateRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        chatRepositoryImpl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindPlaceRepository(
        placeRepositoryImpl: PlaceRepositoryImpl
    ): PlaceRepository

    @Binds
    @Singleton
    abstract fun bindTrainRepository(
        trainRepositoryImpl: TrainRepositoryImpl
    ): TrainRepository

    @Binds
    @Singleton
    abstract fun bindRegionRepository(
        regionRepositoryImpl: RegionRepositoryImpl
    ): RegionRepository
}