package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.TrainMapper.toDTO
import com.codemon.sulrail.data.mapper.TrainMapper.toEntity
import com.codemon.sulrail.data.mapper.TrainMapper.toQueryMap
import com.codemon.sulrail.data.remote.api.TrainApi
import com.codemon.sulrail.domain.entity.train.TrainRecommendation
import com.codemon.sulrail.domain.entity.train.TrainScheduleGet
import com.codemon.sulrail.domain.entity.train.TrainScheduleInfo
import com.codemon.sulrail.domain.entity.train.TrainStation

import com.codemon.sulrail.domain.repository.TrainRepository
import javax.inject.Inject

class TrainRepositoryImpl @Inject constructor(
    private val trainApi: TrainApi
): TrainRepository {

    override suspend fun getTrainStations(): Result<List<TrainStation>> {
        return try {
            val response = trainApi.getStations()
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch train stations"))
            }
        } catch (e: Exception) {
            Result.failure(e)
            }
    }

    override suspend fun getTrainSchedules(filter: TrainScheduleGet): Result<TrainScheduleInfo> {
        return try {
            val dto = filter.toDTO()
            val queryMap = dto.toQueryMap()
            val response = trainApi.getTrainSchedule(queryMap)
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch train schedule list"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTrainRecommendations(planId: Long): Result<List<TrainRecommendation>> {
        return try {
            val response = trainApi.getTrainRecommendations(planId)
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch train recommendations"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}