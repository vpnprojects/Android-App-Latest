package com.example.vpnview.ui.logs.interfaces

import com.gentlebreeze.vpn.sdk.tier.domain.failure.Failure
import io.reactivex.Completable

interface SendCommentsContract {

    interface Interactor {
        fun execute(comments: String, includeLogs: Boolean): Completable
    }

    //Failures
    class EmptyCommentsFailure : Failure("User comments are empty")
}