package com.nitte.radio.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nitte.radio.Config
import com.nitte.radio.data.model.StreamQuality
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Config.PREFS_NAME)

data class NotificationSettings(
    val goingLiveAlerts: Boolean = true,
    val newEpisodes: Boolean = true,
    val dailyPlaylistReminder: Boolean = true,
    val festPlacementUpdates: Boolean = true
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val KEY_STREAM_QUALITY = stringPreferencesKey("stream_quality")
        val KEY_WIFI_ONLY_DOWNLOADS = booleanPreferencesKey("wifi_only_downloads")
        val KEY_NOTIF_GOING_LIVE = booleanPreferencesKey("notif_going_live")
        val KEY_NOTIF_NEW_EPISODES = booleanPreferencesKey("notif_new_episodes")
        val KEY_NOTIF_PLAYLIST = booleanPreferencesKey("notif_playlist")
        val KEY_NOTIF_FEST = booleanPreferencesKey("notif_fest")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_BRANCH = stringPreferencesKey("user_branch")
    }

    val streamQualityFlow: Flow<StreamQuality> = dataStore.data.map { prefs ->
        StreamQuality.fromName(prefs[KEY_STREAM_QUALITY])
    }

    suspend fun setStreamQuality(quality: StreamQuality) {
        dataStore.edit { prefs ->
            prefs[KEY_STREAM_QUALITY] = quality.name
        }
    }

    val wifiOnlyDownloadsFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_WIFI_ONLY_DOWNLOADS] ?: true
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_WIFI_ONLY_DOWNLOADS] = enabled
        }
    }

    val notificationSettingsFlow: Flow<NotificationSettings> = dataStore.data.map { prefs ->
        NotificationSettings(
            goingLiveAlerts = prefs[KEY_NOTIF_GOING_LIVE] ?: true,
            newEpisodes = prefs[KEY_NOTIF_NEW_EPISODES] ?: true,
            dailyPlaylistReminder = prefs[KEY_NOTIF_PLAYLIST] ?: true,
            festPlacementUpdates = prefs[KEY_NOTIF_FEST] ?: true
        )
    }

    suspend fun updateNotificationSetting(key: String, enabled: Boolean) {
        dataStore.edit { prefs ->
            when (key) {
                "going_live" -> prefs[KEY_NOTIF_GOING_LIVE] = enabled
                "new_episodes" -> prefs[KEY_NOTIF_NEW_EPISODES] = enabled
                "playlist" -> prefs[KEY_NOTIF_PLAYLIST] = enabled
                "fest" -> prefs[KEY_NOTIF_FEST] = enabled
            }
        }
    }

    val userNameFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_NAME] ?: "Rohan Shetty"
    }

    val userBranchFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_BRANCH] ?: "3rd-year CSE  ·  Day scholar"
    }

    suspend fun updateUserProfile(name: String, branch: String) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
            prefs[KEY_USER_BRANCH] = branch
        }
    }

    fun getResumePosition(episodeId: String): Flow<Long> {
        val key = longPreferencesKey("resume_pos_$episodeId")
        return dataStore.data.map { prefs -> prefs[key] ?: 0L }
    }

    suspend fun saveResumePosition(episodeId: String, positionMs: Long) {
        val key = longPreferencesKey("resume_pos_$episodeId")
        dataStore.edit { prefs ->
            prefs[key] = positionMs
        }
    }
}
