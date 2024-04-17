package com.view.VPNView.ui.logs.interfaces

import io.reactivex.Single

interface GetApplicationLogsContract {

    interface Interactor {

        fun execute(): Single<String>
    }
}