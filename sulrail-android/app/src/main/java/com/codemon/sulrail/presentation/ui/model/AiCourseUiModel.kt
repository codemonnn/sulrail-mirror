package com.codemon.sulrail.presentation.ui.model

import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse

data class AiCourseUiModel(
    val id: String,
    val title: String,
    val route: String,
    val duration: String,
    val description: String?,
    val badgeText: String?,
    val badgeColor: androidx.compose.ui.graphics.Color?,
    val backgroundGradient: List<androidx.compose.ui.graphics.Color>,
    val imageUrl: String?
) {
    companion object {
        fun from(course: AiRecommendedCourse): AiCourseUiModel {
            val (badgeText, badgeColor) = when {
                course.isHot -> "HOT" to androidx.compose.ui.graphics.Color(0xFFFF5722)
                course.isNew -> "NEW" to androidx.compose.ui.graphics.Color(0xFF4CAF50)
                else -> null to null
            }

            return AiCourseUiModel(
                id = course.id,
                title = course.title,
                route = course.route,
                duration = course.duration,
                description = course.description,
                badgeText = badgeText,
                badgeColor = badgeColor,
                backgroundGradient = getRandomGradient(),
                imageUrl = course.imageUrl
            )
        }

        private fun getRandomGradient(): List<androidx.compose.ui.graphics.Color> {
            val gradients = listOf(
                listOf(
                    androidx.compose.ui.graphics.Color(0xFF667eea),
                    androidx.compose.ui.graphics.Color(0xFF764ba2)
                ),
                listOf(
                    androidx.compose.ui.graphics.Color(0xFFf093fb),
                    androidx.compose.ui.graphics.Color(0xFFf5576c)
                ),
                listOf(
                    androidx.compose.ui.graphics.Color(0xFF4facfe),
                    androidx.compose.ui.graphics.Color(0xFF00f2fe)
                )
            )
            return gradients.random()
        }
    }
}