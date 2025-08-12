package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.region.common.SidoDTO
import com.codemon.sulrail.data.remote.dto.region.common.SigunguDTO
import com.codemon.sulrail.data.remote.dto.region.response.RegionGetResponseDTO
import com.codemon.sulrail.domain.entity.region.Region
import com.codemon.sulrail.domain.entity.region.Sido
import com.codemon.sulrail.domain.entity.region.Sigungu

object RegionMapper {

    fun RegionGetResponseDTO.toEntity(): Region =
        Region(
            sds = sds.map { it.toEntity() }
        )

    fun SidoDTO.toEntity(): Sido =
        Sido(
            sdCode = sdCode,
            sdName = sdName,
            sggs = sggs.map { it.toEntity() }
        )

    fun SigunguDTO.toEntity(): Sigungu =
        Sigungu(
            sggCode = sggCode,
            sggName = sggName
        )
}