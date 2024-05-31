package com.view.VPNView.ui.settings

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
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
           // 7521d970c842c3efd60adbe83b62275d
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
        val epoch: Long = sessionManager.getExpireEpoch().toLong()
        val expiry = Date(epoch * 1000)
        if (epoch == 0L) {
            val dateFormated = "Expires on: 0000:00:00"
            binding.expirationtext.text = dateFormated.toString()
        } else {
            val dateFormated = "Expires on: " + SimpleDateFormat("dd MMM yy").format(expiry)
            binding.expirationtext.text = dateFormated.toString()
        }
        val planCode = sessionManager.getSubsPlanName()
        binding.subscriptiontext.text = if (planCode == "1month") {
            "1 Month Subscription"
        } else if (planCode == "12month") {
            "12 Month Subscription"
        } else {
            "Free Subscription"
        }
    }
}