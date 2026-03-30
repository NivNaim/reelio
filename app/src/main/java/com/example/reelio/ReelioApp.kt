package com.example.reelio

import android.app.Application
import com.example.reelio.data.local.AppDatabase

class ReelioApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: ReelioApp
            private set
    }
}
