package com.maxing.app

import android.app.Application
import com.maxing.app.system.ServiceLocator

class MaxingApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
