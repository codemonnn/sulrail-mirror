package com.codemon.sulrail.presentation.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

object DateTimeUtils {
    
    fun formatTrainTime(time: String): String {
        return try {
            when {
                time.contains("T") -> {
                    val dateTime = LocalDateTime.parse(time)
                    String.format(
                        Locale.KOREA,
                        "%02d-%02d %02d:%02d",
                        dateTime.monthValue, 
                        dateTime.dayOfMonth,
                        dateTime.hour, 
                        dateTime.minute)
                }
                time.length == 4 && time.all { it.isDigit() } -> {
                    val hour = time.substring(0, 2).toInt()
                    val minute = time.substring(2, 4).toInt()
                    String.format("%02d:%02d", hour, minute)
                }
                time.contains(":") && time.length <= 5 -> time
                else -> time
            }
        } catch (e: Exception) {
            time
        }
    }
    
    fun formatScheduleDateTime(
        depDate: LocalDate?,
        selectedAmPm: String,
        selectedHour: Int
    ): String {
        return if (depDate != null) {
            val hour = when {
                selectedAmPm == "오후" && selectedHour != 12 -> selectedHour + 12
                selectedAmPm == "오전" && selectedHour == 12 -> 0
                else -> selectedHour
            }
            String.format(Locale.KOREA,
                "%02d-%02d %02d:%02d 이후",
                depDate.monthValue, 
                depDate.dayOfMonth,
                hour, 
                0)
        } else {
            "날짜 미선택"
        }
    }
}