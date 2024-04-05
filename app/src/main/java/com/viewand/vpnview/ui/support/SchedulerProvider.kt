package com.viewand.vpnview.ui.support

import io.reactivex.Scheduler
import io.reactivex.Single

interface SchedulerProvider {
    fun ui(): Scheduler
    fun computation(): Scheduler
    fun trampoline(): Scheduler
    fun newThread(): Scheduler
    fun io(): Scheduler
    fun execute(): Single<String>

}