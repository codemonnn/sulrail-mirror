package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.MateDashBoard
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class GetMateDashBoardUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(): Result<MateDashBoard> {
        return mateRepository.getMateDashBoard()
    }
}