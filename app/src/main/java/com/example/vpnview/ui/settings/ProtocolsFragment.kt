package com.example.vpnview.ui.settings

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentProtocolsBinding
import com.example.vpnview.utils.SessionManager
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class ProtocolsFragment : Fragment() {
    private lateinit var binding: FragmentProtocolsBinding
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentProtocolsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backbuttonnprotocol.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)

        }
        binding.radiogroup.setOnCheckedChangeListener { radioGroup, i ->
            val radioButton = view.findViewById<RadioButton>(i)

            sessionManager.setCurrentlySelectedProtocol(radioButton.text.toString())
        }
        val vpnText = sessionManager.getCurrentlySelectedProtocol()
        if (vpnText == "OpenVPN") {
            binding.openradio.isChecked = true
        } else if (vpnText == "Wireguard") {
            binding.wireradio.isChecked = true
        } else if (vpnText == "IKEv2") {
            binding.ikradio.isChecked = true
        } else if (vpnText == "IPSec") {
            binding.ipradio.isChecked = true
        } else {
            binding.ikradio.isChecked = false
            binding.ipradio.isChecked = false
            binding.openradio.isChecked = false
            binding.wireradio.isChecked = false


        }

//        getVpnPopCallback()
    }

    fun getVpnPopCallback(): ICallback<List<VpnPop>>? {
        return ViewVpnApplication.vpnSdk?.fetchAllPops(
            SortPop(
                SortPopOption.COUNTRY, SortOrder.DESC
            )
        )?.onNext { vpnPopsList ->

            // Manipulate vpnPop List like set it into a Recycler View Adapter
            Log.e("sdfsdfsf", "{$vpnPopsList}")
        }?.onError { throwable ->
            throwable.printStackTrace()
            // Handle any error scenario in here
        }?.subscribe()
    }

}