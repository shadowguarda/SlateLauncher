package com.slate.launcher.services

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.slate.launcher.core.model.NotificationBadge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Optional NotificationListenerService providing live badge counts and inline previews.
 */
class SlateNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshActiveNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshActiveNotifications()
    }

    private fun refreshActiveNotifications() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val grouped = HashMap<String, MutableList<StatusBarNotification>>()
        for (sbn in active) {
            if (sbn.isOngoing) continue
            grouped.getOrPut(sbn.packageName) { mutableListOf() }.add(sbn)
        }

        val badges = grouped.mapValues { (pkg, list) ->
            val latest = list.maxByOrNull { it.postTime }
            val extras = latest?.notification?.extras
            NotificationBadge(
                packageName = pkg,
                count = list.size,
                latestTitle = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
                latestText = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
                timestamp = latest?.postTime ?: 0L,
            )
        }
        _badges.value = badges
    }

    companion object {
        private val _badges = MutableStateFlow<Map<String, NotificationBadge>>(emptyMap())
        val badges: StateFlow<Map<String, NotificationBadge>> = _badges.asStateFlow()
    }
}
