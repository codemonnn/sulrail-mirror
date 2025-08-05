package com.codemon.sulrail.domain.entity.mate

import java.time.LocalDate
import java.time.LocalDateTime

data class MateRecruitmentSearchFilter(
    val start: LocalDate?,                // 여행 시작일 필터, 옵션
    val end: LocalDate?,                  // 여행 종료일 필터, 옵션
    val regionCodes: List<String>?,      // 지역 필터 (2자리 또는 5자리 코드)
    val gender: GenderFilter?,            // 성별 필터 (MALE, FEMALE, ALL)
    val minAge: Short?,                   // 나이 하한
    val maxAge: Short?,                   // 나이 상한
    val minBudget: Int?,                  // 최소 예산
    val maxBudget: Int?,                  // 최대 예산
    val styles: List<TravelStyle>?,       // 여행 스타일 필터 목록
    val isBookmark: Boolean = false,      // 북마크 여부 필터 기본 false
    val sortKey: MateSortKey = MateSortKey.DEADLINE_ASC,
    val lastCreatedAt: LocalDateTime?,    // 커서 마지막 생성 일시 (페이징용)
    val lastDeadline: LocalDateTime?,     // 커서 마지막 여행 시작일 (페이징용)
    val lastLeftSeat: Short?,             // 커서 마지막 빈자리 수 (페이징용)
    val size: Int = 8                    // 페이지 크기 기본값 8
)