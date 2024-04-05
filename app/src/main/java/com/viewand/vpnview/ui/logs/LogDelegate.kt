package com.viewand.vpnview.ui.logs

import io.reactivex.Single

interface LogDelegate {

    fun getApplicationLogs(): Single<String>

}