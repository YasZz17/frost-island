package com.xynn.island
import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        val ex = sbn.notification.extras
        IslandState.title = ex.getString(Notification.EXTRA_TITLE) ?: sbn.packageName
        IslandState.text = ex.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        IslandState.expandedUntil = System.currentTimeMillis() + 5000
    }
}
