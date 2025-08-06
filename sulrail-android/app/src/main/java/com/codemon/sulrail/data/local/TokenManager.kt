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
class TokenManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val KEY_KEY = stringPreferencesKey("key")
        private val MEMBER_ID_KEY = longPreferencesKey("member_id")
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    suspend fun saveKey(key: String) {
        dataStore.edit { it[KEY_KEY] = key }
    }

    fun getAccessToken(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[ACCESS_TOKEN_KEY]
        }
    }

    fun getRefreshToken(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[REFRESH_TOKEN_KEY]
        }
    }

    fun getKey(): Flow<String?> {
        return dataStore.data.map { it[KEY_KEY] }
    }

    suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(KEY_KEY)
            preferences.remove(MEMBER_ID_KEY)
        }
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

    suspend fun hasTokens(): Boolean {
        val preferences = dataStore.data.first()
        val accessToken = preferences[ACCESS_TOKEN_KEY]
        val refreshToken = preferences[REFRESH_TOKEN_KEY]
        return !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()
    }

    suspend fun getAccessTokenValue(): String? {
        return dataStore.data.first()[ACCESS_TOKEN_KEY]
    }

    suspend fun getRefreshTokenValue(): String? {
        return dataStore.data.first()[REFRESH_TOKEN_KEY]
    }
}