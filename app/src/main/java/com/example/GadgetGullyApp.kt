package com.example

import android.app.Application
import com.example.data.GadgetGullyDatabase
import com.example.data.SessionPreferences
import com.example.data.StoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GadgetGullyApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: GadgetGullyDatabase
        private set
    lateinit var sessionPreferences: SessionPreferences
        private set
    lateinit var repository: StoreRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = GadgetGullyDatabase.getInstance(this)
        sessionPreferences = SessionPreferences(this)
        repository = StoreRepository(database, sessionPreferences)
        appScope.launch {
            database.ensureSeeded(this@GadgetGullyApp)
        }
    }
}
