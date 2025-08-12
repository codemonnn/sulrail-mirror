package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.region.Region

interface RegionRepository {

    suspend fun getRegions(): Result<Region>
}