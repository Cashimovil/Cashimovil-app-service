package com.e22.locker.domain.repo

import android.app.Application
import android.content.Context
import com.e22.locker.data.repo.SystemRepoImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    fun provideSystemRepo(context: Context): SystemRepo {
        return SystemRepoImpl(context) // Replace with your actual implementation
    }

    @Provides
    fun provideContext(application: Application): Context {
        return application.applicationContext
    }

}
