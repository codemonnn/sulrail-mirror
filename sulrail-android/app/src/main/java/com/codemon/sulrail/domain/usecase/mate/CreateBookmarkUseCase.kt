package com.codemon.sulrail.domain.usecase.mate

import com.codemon.sulrail.domain.entity.mate.BookmarkEntity
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class CreateBookmarkUseCase @Inject constructor(
    private val mateRepository: MateRepository
) {
    suspend operator fun invoke(bookmark: BookmarkEntity): Result<Unit> {
        return mateRepository.createBookmark(bookmark)
    }
}