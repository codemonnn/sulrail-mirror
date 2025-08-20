package com.codemon.sulrail.di

import com.codemon.sulrail.data.auth.AuthTokenManager
import com.codemon.sulrail.data.auth.AuthEventManager
import com.codemon.sulrail.data.auth.TokenAuthenticator
import com.codemon.sulrail.data.remote.api.AuthApi
import com.codemon.sulrail.data.remote.api.MateApi
import com.codemon.sulrail.data.remote.api.PlaceApi
import com.codemon.sulrail.data.remote.api.UserApi
import com.codemon.sulrail.data.remote.api.ScheduleApi
import com.codemon.sulrail.data.remote.api.ChatApi
import com.codemon.sulrail.data.remote.api.RegionApi
import com.codemon.sulrail.data.remote.api.TrainApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Authenticator
import okhttp3.CookieJar
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

// Qualifier annotations
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Auth 전용 클라이언트 (토큰 갱신용, Authenticator 없음)
    @Provides
    @Singleton
    @AuthClient
    fun provideAuthOkHttpClient(cookieJar: CookieJar): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .cookieJar(cookieJar)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // 일반 API 클라이언트 (Authenticator 포함)
    @Provides
    @Singleton
    @ApiClient
    fun provideApiOkHttpClient(
        cookieJar: CookieJar,
        authenticator: Authenticator
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .cookieJar(cookieJar)
            .authenticator(authenticator)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)  // AI 요청은 더 긴 타임아웃 필요
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        @AuthClient authClient: OkHttpClient,
        authTokenManager: AuthTokenManager,
        authEventManager: AuthEventManager
    ): Authenticator {
        // Auth 전용 Retrofit과 AuthApi 생성
        val authRetrofit = Retrofit.Builder()
            .baseUrl("https://i13d105.p.ssafy.io/")
            .client(authClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        val authApi = authRetrofit.create(AuthApi::class.java)
        
        return TokenAuthenticator(authApi, authTokenManager, authEventManager)
    }

    @Provides
    @Singleton
    fun provideRetrofit(@ApiClient okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://i13d105.p.ssafy.io/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMateApi(retrofit: Retrofit): MateApi {
        return retrofit.create(MateApi::class.java)
    }

    @Provides
    @Singleton
    fun provideScheduleApi(retrofit: Retrofit): ScheduleApi {
        return retrofit.create(ScheduleApi::class.java)
    }

    @Provides
    @Singleton
    fun provideChatApi(retrofit: Retrofit): ChatApi {
        return retrofit.create(ChatApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlaceApi(retrofit: Retrofit): PlaceApi {
        return retrofit.create(PlaceApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTrainApi(retrofit: Retrofit): TrainApi {
        return retrofit.create(TrainApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRegionApi(retrofit: Retrofit): RegionApi {
        return retrofit.create(RegionApi::class.java)
    }
}