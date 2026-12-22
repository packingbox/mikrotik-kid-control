package com.example.kidcontrol

import android.app.Application
import com.example.kidcontrol.data.local.RouterConfigStore
import com.example.kidcontrol.data.remote.RouterOsClientFactory
import com.example.kidcontrol.data.repository.KidControlRepository

class KidControlApp : Application() {
    lateinit var configStore: RouterConfigStore
        private set
    lateinit var clientFactory: RouterOsClientFactory
        private set
    lateinit var repository: KidControlRepository
        private set

    override fun onCreate() {
        super.onCreate()
        configStore = RouterConfigStore(this)
        clientFactory = RouterOsClientFactory()
        repository = KidControlRepository(
            configStore = configStore,
            clientFactory = clientFactory
        )
    }
}
