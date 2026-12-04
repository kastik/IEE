package com.kastik.apps.core.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.kastik.apps.core.crashlytics.Crashlytics
import com.kastik.apps.core.data.mappers.extractImages
import com.kastik.apps.core.data.mappers.toAnnouncementEntity
import com.kastik.apps.core.data.mappers.toAttachmentEntity
import com.kastik.apps.core.data.mappers.toAuthorEntity
import com.kastik.apps.core.data.mappers.toBodyEntity
import com.kastik.apps.core.data.mappers.toTagCrossRefs
import com.kastik.apps.core.data.mappers.toTagEntity
import com.kastik.apps.core.data.utils.Base64ImageExtractor
import com.kastik.apps.core.database.db.AppDatabase
import com.kastik.apps.core.database.entities.RemoteKeysEntity
import com.kastik.apps.core.database.relations.AnnouncementPreviewRelation
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.network.datasource.AnnouncementRemoteDataSource
import com.kastik.apps.core.network.model.common.PagedResponseDto
import com.kastik.apps.core.network.model.response.AnnouncementDto
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalPagingApi::class)
class AnnouncementRemoteMediator(
    private val titleQuery: String = "",
    private val bodyQuery: String = "",
    private val tagIds: List<Int> = emptyList(),
    private val authorIds: List<Int> = emptyList(),
    private val sortType: SortType = SortType.DESC,
    private val crashlytics: Crashlytics,
    private val database: AppDatabase,
    private val announcementRemoteDataSource: AnnouncementRemoteDataSource,
    private val base64ImageExtractor: Base64ImageExtractor,
) : RemoteMediator<Int, AnnouncementPreviewRelation>() {
    private val remoteKeysDao = database.remoteKeysDao()
    private val announcementLocalDataSource = database.announcementDao()
    private val authorLocalDataSource = database.authorDao()
    private val tagsLocalDataSource = database.tagsDao()

    override suspend fun initialize(): InitializeAction {
        // TODO We should schedule sync manager and SKIP_INITIAL_REFRESH if recent sync
        return InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, AnnouncementPreviewRelation>,
    ): MediatorResult =
        try {

            val page =
                when (loadType) {
                    LoadType.REFRESH -> 1

                    LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)

                    LoadType.APPEND -> {
                        val remoteKeys = getRemoteKeyForLastItem(state)
                        val nextKey =
                            remoteKeys?.nextKey
                                ?: return MediatorResult.Success(
                                    // Note, here we check "remoteKeys", cause if it's null it means
                                    // no pages are
                                    // loaded yet
                                    // Should switch it to true once we find the issue in
                                    // :feature:search
                                    endOfPaginationReached = remoteKeys != null,
                                )
                        nextKey
                    }
                }

            val response =
                announcementRemoteDataSource.fetchPagedAnnouncements(
                    page = page,
                    title = titleQuery,
                    body = bodyQuery,
                    tagIds = tagIds,
                    authorIds = authorIds,
                    perPage = state.config.pageSize,
                    sortBy = sortType,
                )

            val endOfPaginationReached = response.data.isEmpty() || page >= response.meta.lastPage

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    remoteKeysDao.clearKeys(
                        sortType = sortType,
                        titleQuery = titleQuery,
                        bodyQuery = bodyQuery,
                        authorIds = authorIds,
                        tagIds = tagIds,
                    )
                }

                val prevKey = if (page == 1) null else page - 1
                val nextKey = if (endOfPaginationReached) null else page + 1

                val keys =
                    response.data.map { dto ->
                        RemoteKeysEntity(
                            announcementId = dto.id,
                            titleQuery = titleQuery,
                            bodyQuery = bodyQuery,
                            authorIds = authorIds,
                            tagIds = tagIds,
                            sortType = sortType,
                            prevKey = prevKey,
                            nextKey = nextKey,
                        )
                    }

                remoteKeysDao.insertOrReplaceKeys(keys)
                insertAnnouncement(response)
            }
            return MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            crashlytics.recordException(e)
            return MediatorResult.Error(e)
        }

    private suspend fun insertAnnouncement(dto: PagedResponseDto<AnnouncementDto>) {

        val mappedAuthors =
            dto.data.map { announcementsDto -> announcementsDto.author.toAuthorEntity() }
        authorLocalDataSource.insertOrIgnoreAuthors(mappedAuthors)

        val mappedAnnouncements =
            dto.data.map { announcementsDto -> announcementsDto.toAnnouncementEntity() }
        announcementLocalDataSource.upsertAnnouncements(mappedAnnouncements)

        val mappedBodies =
            dto.data.map { announcementsDto ->
                announcementsDto.extractImages(base64ImageExtractor).toBodyEntity()
            }
        announcementLocalDataSource.upsertBodies(mappedBodies)

        val mappedAttachments =
            dto.data.flatMap { announcementsDto ->
                announcementsDto.attachments.map { it.toAttachmentEntity() }
            }
        announcementLocalDataSource.upsertAttachments(mappedAttachments)

        val mappedTags =
            dto.data.flatMap { announcementsDto ->
                announcementsDto.tags.map { tags -> tags.toTagEntity() }
            }
        tagsLocalDataSource.upsertTags(mappedTags)

        val mappedTagCrossRefs =
            dto.data.flatMap { announcementsDto -> announcementsDto.toTagCrossRefs() }
        announcementLocalDataSource.upsertTagCrossRefs(mappedTagCrossRefs)
    }

    private suspend fun getRemoteKeyForLastItem(
        state: PagingState<Int, AnnouncementPreviewRelation>,
    ): RemoteKeysEntity? {
        val lastItem =
            state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull() ?: return null

        return remoteKeysDao.getKeyByAnnouncementId(
            lastItem.announcement.id,
            sortType,
            titleQuery,
            bodyQuery,
            authorIds,
            tagIds,
        )
    }
}
