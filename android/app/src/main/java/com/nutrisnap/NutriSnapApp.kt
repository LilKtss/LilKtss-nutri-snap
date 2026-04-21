package com.nutrisnap

import android.app.Application
import com.nutrisnap.data.ServiceLocator

class NutriSnapApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
