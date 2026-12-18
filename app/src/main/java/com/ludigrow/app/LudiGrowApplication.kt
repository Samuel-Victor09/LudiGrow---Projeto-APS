package com.ludigrow.app

import android.app.Application
import com.ludigrow.app.data.local.LudiGrowDatabase

class LudiGrowApplication : Application() {
    val database: LudiGrowDatabase by lazy {
        LudiGrowDatabase.getInstance(this)
    }
}