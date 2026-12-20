package com.asap3210.autosms

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WatchedContact(val name: String, val number: String, val messageIndex: Int)

enum class TriggerMode { RINGS, SECONDS }

/** Todos los ajustes y el estado de la app, guardados en SharedPreferences. */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("auto_sms", Context.MODE_PRIVATE)

    // ---- Ajustes ----

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", true)
        set(v) = prefs.edit().putBoolean("enabled", v).apply()

    var triggerMode: TriggerMode
        get() = TriggerMode.valueOf(prefs.getString("trigger_mode", TriggerMode.RINGS.name)!!)
        set(v) = prefs.edit().putString("trigger_mode", v.name).apply()

    var rings: Int
        get() = prefs.getInt("rings", 2)
        set(v) = prefs.edit().putInt("rings", v).apply()

    var secondsPerRing: Int
        get() = prefs.getInt("seconds_per_ring", 5)
        set(v) = prefs.edit().putInt("seconds_per_ring", v).apply()

    var seconds: Int
        get() = prefs.getInt("seconds", 10)
        set(v) = prefs.edit().putInt("seconds", v).apply()

    /** Segundos que tiene que sonar la llamada sin contestar para enviar el mensaje. */
    val thresholdSeconds: Int
        get() = when (triggerMode) {
            TriggerMode.RINGS -> rings * secondsPerRing
            TriggerMode.SECONDS -> seconds
        }

    var messages: List<String>
        get() {
            val raw = prefs.getString("messages", null) ?: return DEFAULT_MESSAGES
            val arr = JSONArray(raw)
            return List(arr.length()) { arr.getString(it) }
        }
        set(v) = prefs.edit().putString("messages", JSONArray(v).toString()).apply()

    var contacts: List<WatchedContact>
        get() {
            val arr = JSONArray(prefs.getString("contacts", "[]"))
            return List(arr.length()) {
                val o = arr.getJSONObject(it)
                WatchedContact(o.getString("name"), o.getString("number"), o.optInt("message", 0))
            }
        }
        set(v) {
            val arr = JSONArray()
            v.forEach {
                arr.put(JSONObject().put("name", it.name).put("number", it.number).put("message", it.messageIndex))
            }
            prefs.edit().putString("contacts", arr.toString()).apply()
        }

    fun messageFor(contact: WatchedContact): String {
        val list = messages
        if (list.isEmpty()) return DEFAULT_MESSAGES.first()
        return list[contact.messageIndex.coerceIn(0, list.size - 1)]
    }

    // ---- Estado de la llamada en curso ----

    var lastCallState: String
        get() = prefs.getString("call_state", "IDLE")!!
        set(v) = prefs.edit().putString("call_state", v).commit().let { }

    var ringStart: Long
        get() = prefs.getLong("ring_start", 0L)
        set(v) = prefs.edit().putLong("ring_start", v).commit().let { }

    var ringNumber: String?
        get() = prefs.getString("ring_number", null)
        set(v) = prefs.edit().putString("ring_number", v).commit().let { }

    var answered: Boolean
        get() = prefs.getBoolean("answered", false)
        set(v) = prefs.edit().putBoolean("answered", v).commit().let { }

    // ---- Registro ----

    val logLines: List<String>
        get() {
            val arr = JSONArray(prefs.getString("log", "[]"))
            return List(arr.length()) { arr.getString(it) }
        }

    @Synchronized
    fun log(line: String) {
        val stamp = SimpleDateFormat("dd/MM HH:mm:ss", Locale("es", "ES")).format(Date())
        val lines = (listOf("$stamp  $line") + logLines).take(50)
        prefs.edit().putString("log", JSONArray(lines).toString()).apply()
    }

    fun clearLog() = prefs.edit().remove("log").apply()

    companion object {
        val DEFAULT_MESSAGES = listOf(
            "Hola, en estos momentos no te puedo contestar. Cuando pueda te llamo. Un beso. (Mensaje automático)",
            "Hola, en estos momentos no te puedo contestar. Cuando pueda te llamo. Gracias. (Mensaje automático)",
            "Mensaje automático: no he podido contestar tu llamada. Te respondo en cuanto pueda.",
            "Mensaje automático: ahora mismo estoy ocupado. Te llamo en cuanto pueda.",
            "Mensaje automático: estoy conduciendo. Te devuelvo la llamada cuando pueda.",
            "Mensaje automático: estoy en una reunión. Te contesto en cuanto termine.",
        )
    }
}
