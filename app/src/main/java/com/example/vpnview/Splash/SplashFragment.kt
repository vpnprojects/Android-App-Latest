package com.example.vpnview.Splash

import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentSplashBinding

class SplashFragment : Fragment() {
    var handle = Handler()
    private lateinit var binding: FragmentSplashBinding


    private lateinit var viewModel: SplashViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return FragmentSplashBinding.inflate(layoutInflater).also { binding = it }.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        lifecycleScope.launchWhenResumed{
//
//        }
        handle.postDelayed({
            if (ViewVpnApplication.vpnSdk?.isUserLoggedIn()==true){
                findNavController().navigate(R.id.homeFragment)

            }
            else {
                findNavController().navigate(R.id.loginFragment)
            }

        }, 2000)
    }


}