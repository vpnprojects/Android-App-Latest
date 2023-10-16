package com.example.vpnview.ui.logs.interfaces

import io.reactivex.Single

interface LogsGateway {
    fun getStoredLogs(): Single<String>
}