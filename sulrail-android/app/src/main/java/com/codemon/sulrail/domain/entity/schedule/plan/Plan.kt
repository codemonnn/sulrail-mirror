package com.codemon.sulrail.domain.entity.schedule.plan

import com.codemon.sulrail.domain.entity.schedule.place.Place
import com.codemon.sulrail.domain.entity.schedule.train.Station
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

sealed class Plan {
    abstract val id: Long
    abstract val date: LocalDate
    abstract val index: Int
    abstract val startTime: LocalTime?
    abstract val distance: Double?

    data class PlacePlan(
        override val id: Long,
        override val date: LocalDate,
        override val index: Int,
        override val startTime: LocalTime? = null,
        override val distance: Double? = null,
        val place: Place
    ) : Plan()

    data class TrainPlan(
        override val id: Long,
        override val date: LocalDate = LocalDate.now(),
        override val index: Int,
        override val startTime: LocalTime? = null,
        override val distance: Double? = null,
        val trainType: String,
        val departureStation: Station,
        val arrivalStation: Station,
        val departureTime: LocalDateTime,
        val arrivalTime: LocalDateTime,
        val ticketCount: Int = 0,
        val seatCount: Int = 0
    ): Plan()

    data class CustomPlan(
        override val id: Long,
        override val date: LocalDate,
        override val index: Int,
        override val startTime: LocalTime? = null,
        override val distance: Double? = null,
        val title: String,
        val content: String,
        val address: String,
        val latitude: Double,
        val longitude: Double
    ): Plan()

    companion object
}