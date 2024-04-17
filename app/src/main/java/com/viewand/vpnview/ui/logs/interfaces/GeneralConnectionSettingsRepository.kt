package com.view.VPNView.ui.logs.interfaces

import com.view.VPNView.ui.logs.Settings
import io.reactivex.Completable
import io.reactivex.Maybe

interface GeneralConnectionSettingsRepository {

    fun getGeneralSettings(): Maybe<Settings.GeneralConnection>

    fun clear(): Completable

    fun setGeneralConnectionSettings(
        generalConnection: Settings.GeneralConnection
    ): Completable
}