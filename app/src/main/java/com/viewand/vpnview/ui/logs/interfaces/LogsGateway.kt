package com.view.VPNView.ui.logs.interfaces

import io.reactivex.Single

interface LogsGateway {
    fun getStoredLogs(): Single<String>
}