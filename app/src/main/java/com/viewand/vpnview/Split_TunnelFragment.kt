package com.viewand.vpnview

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.view.VPNView.R
import com.view.VPNView.databinding.FragmentSplitTunnelBinding
import com.view.VPNView.roomdatabaseforapplist.AppCustom
import com.view.VPNView.roomdatabaseforapplist.AppViewModal
import com.view.VPNView.ui.server.adapters.AppListAdapter
import com.view.VPNView.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class Split_TunnelFragment : Fragment() {

    private lateinit var binding: FragmentSplitTunnelBinding
    private var selectedapplist: List<AppCustom>? = null
    private var diselectedapplist: List<AppCustom>? = null
    val viewModel: AppViewModal by activityViewModels()
    var isdiselected: Boolean = false

    @Inject
    lateinit var sessionManager: SessionManager
    private lateinit var appListAdapter: AppListAdapter
    private lateinit var disselectedappListAdapter: AppListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentSplitTunnelBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initdata()
        initclick()


    }

    private fun initView() {
        viewModel.getSelectedapps()
        viewModel.getdisSelectedapps()

        appListAdapter = AppListAdapter(emptyList())
        binding.applistrecyler.layoutManager = LinearLayoutManager(context)
        binding.applistrecyler.adapter = appListAdapter

        disselectedappListAdapter = AppListAdapter(emptyList())
        binding.applistrecylerdisallowed.layoutManager = LinearLayoutManager(context)
        binding.applistrecylerdisallowed.adapter = disselectedappListAdapter
    }


    private fun initdata() {

        initSelectedApplistAdapter()
        initDisSelectedApplistAdapter()

    }

    private fun initDisSelectedApplistAdapter() {
        viewModel.getdisSelectedapps()
        viewModel.disselectedapplist.observe(viewLifecycleOwner) { appList ->
            requireActivity().runOnUiThread {
                diselectedapplist = appList
                disselectedappListAdapter.applist = diselectedapplist!!
                disselectedappListAdapter.notifyDataSetChanged()
                appListAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun initSelectedApplistAdapter() {

        viewModel.getSelectedapps()
        viewModel.selectedapplist.observe(viewLifecycleOwner) { appList ->
            requireActivity().runOnUiThread {
                selectedapplist = appList
                appListAdapter.applist = selectedapplist!!
                disselectedappListAdapter.notifyDataSetChanged()
                appListAdapter.notifyDataSetChanged()

            }
        }
    }

    private fun initclick() {
        binding.backbutton.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)

        }
        binding.edittextCountry.addTextChangedListener(object :

            TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // No implementation needed here
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // No implementation needed here
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                filter(query)
            }
        })
        appListAdapter.onSelectedapp = { app ->
            val appentity = AppCustom(
                packagename = app.packagename,
                appName = app.appName,
                appIcon = app.appIcon,
                isappselected = app.isappselected
            )
            isdiselected = app.isappselected
            viewModel.updateapp(appentity)

        }
        disselectedappListAdapter.onSelectedapp = { app ->
            val appentity = AppCustom(
                packagename = app.packagename,
                appName = app.appName,
                appIcon = app.appIcon,
                isappselected = app.isappselected
            )
            isdiselected = app.isappselected

            viewModel.updateapp(appentity)
        }

    }


    private fun filter(text: String) {
        val filteredlistAllowed = mutableListOf<AppCustom>()
        val filteredlistNotAllowed = mutableListOf<AppCustom>()


        for (item in diselectedapplist ?: listOf()) {
            if (item.appName.lowercase().contains(text.lowercase())) {

                filteredlistNotAllowed.add(item)
            }
        }
        for (item in selectedapplist ?: listOf()) {
            if (item.appName.lowercase().contains(text.lowercase())) {

                filteredlistAllowed.add(item)
            }
        }




        appListAdapter.filterList(filteredlistAllowed)
        disselectedappListAdapter.filterList(filteredlistNotAllowed)
    }

}

