package com.example.vpnview.settings

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.databinding.FragmentDiagonisticBinding
import com.example.vpnview.databinding.FragmentHomeBinding

class DiagonisticFragment : Fragment() {
private lateinit var binding:FragmentDiagonisticBinding
    companion object {
        fun newInstance() = DiagonisticFragment()
    }

    private lateinit var viewModel: DiagonisticViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentDiagonisticBinding.inflate(inflater,container,false)
        return binding.root    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(DiagonisticViewModel::class.java)
        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
binding.backbutton.setOnClickListener {
    findNavController().navigate(R.id.settingsFragment)
}
    }

}