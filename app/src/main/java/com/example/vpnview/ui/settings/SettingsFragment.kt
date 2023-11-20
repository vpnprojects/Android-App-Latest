package com.example.vpnview.ui.settings

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat.finishAffinity
import androidx.core.os.postDelayed
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentSettingsBinding
import com.example.vpnview.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding
    var handle = Handler()
    var isprogressbarvisible = false

    @Inject
    lateinit var sessionManager: SessionManager
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return FragmentSettingsBinding.inflate(layoutInflater).also { binding = it }.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initClickListener()
    }

    private fun initClickListener() {
        binding.killswitchconstraint.setOnClickListener {
            val intent = Intent("android.net.vpn.SETTINGS")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
        binding.diagonisticconstraint.setOnClickListener {
            findNavController().navigate(R.id.diagonisticFragment)

        }
        binding.protocolconstraint.setOnClickListener {
            findNavController().navigate(R.id.protocolsFragment)
        }
        binding.changeplanbutton.setOnClickListener {
            findNavController().navigate(R.id.pricingFragment)
        }
        binding.splittunelconstraint.setOnClickListener {
            findNavController().navigate(R.id.split_TunnelFragment)
        }
        binding.logoutconstraint.setOnClickListener {
            if (isprogressbarvisible == false) {
                binding.progress.visibility = View.VISIBLE
                isprogressbarvisible = true
            }

            CoroutineScope(Dispatchers.IO).launch {

                ViewVpnApplication.vpnSdk?.logout()
                    ?.subscribe({ unit ->
                        if (isprogressbarvisible) {
                            binding.progress.visibility = View.GONE
                            isprogressbarvisible = false
                        }
                        ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({


                        }) { throwable ->
                            Log.e("connect problem", "not disconnected, ${throwable.message}")
                        }

                        // Handle any action after a successful log out
                        findNavController().popBackStack()
                        findNavController().navigate(R.id.loginFragment)

                    }) { throwable ->
                        // Handle and manipulate errors in here
                        throwable.printStackTrace()

                        Log.e("logout error", "${throwable.cause}")

                    }
            }
        }

        /*
                binding.logoutconstraint.setOnClickListener {

                    CoroutineScope(Dispatchers.IO).launch {
                        ViewVpnApplication.vpnSdk?.logout()
                            ?.subscribe({ unit ->
                                // Handle any action after a successful log out
                                findNavController().popBackStack()
                                findNavController().navigate(R.id.loginFragment)

                            }) { throwable ->
                                // Handle and manipulate errors in here
                                throwable.printStackTrace()

                                Log.e("logout error", "${throwable.cause}")

                            }
                    }
                }
        */
    }

    private fun initView() {
binding.emailidsettings.text = sessionManager.getUserName()
    }
}