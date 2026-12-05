package com.kastik.apps.core.domain.repository

import com.kastik.apps.core.model.aboard.Tag
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTagsRepository : TagsRepository {

    override val announcementTags = MutableStateFlow<List<Tag>>(emptyList())
    override val subscribedTags = MutableStateFlow<List<Tag>>(emptyList())
    override val subscribableTags = MutableStateFlow<List<Tag>>(emptyList())

    var syncResult: Result<Unit, NetworkError> = Result.Success(Unit)
    var subscribeResult: Result<Unit, NetworkError> = Result.Success(Unit)

    val subscribedTagIds = mutableListOf<List<Int>>()

    var syncAnnouncementTagsCalls = 0
        private set

    var syncSubscribedTagsCalls = 0
        private set

    var syncSubscribableTagsCalls = 0
        private set

    override suspend fun syncAnnouncementTags(): Result<Unit, NetworkError> {
        syncAnnouncementTagsCalls++
        return syncResult
    }

    override suspend fun syncSubscribedTags(): Result<Unit, NetworkError> {
        syncSubscribedTagsCalls++
        return syncResult
    }

    override suspend fun syncSubscribableTags(): Result<Unit, NetworkError> {
        syncSubscribableTagsCalls++
        return syncResult
    }

    override suspend fun subscribeToTags(tagIds: List<Int>): Result<Unit, NetworkError> {
        subscribedTagIds += tagIds
        return subscribeResult
    }
}
