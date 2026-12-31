package com.example

import android.app.Application
import com.example.data.PreferencesManager
import com.example.data.RaqimDatabase
import com.example.data.RaqimRepository

class RaqimApplication : Application() {
    val database: RaqimDatabase by lazy { RaqimDatabase.getInstance(this) }
    val repository: RaqimRepository by lazy { RaqimRepository(database.raqimDao()) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(this) }
}
