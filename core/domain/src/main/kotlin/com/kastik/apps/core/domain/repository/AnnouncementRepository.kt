package com.kastik.apps.core.domain.repository

import androidx.paging.PagingData
import com.kastik.apps.core.model.aboard.Announcement
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface AnnouncementRepository {
    fun getPagedAnnouncements(
        sortType: SortType = SortType.Priority,
        titleQuery: String = "",
        bodyQuery: String = "",
        tagIds: List<Int> = emptyList(),
        authorIds: List<Int> = emptyList(),
    ): Flow<PagingData<Announcement>>

    fun getPagedAnnouncementsByIds(
        ids: List<Int>,
        sortType: SortType = SortType.DESC,
    ): Flow<PagingData<Announcement>>

    suspend fun fetchAnnouncements(
        page: Int,
        perPage: Int,
        sortType: SortType = SortType.Priority,
        titleQuery: String = "",
        bodyQuery: String = "",
        authorIds: List<Int> = emptyList(),
        tagIds: List<Int> = emptyList(),
        updatedAfter: Instant? = null,
    ): Result<List<Announcement>, NetworkError>

    fun getAnnouncementsQuickResults(
        sortType: SortType,
        titleQuery: String = "",
        bodyQuery: String = "",
    ): Flow<List<Announcement>>

    fun getAnnouncementWithId(id: Int): Flow<Announcement?>

    suspend fun getAttachmentUrl(attachmentId: Int): String

    suspend fun syncAnnouncementWithId(id: Int): Result<Unit, NetworkError>

    suspend fun syncAnnouncementWithIds(ids: List<Int>): Result<Unit, NetworkError>

    suspend fun clearAnnouncementCache()
}
