package com.kastik.apps.core.domain.service

import com.kastik.apps.core.model.sync.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow

class FakeWorkScheduler : WorkScheduler {

    override val startupSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val subscribeToTagsSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val announcementSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val bookmarksSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val announcementAlertsSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)

    val scheduledSubscribeToTagsIds = mutableListOf<List<Int>>()
    val scheduledAnnouncementSyncIds = mutableListOf<Int>()
    val scheduledAnnouncementAlertIntervals = mutableListOf<Int>()

    var startupSyncScheduledCount = 0
        private set

    var bookmarksSyncScheduledCount = 0
        private set

    val cancelledWork = mutableListOf<String>()

    override fun scheduleStartupSync() {
        startupSyncScheduledCount++
    }

    override fun scheduleSubscribeToTags(ids: List<Int>) {
        scheduledSubscribeToTagsIds += ids
    }

    override fun scheduleAnnouncementSync(announcementId: Int) {
        scheduledAnnouncementSyncIds += announcementId
    }

    override fun scheduleBookmarksSync() {
        bookmarksSyncScheduledCount++
    }

    override fun scheduleAnnouncementAlerts(intervalMinutes: Int) {
        scheduledAnnouncementAlertIntervals += intervalMinutes
    }

    override fun cancelStartupSync() {
        cancelledWork += "startupSync"
    }

    override fun cancelSubscribeToTags() {
        cancelledWork += "subscribeToTags"
    }

    override fun cancelAnnouncementSync() {
        cancelledWork += "announcementSync"
    }

    override fun cancelBookmarksSync() {
        cancelledWork += "bookmarksSync"
    }

    override fun cancelAnnouncementAlerts() {
        cancelledWork += "announcementAlerts"
    }
}
