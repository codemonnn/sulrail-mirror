package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.train.TrainRecommendation
import com.codemon.sulrail.domain.entity.train.TrainScheduleGet
import com.codemon.sulrail.domain.entity.train.TrainScheduleInfo
import com.codemon.sulrail.domain.entity.train.TrainStation

interface TrainRepository {

    suspend fun getTrainStations(): Result<List<TrainStation>>
    suspend fun getTrainSchedules(filter: TrainScheduleGet): Result<TrainScheduleInfo>
    suspend fun getTrainRecommendations(planId: Long): Result<List<TrainRecommendation>>
}