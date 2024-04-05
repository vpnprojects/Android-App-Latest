package com.viewand.vpnview.ui.logs

import com.viewand.vpnview.ui.support.SchedulerProvider
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

/**
 * A provider with the common Rx schedulers.
 */
class DefaultSchedulerProvider : SchedulerProvider {
    override fun ui(): Scheduler = AndroidSchedulers.mainThread()

    override fun computation(): Scheduler = Schedulers.computation()

    override fun trampoline(): Scheduler = Schedulers.trampoline()

    override fun newThread(): Scheduler = Schedulers.newThread()

    override fun io(): Scheduler = Schedulers.io()
    override fun execute(): Single<String> {
        TODO("Not yet implemented")
    }
}