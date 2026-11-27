package com.nitte.radio

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NitteRadioApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
