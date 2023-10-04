package com.example.vpnview.settings

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentHomeBinding
import com.example.vpnview.databinding.FragmentProtocolsBinding
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption

class ProtocolsFragment : Fragment() {
private lateinit var binding:FragmentProtocolsBinding
    companion object {
        fun newInstance() = ProtocolsFragment()
    }

    private lateinit var viewModel: ProtocolsViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentProtocolsBinding.inflate(inflater,container,false)
        return binding.root    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(ProtocolsViewModel::class.java)
        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.backbuttonnprotocol
            .setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)

            }
//        getVpnPopCallback()
    }
    fun getVpnPopCallback(): ICallback<List<VpnPop>>? {
        return ViewVpnApplication.vpnSdk
            ?.fetchAllPops(SortPop(SortPopOption.COUNTRY, SortOrder.DESC))
            ?.onNext { vpnPopsList ->

                // Manipulate vpnPop List like set it into a Recycler View Adapter
                Log.e("sdfsdfsf", "{$vpnPopsList}")
            }
            ?.onError { throwable ->
                throwable.printStackTrace()
                // Handle any error scenario in here
            }
            ?.subscribe()
    }

}