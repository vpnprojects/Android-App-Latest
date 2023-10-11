package com.example.vpnview.ui.login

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
import com.example.vpnview.utils.SessionManager
import com.gentlebreeze.vpn.sdk.model.VpnConnectionProtocolOptions
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding

    val viewModel: PopViewModal by activityViewModels()
    var isprogressbarvisible = false

    @Inject
    lateinit var sessionManager: SessionManager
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

            Log.e("enter", "enter button")
            if (isprogressbarvisible == false) {
                binding.progress.visibility = View.VISIBLE
                isprogressbarvisible = true
            }

            ViewVpnApplication.vpnSdk?.loginWithUsername(
                binding.emailET.text.toString(), binding.passwordedit.text.toString()
            )
                ?.subscribe({ (accessToken, refreshToken, accountType, accountStatus, accessExpireEpoch, subEndEpoch, email) ->
                    sessionManager.setUserName(binding.emailET.text.toString())
                    sessionManager.setUserPass(binding.passwordedit.text.toString())
                    fetchallpops()
                    if (isprogressbarvisible) {
                        binding.progress.visibility = View.GONE
                        isprogressbarvisible = false
                    }
                })
                { throwable ->
                    throwable.printStackTrace()
                }
        }

    }

    private fun fetchallpops() {
        ViewVpnApplication.vpnSdk?.fetchAllPops(
            SortPop(
                SortPopOption.COUNTRY, SortOrder.DESC
            )
        )?.onNext { vpnPopList ->
            val popentity = vpnPopList.map { pop ->
                com.example.vpnview.roomdatabase.VpnPopCustom(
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
            viewModel.isInsertCompleted.observe(viewLifecycleOwner) {
                if (it == true) {
                    requireActivity().runOnUiThread {
                        findNavController().navigate(R.id.homeFragment)
                    }
                }
            }
        }?.onError { throwable ->
            throwable.printStackTrace()
        }?.subscribe()
    }

    private fun fetchpopbyvpnprotocol() {
        ViewVpnApplication.vpnSdk?.fetchPopsByCountryQueryAndVpnProtocol(
            "", VpnConnectionProtocolOptions.OPENVPN.toString()
        )?.onNext { vpnPopList ->
            val popentity = vpnPopList.map { pop ->
                com.example.vpnview.roomdatabase.VpnPopCustom(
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
            viewModel.isInsertCompleted.observe(viewLifecycleOwner) {
                if (it == true) {
                    requireActivity().runOnUiThread {
                        findNavController().navigate(R.id.homeFragment)

                    }
                }
            }

        }?.onError {

        }?.subscribe()
    }

}