package com.kastik.apps.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.map
import androidx.room.withTransaction
import com.kastik.apps.core.common.di.IoDispatcher
import com.kastik.apps.core.crashlytics.Crashlytics
import com.kastik.apps.core.data.mappers.extractImages
import com.kastik.apps.core.data.mappers.toAnnouncement
import com.kastik.apps.core.data.mappers.toAnnouncementEntity
import com.kastik.apps.core.data.mappers.toAttachmentEntity
import com.kastik.apps.core.data.mappers.toAuthorEntity
import com.kastik.apps.core.data.mappers.toBodyEntity
import com.kastik.apps.core.data.mappers.toNetworkError
import com.kastik.apps.core.data.mappers.toTagCrossRefs
import com.kastik.apps.core.data.mappers.toTagEntity
import com.kastik.apps.core.data.paging.AnnouncementRemoteMediator
import com.kastik.apps.core.data.utils.Base64ImageExtractor
import com.kastik.apps.core.data.utils.safeCall
import com.kastik.apps.core.database.db.AppDatabase
import com.kastik.apps.core.domain.repository.AnnouncementRepository
import com.kastik.apps.core.model.aboard.Announcement
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import com.kastik.apps.core.network.datasource.AnnouncementRemoteDataSource
import com.kastik.apps.core.network.model.common.PagedResponseDto
import com.kastik.apps.core.network.model.response.AnnouncementDto
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Singleton
internal class AnnouncementRepositoryImpl
@Inject
constructor(
    private val crashlytics: Crashlytics,
    private val database: AppDatabase,
    private val announcementRemoteDataSource: AnnouncementRemoteDataSource,
    private val base64ImageExtractor: Base64ImageExtractor,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AnnouncementRepository {
    private val announcementLocalDataSource = database.announcementDao()
    private val tagsLocalDataSource = database.tagsDao()
    private val authorLocalDataSource = database.authorDao()

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedAnnouncements(
        sortType: SortType,
        titleQuery: String,
        bodyQuery: String,
        tagIds: List<Int>,
        authorIds: List<Int>,
    ) =
        Pager(
                config =
                    PagingConfig(
                        pageSize = 20,
                        initialLoadSize = 60,
                        prefetchDistance = 10,
                        enablePlaceholders = true,
                    ),
                remoteMediator =
                    AnnouncementRemoteMediator(
                        sortType = sortType,
                        titleQuery = titleQuery,
                        bodyQuery = bodyQuery,
                        authorIds = authorIds,
                        tagIds = tagIds,
                        crashlytics = crashlytics,
                        database = database,
                        announcementRemoteDataSource = announcementRemoteDataSource,
                        base64ImageExtractor = base64ImageExtractor,
                    ),
                pagingSourceFactory = {
                    announcementLocalDataSource.getPagedAnnouncements(
                        sortType = sortType,
                        titleQuery = titleQuery,
                        bodyQuery = bodyQuery,
                        tagIds = tagIds,
                        authorIds = authorIds,
                    )
                },
            )
            .flow
            .map { pagingData ->
                pagingData.map { it.toAnnouncement() }
            }

    override fun getPagedAnnouncementsByIds(
        ids: List<Int>,
        sortType: SortType,
    ) =
        Pager(
                config =
                    PagingConfig(
                        pageSize = 20,
                        enablePlaceholders = false,
                    ),
                pagingSourceFactory = {
                    announcementLocalDataSource.getPagedAnnouncementsByIds(
                        ids = ids.toSet(),
                        sortType = sortType,
                    )
                },
            )
            .flow
            .map { pagingData ->
                pagingData.map { it.toAnnouncement() }
            }

    override suspend fun fetchAnnouncements(
        page: Int,
        perPage: Int,
        sortType: SortType,
        titleQuery: String,
        bodyQuery: String,
        authorIds: List<Int>,
        tagIds: List<Int>,
        updatedAfter: Instant?,
    ) =
        try {

            val greekLocalTime: LocalDateTime? =
                updatedAfter?.toLocalDateTime(TimeZone.of("Europe/Athens"))

            Result.Success(
                announcementRemoteDataSource
                    .fetchPagedAnnouncements(
                        page = page,
                        perPage = perPage,
                        sortBy = sortType,
                        title = titleQuery,
                        body = bodyQuery,
                        tagIds = tagIds,
                        authorIds = authorIds,
                        updatedAfter = greekLocalTime,
                    )
                    .data
                    .map { it.toAnnouncement() },
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(e.toNetworkError())
        }

    override fun getAnnouncementsQuickResults(
        sortType: SortType,
        titleQuery: String,
        bodyQuery: String,
    ): Flow<List<Announcement>> = flow {
        emitAll(
            announcementLocalDataSource
                .getQuickSearchAnnouncements(
                    sortType = sortType,
                    titleQuery = titleQuery,
                    bodyQuery = bodyQuery,
                )
                .map { entities ->
                    entities.map { it.toAnnouncement() }
                },
        )
    }
        .onStart {
            if (titleQuery.isNotBlank() || bodyQuery.isNotBlank()) {
                try {
                    val response =
                        announcementRemoteDataSource.fetchPagedAnnouncements(
                            page = 1,
                            perPage = 5,
                            title = titleQuery,
                            body = bodyQuery,
                            sortBy = sortType,
                        )
                    savePagedAnnouncementsToDb(response)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    crashlytics.recordException(e)
                }
            }
        }

    private suspend fun savePagedAnnouncementsToDb(dto: PagedResponseDto<AnnouncementDto>) {
        database.withTransaction {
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
    }

    override suspend fun syncAnnouncementWithId(id: Int) =
        withContext(ioDispatcher) {
            safeCall(
                mapException = Exception::toNetworkError,
                recordException = crashlytics::recordException,
            ) {
                val remote = announcementRemoteDataSource.fetchAnnouncementWithId(id).data

                database.withTransaction {
                    authorLocalDataSource.upsertAuthors(remote.author.toAuthorEntity())
                    tagsLocalDataSource.upsertTags(remote.tags.map { it.toTagEntity() })

                    announcementLocalDataSource.upsertAnnouncements(remote.toAnnouncementEntity())

                    announcementLocalDataSource.upsertTagCrossRefs(remote.toTagCrossRefs())
                    announcementLocalDataSource.upsertBodies(
                        remote.extractImages(base64ImageExtractor).toBodyEntity(),
                    )
                    announcementLocalDataSource.upsertAttachments(
                        remote.attachments.map { it.toAttachmentEntity() },
                    )
                }
            }
        }

    override suspend fun syncAnnouncementWithIds(ids: List<Int>): Result<Unit, NetworkError> =
        withContext(ioDispatcher) {
            ids.map { id -> async { syncAnnouncementWithId(id) } }
                .awaitAll()
                .firstOrNull { it is Result.Error } ?: Result.Success(Unit)
        }

    override fun getAnnouncementWithId(id: Int): Flow<Announcement?> {
        return announcementLocalDataSource.getAnnouncementWithId(id).map { it?.toAnnouncement() }
    }

    override suspend fun getAttachmentUrl(attachmentId: Int): String =
        withContext(ioDispatcher) {
            announcementLocalDataSource.getAttachmentWithId(attachmentId)
        }

    override suspend fun clearAnnouncementCache() =
        withContext(ioDispatcher) {
            announcementLocalDataSource.clearAllAnnouncements()
            announcementLocalDataSource.clearBodies()
            announcementLocalDataSource.clearAttachments()
            announcementLocalDataSource.clearTagCrossRefs()
        }
}
