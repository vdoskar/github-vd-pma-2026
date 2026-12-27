package com.example.a17lbctipovacka

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Systémové notifikace (podle wiki 010c). */
object Notifications {
    private const val CHANNEL = "rounds_channel"

    /** Kanál se musí vytvořit před první notifikací. Opakované volání nevadí. */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL,
            context.getString(R.string.notification_channel),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** @param tag nová notifikace se stejným označením nahradí předchozí */
    fun show(context: Context, tag: String, title: String, text: String) {
        // Bez povolení od uživatele notifikaci zobrazit nejde
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_puck)
            .setContentTitle(title)
            .setContentText(text)
            .build()
        NotificationManagerCompat.from(context).notify(tag, 0, notification)
    }
}
