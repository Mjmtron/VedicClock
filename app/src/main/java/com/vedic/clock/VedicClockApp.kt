package com.vedic.clock

import android.app.Application

/**
 * Application class. Currently minimal — present for parity with the
 * spec's file structure and as a natural place to hook up future
 * app-wide singletons (e.g. a Room database or DataStore instance).
 */
class VedicClockApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
