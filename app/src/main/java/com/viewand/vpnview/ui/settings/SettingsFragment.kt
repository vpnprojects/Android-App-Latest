package com.view.VPNView.ui.settings

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.gentlebreeze.vpn.sdk.model.VpnState
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentSettingsBinding
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.ui.signup.SignupViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import javax.inject.Inject

@AndroidEntryPoint

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding
    var handle = Handler()
    var isprogressbarvisible = false
    val signUpViewModel: SignupViewModel by activityViewModels()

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
        initData()
        initView()
        initClickListener()
    }

    private fun initData() {
        signUpViewModel.checkIfUserExists(sessionManager.getUserName() ?: "")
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

        binding.deleteConstraint.setOnClickListener {
        }
        binding.logoutconstraint.setOnClickListener {
            if (!isprogressbarvisible) {
                binding.progress.visibility = View.VISIBLE
                isprogressbarvisible = true
            }
            if (ViewVpnApplication.vpnSdk?.getConnectionState() == VpnState.DISCONNECTED) {
                checkTokenValidity()
            } else {
                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({ checkTokenValidity() })
            }
        }
    }

    private fun checkTokenValidity() {
        if (ViewVpnApplication.vpnSdk?.isAccessTokenValid() == true) {
            directLogout()
        } else {
            ViewVpnApplication.vpnSdk?.refreshToken(
                sessionManager.getUserName(), sessionManager.getUserPass()
            )?.subscribe({
                directLogout()
            }, {
                Toast.makeText(
                    requireContext(),
                    "Failed to logout due to expired user token.",
                    Toast.LENGTH_SHORT
                ).show()
            })
        }
    }

    private fun directLogout() {
        CoroutineScope(Dispatchers.IO).launch {
            ViewVpnApplication.vpnSdk?.logout()?.subscribe({
                CoroutineScope(Dispatchers.Main).launch {
                    if (isprogressbarvisible) {
                        binding.progress.visibility = View.GONE
                        isprogressbarvisible = false
                    }
                    sessionManager.setSubsPlanName("")
                    findNavController().popBackStack()
                    findNavController().navigate(R.id.loginFragment)
                }
            }, { response ->
            })
        }

    }

    private fun initView() {
        binding.emailidsettings.text = sessionManager.getUserName()
        val planCode = sessionManager.getSubsPlanName()
        binding.premiumtext.text = if (planCode == "1month") {
            "1-Month Plan Active"
        } else if (planCode == "12month") {
            "1-Year Plan Active"
        } else {
            "Cancelled"
        }
        val epoch: Long = sessionManager.getExpireEpoch().toLong()
        val expiry = Date(epoch * 1000)
        if (epoch == 0L) {
            val dateFormated = "Expires on: 0000:00:00"
            binding.expirationtext.text = dateFormated.toString()
        } else {
            val dateFormated = "Expires on: " + SimpleDateFormat("dd MMM yy").format(expiry)
            binding.expirationtext.text = dateFormated.toString()
        }

        binding.subscriptiontext.text = if (planCode == "1month") {
            "1-Month Plan Active"
        } else if (planCode == "12month") {
            "12-Month Plan Active"
        } else {
            "Cancelled"
        }
    }
}