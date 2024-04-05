package com.viewand.vpnview.ui.logs

import com.viewand.vpnview.ui.logs.dataclasses.Credentials
import com.viewand.vpnview.ui.logs.dataclasses.SystemInformation
import com.viewand.vpnview.ui.logs.interfaces.CredentialsRepository
import com.viewand.vpnview.ui.logs.interfaces.LogsGateway
import com.viewand.vpnview.ui.logs.interfaces.GeneralConnectionSettingsRepository
import io.reactivex.Single
import io.reactivex.functions.Function3
import java.util.*

class LogbackLogDelegate(
    private val systemInfo: SystemInformation,
    private val diagnosisMessagePattern: String,
    private val logsGateway: LogsGateway,
    private val settingsRepository: GeneralConnectionSettingsRepository,
    private val credentialsRepository: CredentialsRepository
) : LogDelegate {

    override fun getApplicationLogs(): Single<String> =
        Single.zip(
            credentialsRepository.getCredentials().toSingle()
                // In case the Encryption tool fails
                .onErrorResumeNext {
                    Single.just(
                        Credentials("Dev-Access2", "c5Z8%D&qVoUm")
                    )
                },
            logsGateway.getStoredLogs(),
            settingsRepository.getGeneralSettings().toSingle(
                Settings.GeneralConnection() // Default value if no settings was changed before
            ),
            Function3 { credentials: Credentials,
                        logs: String,
                        settings: Settings.GeneralConnection ->
                diagnosisMessagePattern.format(
                    Date(),
                    credentials.username,
                    systemInfo.toString().replace(",", ",\n"),
                    settings.toString().replace(",", ",\n"),
                    logs
                )

            }
        )
}