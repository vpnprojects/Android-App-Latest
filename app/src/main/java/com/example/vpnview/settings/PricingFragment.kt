package com.example.vpnview.settings

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.databinding.FragmentHomeBinding
import com.example.vpnview.databinding.FragmentPricingBinding
import com.example.vpnview.databinding.FragmentProtocolsBinding

class PricingFragment : Fragment() {
private lateinit var binding: FragmentPricingBinding
    companion object {
        fun newInstance() = PricingFragment()
    }

    private lateinit var viewModel: PricingViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentPricingBinding.inflate(inflater,container,false)
        return binding.root    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(PricingViewModel::class.java)
        // TODO: Use the ViewModel
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.backbuttonnpricing.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
findNavController().popBackStack()
        }
    }

}