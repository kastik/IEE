package com.kastik.apps.core.domain.usecases

import com.kastik.apps.core.domain.repository.BookmarksRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.map

class AreBookmarksAvailableUseCase
@Inject
constructor(private val bookmarksRepository: BookmarksRepository) {
    operator fun invoke() = bookmarksRepository.bookmarkedIds.map { it.isNotEmpty() }
}

class GetBookmarkUseCase @Inject constructor(private val bookmarksRepository: BookmarksRepository) {
    operator fun invoke() = bookmarksRepository.bookmarkedIds
}

class IsBookmarkedUseCase
@Inject
constructor(private val bookmarksRepository: BookmarksRepository) {
    operator fun invoke(id: Int) = bookmarksRepository.isBookmarked(id)
}

class AddBookmarkUseCase @Inject constructor(private val bookmarksRepository: BookmarksRepository) {
    suspend operator fun invoke(id: Int) = bookmarksRepository.addBookmark(id)
}

class RemoveBookmarkUseCase
@Inject
constructor(private val bookmarksRepository: BookmarksRepository) {
    suspend operator fun invoke(id: Int) = bookmarksRepository.removeBookmark(id)
}

class ClearBookmarkUseCase
@Inject
constructor(private val bookmarksRepository: BookmarksRepository) {
    suspend operator fun invoke() = bookmarksRepository.clearBookmarks()
}
