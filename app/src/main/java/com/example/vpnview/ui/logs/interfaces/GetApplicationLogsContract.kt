package com.example.vpnview.ui.logs.interfaces

import io.reactivex.Single

interface GetApplicationLogsContract {

    interface Interactor {

        fun execute(): Single<String>
    }
}