package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.train.request.TrainScheduleGetRequestDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainGetResponseDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainScheduleGetResponseDTO
import com.codemon.sulrail.domain.entity.train.TrainSchedule
import com.codemon.sulrail.domain.entity.train.TrainScheduleGet
import com.codemon.sulrail.domain.entity.train.TrainScheduleInfo
import com.codemon.sulrail.domain.entity.train.TrainStation

object TrainMapper {

    fun TrainScheduleGet.toDTO(): TrainScheduleGetRequestDTO {
        return TrainScheduleGetRequestDTO(
            depPlaceCode = depPlaceCode,
            arrPlaceCode = arrPlaceCode,
            depDate = depDate.toString(),
            pageNo = pageNo
        )
    }

    fun TrainScheduleGetRequestDTO.toQueryMap(): Map<String, Any>{
        val map = mutableMapOf<String, Any>()

        depPlaceCode.let { map["depPlaceCode"] = it }
        arrPlaceCode.let { map["arrPlaceCode"] = it }
        depDate.let { map["depDate"] = it }
        pageNo.let { map["pageNo"] = it }

        return map
    }

    fun TrainGetResponseDTO.toEntity(): List<TrainStation> {
        return stations.map {
            TrainStation(
                stationId = it.stationId,
                stationCode = it.stationCode,
                stationName = it.stationName
            )
        }
    }

    fun TrainScheduleGetResponseDTO.toEntity(): TrainScheduleInfo {
        return TrainScheduleInfo(
            trainSchedule = route.map {
                TrainSchedule(
                    trainNo = it.trainNo,
                    depPlaceName = it.depPlaceName,
                    arrPlaceName = it.arrPlaceName,
                    depPlanTime = it.depPlanTime,
                    arrPlanTime = it.arrPlanTime,
                    trainGradeName = it.trainGradeName,
                    adultCharge = it.adultCharge
                )
            },
            totalCount = totalCount,
            pageNo = pageNo,
            numOfRows = numOfRows
        )
    }
}