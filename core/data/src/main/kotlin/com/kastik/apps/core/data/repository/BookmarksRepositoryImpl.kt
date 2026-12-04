package com.kastik.apps.core.data.repository

import com.kastik.apps.core.data.mappers.toStage
import com.kastik.apps.core.data.mappers.toStageProto
import com.kastik.apps.core.datastore.datasource.BookmarksLocalDatasource
import com.kastik.apps.core.datastore.datasource.OnboardLocalDatasource
import com.kastik.apps.core.domain.repository.BookmarksRepository
import com.kastik.apps.core.domain.repository.OnboardRepository
import com.kastik.apps.core.model.onboard.OnboardStage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class BookmarksRepositoryImpl
@Inject
constructor(private val bookmarksLocalDatasource: BookmarksLocalDatasource) : BookmarksRepository {

    override val bookmarkedIds: Flow<List<Int>> = bookmarksLocalDatasource.bookmarkedIds.map { it.bookmarksList }

    override fun isBookmarked(id: Int): Flow<Boolean> = bookmarksLocalDatasource.isBookmarked(id)

    override suspend fun addBookmark(id: Int) = bookmarksLocalDatasource.addBookmark(id)

    override suspend fun removeBookmark(id: Int) = bookmarksLocalDatasource.removeBookmark(id)


    override suspend fun clearBookmarks() = bookmarksLocalDatasource.clearBookmarks()
}