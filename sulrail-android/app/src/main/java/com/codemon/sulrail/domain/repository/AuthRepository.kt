package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.TokenInfo

interface AuthRepository {
    suspend fun basicLogin(username: String, password: String): Result<TokenInfo>
    suspend fun reissueToken(): Result<TokenInfo>
    suspend fun signOut(): Result<Boolean>
    suspend fun validateToken(): Result<Boolean>
    suspend fun hasStoredTokens(): Boolean
}