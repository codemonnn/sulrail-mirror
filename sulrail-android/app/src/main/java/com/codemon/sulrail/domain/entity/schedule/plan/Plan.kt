package com.codemon.sulrail.domain.entity.schedule.plan

import com.codemon.sulrail.domain.entity.schedule.place.Place
import com.codemon.sulrail.domain.entity.schedule.train.Section
import com.codemon.sulrail.domain.entity.schedule.train.Train
import java.time.LocalDateTime

sealed class Plan {
    abstract val id: Long
    abstract val date: LocalDateTime
    abstract val distance: Double?

    data class PlacePlan(
        override val id: Long,
        override val date: LocalDateTime,
        override val distance: Double? = null,
        val place: Place
    ) : Plan()

    data class TrainPlan(
        override val id: Long,
        override val date: LocalDateTime,
        override val distance: Double? = null,
        val train: Train,
        val departureSection: Section,
        val arrivalSection: Section
    ): Plan()

    data class CustomPlan(
        override val id: Long,
        override val date: LocalDateTime,
        override val distance: Double? = null,
        val title: String,
        val content: String,
        val address: String,
        val latitude: Double,
        val longitude: Double
    ): Plan()
}