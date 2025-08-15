package com.codemon.sulrail.data.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

fun parseToLocalDateTime(input: String): LocalDateTime {
    return try {
        LocalDateTime.parse(input, DateTimeFormatter.ISO_DATE_TIME)
    } catch (e: DateTimeParseException) {
        LocalDate.parse(input, DateTimeFormatter.ISO_DATE).atStartOfDay()
    }
}