package com.example.tq

import android.app.Application
import com.example.tq.domain.usecases.InitializeUserUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class HogwartsTaskManagerApp : Application() {

    @Inject
    lateinit var initializeUserUseCase: InitializeUserUseCase

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        // Initialize user if needed
        applicationScope.launch {
            try {
                initializeUserUseCase()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
