package com.asap3210.autosms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager

/** Recibe el resultado del envío de cada parte del SMS y lo apunta en el registro. */
class SmsSentReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val store = Store(context)
        val name = intent.getStringExtra(EXTRA_NAME) ?: "?"
        val part = intent.getIntExtra(EXTRA_PART, 0)
        val parts = intent.getIntExtra(EXTRA_PARTS, 1)
        val label = if (parts > 1) " (parte ${part + 1} de $parts)" else ""

        if (resultCode == Activity.RESULT_OK) {
            store.log("$name: SMS enviado ✅$label")
            return
        }
        val reason = when (resultCode) {
            SmsManager.RESULT_ERROR_NO_SERVICE -> "sin cobertura"
            SmsManager.RESULT_ERROR_RADIO_OFF -> "radio apagada o modo avión"
            SmsManager.RESULT_ERROR_NULL_PDU -> "error interno"
            SmsManager.RESULT_ERROR_GENERIC_FAILURE -> "fallo general (¿saldo o SIM?)"
            else -> "código $resultCode"
        }
        store.log("$name: el SMS no se pudo enviar ❌$label: $reason")
        // Solo se avisa una vez por mensaje, aunque falle en varias partes.
        if (part == 0) {
            SmsSender.notifyManualSend(
                context,
                name,
                intent.getStringExtra(EXTRA_NUMBER) ?: return,
                intent.getStringExtra(EXTRA_TEXT) ?: return,
            )
        }
    }

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_NUMBER = "number"
        const val EXTRA_TEXT = "text"
        const val EXTRA_PART = "part"
        const val EXTRA_PARTS = "parts"
    }
}
