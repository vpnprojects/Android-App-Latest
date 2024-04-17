package com.view.VPNView.ui.logs

import io.reactivex.Single

interface LogDelegate {

    fun getApplicationLogs(): Single<String>

}