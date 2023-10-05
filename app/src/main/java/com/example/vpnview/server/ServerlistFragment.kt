package com.example.vpnview.server

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.data.VpnPopCustom
import com.example.vpnview.databinding.FragmentServerlistBinding
import com.example.vpnview.server.country.CountryParentAdapter
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.model.VpnServer
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.gentlebreeze.vpn.sdk.sort.SortServer
import com.gentlebreeze.vpn.sdk.sort.SortServerOption


class ServerlistFragment : Fragment() {
    private lateinit var binding: FragmentServerlistBinding
    private lateinit var adapter: ServerAdapter
    private var dataList: List<VpnPopCustom>? = null
    private lateinit var countrydadapter: CountryParentAdapter
    private var serverlist: List<List<VpnPop>>? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentServerlistBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViewClick()
    }

    private fun initViewClick() {
        binding.edittextCountry.addTextChangedListener(object:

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
        getVpnPopCallback()

        binding.citycons.setOnClickListener {
            binding.regionsRecyclerView.visibility = View.VISIBLE
            binding.serverRecyclerView.visibility = View.GONE
        }
        binding.countrycons.setOnClickListener {
            binding.regionsRecyclerView.visibility = View.GONE
            binding.serverRecyclerView.visibility = View.VISIBLE

          /*  ViewVpnApplication.vpnSdk?.fetchAllServers(
                SortServer(SortServerOption.COUNTRY,SortOrder.DESC)
            )?.onNext {
                    vpnServers ->
                Log.e("server", "${vpnServers}")

            }?.onError { throwable ->
                throwable.printStackTrace()
                // Handle any error scenario in here
            }?.subscribe()*/
        }
    }

    fun getVpnPopCallback(): ICallback<List<VpnPop>>? {
        binding.regionsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.serverRecyclerView.layoutManager = LinearLayoutManager(context)
       countrydadapter = CountryParentAdapter(emptyList(), requireContext())
        binding.serverRecyclerView.adapter = countrydadapter

        adapter = ServerAdapter(emptyList(), requireContext()) // Initially, the adapter is empty
        binding.regionsRecyclerView.adapter = adapter

        return ViewVpnApplication.vpnSdk?.fetchAllPops(
            SortPop(
                SortPopOption.COUNTRY, SortOrder.DESC
            )
        )?.onNext { vpnPopsList ->

            val toRecyclerList = mutableListOf<VpnPopCustom>()
            vpnPopsList.forEach { item ->
                val tempItem = VpnPopCustom(
                    name = item.name,
                    city = item.city,
                    country = item.country,
                    countryCode = item.countryCode,
                    latitude = item.latitude,
                    longitude = item.longitude,
                    servercount = item.serverCount,
                    isFav = false
                )
                toRecyclerList.add(tempItem)
            }
            dataList = toRecyclerList
            val countrygroup = vpnPopsList.groupBy { it.country }

            Log.e("group", "${countrygroup}")
            countrydadapter.itemlist = countrygroup.toList()
           countrydadapter.notifyDataSetChanged()
            adapter.itemlist = toRecyclerList

            adapter.onCLickChild={
                findNavController().popBackStack()
    findNavController().navigate(R.id.homeFragment, bundleOf("connect" to true))
}
            adapter.initList(toRecyclerList)

//            adapter.notifyDataSetChanged()                // Manipulate vpnPop List like set it into a Recycler View Adapter
            Log.e("sdfsdfsf", "{${VpnServer}}")

        }?.onError { throwable ->
            throwable.printStackTrace()
            // Handle any error scenario in here
        }?.subscribe()
    }
    private fun filter(text: String) {
        val filteredlist= mutableListOf<VpnPopCustom>()

        for (item in dataList ?: listOf()) {
            if (item.name.toLowerCase().contains(text.toLowerCase())) {

                filteredlist.add(item)
            }
        }
        if (filteredlist.isEmpty()) {

        } else {

            adapter.filterList(filteredlist)
        }
    }


}