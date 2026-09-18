package com.kastik.apps.core.work.scheduler

import com.kastik.apps.core.domain.service.WorkScheduler
import com.kastik.apps.core.model.sync.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeWorkScheduler : WorkScheduler {

    private val _startupSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val startupSyncStatus: Flow<SyncStatus> = _startupSyncStatus.asStateFlow()

    private val _subscribeToTagsSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val subscribeToTagsSyncStatus: Flow<SyncStatus> = _subscribeToTagsSyncStatus.asStateFlow()

    private val _announcementSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val announcementSyncStatus: Flow<SyncStatus> = _announcementSyncStatus.asStateFlow()

    private val _announcementAlertsSyncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val announcementAlertsSyncStatus: Flow<SyncStatus> = _announcementAlertsSyncStatus.asStateFlow()

    fun setStartupSyncStatus(status: SyncStatus) {
        _startupSyncStatus.value = status
    }

    fun setSubscribeToTagsSyncStatus(status: SyncStatus) {
        _subscribeToTagsSyncStatus.value = status
    }

    fun setAnnouncementSyncStatus(status: SyncStatus) {
        _announcementSyncStatus.value = status
    }

    fun setAnnouncementAlertsSyncStatus(status: SyncStatus) {
        _announcementAlertsSyncStatus.value = status
    }

    // Overrides: We simulate the enqueueing and canceling behavior by updating the flows directly.

    override fun scheduleStartupSync() {
        _startupSyncStatus.value = SyncStatus.Enqueued
    }

    override fun scheduleSubscribeToTags(ids: List<Int>) {
        _subscribeToTagsSyncStatus.value = SyncStatus.Enqueued
    }

    override fun scheduleAnnouncementSync(announcementId: Int) {
        _announcementSyncStatus.value = SyncStatus.Enqueued
    }

    override fun scheduleAnnouncementAlerts(intervalMinutes: Int) {
        _announcementAlertsSyncStatus.value = SyncStatus.Enqueued
    }

    override fun cancelStartupSync() {
        _startupSyncStatus.value = SyncStatus.Idle
    }

    override fun cancelSubscribeToTags() {
        _subscribeToTagsSyncStatus.value = SyncStatus.Idle
    }

    override fun cancelAnnouncementSync() {
        _announcementSyncStatus.value = SyncStatus.Idle
    }

    override fun cancelAnnouncementAlerts() {
        _announcementAlertsSyncStatus.value = SyncStatus.Idle
    }
}