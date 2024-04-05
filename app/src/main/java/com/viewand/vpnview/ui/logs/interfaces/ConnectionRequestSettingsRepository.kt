package com.viewand.vpnview.ui.logs.interfaces

import com.viewand.vpnview.ui.logs.Settings
import io.reactivex.Completable
import io.reactivex.Maybe

interface ConnectionRequestSettingsRepository {

    fun getConnectionRequestSettings(): Maybe<Settings.ConnectionRequest>

    fun setConnectionRequestSettings(
        connectionRequest: Settings.ConnectionRequest
    ): Completable

    fun clear(): Completable

}