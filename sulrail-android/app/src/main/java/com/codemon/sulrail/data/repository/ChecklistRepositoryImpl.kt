package com.codemon.sulrail.data.repository

import android.content.Context
import com.codemon.sulrail.domain.entity.schedule.checklist.ChecklistCategory
import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist
import com.codemon.sulrail.domain.repository.ChecklistRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChecklistRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ChecklistRepository {

    private val sharedPreferences = context.getSharedPreferences("checklist_prefs", Context.MODE_PRIVATE)

    override fun getTravelChecklist(): List<TravelChecklist> {
        return getDefaultChecklist().map { template ->
            template.copy(isCompleted = getChecklistItemState(template.id))
        }
    }

    override fun updateChecklistItem(id: String, isCompleted: Boolean) {
        sharedPreferences.edit()
            .putBoolean(id, isCompleted)
            .apply()
    }

    override fun getChecklistItemState(id: String): Boolean {
        return sharedPreferences.getBoolean(id, false)
    }

    private fun getDefaultChecklist(): List<TravelChecklist> {
        return listOf(
            // 예약 확인
            TravelChecklist(
                id = "reservation_1",
                title = "기차표 예약 확인",
                isCompleted = false,
                category = ChecklistCategory.RESERVATION
            ),
            TravelChecklist(
                id = "reservation_2",
                title = "숙소 예약 완료",
                isCompleted = false,
                category = ChecklistCategory.RESERVATION
            ),
            TravelChecklist(
                id = "reservation_3",
                title = "여행자 보험 가입",
                isCompleted = false,
                category = ChecklistCategory.RESERVATION
            ),

            // 준비물
            TravelChecklist(
                id = "preparation_1",
                title = "여행 가방 준비",
                isCompleted = false,
                category = ChecklistCategory.PREPARATION
            ),
            TravelChecklist(
                id = "preparation_2",
                title = "보조 배터리 충전",
                isCompleted = false,
                category = ChecklistCategory.PREPARATION
            ),
            TravelChecklist(
                id = "preparation_3",
                title = "현지 날씨 확인",
                isCompleted = false,
                category = ChecklistCategory.PREPARATION
            ),
            TravelChecklist(
                id = "preparation_4",
                title = "여행용 의류 준비",
                isCompleted = false,
                category = ChecklistCategory.PREPARATION
            ),

            // 서류
            TravelChecklist(
                id = "document_1",
                title = "신분증 확인",
                isCompleted = false,
                category = ChecklistCategory.DOCUMENT
            ),
            TravelChecklist(
                id = "document_2",
                title = "내일로 패스 준비",
                isCompleted = false,
                category = ChecklistCategory.DOCUMENT
            ),
            TravelChecklist(
                id = "document_3",
                title = "할인카드 준비",
                isCompleted = false,
                category = ChecklistCategory.DOCUMENT
            ),

            // 안전
            TravelChecklist(
                id = "safety_1",
                title = "비상 연락처 저장",
                isCompleted = false,
                category = ChecklistCategory.SAFETY
            ),
            TravelChecklist(
                id = "safety_2",
                title = "응급약품 준비",
                isCompleted = false,
                category = ChecklistCategory.SAFETY
            ),
            TravelChecklist(
                id = "safety_3",
                title = "여행 경로 가족에게 공유",
                isCompleted = false,
                category = ChecklistCategory.SAFETY
            )
        )
    }
}