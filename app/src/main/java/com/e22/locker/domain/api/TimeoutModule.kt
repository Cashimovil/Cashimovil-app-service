package com.e22.locker.domain.api

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier

@Module
@InstallIn(SingletonComponent::class)
object TimeoutModule {


    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class ConnectTimeout

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class ReadTimeout

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class WriteTimeout

    @Provides
    @ConnectTimeout
    fun provideConnectTimeout(): Long = 10L // Timeout de conexión por defecto

    @Provides
    @ReadTimeout
    fun provideReadTimeout(): Long = 10L // Timeout de lectura por defecto

    @Provides
    @WriteTimeout
    fun provideWriteTimeout(): Long = 10L // Timeout de escritura por defecto
}
