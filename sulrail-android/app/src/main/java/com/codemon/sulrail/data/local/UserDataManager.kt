package com.codemon.sulrail.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserDataManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_KEY = stringPreferencesKey("key")
        private val MEMBER_ID_KEY = longPreferencesKey("member_id")
    }

    suspend fun saveKey(key: String) {
        dataStore.edit { it[KEY_KEY] = key }
    }

    fun getKey(): Flow<String?> {
        return dataStore.data.map { it[KEY_KEY] }
    }

    suspend fun clearKey() {
        dataStore.edit { it.remove(KEY_KEY) }
    }

    suspend fun saveMemberId(memberId: Long) {
        dataStore.edit { preferences ->
            preferences[MEMBER_ID_KEY] = memberId
        }
    }

    suspend fun getMemberId(): Long? {
        return dataStore.data.map { preferences ->
            preferences[MEMBER_ID_KEY]
        }.first()
    }

    fun getMemberIdFlow(): Flow<Long?> {
        return dataStore.data.map { preferences ->
            preferences[MEMBER_ID_KEY]
        }
    }

    suspend fun clearMemberId() {
        dataStore.edit { preferences ->
            preferences.remove(MEMBER_ID_KEY)
        }
    }
}