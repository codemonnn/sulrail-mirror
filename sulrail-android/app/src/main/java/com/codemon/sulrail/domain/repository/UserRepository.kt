package com.codemon.sulrail.domain.repository

interface UserRepository {
    suspend fun isUsernameUnique(username: String, key: String): Boolean
    suspend fun isNicknameUnique(nickname: String): Boolean

    suspend fun signUp(
        username: String,
        password: String,
        nickname: String,
        phoneNumber: String
    ): Boolean

    suspend fun sendAuthCode(phone: String): Boolean
    suspend fun verifyAuthCode(
        phone: String,
        code: String,
        username: String,
        password: String
    ): Boolean
}
