package com.example.vpnview.Home

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.FLAG_MUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.data.VpnConnectionReceiver
import com.example.vpnview.databinding.FragmentHomeBinding
import com.gentlebreeze.vpn.db.sqlite.BuildConfig
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnConnectionConfiguration
import com.gentlebreeze.vpn.sdk.model.VpnConnectionProtocolOptions
import com.gentlebreeze.vpn.sdk.model.VpnNotification
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.model.VpnPortOptions
import com.gentlebreeze.vpn.sdk.model.VpnProtocolOptions
import com.gentlebreeze.vpn.sdk.model.VpnState
import timber.log.Timber

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    var callbackState: ICallback<VpnState>? = null
    var isconnected: Boolean = false
    var value:Boolean=false

//    val appContext=requireContext().applicationContext

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        Log.e("createview","in createview")
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.e("view create","in view created")
value=arguments?.getBoolean("connect",false)?:false
        Log.e("value","{$value}")

        if(value){
            Log.e("enter value condition","in value")

            try {
                if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() == true) {
                    createNotificationChannel(
                        requireContext(),
                        "1001",
                        "VPN Notifications",
                        "VPN Notifications"
                    )
                    val notification = VpnNotification(
                        baseConnectionNotification.build(), 1
                    )

                    val notificationVpnRevoked = VpnNotification(
                        vpnRevokedNotificationBuilder.build(), 2
                    )
                    val sharedPreferences =
                        requireContext().getSharedPreferences("userinfo", Context.MODE_PRIVATE)

                    // Write data to SharedPreferences

                    val name = sharedPreferences.getString("name", "")
                    val city = sharedPreferences.getString("city", "")
                    val country = sharedPreferences.getString("country", "")
                    val countryCode = sharedPreferences.getString("countryCode", "")
                    val latitude = sharedPreferences.getFloat("latitude", 0.0F)
                    val longitude = sharedPreferences.getFloat("longitude", 0.0F)
                    val serverCount = sharedPreferences.getInt("serverCount", 0)


                    val tempItem = VpnPop(
                        name!!,
                        city!!,
                        country!!,
                        countryCode!!,
                        latitude.toDouble(),
                        longitude.toDouble(),
                        serverCount,
                    )

                    if (isconnected == false) {
                        ViewVpnApplication.vpnSdk?.connect(
                            tempItem,
                            notification,
                            notificationVpnRevoked,
                            vpnConnectionConfiguration
                        )?.subscribe({
                            // Check the current connection information
                            val connectionInfo = ViewVpnApplication.vpnSdk!!.getConnectionInfo()
                            val connectedstate = ViewVpnApplication.vpnSdk?.getConnectionState()
                            Log.e("in value condition conect","connected")

                            /*   CONNECTED: 0
                       CONNECTING: 1
                       DISCONNECTED: 2
                       DISCONNECTED_ERROR: 3*/
                            Log.e("state", "${connectedstate}")
                            if (connectedstate == 0) {
                                isconnected = true

                            }
                            Timber.i("Server IP Address: ${connectionInfo.ipAddress}")
                        }, { throwable ->
                            Log.e("connect problem", "not connected")
                        })
                    }


                } else {
                    ViewVpnApplication.vpnSdk?.prepareVpnService(this)
                }
            } catch (ex: ActivityNotFoundException) {
                ex.printStackTrace()
                Log.e("prepare", "not prepared")
                // Handle here any error if was impossible to execute prepare vpn
            }        }
        initClick()
        initView()

    }

    private fun initClick() {
        binding.disconnectedStateLayout.connectbutton.setOnClickListener {
            Log.e("in connectedbutton","in connected button")

            connectfunc()
        }
    }
    private fun connectfunc(){
        try {
            if (ViewVpnApplication.vpnSdk?.isVpnServicePrepared() == true) {
                createNotificationChannel(
                    requireContext(),
                    "1001",
                    "VPN Notifications",
                    "VPN Notifications"
                )
                val notification = VpnNotification(
                    baseConnectionNotification.build(), 1
                )

                val notificationVpnRevoked = VpnNotification(
                    vpnRevokedNotificationBuilder.build(), 2
                )
                val sharedPreferences =
                    requireContext().getSharedPreferences("userinfo", Context.MODE_PRIVATE)

                // Write data to SharedPreferences

                val name = sharedPreferences.getString("name", "")
                val city = sharedPreferences.getString("city", "")
                val country = sharedPreferences.getString("country", "")
                val countryCode = sharedPreferences.getString("countryCode", "")
                val latitude = sharedPreferences.getFloat("latitude", 0.0F)
                val longitude = sharedPreferences.getFloat("longitude", 0.0F)
                val serverCount = sharedPreferences.getInt("serverCount", 0)


                val tempItem = VpnPop(
                    name!!,
                    city!!,
                    country!!,
                    countryCode!!,
                    latitude.toDouble(),
                    longitude.toDouble(),
                    serverCount,
                )

                if (isconnected == false) {
                    ViewVpnApplication.vpnSdk?.connect(
                        tempItem,
                        notification,
                        notificationVpnRevoked,
                        vpnConnectionConfiguration
                    )?.subscribe({
                        // Check the current connection information
                        val connectionInfo = ViewVpnApplication.vpnSdk!!.getConnectionInfo()
                        val connectedstate = ViewVpnApplication.vpnSdk?.getConnectionState()
                        Log.e("in connected button connect","connectd")

                        /*   CONNECTED: 0
                   CONNECTING: 1
                   DISCONNECTED: 2
                   DISCONNECTED_ERROR: 3*/
                        Log.e("state", "${connectedstate}")
                        if (connectedstate == 0) {
                            isconnected = true

                        }
                        Timber.i("Server IP Address: ${connectionInfo.ipAddress}")
                    }, { throwable ->
                        Log.e("connect problem", "not connected")
                    })
                } else if (isconnected) {

                    ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({
                        isconnected = false
                        Log.e("in connected button disconnect","disconnected")

                    }


                    ) { throwable ->
                        Log.e("connect problem", "not disconnected")

                    }
                }


            } else {
                ViewVpnApplication.vpnSdk?.prepareVpnService(this)
            }
        } catch (ex: ActivityNotFoundException) {
            ex.printStackTrace()
            Log.e("prepare", "not prepared")
            // Handle here any error if was impossible to execute prepare vpn
        }
    }

    private fun initView() {
        binding.disconnectedStateLayout.root.visibility = View.VISIBLE
        val sharedPreferences =
            requireContext().getSharedPreferences("userinfo", Context.MODE_PRIVATE)

        // Write data to SharedPreferences
        Log.e("in init view","in initview")

        val name = sharedPreferences.getString("name", "")
        val city = sharedPreferences.getString("city", "California, server- 109")
        val country = sharedPreferences.getString("country", "United State")
        val countryCode = sharedPreferences.getString("countryCode", "")
        val latitude = sharedPreferences.getFloat("latitude", 0.0F)
        val longitude = sharedPreferences.getFloat("longitude", 0.0F)
        val serverCount = sharedPreferences.getInt("serverCount", 0)
        binding.disconnectedStateLayout.countryname.text = country
        binding.disconnectedStateLayout.cityinfo.text = city
        binding.disconnectedStateLayout.notification.setOnClickListener {
            findNavController().navigate(
                R.id.notificationFragment
            )

        }
    }

    val baseConnectionNotification: NotificationCompat.Builder
        get() {
            val bitmapIconLarge = BitmapFactory.decodeResource(
                requireContext().resources, R.drawable.locationic
            )

            return NotificationCompat.Builder(
                requireContext(),
                "1001"
            )
                .setLocalOnly(false)
                .setOngoing(true)
                .setSmallIcon(R.drawable.notification)
                .setLargeIcon(bitmapIconLarge)
                .setVisibility(NotificationCompat.VISIBILITY_SECRET)
                .setContentText("Connected")
                .setContentIntent(pendingOpenAppIntent)
                .setUsesChronometer(true)
                .setShowWhen(true)
                .addAction(0, "Disconnect", pendingDisconnectIntent)
        }

    val vpnRevokedNotificationBuilder: NotificationCompat.Builder
        get() {
            val bitmapIconLarge = BitmapFactory.decodeResource(
                requireContext().resources, R.drawable.locationic
            )

            return NotificationCompat.Builder(
                requireContext(),
                "1001"
            )
                .setSmallIcon(R.drawable.notification)
                .setLargeIcon(bitmapIconLarge)
                .setContentTitle("VPN Revoked")
                .setContentText("The system revoked the VPN permission")
        }
    val vpnConnectionConfiguration: VpnConnectionConfiguration
        get() {
            // Create your own routine to saved and retrieve user credentials
            val (_, _, _, _, _, vpnAuthUsername, vpnAuthPassword) =
                ViewVpnApplication.vpnSdk!!.getAuthInfo()
            val sharedPreferences =
                requireContext().getSharedPreferences("userinfo", Context.MODE_PRIVATE)


            val username = vpnAuthUsername ?: sharedPreferences.getString("username", "")
            val password = vpnAuthPassword ?: sharedPreferences.getString("password", "")

            return VpnConnectionConfiguration.Builder(username!!, password!!)
                .scrambleOn(false)
                .reconnectOn(true)
                .port(VpnPortOptions.PORT_443)
                .vpnProtocol(VpnProtocolOptions.PROTOCOL_UDP)
                .connectionProtocol(VpnConnectionProtocolOptions.OPENVPN)
                .debugLevel(if (BuildConfig.DEBUG) 5 else 0)
                .build()
        }
    val pendingOpenAppIntent: PendingIntent
        get() {
            val intentOpenApp = Intent(requireContext(), HomeFragment::class.java)
            intentOpenApp.action = Intent.ACTION_MAIN
            intentOpenApp.addCategory(Intent.CATEGORY_LAUNCHER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return PendingIntent.getActivity(
                    requireContext(), 0,
                    intentOpenApp, FLAG_MUTABLE or FLAG_UPDATE_CURRENT
                )
            } else {
                return PendingIntent.getActivity(
                    requireContext(), 0,
                    intentOpenApp, FLAG_MUTABLE or 0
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
                    requireContext(), 0,
                    intentDisconnect, FLAG_MUTABLE or FLAG_UPDATE_CURRENT
                )
            } else {
                return PendingIntent.getActivity(
                    requireContext(), 0,
                    intentDisconnect, FLAG_MUTABLE or 0
                )
            }

        }

    override fun onResume() {
        super.onResume()
        callbackState = registerVpnStateListener()
    }

    private fun registerVpnStateListener(): ICallback<VpnState>? =
        ViewVpnApplication.vpnSdk?.listenToConnectState()?.subscribe(
            { vpnState ->
                when (vpnState.connectionState) {
                    VpnState.CONNECTED -> {
                        Log.e("in vpnstate connect","in connected state ui")

                        binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.locationglow)
                        binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.connectedbutton)
                        binding.disconnectedStateLayout.connectext.text = "Disconnect"
                        binding.disconnectedStateLayout.disconnectedText.setTextColor(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.warngreen
                            )
                        )
                        binding.disconnectedStateLayout.disconnectedText.text = "Connected"
                    }

                    VpnState.DISCONNECTED -> {
                        Log.e("in disconnedted state","in disconnected state ui")

                        binding.disconnectedStateLayout.locationpinimage.setImageResource(R.drawable.location_pin)

                        binding.disconnectedStateLayout.connectbutton.setBackgroundResource(R.drawable.loginbutton)
                        binding.disconnectedStateLayout.connectext.text = "Connect"
                        binding.disconnectedStateLayout.disconnectedText.setTextColor(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.red
                            )
                        )
                        binding.disconnectedStateLayout.disconnectedText.text = "Not Connected"
                    }

                }
            }
        ) { throwable ->
            throwable.printStackTrace()
            Log.e("error in ui change", "error in ui change")
        }

    fun createNotificationChannel(
        context: Context,
        channelId: String,
        channelName: String,
        channelDescription: String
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

    /* override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
         super.onActivityResult(requestCode, resultCode, data)
         if (resultCode == RESULT_OK && requestCode == VPN_PREPARE) {
             startVpnConnection()
         } else {
             //Canceled
         }
     }*/

}