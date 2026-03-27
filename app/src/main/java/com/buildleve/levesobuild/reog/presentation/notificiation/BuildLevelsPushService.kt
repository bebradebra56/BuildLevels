package com.buildleve.levesobuild.reog.presentation.notificiation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.os.bundleOf
import com.buildleve.levesobuild.BuildLevelsActivity
import com.buildleve.levesobuild.R
import com.buildleve.levesobuild.reog.presentation.app.BuildLevelsApplication
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

private const val BUILD_LEVELS_CHANNEL_ID = "build_levels_notifications"
private const val BUILD_LEVELS_CHANNEL_NAME = "BuildLevels Notifications"
private const val BUILD_LEVELS_NOT_TAG = "BuildLevels"

class BuildLevelsPushService : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Обработка notification payload
        remoteMessage.notification?.let {
            if (remoteMessage.data.contains("url")) {
                buildLevelsShowNotification(it.title ?: BUILD_LEVELS_NOT_TAG, it.body ?: "", data = remoteMessage.data["url"])
            } else {
                buildLevelsShowNotification(it.title ?: BUILD_LEVELS_NOT_TAG, it.body ?: "", data = null)
            }
        }

        // Обработка data payload
        if (remoteMessage.data.isNotEmpty()) {
            buildLevelsHandleDataPayload(remoteMessage.data)
        }
    }

    private fun buildLevelsShowNotification(title: String, message: String, data: String?) {
        val buildLevelsNotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Создаем канал уведомлений для Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BUILD_LEVELS_CHANNEL_ID,
                BUILD_LEVELS_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            buildLevelsNotificationManager.createNotificationChannel(channel)
        }

        val buildLevelsIntent = Intent(this, BuildLevelsActivity::class.java).apply {
            putExtras(bundleOf(
                "url" to data
            ))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val buildLevelsPendingIntent = PendingIntent.getActivity(
            this,
            0,
            buildLevelsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val buildLevelsNotification = NotificationCompat.Builder(this, BUILD_LEVELS_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.build_levels_noti_ic)
            .setAutoCancel(true)
            .setContentIntent(buildLevelsPendingIntent)
            .build()

        buildLevelsNotificationManager.notify(System.currentTimeMillis().toInt(), buildLevelsNotification)
    }

    private fun buildLevelsHandleDataPayload(data: Map<String, String>) {
        data.forEach { (key, value) ->
            Log.d(BuildLevelsApplication.BUILD_LEVELS_MAIN_TAG, "Data key=$key value=$value")
        }
    }
}