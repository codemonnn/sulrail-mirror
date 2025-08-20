package com.codemon.sulrail.presentation.util

/**
 * Schedule Detail 화면에서 사용하는 에러 타입 정의
 * Presentation Layer의 에러 처리를 위한 sealed class
 */
sealed class ScheduleDetailError {
    data class NetworkError(val message: String) : ScheduleDetailError()
    data class DataParsingError(val message: String) : ScheduleDetailError()
    data class ValidationError(val message: String) : ScheduleDetailError()
    data class UnknownError(val message: String) : ScheduleDetailError()
    
    /**
     * 사용자에게 표시할 친화적인 메시지로 변환
     */
    fun toUserMessage(): String {
        return when (this) {
            is NetworkError -> "네트워크 오류: $message"
            is DataParsingError -> "데이터 처리 오류: $message"
            is ValidationError -> "입력값 오류: $message"
            is UnknownError -> "알 수 없는 오류: $message"
        }
    }
}