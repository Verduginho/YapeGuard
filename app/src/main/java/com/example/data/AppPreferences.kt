package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.yapeGuardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "yapeguard_pro_prefs"
)

class AppPreferences(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val SAVED_USER_JSON = stringPreferencesKey("saved_user_json")
        val SAVED_TIENDA_JSON = stringPreferencesKey("saved_tienda_json")
        val VOICE_SETTINGS_JSON = stringPreferencesKey("voice_settings_json")
        val VOICE_SETTINGS_BY_TIENDA_JSON = stringPreferencesKey("voice_settings_by_tienda_json")
        val PENDING_TTS_SYNC_TIENDA_ID = stringPreferencesKey("pending_tts_sync_tienda_id")
        val KEEP_ALIVE_SETTINGS_JSON = stringPreferencesKey("keep_alive_settings_json")
        val OFFLINE_QUEUE_JSON = stringPreferencesKey("offline_queue_json")
        val LAST_HEARTBEAT = stringPreferencesKey("last_heartbeat")
        val SERVICE_RUNNING = booleanPreferencesKey("service_running")
        val EXPECTED_AMOUNT_STR = stringPreferencesKey("expected_amount_str")
        val VOICE_RATE = floatPreferencesKey("voice_rate")
        val VOICE_VOL = intPreferencesKey("voice_vol")
    }

    val savedSessionFlow: Flow<Pair<UsuarioApp?, TiendaConfig?>> = context.yapeGuardDataStore.data.map { prefs ->
        val userStr = prefs[Keys.SAVED_USER_JSON]
        val tiendaStr = prefs[Keys.SAVED_TIENDA_JSON]
        val user = userStr?.let { runCatching { json.decodeFromString<UsuarioApp>(it) }.getOrNull() }
        val tienda = tiendaStr?.let { runCatching { json.decodeFromString<TiendaConfig>(it) }.getOrNull() }
        user to tienda
    }

    val voiceSettingsFlow: Flow<VoiceSettings> = context.yapeGuardDataStore.data.map { prefs ->
        val raw = prefs[Keys.VOICE_SETTINGS_JSON]
        raw?.let { runCatching { json.decodeFromString<VoiceSettings>(it) }.getOrNull() } ?: VoiceSettings()
    }

    val keepAliveSettingsFlow: Flow<KeepAliveSettings> = context.yapeGuardDataStore.data.map { prefs ->
        val raw = prefs[Keys.KEEP_ALIVE_SETTINGS_JSON]
        raw?.let { runCatching { json.decodeFromString<KeepAliveSettings>(it) }.getOrNull() } ?: KeepAliveSettings()
    }

    val offlineQueueFlow: Flow<List<PendingPaymentQueueItem>> = context.yapeGuardDataStore.data.map { prefs ->
        val raw = prefs[Keys.OFFLINE_QUEUE_JSON] ?: "[]"
        runCatching { json.decodeFromString<List<PendingPaymentQueueItem>>(raw) }.getOrElse { emptyList() }
    }

    val lastHeartbeatFlow: Flow<String> = context.yapeGuardDataStore.data.map { prefs ->
        prefs[Keys.LAST_HEARTBEAT] ?: "--:--:--"
    }

    val serviceRunningFlow: Flow<Boolean> = context.yapeGuardDataStore.data.map { prefs ->
        prefs[Keys.SERVICE_RUNNING] ?: false
    }

    suspend fun saveSession(usuario: UsuarioApp, tienda: TiendaConfig) {
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.SAVED_USER_JSON] = json.encodeToString(usuario)
            prefs[Keys.SAVED_TIENDA_JSON] = json.encodeToString(tienda)
        }
    }

    suspend fun updateSavedTienda(tienda: TiendaConfig) {
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.SAVED_TIENDA_JSON] = json.encodeToString(tienda)
        }
    }

    suspend fun clearSession() {
        context.yapeGuardDataStore.edit { prefs ->
            prefs.remove(Keys.SAVED_USER_JSON)
            prefs.remove(Keys.SAVED_TIENDA_JSON)
        }
    }

    suspend fun getSavedSessionOnce(): Pair<UsuarioApp?, TiendaConfig?> {
        return savedSessionFlow.first()
    }

    suspend fun saveVoiceSettings(settings: VoiceSettings) {
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.VOICE_SETTINGS_JSON] = json.encodeToString(settings)
        }
    }

    suspend fun getVoiceSettingsOnce(): VoiceSettings {
        return voiceSettingsFlow.first()
    }

    suspend fun saveVoiceSettingsForTienda(tiendaId: String, settings: VoiceSettings) {
        if (tiendaId.isBlank()) return
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.VOICE_SETTINGS_JSON] = json.encodeToString(settings)
            val currentMap = prefs[Keys.VOICE_SETTINGS_BY_TIENDA_JSON]?.let {
                runCatching { json.decodeFromString<Map<String, VoiceSettings>>(it) }.getOrNull()
            }?.toMutableMap() ?: mutableMapOf()
            currentMap[tiendaId] = settings
            prefs[Keys.VOICE_SETTINGS_BY_TIENDA_JSON] = json.encodeToString(currentMap)
        }
    }

    suspend fun getVoiceSettingsForTiendaOnce(tiendaId: String): VoiceSettings? {
        if (tiendaId.isBlank()) return null
        val prefs = context.yapeGuardDataStore.data.first()
        val rawMap = prefs[Keys.VOICE_SETTINGS_BY_TIENDA_JSON] ?: return null
        val map = runCatching { json.decodeFromString<Map<String, VoiceSettings>>(rawMap) }.getOrNull()
        return map?.get(tiendaId)
    }

    suspend fun setPendingTtsSyncTienda(tiendaId: String?) {
        context.yapeGuardDataStore.edit { prefs ->
            if (tiendaId.isNullOrBlank()) {
                prefs.remove(Keys.PENDING_TTS_SYNC_TIENDA_ID)
            } else {
                prefs[Keys.PENDING_TTS_SYNC_TIENDA_ID] = tiendaId
            }
        }
    }

    suspend fun getPendingTtsSyncTiendaOnce(): String? {
        return context.yapeGuardDataStore.data.first()[Keys.PENDING_TTS_SYNC_TIENDA_ID]
    }

    suspend fun saveKeepAliveSettings(settings: KeepAliveSettings) {
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.KEEP_ALIVE_SETTINGS_JSON] = json.encodeToString(settings)
        }
    }

    suspend fun getKeepAliveSettingsOnce(): KeepAliveSettings {
        return keepAliveSettingsFlow.first()
    }

    suspend fun enqueueOfflinePayment(item: PendingPaymentQueueItem) {
        context.yapeGuardDataStore.edit { prefs ->
            val current = prefs[Keys.OFFLINE_QUEUE_JSON]?.let {
                runCatching { json.decodeFromString<List<PendingPaymentQueueItem>>(it) }.getOrElse { emptyList() }
            } ?: emptyList()
            val updated = (current + item).takeLast(100)
            prefs[Keys.OFFLINE_QUEUE_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun removeOfflinePayment(localId: String) {
        context.yapeGuardDataStore.edit { prefs ->
            val current = prefs[Keys.OFFLINE_QUEUE_JSON]?.let {
                runCatching { json.decodeFromString<List<PendingPaymentQueueItem>>(it) }.getOrElse { emptyList() }
            } ?: emptyList()
            val updated = current.filterNot { it.localId == localId }
            prefs[Keys.OFFLINE_QUEUE_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun getOfflineQueueOnce(): List<PendingPaymentQueueItem> {
        return offlineQueueFlow.first()
    }

    suspend fun setLastHeartbeat(timeLabel: String) {
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.LAST_HEARTBEAT] = timeLabel
        }
    }

    suspend fun setServiceRunning(running: Boolean) {
        context.yapeGuardDataStore.edit { prefs ->
            prefs[Keys.SERVICE_RUNNING] = running
        }
    }
}
