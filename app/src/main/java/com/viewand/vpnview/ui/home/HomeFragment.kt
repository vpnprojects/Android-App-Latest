package com.view.VPNView.ui.home

import android.animation.Animator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_MUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieDrawable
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
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.data.VpnConnectionReceiver
import com.view.VPNView.databinding.FragmentHomeBinding
import com.view.VPNView.roomdatabase.PopViewModal
import com.view.VPNView.roomdatabase.VpnPopCustom
import com.view.VPNView.roomdatabaseforapplist.AppViewModal
import com.view.VPNView.ui.server.forcountryflags.CountryCodeUtility
import com.view.VPNView.ui.server.forcountryflags.CountryImageUtility
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.ui.signup.SignupViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.view.VPNView.BuildConfig as ViewVpnBuildConfig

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
    var appNamesList: List<String>? = null
    val appViewModal: AppViewModal by activityViewModels()
    val signUpViewModel: SignupViewModel by activityViewModels()
    var coubtrycodetonumeric: String? = null

    private var totalTimeInSeconds: Long = 0
    private val handler = Handler(Looper.getMainLooper())
    var isanim = false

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
        initData()
    }

    private fun initData() {
        signUpViewModel.checkIfUserExists(sessionManager.getUserName() ?: "")
        signUpViewModel.isFromSignUp = false
    }

    private fun checkIfComingFromServerFragment() {
        val value = arguments?.getBoolean("connect", false) ?: false
        val connecttonearest = arguments?.getBoolean("connecttonearest", false) ?: false
        if (connecttonearest) {
            isconnected = true
            isanim = true
            startconnectingtonearestserver(connecttonearest)
        }
        if (value) {
            isanim = true

            Log.e("in value", "${isconnected}")
            isconnected = true
            startConnectingToServer(value)
        }
    }

    private fun startconnectingtonearestserver(value: Boolean) {

        if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() != true) {
            ViewVpnApplication.vpnSdk?.prepareVpnService(this)
        }
        val (notification, notificationVpnRevoked) = handleNotification()
        if (isconnected == false) {
            ViewVpnApplication.vpnSdk?.connectToNearest(
                notification, notificationVpnRevoked, vpnConnectionConfiguration

            )?.subscribe({ it ->
                Log.e("nearest subscribe", "${it}")

            }) { it ->
                Log.e("nearest problem", "${it.message}")
            }

        } else {
            ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({
                if (value) {
                    ViewVpnApplication.vpnSdk?.connectToNearest(
                        notification, notificationVpnRevoked, vpnConnectionConfiguration
                    )?.subscribe { throwable ->
                        Log.e("nearest problem", "${throwable.message}")
                    }
                }

            }) { throwable ->
                Log.e("connect problem", "not disconnected, ${throwable.message}")
            }
        }
    }

    private fun initClick() {
        binding.disconnectedStateLayout.connectbutton.setOnClickListener {
            isanim = true
            Log.e("inbutton", "")
            startConnectingToServer(false)
        }
        binding.disconnectedStateLayout.serverinfo.setOnClickListener {
            findNavController().navigate(R.id.serverlistFragment)
        }

        binding.disconnectedStateLayout.iptitle.setOnClickListener {
            Log.e("iptitle", "clicked")
            viewModel.serverList.postValue(listOf())
            initView()
        }
    }

    private fun startConnectingToServer(value: Boolean) {


        if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() != true) {
            ViewVpnApplication.vpnSdk?.prepareVpnService(this)
        }

        val (notification, notificationVpnRevoked) = handleNotification()
        val lastSelectedServer = viewModel.getLastSelectedServer()
        Log.e("lastselectedserver", "${lastSelectedServer}")
        if (lastSelectedServer != null) {


            val tempServer = VpnPop(
                lastSelectedServer.name ?: "",
                lastSelectedServer.city,
                lastSelectedServer.country,
                lastSelectedServer.countryCode,
                lastSelectedServer.latitude,
                lastSelectedServer.longitude,
                lastSelectedServer.serverCount,
            )
            if (isconnected == false) {

                connettovpn(
                    tempServer, notification, notificationVpnRevoked, vpnConnectionConfiguration
                )
            } else {
                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({
                    Log.e("Ilma Check : ", "Disconnected Top")
                    if (value) {
                        connettovpn(
                            tempServer,
                            notification,
                            notificationVpnRevoked,
                            vpnConnectionConfiguration
                        )
                    }
                }) { throwable ->
                    Log.e("connect problem", "not disconnected, ${throwable.message}")
                }
            }
        }

        Log.e("is startConnectingToServer function", "${isconnected}")


    }

    private fun connettovpn(
        tempServer: VpnPop,
        notification: VpnNotification,
        notificationVpnRevoked: VpnNotification,
        vpnConnectionConfiguration: VpnConnectionConfiguration
    ) {
        ViewVpnApplication.vpnSdk?.connect(
            tempServer, notification, notificationVpnRevoked, vpnConnectionConfiguration
        )?.subscribe({
            Log.e("VpnConnect Funtion", "in connect function of vpn")

        }, { it ->
            if (it is NetworkUnavailableException) {
                ViewVpnApplication.vpnSdk?.refreshToken(
                    sessionManager.getUserName()!!, sessionManager.getUserPass()!!
                )?.subscribe({
                    Log.e("refresh token", "${it}")
                }) {

                }
            }
            Log.e("connect error problem", "${it.message}")
            Toast.makeText(
                requireContext(), "Error in connection.Please try again", Toast.LENGTH_SHORT
            ).show()
        })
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
        binding.disconnectedStateLayout.versionname.text =
            "Version: ${ViewVpnBuildConfig.VERSION_NAME}"
        Log.e("subscriptionend", "${ViewVpnApplication.vpnSdk?.getAccountInfo()}")
        viewModel.getgeodata()

        var lastSelectedServer = viewModel.getLastSelectedServer()
        if (lastSelectedServer == null) {

            viewModel.getPops().observe(viewLifecycleOwner) { dataList ->
                if (dataList.isNotEmpty()) {
                    lastSelectedServer = dataList?.get(0)!!
                    val copiedObj = dataList[0].copy()
                val pop = VpnPopCustom(
                    name = copiedObj.name,
                    city = copiedObj.city,
                    country = copiedObj.country,
                    countryCode = copiedObj.countryCode,
                    latitude = copiedObj.latitude,
                    longitude = copiedObj.longitude,
                    serverCount = copiedObj.serverCount,
                    isFav = false,
                    iscountryFav = false,
                    isserverconnected = true
                )
                viewModel.updatepop(pop)
                coubtrycodetonumeric =
                    CountryCodeUtility.getnumericocde(copiedObj.countryCode.toString())
                binding.disconnectedStateLayout.flag.setImageDrawable(
                    ContextCompat.getDrawable(
                        requireContext(), CountryImageUtility.getImage(coubtrycodetonumeric)
                    )
                )

                binding.disconnectedStateLayout.root.visibility = View.VISIBLE
                binding.disconnectedStateLayout.countryname.text = copiedObj.country
                binding.disconnectedStateLayout.cityinfo.text = copiedObj.city
                binding.disconnectedStateLayout.notification.setOnClickListener {
                    findNavController().navigate(R.id.notificationFragment)
                }
                } else {
                    initView()
                }
            }
        } else {
            //Handler(Looper.getMainLooper()).postDelayed({ initView() }, 2000L)

            binding.disconnectedStateLayout.root.visibility = View.VISIBLE
            binding.disconnectedStateLayout.countryname.text = lastSelectedServer?.country
            binding.disconnectedStateLayout.cityinfo.text = lastSelectedServer?.city

            coubtrycodetonumeric =
                CountryCodeUtility.getnumericocde(lastSelectedServer?.countryCode.toString())
            binding.disconnectedStateLayout.flag.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(), CountryImageUtility.getImage(coubtrycodetonumeric)
                )
            )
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
                .setContentText("connected").setContentIntent(pendingOpenAppIntent)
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
            val tcpupdprotocolselection = sessionManager.getCurrentlySelectedtcpudpProtocol()
            var tcpudprotocol: VpnProtocolOptions = VpnProtocolOptions.PROTOCOL_UDP
            var selectedvpnprotocol: VpnConnectionProtocolOptions =
                VpnConnectionProtocolOptions.OPENVPN
            if (tcpupdprotocolselection == "UDP") {
                tcpudprotocol = VpnProtocolOptions.PROTOCOL_UDP
            } else if (tcpupdprotocolselection == "TCP") {
                tcpudprotocol = VpnProtocolOptions.PROTOCOL_TCP

            }
            if (vpnText == "OpenVPN") {
                selectedvpnprotocol = VpnConnectionProtocolOptions.OPENVPN

            } else if (vpnText == "Wireguard") {
                selectedvpnprotocol = VpnConnectionProtocolOptions.WIREGUARD.apply {

                }
                tcpudprotocol = VpnProtocolOptions.PROTOCOL_UDP

            } else if (vpnText == "IKEv2") {
                selectedvpnprotocol = VpnConnectionProtocolOptions.IKEV2

            } else if (vpnText == "IPSec") {
            }

            appNamesList = appViewModal.getdiselectedapp().map { it.packagename }
            Log.e("diselectedapp", "${appNamesList}")





            Log.e("selected protocol", "${selectedvpnprotocol}")
            Log.e("selected tcpudpprotocol", "${tcpudprotocol}")
            Log.e("tcp or udp", "${tcpupdprotocolselection}")
            return VpnConnectionConfiguration.Builder(username!!, password!!).scrambleOn(false)
                .reconnectOn(true).port(VpnPortOptions.PORT_443).vpnProtocol(tcpudprotocol)
                .apiAuthMode(ApiAuthMode.BEARER_TOKEN_AUTH).splitTunnelApps(appNamesList!!)
                .connectionProtocol(selectedvpnprotocol).debugLevel(if (BuildConfig.DEBUG) 5 else 0)
                .build()
        }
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
                    Log.e("Ilma Check : ", "Connected")
                    sessionManager.setIsConnected(true)
                    uiwhenconnected()
                }

                VpnState.DISCONNECTED -> {
                    Log.e("Ilma Check : ", "Disconnected")
                    sessionManager.setIsConnected(false)
                    uiwhendisconnected()

                }

                VpnState.CONNECTING -> {
                    Log.e("Ilma Check : ", "Connecting")
                    uiwhenconnecting()
                }
            }
        }) { throwable ->
            throwable.printStackTrace()
        }

    private fun uiwhenconnecting() {
        Log.e("in connecting", "connecting")
        sessionManager.setconnecting(true)

        binding.disconnectedStateLayout.mainAnim.visibility = View.VISIBLE

        binding.disconnectedStateLayout.mainAnim.setAnimation("connecting.json")

        binding.disconnectedStateLayout.mainAnim.playAnimation()
        binding.disconnectedStateLayout.mainAnim.repeatCount = LottieDrawable.INFINITE

        Log.e("maxframe", "${binding.disconnectedStateLayout.mainAnim}")

        isconnected = false
        Handler(Looper.getMainLooper()).postDelayed({
            getVpnPopCallback()
        }, 500)

        binding.disconnectedStateLayout.disconnectedlogo.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.locipinfo.alpha = 0.2f
        binding.disconnectedStateLayout.connectingbutton.visibility = View.VISIBLE
        binding.disconnectedStateLayout.connectbutton.visibility = View.GONE

        binding.disconnectedStateLayout.disconnectedText.text = "Connecting..."
        binding.disconnectedStateLayout.disconnectedText.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.grey
            )
        )
        binding.disconnectedStateLayout.disconnectedText.typeface =
            Typeface.create("inter", Typeface.BOLD)
        binding.disconnectedStateLayout.timer.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.connectext.text = "Connecting..."
        binding.disconnectedStateLayout.connectext.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.grey
            )
        )

        binding.disconnectedStateLayout.connectext.typeface =
            Typeface.create("inter", Typeface.BOLD)
        binding.disconnectedStateLayout.timer.visibility = View.INVISIBLE
    }

    private fun uiwhendisconnected() {
        sessionManager.setconnecting(false)

        Log.e("in disconnected", "disconnected")
        binding.disconnectedStateLayout.connectingbutton.visibility = View.INVISIBLE

        binding.disconnectedStateLayout.disconnectedlogo.visibility = View.VISIBLE
        binding.disconnectedStateLayout.disconnectedlogo.setImageResource(R.drawable.disconnectedlogo)

        binding.disconnectedStateLayout.mainAnim.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.timer.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            getVpnPopCallback()

        }, 500)
        binding.disconnectedStateLayout.locipinfo.alpha = 1.0f
        binding.disconnectedStateLayout.connectbutton.visibility = View.VISIBLE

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

    private fun uiwhenconnected() {
        sessionManager.setconnecting(false)

        Log.e("in connected", "connected")
        if (isanim) {
            Log.e("Ilma Check : ", "Anime True")
            binding.disconnectedStateLayout.mainAnim.invalidate()
            binding.disconnectedStateLayout.mainAnim.visibility = View.VISIBLE
            binding.disconnectedStateLayout.mainAnim.setAnimation("connected.json")
            binding.disconnectedStateLayout.mainAnim.repeatCount = 0
            binding.disconnectedStateLayout.mainAnim.playAnimation()
            binding.disconnectedStateLayout.mainAnim.addAnimatorListener(object :
                Animator.AnimatorListener {
                override fun onAnimationStart(p0: Animator) {
                    binding.disconnectedStateLayout.disconnectedText.setTextColor(
                        ContextCompat.getColor(
                            requireContext(), R.color.grey
                        )
                    )
                    binding.disconnectedStateLayout.locipinfo.alpha = 0.5f

                    binding.disconnectedStateLayout.disconnectedlogo.visibility = View.INVISIBLE

                    binding.disconnectedStateLayout.timer.visibility = View.INVISIBLE

                    binding.disconnectedStateLayout.disconnectedText.text = "Connecting..."
                    binding.disconnectedStateLayout.connectingbutton.visibility = View.VISIBLE
                    binding.disconnectedStateLayout.connectbutton.visibility = View.GONE
                    binding.disconnectedStateLayout.iptitle.text = "Unprotected IP:"

                    binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.location_pin)

                }

                override fun onAnimationEnd(p0: Animator) {

                }

                override fun onAnimationCancel(p0: Animator) {
                }

                override fun onAnimationRepeat(p0: Animator) {
                    binding.disconnectedStateLayout.mainAnim.repeatCount = 0
                }

            })

            Handler(Looper.getMainLooper()).postDelayed({
                binding.disconnectedStateLayout.disconnectedText.setTextColor(
                    ContextCompat.getColor(
                        requireContext(), R.color.warngreen
                    )
                )

                binding.disconnectedStateLayout.locipinfo.alpha = 1.0f
                binding.disconnectedStateLayout.iptitle.text = "Protected IP:"

                binding.disconnectedStateLayout.timer.visibility = View.VISIBLE
                binding.disconnectedStateLayout.disconnectedlogo.visibility = View.INVISIBLE
                binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.locationglow)

                binding.disconnectedStateLayout.disconnectedText.text = "Connected"
                binding.disconnectedStateLayout.connectingbutton.visibility = View.GONE
                binding.disconnectedStateLayout.connectbutton.visibility = View.VISIBLE
                binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.connectedbutton)


            }, 1000)

            Log.e("in connectinganim", "")

            isanim = false
        } else {
            Log.e("Ilma Check : ", "Anime False")
            Log.e("in connectedanim", "")
            binding.disconnectedStateLayout.mainAnim.invalidate()
            binding.disconnectedStateLayout.mainAnim.animation = null
            binding.disconnectedStateLayout.disconnectedlogo.visibility = View.VISIBLE
            binding.disconnectedStateLayout.connectingbutton.visibility = View.INVISIBLE
            binding.disconnectedStateLayout.connectbutton.visibility = View.VISIBLE
            binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.connectedbutton)
            binding.disconnectedStateLayout.disconnectedlogo.setImageResource(R.drawable.connectedlogo)
            binding.disconnectedStateLayout.disconnectedText.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.warngreen
                )
            )
            binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.locationglow)

            binding.disconnectedStateLayout.disconnectedText.text = "Connected"
            binding.disconnectedStateLayout.timer.visibility = View.VISIBLE
            binding.disconnectedStateLayout.locipinfo.alpha = 1.0f


        }
        startTimer()

        binding.disconnectedStateLayout.connectbutton.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({ getVpnPopCallback() }, 500)

        binding.disconnectedStateLayout.timer.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.distextcolor
            )
        )
        binding.disconnectedStateLayout.iptitle.text = "Protected IP:"

        binding.disconnectedStateLayout.connectext.text = "Disconnect"
        binding.disconnectedStateLayout.connectext.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.distextcolor
            )
        )
        isconnected = true
        arguments?.putBoolean("connect", false)
        arguments?.putBoolean("connecttonearest", false)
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

            binding.disconnectedStateLayout.locationvalue.text = vpnGeoData.geoCity.toString()

            binding.disconnectedStateLayout.ipvalue.text = vpnGeoData.geoIp.toString()

            Log.e("ipgeo", "${vpnGeoData}")
        }, { throwable: Throwable ->

        })
    }


}