package com.example.vpnview.server

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.vpnview.R

class CitelistitemFragment : Fragment() {

    companion object {
        fun newInstance() = CitelistitemFragment()
    }

    private lateinit var viewModel: CitelistitemViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_citelistitem, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(CitelistitemViewModel::class.java)
        // TODO: Use the ViewModel
    }

}