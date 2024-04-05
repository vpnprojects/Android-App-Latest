package com.viewand.vpnview.ui.logs

import com.viewand.vpnview.ui.logs.dataclasses.Server
import com.viewand.vpnview.ui.logs.dataclasses.ServerLocation
import com.viewand.vpnview.ui.logs.dataclasses.VpnProtocol
import com.gentlebreeze.vpn.module.openvpn.api.configuration.Protocol


sealed class Settings {

    data class GeneralConnection(
        var autoReconnect: Boolean = false,
        var scramble: Boolean = false,
        var vpnProtocol: VpnProtocol = VpnProtocol.OPENVPN,
        var protocol: Protocol = Protocol.TCP,
        var port: Port = Port(),
        var availablePorts: List<Port> = emptyList(),
        var startupConnectOption: StartupConnectOption = StartupConnectOption.NONE,
        var StartupConnectLocation: ServerLocation? = null
    ) : Settings() {
        enum class StartupConnectOption { LAST_SERVER, FASTEST_SERVER, NONE }
    }

    data class ConnectionRequest(
        //Default to no server
        var server: Server? = null,
        var location: ServerLocation
    ) : Settings()
}