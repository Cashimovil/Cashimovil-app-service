package com.e22.locker

import android.app.Application
import javax.inject.Inject

class LockerApplication @Inject constructor() : Application() {

    companion object {
        lateinit var context: Application
            private set

        fun getString(idStringResource: Int) =
            context.getString(idStringResource)

        fun getColor(idColorResource: Int) =
            context.getColor(idColorResource)
    }

    override fun onCreate() {
        super.onCreate()
        context = this
    }
}