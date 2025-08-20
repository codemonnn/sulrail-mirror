package com.codemon.sulrail.domain.repository

interface AuthRepository {
    suspend fun basicLogin(username: String, password: String): Result<Long>
    suspend fun reissueToken(): Result<Unit>
    suspend fun signOut(): Result<Unit>
}