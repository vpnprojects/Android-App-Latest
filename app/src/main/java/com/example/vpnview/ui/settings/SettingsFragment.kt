package com.example.vpnview.ui.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat.finishAffinity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentSettingsBinding
import com.example.vpnview.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding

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
            ViewVpnApplication.vpnSdk?.logout()
                ?.subscribe({ unit ->
                    // Handle any action after a successful log out
                    findNavController().navigate(R.id.loginFragment)

                }) { throwable ->
                    // Handle and manipulate errors in here
                    throwable.printStackTrace()
                    Log.e("logout error", "${throwable.message}")

                }
        }
    }

    private fun initView() {
binding.emailidsettings.text = sessionManager.getUserName()
    }
}