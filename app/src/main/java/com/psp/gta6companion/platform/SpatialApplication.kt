package com.psp.gta6companion.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.psp.gta6companion.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
