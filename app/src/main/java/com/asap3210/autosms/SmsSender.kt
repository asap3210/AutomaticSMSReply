package com.asap3210.autosms

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Envía el SMS directamente con SmsManager (sin abrir ninguna app ni tocar la pantalla). */
object SmsSender {
    private const val CHANNEL_ID = "envios"

    fun send(context: Context, name: String, number: String, text: String) {
        val store = Store(context)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            store.log("$name: falta el permiso de enviar SMS, aviso para enviar a mano")
            notifyManualSend(context, name, number, text)
            return
        }

        val smsManager: SmsManager =
            if (Build.VERSION.SDK_INT >= 31) context.getSystemService(SmsManager::class.java)
            else @Suppress("DEPRECATION") SmsManager.getDefault()

        try {
            val parts = smsManager.divideMessage(text)
            val requestCode = (System.currentTimeMillis() and 0x7fffffff).toInt()
            val sentIntents = ArrayList(parts.indices.map { i ->
                PendingIntent.getBroadcast(
                    context,
                    requestCode + i,
                    Intent(context, SmsSentReceiver::class.java)
                        .putExtra(SmsSentReceiver.EXTRA_NAME, name)
                        .putExtra(SmsSentReceiver.EXTRA_NUMBER, number)
                        .putExtra(SmsSentReceiver.EXTRA_TEXT, text)
                        .putExtra(SmsSentReceiver.EXTRA_PART, i)
                        .putExtra(SmsSentReceiver.EXTRA_PARTS, parts.size),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT,
                )
            })
            if (parts.size == 1) {
                smsManager.sendTextMessage(number, null, text, sentIntents[0], null)
            } else {
                smsManager.sendMultipartTextMessage(number, null, parts, sentIntents, null)
            }
            store.log("$name: SMS entregado al operador para enviar (${parts.size} parte/s)")
        } catch (e: Exception) {
            store.log("$name: error al enviar el SMS (${e.message}), aviso para enviar a mano")
            notifyManualSend(context, name, number, text)
        }
    }

    /** Plan B: notificación que, al tocarla, abre la app de mensajes con el SMS ya escrito. */
    fun notifyManualSend(context: Context, name: String, number: String, text: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "SMS por enviar", NotificationManager.IMPORTANCE_HIGH)
        )
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(number)}")).apply {
            putExtra("sms_body", text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val pending = PendingIntent.getActivity(
            context,
            number.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_action_email)
            .setContentTitle("Toca para enviar el SMS a $name")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(number.hashCode(), notification)
    }
}
