package com.example.vpnview.LogIn

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentLoginBinding
import com.gentlebreeze.http.api.NetworkUnavailableException
import com.gentlebreeze.vpn.http.api.error.LoginErrorThrowable

class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding

    companion object {
        fun newInstance() = LoginFragment()
    }

    private lateinit var viewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(LoginViewModel::class.java)
        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.loginbutton.setOnClickListener {

            Log.e("enter", "enter button")

            ViewVpnApplication.vpnSdk?.loginWithUsername(
                binding.emailET.text.toString(), binding.passwordedit.text.toString()
            )
                ?.subscribe({ (accessToken, refreshToken, accountType, accountStatus, accessExpireEpoch, subEndEpoch, email) ->

                    // Save any preferences or check any LoginResponse object properties in here

                    Log.e("sdfsdfsf", "logged in")
                    // Send the user to another activity in here
                    findNavController().navigate(R.id.homeFragment)
                })
                { throwable ->
                    if (throwable is NetworkUnavailableException) {
                        Log.e("1233", "${throwable.message}")

                    } else if (throwable is LoginErrorThrowable) {
                        Log.e("1232", "${throwable.message}")

                    } else {
                        Log.e("1231", "${throwable.message}")

                    }


                    throwable.printStackTrace()

                    // Handle and manipulate errors in here
                }

        }

    }

}