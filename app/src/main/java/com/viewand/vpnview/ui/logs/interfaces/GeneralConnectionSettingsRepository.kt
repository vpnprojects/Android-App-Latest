package com.viewand.vpnview.ui.logs.interfaces

import com.viewand.vpnview.ui.logs.Settings
import io.reactivex.Completable
import io.reactivex.Maybe

interface GeneralConnectionSettingsRepository {

    fun getGeneralSettings(): Maybe<Settings.GeneralConnection>

    fun clear(): Completable

    fun setGeneralConnectionSettings(
        generalConnection: Settings.GeneralConnection
    ): Completable
}