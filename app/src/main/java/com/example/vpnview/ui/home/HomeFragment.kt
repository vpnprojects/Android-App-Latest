package com.example.vpnview.ui.home

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_MUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.vpnview.BuildConfig.IKE_REMOTE_ID
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.data.VpnConnectionReceiver
import com.example.vpnview.databinding.FragmentHomeBinding
import com.example.vpnview.roomdatabase.PopViewModal
import com.example.vpnview.roomdatabase.VpnPopCustom
import com.example.vpnview.roomdatabaseforapplist.AppViewModal
import com.example.vpnview.utils.SessionManager
import com.gentlebreeze.http.api.NetworkUnavailableException
import com.gentlebreeze.vpn.core.configuration.ApiAuthMode
import com.gentlebreeze.vpn.db.sqlite.BuildConfig
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnConnectionConfiguration
import com.gentlebreeze.vpn.sdk.model.VpnConnectionProtocolOptions
import com.gentlebreeze.vpn.sdk.model.VpnGeoData
import com.gentlebreeze.vpn.sdk.model.VpnNotification
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.model.VpnPortOptions
import com.gentlebreeze.vpn.sdk.model.VpnProtocolOptions
import com.gentlebreeze.vpn.sdk.model.VpnState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 *  CONNECTED: 0
 * CONNECTING: 1
 * DISCONNECTED: 2
 * DISCONNECTED_ERROR: 3
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    var isconnected = false
    val viewModel: PopViewModal by activityViewModels()
    private var vpnGeoDataCallback: ICallback<VpnGeoData>? = null
    private var countDownTimer: CountDownTimer? = null
    var appNamesList: List<String>? = null
    private var totalTimeInSeconds: Long = 0
    private val handler = Handler(Looper.getMainLooper())
    val appViewModal: AppViewModal by activityViewModels()

    @Inject
    lateinit var sessionManager: SessionManager


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        Log.e("createview", "in createview")
        return binding.root

    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initClick()
        initView()

        checkIfComingFromServerFragment()
        totalTimeInSeconds = ViewVpnApplication.vpnSdk?.getConnectedTimeInSeconds()!!
//        startCountdown()
    }

    private fun checkIfComingFromServerFragment() {
        val value = arguments?.getBoolean("connect", false) ?: false
        val connecttonearest = arguments?.getBoolean("connecttonearest", false) ?: false
        if (connecttonearest) {
            startconnectingtonearestserver()
        }
        if (value) {
            if (!isconnected) {
                Log.e("is connected value", "${isconnected}")

                startConnectingToServer()
            }

        }
    }

    private fun startconnectingtonearestserver() {

        if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() != true) {
            ViewVpnApplication.vpnSdk?.prepareVpnService(this)
        }
        val (notification, notificationVpnRevoked) = handleNotification()
        ViewVpnApplication.vpnSdk?.connectToNearest(
            notification, notificationVpnRevoked, vpnConnectionConfiguration

        )?.subscribe({ it ->
            Log.e("nearest subscribe", "${it}")

        }) { it ->
            Log.e("nearest problem", "${it.message}")
        }
    }

    private fun initClick() {
        binding.disconnectedStateLayout.connectbutton.setOnClickListener {
            startConnectingToServer()
        }
        binding.disconnectedStateLayout.serverinfo.setOnClickListener {
            findNavController().popBackStack()
            findNavController().navigate(R.id.serverlistFragment)
        }
    }

    private fun startConnectingToServer() {
        if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() != true) {
            ViewVpnApplication.vpnSdk?.prepareVpnService(this)
        }

        val (notification, notificationVpnRevoked) = handleNotification()
        val lastSelectedServer = viewModel.getLastSelectedServer()

        val tempServer = VpnPop(
            lastSelectedServer.name,
            lastSelectedServer.city,
            lastSelectedServer.country,
            lastSelectedServer.countryCode,
            lastSelectedServer.latitude,
            lastSelectedServer.longitude,
            lastSelectedServer.serverCount,
        )
        Log.e("is startConnectingToServer function", "${isconnected}")

        if (isconnected == false) {
            ViewVpnApplication.vpnSdk?.connect(
                tempServer, notification, notificationVpnRevoked, vpnConnectionConfiguration
            )?.subscribe({
                Log.e("diselectedapp", "applist")

            }, { it ->
                if (it is NetworkUnavailableException) {
                    ViewVpnApplication.vpnSdk?.refreshToken(
                        sessionManager.getUserName()!!, sessionManager.getUserPass()!!
                    )?.subscribe({
                        Log.e("refresh token", "${it}")
                    }) {

                    }
                }

                Log.e("connect problem", "not connected ${it.message}")
            })
        } else {
            ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({}) { throwable ->
                Log.e("connect problem", "not disconnected, ${throwable.message}")

            }
        }
    }


    private fun handleNotification(): Pair<VpnNotification, VpnNotification> {
        createNotificationChannel(
            requireContext(), "1001", "VPN Notifications", "VPN Notifications"
        )
        val notification = VpnNotification(
            baseConnectionNotification.build(), 1
        )

        val notificationVpnRevoked = VpnNotification(
            vpnRevokedNotificationBuilder.build(), 2
        )
        return Pair(notification, notificationVpnRevoked)
    }

    private fun initView() {
        viewModel.getgeodata()
//        startTimer()

        var lastSelectedServer = viewModel.getLastSelectedServer()
        if (lastSelectedServer == null) {

            viewModel.getPops()
            Handler(Looper.getMainLooper()).postDelayed({
                lastSelectedServer = viewModel.serverList.value?.get(0)!!
                val copiedObj = viewModel.serverList.value?.get(0)!!.copy()

                val pop = VpnPopCustom(
                    name = copiedObj.name,
                    city = copiedObj.city,
                    country = copiedObj.country,
                    countryCode = copiedObj.countryCode,
                    latitude = copiedObj.latitude,
                    longitude = copiedObj.longitude,
                    serverCount = copiedObj.serverCount,
                    isFav = false,
                    isserverconnected = true

                )
                viewModel.updatepop(pop)


                binding.disconnectedStateLayout.root.visibility = View.VISIBLE
                binding.disconnectedStateLayout.countryname.text = copiedObj.country
                binding.disconnectedStateLayout.cityinfo.text = copiedObj.city
                binding.disconnectedStateLayout.notification.setOnClickListener {
                    findNavController().navigate(R.id.notificationFragment)
                }
            }, 500)

        } else {


            binding.disconnectedStateLayout.root.visibility = View.VISIBLE
            binding.disconnectedStateLayout.countryname.text = lastSelectedServer.country
            binding.disconnectedStateLayout.cityinfo.text = lastSelectedServer.city
            binding.disconnectedStateLayout.notification.setOnClickListener {
                findNavController().navigate(R.id.notificationFragment)
            }
        }
    }

    val baseConnectionNotification: NotificationCompat.Builder
        get() {
            val bitmapIconLarge = BitmapFactory.decodeResource(
                requireContext().resources, R.drawable.locationic
            )

            return NotificationCompat.Builder(
                requireContext(), "1001"
            ).setLocalOnly(false).setOngoing(true).setSmallIcon(R.drawable.notification)
                .setLargeIcon(bitmapIconLarge).setVisibility(NotificationCompat.VISIBILITY_SECRET)
                .setContentText("connecting").setContentIntent(pendingOpenAppIntent)
                .setUsesChronometer(true).setShowWhen(true)
                .addAction(0, "Disconnect", pendingDisconnectIntent)
        }

    val vpnRevokedNotificationBuilder: NotificationCompat.Builder
        get() {
            val bitmapIconLarge = BitmapFactory.decodeResource(
                requireContext().resources, R.drawable.locationic
            )

            return NotificationCompat.Builder(
                requireContext(), "1001"
            ).setSmallIcon(R.drawable.notification).setLargeIcon(bitmapIconLarge)
                .setContentTitle("VPN Revoked")
                .setContentText("The system revoked the VPN permission")
        }
    val vpnConnectionConfiguration: VpnConnectionConfiguration
        get() {
            val (_, _, _, _, _, vpnAuthUsername, vpnAuthPassword) = ViewVpnApplication.vpnSdk!!.getAuthInfo()

            val username = sessionManager.getUserName()
            val password = sessionManager.getUserPass()
            val vpnText = sessionManager.getCurrentlySelectedProtocol()

            var selectedvpnprotocol: VpnConnectionProtocolOptions =
                VpnConnectionProtocolOptions.OPENVPN
            if (vpnText == "OpenVPN") {
                selectedvpnprotocol = VpnConnectionProtocolOptions.OPENVPN

            } else if (vpnText == "Wireguard") {
                selectedvpnprotocol = VpnConnectionProtocolOptions.WIREGUARD.apply {

                }
            } else if (vpnText == "IKEv2") {
                selectedvpnprotocol = VpnConnectionProtocolOptions.IKEV2

            } else if (vpnText == "IPSec") {
            }

            appNamesList = appViewModal.getdiselectedapp().map { it.packagename }
            Log.e("diselectedapp", "${appNamesList}")





            Log.e("selected protocol", "${selectedvpnprotocol}")
            return VpnConnectionConfiguration.Builder(username!!, password!!).scrambleOn(false)
                .reconnectOn(true).port(VpnPortOptions.PORT_443)
                .vpnProtocol(VpnProtocolOptions.PROTOCOL_UDP)
                .apiAuthMode(ApiAuthMode.BEARER_TOKEN_AUTH).splitTunnelApps(appNamesList!!)
                .connectionProtocol(selectedvpnprotocol).debugLevel(if (BuildConfig.DEBUG) 5 else 0)
                .build()
        }

    /*    private fun buildVpnConnectionConfig(
        ): VpnConnectionConfiguration =
            VpnConnectionConfiguration.Builder(
                ViewVpnApplication.vpnSdk?.getAuthInfo()?.vpnAuthUsername ?: sessionManager.getUserName() ?: "",
                ViewVpnApplication.vpnSdk?.getAuthInfo()?.vpnAuthPassword ?: sessionManager.getUserPass() ?: ""
            )
                .scrambleOn(false)
                .reconnectOn(true)
                .remoteId(IKE_REMOTE_ID)
                .apply {

                    val vpnText = sessionManager.getCurrentlySelectedProtocol()


                    when(general.vpnProtocol.toVpnConnectionProtocol()){
                        VpnConnectionProtocolOptions.OPENVPN -> {
                            port(general.port.toVpnPort())
                        }
                        VpnConnectionProtocolOptions.WIREGUARD -> {
                            apiAuthMode(ApiAuthMode.BEARER_TOKEN_AUTH)
                        }
                        else -> {
                            // No op
                        }
                    }

                }
                .vpnProtocol(general.protocol.toVpnProtocol())
                .shouldOverrideMobileMtu(false)
                .connectionProtocol(general.vpnProtocol.toVpnConnectionProtocol())
                .debugLevel(if (BuildConfig.DEBUG) 5 else 0)
                .build()*/
    val pendingOpenAppIntent: PendingIntent
        get() {
            val intentOpenApp = Intent(requireContext(), HomeFragment::class.java)
            intentOpenApp.action = Intent.ACTION_MAIN
            intentOpenApp.addCategory(Intent.CATEGORY_LAUNCHER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return PendingIntent.getActivity(
                    requireContext(), 0, intentOpenApp, FLAG_MUTABLE or FLAG_UPDATE_CURRENT
                )
            } else {
                return PendingIntent.getActivity(
                    requireContext(), 0, intentOpenApp, FLAG_MUTABLE or 0
                )
            }

        }
    val pendingDisconnectIntent: PendingIntent
        get() {
            val intentDisconnect = Intent(
                requireContext(), VpnConnectionReceiver::class.java
            )
            intentDisconnect.action = VpnConnectionReceiver.ACTION_DISCONNECT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return PendingIntent.getBroadcast(
                    requireContext(), 0, intentDisconnect, FLAG_MUTABLE or FLAG_UPDATE_CURRENT
                )
            } else {
                return PendingIntent.getActivity(
                    requireContext(), 0, intentDisconnect, FLAG_MUTABLE or 0
                )
            }

        }

    override fun onPause() {
        vpnGeoDataCallback?.unsubscribe()
        vpnGeoDataCallback = null
        super.onPause()
    }

    override fun onResume() {
        super.onResume()

        registerVpnStateListener()
    }

    private fun registerVpnStateListener(): ICallback<VpnState>? =
        ViewVpnApplication.vpnSdk?.listenToConnectState()?.subscribe({ vpnState ->
            when (vpnState.connectionState) {
                VpnState.CONNECTED -> {
                    Log.e("time", "${ViewVpnApplication.vpnSdk?.getConnectedTimeInSeconds()}")
                    startTimer()


                    Handler(Looper.getMainLooper()).postDelayed({
                        getVpnPopCallback()

                    }, 500)

//getgeodatafromlivedata()
                    binding.disconnectedStateLayout.timer.setTextColor(
                        ContextCompat.getColor(
                            requireContext(), R.color.distextcolor
                        )
                    )
                    binding.disconnectedStateLayout.iptitle.text = "Protected IP:"
                    binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.locationglow)
                    binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.connectedbutton)
                    binding.disconnectedStateLayout.connectext.text = "Disconnect"
                    binding.disconnectedStateLayout.disconnectedText.setTextColor(
                        ContextCompat.getColor(
                            requireContext(), R.color.warngreen
                        )
                    )
                    binding.disconnectedStateLayout.disconnectedText.text = "Connected"
                    isconnected = true
                    arguments?.putBoolean("connect", false)
                    arguments?.putBoolean("connecttonearest", false)

                }

                VpnState.DISCONNECTED -> {
                    Handler(Looper.getMainLooper()).postDelayed({
                        getVpnPopCallback()

                    }, 500)
                    //                    getgeodatafromlivedata()
                    binding.disconnectedStateLayout.iptitle.text = "Unprotected IP:"

                    binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.location_pin)

                    binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.loginbutton)
                    binding.disconnectedStateLayout.connectext.text = "CONNECT"
                    binding.disconnectedStateLayout.disconnectedText.setTextColor(
                        ContextCompat.getColor(
                            requireContext(), R.color.red
                        )
                    )
                    binding.disconnectedStateLayout.disconnectedText.text = "Not Connected"
                    isconnected = false
                }

            }
        }) { throwable ->
            throwable.printStackTrace()
        }

    private fun startCountdown() {
        countDownTimer = object : CountDownTimer(totalTimeInSeconds * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = millisUntilFinished / 3600000
                val minutes = (millisUntilFinished % 3600000) / 60000
                val seconds = (millisUntilFinished % 60000) / 1000
                val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                binding.disconnectedStateLayout.timer.text = timeString
            }

            override fun onFinish() {
                binding.disconnectedStateLayout.timer.text = "00:00:00"
            }
        }

        countDownTimer?.start()
    }

    private fun startTimer() {

        handler.post(object : Runnable {
            override fun run() {
                val startTimeInSeconds = ViewVpnApplication.vpnSdk?.getConnectedTimeInSeconds()!!



                val hours = (startTimeInSeconds / 3600).toInt()
                val minutes = ((startTimeInSeconds % 3600) / 60).toInt()
                val seconds = (startTimeInSeconds % 60).toInt()

                val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                binding.disconnectedStateLayout.timer.text = timeString

                handler.postDelayed(this, 1000) // Update every 1 second
            }
        })
    }

    fun createNotificationChannel(
        context: Context, channelId: String, channelName: String, channelDescription: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel("1001", channelName, NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = channelDescription

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.createNotificationChannel(channel)
        }
    }

    fun getVpnPopCallback(): ICallback<VpnGeoData>? {

        return ViewVpnApplication.vpnSdk?.fetchGeoInfo()?.subscribe({ vpnGeoData: VpnGeoData ->

            binding.disconnectedStateLayout.locationvalue.text =
                vpnGeoData.geoCity.toString()

            binding.disconnectedStateLayout.ipvalue.text = vpnGeoData.geoIp.toString()

            Log.e("ipgeo", "${vpnGeoData}")
        }, { throwable: Throwable ->

        })
    }

    fun getgeodatafromlivedata() {
        Log.e("ipgeo", "in function")

        viewModel.vpnGeoData.observe(viewLifecycleOwner) { vpnGeoData ->

            binding.disconnectedStateLayout.locationvalue.text =
                ViewVpnApplication.vpnSdk?.getConnectionInfo()?.country

//                binding.disconnectedStateLayout.locationvalue.text =
//                    ViewVpnApplication.vpnSdk?.getConnectionInfo()?.country
            binding.disconnectedStateLayout.ipvalue.text = vpnGeoData.geoIp.toString()

            Log.e("ipgeo", "${vpnGeoData}")
        }

    }

}