package com.codemon.sulrail.domain.entity.mate

data class MateRecruitment(
    val id: Long, // 동행 구인 ID
    val title: String, // 동행 구인글 제목
    val startDate: String, // 여행 시작일 (yyyy-MM-dd 포맷)
    val endDate: String, // 여행 종료일 (yyyy-MM-dd 포맷)
    val genderFilter: String, // 성별 필터 ("MALE", "FEMALE", "ALL")
    val isClosed: Boolean, // 구인 마감 여부
    val bookmark: Boolean // 북마크 여부
)