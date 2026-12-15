package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ashika_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ACTIVE_PROFILE = stringPreferencesKey("active_profile")
        val ADMIN_PIN_HASH = stringPreferencesKey("admin_pin_hash")
        val LAN_SYNC_URL = stringPreferencesKey("lan_sync_url")
        val EPG_URL = stringPreferencesKey("epg_url")
        val EPG_LAST_UPDATED = longPreferencesKey("epg_last_updated")
        val IS_BANGLA_MODE = booleanPreferencesKey("is_bangla_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val activeProfileFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[Keys.ACTIVE_PROFILE] ?: DEFAULT_PROFILE }

    val hasAdminPinFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> !prefs[Keys.ADMIN_PIN_HASH].isNullOrBlank() }

    val lanSyncUrlFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[Keys.LAN_SYNC_URL] ?: "" }

    val epgUrlFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[Keys.EPG_URL] ?: "" }

    val epgLastUpdatedFlow: Flow<Long> = context.dataStore.data
        .map { prefs -> prefs[Keys.EPG_LAST_UPDATED] ?: 0L }

    val isBanglaModeFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs ->
            val savedCode = prefs[Keys.APP_LANGUAGE]
            if (savedCode != null) savedCode == AppLanguage.BANGLA.code
            else prefs[Keys.IS_BANGLA_MODE] ?: true
        }

    val appLanguageFlow: Flow<AppLanguage> = context.dataStore.data
        .map { prefs ->
            val savedCode = prefs[Keys.APP_LANGUAGE]
            if (savedCode != null) {
                AppLanguage.fromCode(savedCode)
            } else {
                val bn = prefs[Keys.IS_BANGLA_MODE] ?: true
                if (bn) AppLanguage.BANGLA else AppLanguage.ENGLISH
            }
        }

    suspend fun setActiveProfile(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE] = name
        }
    }

    suspend fun setLanSyncUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAN_SYNC_URL] = url.trim()
        }
    }

    suspend fun setEpgMetadata(url: String, updatedAt: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EPG_URL] = url.trim()
            prefs[Keys.EPG_LAST_UPDATED] = updatedAt
        }
    }

    suspend fun setBanglaMode(enabled: Boolean) {
        setAppLanguage(if (enabled) AppLanguage.BANGLA else AppLanguage.ENGLISH)
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
            prefs[Keys.IS_BANGLA_MODE] = (language == AppLanguage.BANGLA)
        }
    }

    suspend fun saveAdminPin(rawPin: String) {
        val hash = withContext(Dispatchers.Default) { AdminPinHasher.hash(rawPin) }
        context.dataStore.edit { prefs ->
            prefs[Keys.ADMIN_PIN_HASH] = hash
        }
    }

    suspend fun verifyAdminPin(rawPin: String): Boolean {
        val storedHash = context.dataStore.data.first()[Keys.ADMIN_PIN_HASH] ?: return false
        if (withContext(Dispatchers.Default) { AdminPinHasher.verify(rawPin, storedHash) }) return true

        // Upgrade existing unsalted SHA-256 PINs only after a successful legacy verification.
        val matchesLegacy = withContext(Dispatchers.Default) {
            AdminPinHasher.verifyLegacySha256(rawPin, storedHash)
        }
        if (!matchesLegacy) return false
        val upgradedHash = withContext(Dispatchers.Default) { AdminPinHasher.hash(rawPin) }
        context.dataStore.edit { prefs -> prefs[Keys.ADMIN_PIN_HASH] = upgradedHash }
        return true
    }

    companion object {
        const val DEFAULT_PROFILE = "Default"
    }
}
