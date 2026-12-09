package com.example.smartmedmobileapplication

import android.app.Application
import com.example.smartmedmobileapplication.data.AppContainer
import com.example.smartmedmobileapplication.data.DefaultAppContainer

class SmartMedApplication : Application() {
    /** AppContainer instance used by the rest of the classes to obtain dependencies */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
