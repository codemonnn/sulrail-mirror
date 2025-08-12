package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.RegionMapper.toEntity
import com.codemon.sulrail.data.remote.api.RegionApi
import com.codemon.sulrail.domain.entity.region.Region
import com.codemon.sulrail.domain.repository.RegionRepository
import javax.inject.Inject

class RegionRepositoryImpl @Inject constructor(
    private val regionApi: RegionApi
) : RegionRepository {

    override suspend fun getRegions(): Result<Region> {
        return try {
            val response = regionApi.getRegions()
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch region list"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}