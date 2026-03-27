package com.e22.locker.domain

import android.app.Application
import android.content.Context
import com.e22.locker.apputils.notification.NotificationSender
import com.e22.locker.components.extra.JwtManager
import com.e22.locker.components.extra.SharedPreferencesManager
import com.e22.locker.data.repo.DeviceImeiRepositoryImpl
import com.e22.locker.domain.repo.DeviceImeiRepository
import com.e22.locker.domain.repo.DeviceStatusRepository
import com.e22.locker.domain.service.AuthService
import com.e22.locker.domain.service.TokenRefreshService
import com.e22.locker.domain.service.credit.CreditService
import com.e22.locker.domain.service.device_status.DeviceStatusService
import com.e22.locker.domain.service.enable.EnableService
import com.e22.locker.domain.usecase.analytics.AnalyticsUseCase
import com.e22.locker.domain.usecase.apk.ApkUpdateUseCase
import com.e22.locker.domain.usecase.apk.ApkUpdateUseCaseImpl
import com.e22.locker.domain.usecase.auth.CreatePasswordUseCase
import com.e22.locker.domain.usecase.auth.CreatePasswordUseCaseImpl
import com.e22.locker.domain.usecase.auth.LoginUseCase
import com.e22.locker.domain.usecase.auth.LoginUseCaseImpl
import com.e22.locker.domain.usecase.clock.InternalClockUseCase
import com.e22.locker.domain.usecase.clock.InternalClockUseCaseImpl
import com.e22.locker.domain.usecase.deviceStatus.DeviceStatusUseCase
import com.e22.locker.domain.usecase.deviceStatus.DeviceStatusUseCaseImpl
import com.e22.locker.domain.usecase.enable.CheckCodeUseCase
import com.e22.locker.domain.usecase.enable.CheckCodeUseCaseImpl
import com.e22.locker.domain.usecase.enable.EnableDeviceUseCase
import com.e22.locker.domain.usecase.enable.EnableDeviceUseCaseImpl
import com.e22.locker.domain.usecase.jwt.CreditUseCase
import com.e22.locker.domain.usecase.jwt.CreditUseCaseImpl
import com.e22.locker.domain.usecase.payments.CreateOxxoPaymentUseCase
import com.e22.locker.domain.usecase.payments.CreateOxxoPaymentUseCaseImpl
import com.e22.locker.domain.usecase.payments.PaymentsUseCase
import com.e22.locker.domain.usecase.payments.PaymentsUseCaseImpl
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCase
import com.e22.locker.domain.usecase.signature.GetDeviceImeiUseCaseImpl
import com.e22.locker.domain.usecase.stripe.StripeUseCase
import com.e22.locker.domain.usecase.stripe.StripeUseCaseImpl
import com.e22.locker.domain.usecase.token.TokenRefreshUseCase
import com.e22.locker.domain.usecase.token.TokenRefreshUseCaseImpl
import com.e22.locker.presentation.PaymentsRepository
import com.e22.locker.presentation.apk.ApkUpdateRepository
import com.e22.locker.presentation.location.LocationRepository
import com.e22.locker.presentation.payments.OxxoPaymentsRepository
import com.e22.locker.presentation.stripe.StripeRepository
import com.e22.locker.utils.helpers.SecureStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideSharedPreferencesManager(): SharedPreferencesManager {
        return SharedPreferencesManager
    }

    @Provides
    @ApplicationContext
    fun provideContext(application: Application): Context {
        return application.applicationContext
    }

    @Provides
    fun provideLoginUseCase(authService: AuthService): LoginUseCase {
        return LoginUseCaseImpl(authService)
    }

    @Provides
    fun provideRefreshTokenUseCase(tokenRefreshService: TokenRefreshService): TokenRefreshUseCase {
        return TokenRefreshUseCaseImpl(tokenRefreshService)
    }

    @Provides
    fun providePaymentsUseCase(paymentsRepository: PaymentsRepository): PaymentsUseCase {
        return PaymentsUseCaseImpl(paymentsRepository)
    }

    @Provides
    fun provideDeviceStatusUseCase(deviceStatusRepository: DeviceStatusRepository) : DeviceStatusUseCase {
        return DeviceStatusUseCaseImpl(deviceStatusRepository)
    }
    @Provides
    fun providesInternalClock(sharedPreferencesManager: SharedPreferencesManager): InternalClockUseCase {
        return InternalClockUseCaseImpl(sharedPreferencesManager)
    }

    @Provides
    fun providesJwt(): JwtManager {
        return JwtManager
    }

    @Provides
    fun providesCreditUseCase(creditService: CreditService): CreditUseCase {
        return CreditUseCaseImpl(creditService)
    }

    @Provides
    fun providesLocationRepository(context: Context): LocationRepository {
        return LocationRepository(context)
    }

    @Provides
    fun providesApkUseCase(apkUpdateRepository: ApkUpdateRepository): ApkUpdateUseCase {
        return ApkUpdateUseCaseImpl(apkUpdateRepository)
    }

    @Provides
    fun providesNotificationSender(context: Context): NotificationSender {
        return NotificationSender(context)
    }

    @Provides
    fun provideStripeUseCase(stripeRepository: StripeRepository): StripeUseCase {
        return StripeUseCaseImpl(stripeRepository)
    }

    @Provides
    fun provideDeviceImeiRepository(): DeviceImeiRepository {
        return DeviceImeiRepositoryImpl()
    }

    @Provides
    fun provideGetDeviceImeiUseCase(appSignatureRepository: DeviceImeiRepository): GetDeviceImeiUseCase {
        return GetDeviceImeiUseCaseImpl(appSignatureRepository)
    }

    @Provides
    fun provideEnableDeviceUseCase(enableDeviceRepository: EnableService): EnableDeviceUseCase {
        return EnableDeviceUseCaseImpl(enableDeviceRepository)
    }

    @Provides
    fun provideCheckCodeUseCase(enableDeviceRepository: EnableService): CheckCodeUseCase {
        return CheckCodeUseCaseImpl(enableDeviceRepository)
    }

    @Provides
    fun provideCreatePaymentOxxoUseCase(oxxoPaymentsRepository: OxxoPaymentsRepository): CreateOxxoPaymentUseCase {
        return CreateOxxoPaymentUseCaseImpl(oxxoPaymentsRepository)
    }

    @Provides
    fun provideCreatePasswordUseCase(authService: AuthService) : CreatePasswordUseCase {
        return CreatePasswordUseCaseImpl(authService)
    }

    @Provides
    fun provideSecureStorage(context: Context) : SecureStorage {
        return SecureStorage(context)
    }

    @Provides
    fun provideMdmAnalyticsUseCase(context: Context) : AnalyticsUseCase {
        return AnalyticsUseCase(context)
    }
}
