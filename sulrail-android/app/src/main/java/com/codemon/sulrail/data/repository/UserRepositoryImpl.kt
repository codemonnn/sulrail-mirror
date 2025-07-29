package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.remote.api.UserService
import com.codemon.sulrail.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.codemon.sulrail.data.remote.api.SendCodeRequest
import com.codemon.sulrail.data.remote.api.VerifyCodeRequest

import javax.inject.Inject

import android.util.Log

class UserRepositoryImpl @Inject constructor(
    private val userService: UserService
) : UserRepository {

    override suspend fun isUsernameUnique(username: String, key: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userService.checkUsernameUnique(username, key)
                val body=response.body()

                Log.d("UsernameCheck", "username=$username, key=$key")
                Log.d("UsernameCheck", "isSuccessful=${response.isSuccessful}")
                Log.d("UsernameCheck", "responseBody=$body")

                response.isSuccessful && response.body()?.isUnique == true

            } catch (e: Exception) {
                Log.e("UsernameCheck", "Exception: ${e.message}", e)
                false // 예외 발생 시 중복된 것으로 간주
            }
        }
    }

    override suspend fun isNicknameUnique(nickname: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userService.checkNicknameUnique(nickname)
                response.isSuccessful && response.body()?.isUnique == true
            } catch (e: Exception) {
                false // 예외 발생 시 중복된 것으로 간주
            }
        }
    }

    override suspend fun signUp(
        username: String,
        password: String,
        nickname: String,
        phoneNumber: String
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userService.signUp(
                    com.codemon.sulrail.data.remote.api.SignUpRequest(
                        username = username,
                        password = password,
                        nickname = nickname,
                        phoneNumber = phoneNumber
                    )
                )
                response.isSuccessful
            } catch (e: Exception) {
                false
            }
        }
    }

    override suspend fun sendAuthCode(phone: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userService.sendAuthCode(
                    SendCodeRequest(phone = phone)
                )
                response.isSuccessful && response.body()?.isSent == true
            } catch (e: Exception) {
                false
            }
        }
    }

    override suspend fun verifyAuthCode(
        phone: String,
        code: String,
        username: String,
        password: String
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userService.verifyAuthCode(
                    VerifyCodeRequest(
                        phone = phone,
                        code = code,
                        username = username,
                        password = password
                    )
                )
                response.isSuccessful && response.body()?.success == true
            } catch (e: Exception) {
                false
            }
        }
    }

}
