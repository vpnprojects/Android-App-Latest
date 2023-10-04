package com.example.vpnview.settings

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
import com.example.vpnview.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private lateinit var binding: FragmentSettingsBinding

    companion object {
        fun newInstance() = SettingsFragment()
    }

    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return FragmentSettingsBinding.inflate(layoutInflater).also { binding = it }.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initClickListener()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)
        // TODO: Use the ViewModel
    }

    private fun initClickListener() {
        binding.diagonisticconstraint.setOnClickListener {
            findNavController().navigate(R.id.diagonisticFragment)

        }
        binding.protocolconstraint.setOnClickListener {
            findNavController().navigate(R.id.protocolsFragment)
        }
        binding.changeplanbutton.setOnClickListener {
            findNavController().navigate(R.id.pricingFragment)
        }
        binding.logoutconstraint.setOnClickListener {
            ViewVpnApplication.vpnSdk?.logout()
                ?.subscribe({ unit ->
                    // Handle any action after a successful log out
                    findNavController().navigate(R.id.loginFragment)

                }) { throwable ->
                    // Handle and manipulate errors in here
                    throwable.printStackTrace()
                    Log.e("1233", "${throwable.message}")

                }
        }
    }

    private fun initView() {

    }
}