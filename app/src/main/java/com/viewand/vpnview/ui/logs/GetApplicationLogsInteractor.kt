package com.view.VPNView.ui.logs

import android.app.Application
import com.view.VPNView.R
import com.view.VPNView.ui.logs.dataclasses.SystemInformation
import com.view.VPNView.ui.logs.interfaces.CredentialsRepository
import com.view.VPNView.ui.logs.interfaces.GeneralConnectionSettingsRepository
import com.view.VPNView.ui.logs.interfaces.GetApplicationLogsContract
import com.view.VPNView.ui.logs.interfaces.LogsGateway
import com.view.VPNView.ui.logs.interfaces.SendCommentsContract
import com.view.VPNView.ui.support.SchedulerProvider
import io.reactivex.Single

class GetApplicationLogsInteractor(
    private val systemInfo: SystemInformation,
    private val diagnosisMessagePattern: String,
    private val logsGateway: LogsGateway,
    private val settingsRepository: GeneralConnectionSettingsRepository,
    private val credentialsRepository: CredentialsRepository,

    ) : GetApplicationLogsContract.Interactor, LogDelegate by LogbackLogDelegate(
    systemInfo, diagnosisMessagePattern, logsGateway, settingsRepository, credentialsRepository
) {

    private val logs: Single<String> = getApplicationLogs().cache()

    override fun execute(): Single<String> = logs

}

object LogCallBack {

    fun providesLogsInteractor(
        systemInfo: SystemInformation,
        application: Application,
        logsGateway: LogsGateway,
        settingsRepository: GeneralConnectionSettingsRepository,
        credentialsRepository: CredentialsRepository,

        ): GetApplicationLogsContract.Interactor = GetApplicationLogsInteractor(
        systemInfo,
        application.getString(R.string.support_label_diagnosis_message_format),
        logsGateway,
        settingsRepository,
        credentialsRepository
    )


}










