package com.viewand.vpnview.ui.logs.interfaces

import io.reactivex.Single

interface LogsGateway {
    fun getStoredLogs(): Single<String>
}