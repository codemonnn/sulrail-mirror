package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.train.request.TrainScheduleGetRequestDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainGetResponseDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainRecommendResponseDTO
import com.codemon.sulrail.data.remote.dto.train.response.TrainScheduleGetResponseDTO
import com.codemon.sulrail.domain.entity.train.TrainRecommendation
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
            size = size,
            lastDepPlanTime = lastDepPlanTime,
            lastTrainNo = lastTrainNo
        )
    }

    fun TrainScheduleGetRequestDTO.toQueryMap(): Map<String, Any>{
        val map = mutableMapOf<String, Any>()

        depPlaceCode.let { map["depPlaceCode"] = it }
        arrPlaceCode.let { map["arrPlaceCode"] = it }
        depDate.let { map["depDate"] = it }
        size?.let { map["size"] = it }
        lastDepPlanTime?.let { map["lastDepPlanTime"] = it }
        lastTrainNo?.let { map["lastTrainNo"] = it }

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
            hasNext = hasNext
        )
    }

    fun TrainRecommendResponseDTO.toEntity(): List<TrainRecommendation> {
        return recommends.map {
            TrainRecommendation(
                trainNo = it.train.trainNo,
                depStationId = it.depStation.stationId,
                arrStationId = it.arrStation.stationId,
                depPlaceName = it.depStation.depPlaceName,
                arrPlaceName = it.arrStation.arrPlaceName,
                depPlanTime = it.train.depPlanTime,
                arrPlanTime = it.train.arrPlanTime,
                trainGradeName = it.train.trainGradeName,
                recommendationReason = it.train.recommendationReason
            )
        }
    }
}