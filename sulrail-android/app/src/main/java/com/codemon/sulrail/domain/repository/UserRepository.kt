package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.data.remote.dto.SignUpRequest
import com.codemon.sulrail.domain.entity.member.MemberInfo

interface UserRepository {
    suspend fun isUsernameUnique(username: String, key: String): Boolean
    suspend fun isNicknameUnique(nickname: String): Boolean

    suspend fun signUp(request: SignUpRequest, key: String): Boolean

    suspend fun sendAuthCode(phone: String): Boolean
    suspend fun verifyAuthCode(
        phone: String,
        code: String,
        username: String,
        password: String
    ): Boolean

    suspend fun registerFcmToken(token: String): Result<Unit>
    suspend fun getUserInfo(userId: Long): Result<MemberInfo>
}
