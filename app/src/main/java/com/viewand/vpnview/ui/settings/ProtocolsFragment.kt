package com.view.VPNView.ui.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentProtocolsBinding
import com.view.VPNView.utils.SessionManager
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
        setCurrentlySelectedProtocol()/*binding.radiogroup.setOnCheckedChangeListener { radioGroup, i ->
            val radioButton = view.findViewById<RadioButton>(i)
            Log.e("radioButton","${i}")

            radioButton.setOnClickListener {
                Log.e("protocolradip","")
                showPopupDialog(radioButton.text.toString())
            }

        }*/
        binding.wireradio.setOnClickListener {
            Log.e("protocolradip", "")
            showPopupDialog(binding.wireradio.text.toString())
        }
        binding.openradio.setOnClickListener {
            Log.e("protocolradip", "")
            showPopupDialog(binding.openradio.text.toString())
        }
        binding.openvpnback.setOnClickListener {
            if (binding.tcpupdprotocolconstraint.visibility == View.VISIBLE) {
                binding.tcpupdprotocolconstraint.visibility = View.GONE
                binding.openvpnback.setImageResource(R.drawable.arrow)

            } else {
                binding.tcpupdprotocolconstraint.visibility = View.VISIBLE
                binding.openvpnback.setImageResource(R.drawable.arroddown)
            }
        }
        binding.tcpradio.setOnClickListener {
            showPopupDialogfortcpudp("TCP")
        }
        binding.udpradio.setOnClickListener {
            showPopupDialogfortcpudp("UDP")
        }

        tcpupdcheckfunction()
        vpnprotocolfunction()
    }

    private fun vpnprotocolfunction() {
        val vpnText = sessionManager.getCurrentlySelectedProtocol()
        Log.e("selectedprotocol", "${vpnText}")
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
            binding.openradio.isChecked = true

            binding.wireradio.isChecked = false


        }
    }

    private fun tcpupdcheckfunction() {
        val tcpudpvpnText = sessionManager.getCurrentlySelectedtcpudpProtocol()
        if (tcpudpvpnText == "UDP") {
            binding.udpradio.isChecked = true
            binding.tcpradio.isChecked = false
        } else if (tcpudpvpnText == "TCP") {
            binding.udpradio.isChecked = false
            binding.tcpradio.isChecked = true
        }
    }

    private fun setTcpChecked(isChecked: Boolean = true) {
        if (isChecked) {
            binding.tcpradio.isChecked = true
            binding.udpradio.isChecked = false
        } else {
            binding.udpradio.isChecked = true
            binding.tcpradio.isChecked = false
        }
    }

    private fun showPopupDialogfortcpudp(text: String) {
        val tcpudpvpnText = sessionManager.getCurrentlySelectedtcpudpProtocol()
        if (text != tcpudpvpnText) {
            val alertDialogBuilder =
                MaterialAlertDialogBuilder(requireContext(), R.style.MaterialAlertDialog_rounded)

            alertDialogBuilder.setTitle("Do you want to change to " + text + " Protocol")
            alertDialogBuilder.setPositiveButton("Yes") { _, _ ->
                sessionManager.setCurrentlySelectedtcpudpProtocol(text)
                if (text == "UDP") {
                    setTcpChecked(false)
                } else if (text == "TCP") {
                    setTcpChecked()
                }
                ViewVpnApplication.vpnSdk?.disconnect()
            }
            alertDialogBuilder.setNegativeButton("No") { _, _ ->
                setCurrentlySelectedProtocol()
            }
            val alertDialog = alertDialogBuilder.create()
            alertDialog.setCanceledOnTouchOutside(false)
            alertDialog.setOnShowListener {
                alertDialog.setCanceledOnTouchOutside(false)
            }
            alertDialog.show()
        }
    }

    private fun setCurrentlySelectedProtocol() {
        val vpnText = sessionManager.getCurrentlySelectedtcpudpProtocol()
        if (vpnText == "UDP") {
            setTcpChecked(false)
        } else if (vpnText == "TCP") {
            setTcpChecked()
        } else {
            setTcpChecked()
        }
    }

    private fun showPopupDialog(text: String) {
        val alertDialogBuilder =
            MaterialAlertDialogBuilder(requireContext(), R.style.MaterialAlertDialog_rounded)
        alertDialogBuilder.setTitle("Do you want to change to " + text + " Protocol")

        alertDialogBuilder.setPositiveButton("Yes") { _, _ ->
            sessionManager.setCurrentlySelectedProtocol(text)
            val vpnText = sessionManager.getCurrentlySelectedProtocol()
            if (vpnText == "OpenVPN") {
                binding.wireradio.isChecked = false
            } else if (vpnText == "Wireguard") {
                binding.openradio.isChecked = false
            }

            ViewVpnApplication.vpnSdk?.disconnect()
        }

        alertDialogBuilder.setNegativeButton("No") { _, _ ->
            val vpnText = sessionManager.getCurrentlySelectedProtocol()
            if (vpnText == "OpenVPN") {

                binding.openradio.isChecked = true
                binding.wireradio.isChecked = false
            } else if (vpnText == "Wireguard") {
                binding.wireradio.isChecked = true
                binding.openradio.isChecked = false


            } else {
                binding.openradio.isChecked = true
                binding.wireradio.isChecked = false


            }


        }

        alertDialogBuilder.setOnCancelListener {}

        val alertDialog = alertDialogBuilder.create()

        // Set canceledOnTouchOutside to false
        alertDialog.setCanceledOnTouchOutside(false)

        // Set an OnShowListener to ensure the canceledOnTouchOutside behavior
        alertDialog.setOnShowListener {
            alertDialog.setCanceledOnTouchOutside(false)
        }

        alertDialog.show()
    }

    fun onRadioButtonClicked(view: View) {
        if (view is RadioButton) {
            // Check the clicked RadioButton
            view.isChecked = true

            // Uncheck the other RadioButton
            val openradio = binding.openradio
            val wireradio = binding.wireradio

            if (view.id == openradio.id) {
                openradio.isChecked = false
            } else if (view.id == wireradio.id) {
                wireradio.isChecked = false
            }
        }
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