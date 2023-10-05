package com.example.vpnview.LogIn

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentLoginBinding
import com.gentlebreeze.http.api.NetworkUnavailableException
import com.gentlebreeze.vpn.http.api.error.LoginErrorThrowable

class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding

    private lateinit var viewModel: LoginViewModel
var isprogressbarvisible=false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.e("enter", "enter view")

        binding.loginbutton.setOnClickListener {
            val sharedPreferences =
                requireContext().getSharedPreferences("userinfo", Context.MODE_PRIVATE)

            // Write data to SharedPreferences
            val editor = sharedPreferences.edit()
            // Save the changes

            Log.e("enter", "enter button")
if (isprogressbarvisible==false){
    binding.progress.visibility=View.VISIBLE
    isprogressbarvisible=true
}
            ViewVpnApplication.vpnSdk?.loginWithUsername(
                binding.emailET.text.toString(), binding.passwordedit.text.toString()
            )
                ?.subscribe({ (accessToken, refreshToken, accountType, accountStatus, accessExpireEpoch, subEndEpoch, email) ->
                    editor.putString("username", binding.emailET.text.toString())
                    editor.putString("password", binding.passwordedit.text.toString())
                    editor.apply()
                    // Save any preferences or check any LoginResponse object properties in here
if(isprogressbarvisible){
    binding.progress.visibility=View.GONE
    isprogressbarvisible=false
}
                    Log.e("sdfsdfsf", "logged in")


                    // Send the user to another activity in here
                    requireActivity().runOnUiThread {
                        findNavController().navigate(R.id.homeFragment)

                    }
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