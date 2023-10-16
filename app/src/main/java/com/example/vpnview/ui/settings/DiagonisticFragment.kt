package com.example.vpnview.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentDiagonisticBinding
import com.example.vpnview.ui.logs.LogCallBack
import com.example.vpnview.ui.logs.interfaces.GetApplicationLogsContract

class DiagonisticFragment : Fragment() {
    private lateinit var binding: FragmentDiagonisticBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentDiagonisticBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.backbutton.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }

        initData()
    }

    private fun initData() {
//        LogCallBack.providesLogsInteractor().execute().subscribe({
//
//        }){
//
//        }
    }

}