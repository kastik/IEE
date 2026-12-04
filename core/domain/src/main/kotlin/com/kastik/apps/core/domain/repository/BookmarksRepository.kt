package com.kastik.apps.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface BookmarksRepository {
    val bookmarkedIds: Flow<List<Int>>

    fun isBookmarked(id: Int): Flow<Boolean>

    suspend fun addBookmark(id: Int)

    suspend fun removeBookmark(id: Int)

    suspend fun clearBookmarks()
}
