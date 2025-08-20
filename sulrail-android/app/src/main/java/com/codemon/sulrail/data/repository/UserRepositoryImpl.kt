package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.remote.api.UserApi
import com.codemon.sulrail.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.codemon.sulrail.data.remote.dto.SendCodeRequest
import com.codemon.sulrail.data.remote.dto.VerifyCodeRequest
import com.codemon.sulrail.data.remote.dto.SignUpRequest

import javax.inject.Inject

import android.util.Log
import com.codemon.sulrail.data.mapper.ScheduleMapper.toEntity
import com.codemon.sulrail.data.remote.dto.member.request.FcmTokenRequestDTO
import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.domain.entity.member.MemberInfo
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody.Companion.asRequestBody

class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {

    override suspend fun isUsernameUnique(username: String, key: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userApi.checkUsernameUnique(username, key)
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
                val response = userApi.checkNicknameUnique(nickname)
                response.isSuccessful && response.body()?.isUnique == true
            } catch (e: Exception) {
                false // 예외 발생 시 중복된 것으로 간주
            }
        }
    }

    override suspend fun signUp(request: SignUpRequest, key: String): Boolean {
        return try {
            val username = request.username.toRequestBody("text/plain".toMediaTypeOrNull())
            val password = request.password.toRequestBody("text/plain".toMediaTypeOrNull())
            val nickname = request.nickname.toRequestBody("text/plain".toMediaTypeOrNull())
            val name = request.name.toRequestBody("text/plain".toMediaTypeOrNull())
            val phone = request.phone.toRequestBody("text/plain".toMediaTypeOrNull())
            val gender = request.gender.toRequestBody("text/plain".toMediaTypeOrNull())
            val birthDate = request.birthDate.toRequestBody("text/plain".toMediaTypeOrNull())
            val introduction = request.introduction
                ?.toRequestBody("text/plain".toMediaTypeOrNull())
            val mbti = request.mbti
                ?.toRequestBody("text/plain".toMediaTypeOrNull())
            val keyBody = key.toRequestBody("text/plain".toMediaTypeOrNull())
            val profilePart: MultipartBody.Part? = request.profile?.let { file ->
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("profile", file.name, requestFile)
            }
            val response = userApi.signUp(
                username = username,
                password = password,
                nickname = nickname,
                name = name,
                phone = phone,
                gender = gender,
                birthDate = birthDate,
                introduction = introduction,
                mbti = mbti,
                profile = profilePart,
                key = keyBody
            )
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("SignUp", "SignUp error: ${e.message}", e)
            false
        }
    }

    override suspend fun sendAuthCode(phone: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = userApi.sendAuthCode(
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
        Log.d("VerifyDebug", "username=$username, phone=$phone, password=$password, code=$code")

        return withContext(Dispatchers.IO) {
            try {
                val response = userApi.verifyAuthCode(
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

    override suspend fun registerFcmToken(token: String): Result<Unit> {
        return try {
            Log.d("UserRepositoryImpl", "FCM 토큰 서버 전송 시작")
            Log.d("UserRepositoryImpl", "전송할 토큰: ${token.take(20)}...${token.takeLast(10)}")
            
            val response = userApi.registerFcmToken(FcmTokenRequestDTO(token))
            
            Log.d("UserRepositoryImpl", "서버 응답 수신: success=${response.success}")
            
            if (response.success) {
                Log.d("UserRepositoryImpl", "✅ FCM 토큰 서버 등록 성공!")
                Result.success(Unit)
            } else {
                Log.e("UserRepositoryImpl", "❌ FCM 토큰 서버 등록 실패: success=false")
                Result.failure(Exception("FCM 토큰을 등록하는 데 실패했습니다."))
            }
        } catch (e: Exception) {
            Log.e("UserRepositoryImpl", "❌ FCM 토큰 전송 중 예외 발생", e)
            Result.failure(Exception("FCM 토큰을 등록하는 중 오류가 발생했습니다: ${e.message}"))
        }
    }

    override suspend fun getUserInfo(userId: Long): Result<MemberInfo> {
        return try{
            val response = userApi.getUserInfo(userId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.toEntity())
            } else {
                Result.failure(Exception("사용자 정보를 가져올 수 없습니다."))
            }
        } catch (e: Exception){
            Result.failure(e)
        }
    }

}
