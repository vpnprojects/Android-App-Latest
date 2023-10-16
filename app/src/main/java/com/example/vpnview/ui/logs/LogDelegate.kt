package com.example.vpnview.ui.logs

import io.reactivex.Single

interface LogDelegate {

    fun getApplicationLogs(): Single<String>

}