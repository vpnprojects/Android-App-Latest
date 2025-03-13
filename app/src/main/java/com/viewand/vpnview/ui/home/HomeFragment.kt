package com.view.VPNView.ui.home

import android.animation.Animator
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_MUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.os.postDelayed
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieDrawable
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
    val viewModel: PopViewModal by activityViewModels()
    private var vpnGeoDataCallback: ICallback<VpnGeoData>? = null
    var appNamesList: List<String>? = null
    val appViewModal: AppViewModal by activityViewModels()
    val signUpViewModel: SignupViewModel by activityViewModels()
    var coubtrycodetonumeric: String? = null
    private val vpnPreviousState = MutableLiveData(VpnState.DISCONNECTED)
    private var totalTimeInSeconds: Long = 0
    private val handler = Handler(Looper.getMainLooper())
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = FragmentHomeBinding.inflate(inflater, container, false).also { binding = it }.root


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initClick()
        initView()

        totalTimeInSeconds = ViewVpnApplication.vpnSdk?.getConnectedTimeInSeconds()!!
        initData()
        initObserver()
    }

    private fun initObserver() {
        viewModel.latestGeoData.observe(viewLifecycleOwner) { vpnGeoData ->
            if (vpnGeoData.geoCity?.isNotEmpty() == true) {
                binding.disconnectedStateLayout.locationvalue.text = vpnGeoData.geoCity.toString()
            }
            if (vpnGeoData.geoIp?.isNotEmpty() == true) {
                binding.disconnectedStateLayout.ipvalue.text = vpnGeoData.geoIp.toString()
            }
        }
    }

    private fun initData() {
        signUpViewModel.checkIfUserExists(sessionManager.getUserName())
        signUpViewModel.isFromSignUp = false
    }

    private fun checkIfComingFromServerFragment() {
        binding.disconnectedStateLayout.mainAnim.visibility = View.VISIBLE
        val value = arguments?.getBoolean("connect", false) ?: false
        val connectToNearest = arguments?.getBoolean("connectToNearest", false) ?: false
        if (connectToNearest) {
            connectingUI()
            Handler(Looper.getMainLooper()).postDelayed({
                ViewVpnApplication.vpnSdk?.fetchGeoInfo()?.subscribe({ vpnGeoData: VpnGeoData ->
                    Log.e("GeoIPTest : ", "connectToNearest => " + vpnGeoData.toString())
                    viewModel.latestGeoData.postValue(vpnGeoData)
                    val vpnIntent = VpnService.prepare(requireContext())
                    if (vpnIntent != null) {
                        nearestReq.launch(vpnIntent)
                    } else {
                        startConnectingToNearestServer(connectToNearest)
                    }
                }, {
                    disconnectedUI()
                    Toast.makeText(requireContext(), "${it.message}", Toast.LENGTH_SHORT).show()
                })
            }, 2000L)

        } else if (value) {
            val vpnIntent = VpnService.prepare(requireContext())
            if (vpnIntent != null) {
                activityRes.launch(vpnIntent)
            } else {
                startConnectingToServer(true)
            }
        } else {
            getVpnPopCallback()
        }
    }

    private fun startConnectingToNearestServer(value: Boolean) {

        if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() != true) {
            ViewVpnApplication.vpnSdk?.prepareVpnService(this)
        }
        val (notification, notificationVpnRevoked) = handleNotification()
//        if (ViewVpnApplication.vpnSdk?.getConnectionState() == VpnState.DISCONNECTED) {
//            ViewVpnApplication.vpnSdk?.connectToNearest(
//                notification, notificationVpnRevoked, vpnConnectionConfiguration
//            )?.subscribe({
//                saveQCData()
//            })
//        } else {
//            ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({
//                if (value) {
//                    ViewVpnApplication.vpnSdk?.connectToNearest(
//                        notification, notificationVpnRevoked, vpnConnectionConfiguration
//                    )?.subscribe({
//                        saveQCData()
//                    })
//                }
//            })
//        }
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                ViewVpnApplication.vpnSdk?.connectToNearest(
                    notification, notificationVpnRevoked, vpnConnectionConfiguration
                )?.subscribe({
                    saveQCData()
                }, {
                    disconnectedUI()
                    Toast.makeText(requireContext(), it.message ?: "", Toast.LENGTH_SHORT).show()
                })
            } catch (ex: Exception) {

            }

        }, 2000L)
    }

    private fun saveQCData() {
        ViewVpnApplication.vpnSdk?.fetchGeoInfo()?.subscribe({ vpnGeoData: VpnGeoData ->
            Log.e("GeoIPTest : ", "saveQCData => " + vpnGeoData.toString())
            CoroutineScope(Dispatchers.Main).launch {
                viewModel.latestGeoData.postValue(vpnGeoData)
                try {
                    if (viewLifecycleOwner != null) {
                        qcUpdateRoom(vpnGeoData)
                    } else {
                        Handler(Looper.getMainLooper()).postDelayed({
                            qcUpdateRoom(vpnGeoData)
                        }, 1500)
                    }
                } catch (ex: Exception) {

                }
            }
        })
    }

    private fun qcUpdateRoom(vpnGeoData: VpnGeoData) {
        viewModel.updateQCServer(
            geoLongitude = vpnGeoData.geoLongitude,
            geoLatitude = vpnGeoData.geoLatitude,
            geoCity = vpnGeoData.geoCity ?: "",
            geoCountryCode = vpnGeoData.geoCountryCode
        )

    }

    private fun initClick() {
        binding.disconnectedStateLayout.connectbutton.setOnClickListener {
            binding.disconnectedStateLayout.connectingbutton.isEnabled = false
            binding.disconnectedStateLayout.connectingbutton.isClickable = false
            handler.postDelayed({
                binding.disconnectedStateLayout.connectingbutton.isEnabled = true
                binding.disconnectedStateLayout.connectingbutton.isClickable = true
            }, 1000L)
            val vpnIntent = VpnService.prepare(requireContext())
            if (vpnIntent != null) {
                activityRes.launch(vpnIntent)
            } else {
                startConnectingToServer(false)
            }
        }
        binding.disconnectedStateLayout.serverinfo.setOnClickListener {
            findNavController().navigate(R.id.serverlistFragment)
        }

        binding.disconnectedStateLayout.iptitle.setOnClickListener {
            viewModel.serverList.postValue(listOf())
            initView()
        }
    }

    private val activityRes =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                startConnectingToServer(true)

        }

    private val nearestReq =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            startConnectingToNearestServer(true)
        }

    @SuppressLint("SuspiciousIndentation")
    private fun startConnectingToServer(value: Boolean) {
        binding.disconnectedStateLayout.mainAnim.visibility = View.VISIBLE
        binding.disconnectedStateLayout.mainAnim.invalidate()
        binding.disconnectedStateLayout.mainAnim.animation = null
        if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() != true) {
            ViewVpnApplication.vpnSdk?.prepareVpnService(this)
        }

        val (notification, notificationVpnRevoked) = handleNotification()
        val lastSelectedServer = viewModel.getLastSelectedServer()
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

//            if (ViewVpnApplication.vpnSdk?.getConnectionState() != VpnState.CONNECTED) {
//                connectToVPN(
//                    tempServer, notification, notificationVpnRevoked, vpnConnectionConfiguration
//                )
//            } else {
                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({
                    if (value) {
                        connectToVPN(
                            tempServer,
                            notification,
                            notificationVpnRevoked,
                            vpnConnectionConfiguration
                        )
                    } else {
                        Handler(Looper.getMainLooper()).postDelayed({
                            try {
                                getVpnPopCallback()
                            } catch (_: Exception) {
                            }
                        }, 2000L)
                    }
                })
            //}
        }
    }

    private fun connectToVPN(
        tempServer: VpnPop,
        notification: VpnNotification,
        notificationVpnRevoked: VpnNotification,
        vpnConnectionConfiguration: VpnConnectionConfiguration
    ) {
        Log.e("connectToVPN", "Called")
        ViewVpnApplication.vpnSdk?.connect(
            tempServer, notification, notificationVpnRevoked, vpnConnectionConfiguration
        )?.subscribe(errorCallback = { onError ->
//            if (onError is NetworkUnavailableException) {
//                ViewVpnApplication.vpnSdk?.refreshToken(
//                    sessionManager.getUserName(), sessionManager.getUserPass()
//                )
//            }
            Log.e("errorCallback", onError.toString())
            if (!onError.message.isNullOrEmpty()) {
                Toast.makeText(requireContext(), onError.message ?: "", Toast.LENGTH_SHORT).show()
            }

        }, nextCallback = {
            Log.e("nextCallback", it.toString())
            Handler(Looper.getMainLooper()).postDelayed({
                getVpnPopCallback()
            }, 1000L)
        })
    }


    private fun handleNotification(): Pair<VpnNotification, VpnNotification> {
        createNotificationChannel(
            requireContext(), "VPN Notifications", "VPN Notifications"
        )
        val notification = VpnNotification(baseConnectionNotification.build(), 1)
        val notificationVpnRevoked = VpnNotification(vpnRevokedNotificationBuilder.build(), 2)
        return Pair(notification, notificationVpnRevoked)
    }

    private fun initView() {
        binding.disconnectedStateLayout.versionname.text =
            "Version: ${ViewVpnBuildConfig.VERSION_NAME}"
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

    private val baseConnectionNotification: NotificationCompat.Builder
        get() {
            val bitmapIconLarge =
                BitmapFactory.decodeResource(requireContext().resources, R.drawable.locationic)

            return NotificationCompat.Builder(
                requireContext(), "1001"
            ).setLocalOnly(false).setOngoing(true).setSmallIcon(R.drawable.notification)
                .setLargeIcon(bitmapIconLarge).setVisibility(NotificationCompat.VISIBILITY_SECRET)
                .setContentText("connected").setContentIntent(pendingOpenAppIntent)
                .setUsesChronometer(true).setShowWhen(true)
                .addAction(0, "Disconnect", pendingDisconnectIntent)
        }

    private val vpnRevokedNotificationBuilder: NotificationCompat.Builder
        get() {
            val bitmapIconLarge =
                BitmapFactory.decodeResource(requireContext().resources, R.drawable.locationic)
            return NotificationCompat.Builder(
                requireContext(), "1001"
            ).setSmallIcon(R.drawable.notification).setLargeIcon(bitmapIconLarge)
                .setContentTitle("VPN Revoked")
                .setContentText("The system revoked the VPN permission")
        }
    private val vpnConnectionConfiguration: VpnConnectionConfiguration
        get() {
            val (_, _, _, _, _, _, _) = ViewVpnApplication.vpnSdk!!.getAuthInfo()

            val username = sessionManager.getUserName()
            val password = sessionManager.getUserPass()
            val vpnText = sessionManager.getCurrentlySelectedProtocol()
            val tcpUpdProtocolSelection = sessionManager.getCurrentlySelectedtcpudpProtocol()
            var tcpudprotocol: VpnProtocolOptions = VpnProtocolOptions.PROTOCOL_UDP
            var selectedvpnprotocol: VpnConnectionProtocolOptions =
                VpnConnectionProtocolOptions.OPENVPN
            if (tcpUpdProtocolSelection == "UDP") {
                tcpudprotocol = VpnProtocolOptions.PROTOCOL_UDP
            } else if (tcpUpdProtocolSelection == "TCP") {
                tcpudprotocol = VpnProtocolOptions.PROTOCOL_TCP
            }
            when (vpnText) {
                "OpenVPN" -> {
                    selectedvpnprotocol = VpnConnectionProtocolOptions.OPENVPN
                }

                "Wireguard" -> {
                    selectedvpnprotocol = VpnConnectionProtocolOptions.WIREGUARD
                    tcpudprotocol = VpnProtocolOptions.PROTOCOL_UDP
                }

                "IKEv2" -> {
                    selectedvpnprotocol = VpnConnectionProtocolOptions.IKEV2
                }
            }

            appNamesList = appViewModal.getdiselectedapp().map { it.packagename }
            return VpnConnectionConfiguration.Builder(username, password).scrambleOn(false)
                .reconnectOn(true).port(VpnPortOptions.PORT_443).vpnProtocol(tcpudprotocol)
                .apiAuthMode(ApiAuthMode.BEARER_TOKEN_AUTH).splitTunnelApps(appNamesList!!)
                .connectionProtocol(selectedvpnprotocol).debugLevel(if (BuildConfig.DEBUG) 5 else 0)
                .build()
        }
    private val pendingOpenAppIntent: PendingIntent
        get() {
            val intentOpenApp = Intent(requireContext(), HomeFragment::class.java).apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            return PendingIntent.getActivity(
                requireContext(), 0, intentOpenApp, FLAG_MUTABLE or FLAG_UPDATE_CURRENT
            )
        }
    private val pendingDisconnectIntent: PendingIntent
        get() {
            val intentDisconnect = Intent(
                requireContext(), VpnConnectionReceiver::class.java
            ).apply { action = VpnConnectionReceiver.ACTION_DISCONNECT }
            return PendingIntent.getBroadcast(
                requireContext(), 0, intentDisconnect, FLAG_MUTABLE or FLAG_UPDATE_CURRENT
            )
        }

    override fun onPause() {
        vpnGeoDataCallback?.unsubscribe()
        vpnGeoDataCallback = null
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        checkIfComingFromServerFragment()
        when (ViewVpnApplication.vpnSdk?.getConnectionState()) {
            VpnState.CONNECTED -> {
                connectedUI()
            }

            VpnState.DISCONNECTED -> {
                val connectToNearest = arguments?.getBoolean("connectToNearest", false) ?: false
                if (!connectToNearest) {
                    disconnectedUI()
                }
            }

            VpnState.CONNECTING -> {
                if (vpnPreviousState.value != VpnState.CONNECTING) {
                    connectingUI()
                }
            }
            else -> {
                disconnectedUI()
            }
        }
        registerVpnStateListener()
    }


    private fun registerVpnStateListener(): ICallback<VpnState>? =
        ViewVpnApplication.vpnSdk?.listenToConnectState()?.subscribe({ vpnState ->
            when (vpnState.connectionState) {
                VpnState.CONNECTED -> {
                    connectedUI()
                }

                VpnState.DISCONNECTED -> {
                    val connectToNearest = arguments?.getBoolean("connectToNearest", false) ?: false
                    if (!connectToNearest) {
                        disconnectedUI()
                    }
                }

                VpnState.CONNECTING -> {
                    if (vpnPreviousState.value != VpnState.CONNECTING) {
                        connectingUI()
                    }
                }
            }
            vpnPreviousState.postValue(vpnState.connectionState)
        })

    private fun connectingUI() {
        binding.disconnectedStateLayout.mainAnim.setAnimation("connecting.json")
        binding.disconnectedStateLayout.mainAnim.visibility = View.VISIBLE
        binding.disconnectedStateLayout.mainAnim.speed = 1f
        binding.disconnectedStateLayout.mainAnim.repeatCount = LottieDrawable.INFINITE
        binding.disconnectedStateLayout.mainAnim.playAnimation()
        //handler.postDelayed({ getVpnPopCallback() }, 500)
        binding.disconnectedStateLayout.disconnectedlogo.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.locipinfo.alpha = 0.2f
        binding.disconnectedStateLayout.connectingbutton.visibility = View.VISIBLE
        binding.disconnectedStateLayout.connectbutton.visibility = View.GONE

        binding.disconnectedStateLayout.disconnectedText.text = "Connecting..."
        binding.disconnectedStateLayout.disconnectedText.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.grey)
        )
        binding.disconnectedStateLayout.disconnectedText.typeface =
            Typeface.create("inter", Typeface.BOLD)
        binding.disconnectedStateLayout.timer.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.connectext.text = "Connecting..."
        binding.disconnectedStateLayout.connectext.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.grey)
        )

        binding.disconnectedStateLayout.connectext.typeface =
            Typeface.create("inter", Typeface.BOLD)
        binding.disconnectedStateLayout.timer.visibility = View.INVISIBLE
    }

    private fun disconnectedUI() {
        binding.disconnectedStateLayout.connectingbutton.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.disconnectedlogo.visibility = View.VISIBLE
        binding.disconnectedStateLayout.disconnectedlogo.setImageResource(R.drawable.disconnectedlogo)
        binding.disconnectedStateLayout.mainAnim.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.timer.visibility = View.VISIBLE
        //handler.postDelayed({ getVpnPopCallback() }, 500)
        binding.disconnectedStateLayout.locipinfo.alpha = 1.0f
        binding.disconnectedStateLayout.connectbutton.visibility = View.VISIBLE
        binding.disconnectedStateLayout.iptitle.text = "Unprotected IP:"
        binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.location_pin)
        binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.loginbutton)
        binding.disconnectedStateLayout.connectext.text = "CONNECT"
        binding.disconnectedStateLayout.disconnectedText.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.red)
        )
        binding.disconnectedStateLayout.disconnectedText.text = "Not Connected"
    }

    private fun connectedUI() {
        if (!binding.disconnectedStateLayout.mainAnim.isAnimating) {
            showTimerCount()
            connectedStaticUI()
        } else {
            binding.disconnectedStateLayout.mainAnim.setAnimation("connected.json")
            binding.disconnectedStateLayout.mainAnim.visibility = View.VISIBLE
            binding.disconnectedStateLayout.mainAnim.repeatCount = 0
            binding.disconnectedStateLayout.mainAnim.speed = 1f
            binding.disconnectedStateLayout.mainAnim.playAnimation()
            handler.postDelayed({ highlightConnected() }, 600L)
            binding.disconnectedStateLayout.mainAnim.addAnimatorListener(object :
                Animator.AnimatorListener {
                override fun onAnimationStart(p0: Animator) {
                    binding.disconnectedStateLayout.disconnectedText.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.grey)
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
                    connectedStaticUI()
                    showTimerCount()

                }

                override fun onAnimationCancel(p0: Animator) {}
                override fun onAnimationRepeat(p0: Animator) {}

            })
        }
        //handler.postDelayed({ getVpnPopCallback() }, 500)
        arguments?.putBoolean("connect", false)
        arguments?.putBoolean("connectToNearest", false)
    }

    fun connectedStaticUI() {
        binding.disconnectedStateLayout.disconnectedlogo.visibility = View.VISIBLE
        binding.disconnectedStateLayout.disconnectedlogo.setImageResource(R.drawable.connectedlogo)
        highlightConnected()
        binding.disconnectedStateLayout.mainAnim.visibility = View.INVISIBLE
        initView()
    }

    private fun highlightConnected() {
        showTimerCount()
        binding.disconnectedStateLayout.connectingbutton.visibility = View.INVISIBLE
        binding.disconnectedStateLayout.connectbutton.visibility = View.VISIBLE
        binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.connectedbutton)

        binding.disconnectedStateLayout.disconnectedText.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.warngreen)
        )
        binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.locationglow)
        binding.disconnectedStateLayout.disconnectedText.text = "Connected"
        binding.disconnectedStateLayout.timer.visibility = View.VISIBLE
        binding.disconnectedStateLayout.locipinfo.alpha = 1.0f
        binding.disconnectedStateLayout.timer.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.distextcolor)
        )
        binding.disconnectedStateLayout.iptitle.text = "Protected IP:"
        binding.disconnectedStateLayout.connectext.text = "Disconnect"
        binding.disconnectedStateLayout.connectext.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.distextcolor)
        )
    }


    private fun showTimerCount() {
        handler.post(object : Runnable {
            override fun run() {
                val startTimeInSeconds = ViewVpnApplication.vpnSdk?.getConnectedTimeInSeconds()!!
                val hours = (startTimeInSeconds / 3600).toInt()
                val minutes = ((startTimeInSeconds % 3600) / 60).toInt()
                val seconds = (startTimeInSeconds % 60).toInt()
                val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                binding.disconnectedStateLayout.timer.text = timeString
                if (ViewVpnApplication.vpnSdk?.getConnectionState() == VpnState.CONNECTED) {
                    //getVpnPopCallback()
                }
                handler.postDelayed(this, 1000) // Update every 1 second
            }
        })
    }

    private fun createNotificationChannel(
        context: Context, channelName: String, channelDescription: String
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

    private fun getVpnPopCallback() {
        Log.e("GeoIPTest : ", "getVpnPopCallback called ")

        ViewVpnApplication.vpnSdk?.fetchGeoInfo()?.subscribe({ vpnGeoData: VpnGeoData ->
            Log.e("GeoIPTest : ", "getVpnPopCallback => " + vpnGeoData.toString())
            viewModel.latestGeoData.postValue(vpnGeoData)
            binding.disconnectedStateLayout.locationvalue.text = vpnGeoData.geoCity.toString()
            binding.disconnectedStateLayout.ipvalue.text = vpnGeoData.geoIp.toString()
        }, {
            Toast.makeText(requireContext(), "GeoIP Failed", Toast.LENGTH_SHORT).show()
        })
    }


}