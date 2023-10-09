package com.example.vpnview.LogIn

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentLoginBinding
import com.example.vpnview.roomdatabase.PopViewModal
import com.gentlebreeze.http.api.NetworkUnavailableException
import com.gentlebreeze.vpn.http.api.error.LoginErrorThrowable
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption

class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding

    val viewModel: PopViewModal by activityViewModels()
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

                    ViewVpnApplication.vpnSdk?.fetchAllPops(
                        SortPop(
                            SortPopOption.COUNTRY, SortOrder.DESC
                        )
                    )?.onNext{vpnPopList ->
                        val popentity=vpnPopList.map {
                                pop ->
                            com.example.vpnview.roomdatabase.VpnPopCustom(
                                id=0,
                                name = pop.name,
                                city = pop.city,
                                country = pop.country,
                                countryCode = pop.countryCode,
                                latitude = pop.latitude,
                                longitude = pop.longitude,
                                serverCount = pop.serverCount,
                                isFav = false,
                                isserverconnected = false

                            )

                        }
                        viewModel.insert(popentity)
                        viewModel.isInsertCompleted.observe(viewLifecycleOwner){
                            if(it == true){
                                requireActivity().runOnUiThread {
                                    findNavController().navigate(R.id.homeFragment)

                                }
                            }
                        }

                    }?.onError {
                            throwable ->
                        throwable.printStackTrace()
                    }?.subscribe()

                    // Save any preferences or check any LoginResponse object properties in here
if(isprogressbarvisible){
    binding.progress.visibility=View.GONE
    isprogressbarvisible=false
}
                    Log.e("sdfsdfsf", "logged in")


                    // Send the user to another activity in here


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