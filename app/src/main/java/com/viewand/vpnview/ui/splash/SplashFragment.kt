package com.viewand.vpnview.ui.splash

import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.viewand.vpnview.R
import com.viewand.vpnview.ViewVpnApplication
import com.viewand.vpnview.databinding.FragmentSplashBinding
import com.viewand.vpnview.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : Fragment() {
    var handle = Handler()
    private lateinit var binding: FragmentSplashBinding

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return FragmentSplashBinding.inflate(layoutInflater).also { binding = it }.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        handle.postDelayed({

            if (ViewVpnApplication.vpnSdk?.isUserLoggedIn() == true) {
                findNavController().navigate(R.id.homeFragment)

            } else {
                findNavController().navigate(R.id.loginFragment)
            }


        }, 1000)
    }


}