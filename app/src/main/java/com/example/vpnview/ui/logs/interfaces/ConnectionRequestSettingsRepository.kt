package com.example.vpnview.ui.logs.interfaces

import com.example.vpnview.ui.logs.Settings
import io.reactivex.Completable
import io.reactivex.Maybe

interface ConnectionRequestSettingsRepository {

    fun getConnectionRequestSettings(): Maybe<Settings.ConnectionRequest>

    fun setConnectionRequestSettings(
        connectionRequest: Settings.ConnectionRequest
    ): Completable

    fun clear(): Completable

}