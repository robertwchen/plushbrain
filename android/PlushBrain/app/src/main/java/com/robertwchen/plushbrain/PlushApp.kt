package com.robertwchen.plushbrain

import android.app.Application

/** Application entry point; owns the app-scoped [ServiceLocator]. */
class PlushApp : Application() {

    lateinit var locator: ServiceLocator
        private set

    override fun onCreate() {
        super.onCreate()
        locator = ServiceLocator(this)
    }
}
