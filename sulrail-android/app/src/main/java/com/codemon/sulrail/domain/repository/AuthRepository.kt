package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.data.remote.dto.TokenInfo

interface AuthRepository {
    suspend fun basicLogin(username: String, password: String): Result<TokenInfo>
    suspend fun oauthLogin(type: String): Result<TokenInfo>
    suspend fun reissueToken(): Result<TokenInfo>
    suspend fun signOut(): Result<Boolean>
}