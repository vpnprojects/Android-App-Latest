package com.view.VPNView.ui.logs.interfaces

import com.view.VPNView.ui.logs.Settings
import io.reactivex.Completable
import io.reactivex.Maybe

interface ConnectionRequestSettingsRepository {

    fun getConnectionRequestSettings(): Maybe<Settings.ConnectionRequest>

    fun setConnectionRequestSettings(
        connectionRequest: Settings.ConnectionRequest
    ): Completable

    fun clear(): Completable

}