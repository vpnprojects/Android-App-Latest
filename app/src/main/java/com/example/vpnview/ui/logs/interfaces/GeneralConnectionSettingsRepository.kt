package com.example.vpnview.ui.logs.interfaces

import com.example.vpnview.ui.logs.Settings
import io.reactivex.Completable
import io.reactivex.Maybe

interface GeneralConnectionSettingsRepository {

    fun getGeneralSettings(): Maybe<Settings.GeneralConnection>

    fun clear(): Completable

    fun setGeneralConnectionSettings(
        generalConnection: Settings.GeneralConnection
    ): Completable
}