package com.e22.locker.domain.api

import com.e22.locker.BuildConfig
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.domain.service.AuthService
import com.e22.locker.domain.service.NtpService
import com.e22.locker.domain.service.TokenRefreshService
import com.e22.locker.domain.service.UrlPayService
import com.e22.locker.domain.service.apk.ApkUpdateService
import com.e22.locker.domain.service.credit.CreditService
import com.e22.locker.domain.service.device_status.DeviceStatusService
import com.e22.locker.domain.service.enable.EnableService
import com.e22.locker.domain.service.payments.OxxoPayService
import com.e22.locker.domain.service.payments.PaymentsService
import com.e22.locker.domain.service.stripe.StripeService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class BaseUrl

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class SavedToken

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class NtpUrl


    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        apiResponseInterceptor: ApiResponseInterceptor,
        loggingInterceptor: LoggingInterceptor,
        @TimeoutModule.ConnectTimeout connectTimeout: Long = 20L,
        @TimeoutModule.ReadTimeout readTimeout: Long = 60L,
        @TimeoutModule.WriteTimeout writeTimeout: Long = 60L
    ): OkHttpClient {


        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(apiResponseInterceptor)
            .connectTimeout(connectTimeout, TimeUnit.SECONDS)  // Usamos el timeout si lo pasas
            .readTimeout(readTimeout, TimeUnit.SECONDS)  // Usamos el timeout si lo pasas
            .writeTimeout(writeTimeout, TimeUnit.SECONDS)  // Usamos el timeout si lo pasas
            .apply {
                if (BuildConfig.DEBUG) {
                    protocols(listOf(okhttp3.Protocol.HTTP_1_1))
                }
            }
            .build()

    }

    @Provides
    @BaseUrl
    fun provideBaseUrl(): String =
        BuildConfig.BASE_URL

    @Provides
    @NtpUrl
    fun provideNtpUrl(): String =
        BuildConfig.NTP_URL

    @Provides
    @SavedToken
    fun provideSavedToken(): Flow<String> {
        return flow {
            emit(SharedPreferencesManager.getTokenApi())
        }
    }


    @Provides
    @Singleton
    fun provideRetrofit(@BaseUrl baseUrl: String, okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideNtpService(@NtpUrl ntpUrl: String): NtpService {
        return NtpService(ntpUrl)
    }

    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    @Provides
    fun provideUrlPayService(retrofit: Retrofit): UrlPayService {
        return retrofit.create(UrlPayService::class.java)
    }

    @Provides
    @Singleton
    fun provideRefreshTokenService(
        @BaseUrl baseUrl: String,
        @TimeoutModule.ConnectTimeout connectTimeout: Long,
        @TimeoutModule.ReadTimeout readTimeout: Long,
        @TimeoutModule.WriteTimeout writeTimeout: Long,
        authInterceptor: AuthInterceptor,
        apiResponseInterceptor: ApiResponseInterceptor,
        loggingInterceptor: LoggingInterceptor,
    ): TokenRefreshService {

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(apiResponseInterceptor)
            .connectTimeout(connectTimeout, TimeUnit.SECONDS)
            .readTimeout(readTimeout, TimeUnit.SECONDS)
            .writeTimeout(writeTimeout, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(TokenRefreshService::class.java)
    }

    @Provides
    fun providePaymentsService(retrofit: Retrofit): PaymentsService {
        return retrofit.create(PaymentsService::class.java)
    }

    @Provides
    fun provideDevoceStatusService(retrofit: Retrofit) : DeviceStatusService {
        return retrofit.create(DeviceStatusService::class.java)
    }

    @Provides
    fun provideCreditService(retrofit: Retrofit): CreditService {
        return retrofit.create(CreditService::class.java)
    }

    @Provides
    fun provideApkUpdateService(retrofit: Retrofit): ApkUpdateService {
        return retrofit.create(ApkUpdateService::class.java)
    }

    @Provides
    fun provideStripeService(retrofit: Retrofit): StripeService {
        return retrofit.create(StripeService::class.java)
    }

    @Provides
    fun provideEnableService(retrofit: Retrofit): EnableService {
        return retrofit.create(EnableService::class.java)
    }

    @Provides
    fun provideOxxoPayService(retrofit: Retrofit): OxxoPayService {
        return retrofit.create(OxxoPayService::class.java)
    }

}