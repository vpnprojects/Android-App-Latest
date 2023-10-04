package com.example.vpnview.server

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.data.VpnPopCustom
import com.example.vpnview.databinding.FragmentServerlistBinding
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.model.VpnServer
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption

class ServerlistFragment : Fragment() {
    private lateinit var binding: FragmentServerlistBinding
    private lateinit var adapter: ServerAdapter
    private var dataList: List<VpnPop>? = null

    companion object {
        fun newInstance() = ServerlistFragment()
    }

    private lateinit var viewModel: ServerlistViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = FragmentServerlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(ServerlistViewModel::class.java)
        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViewClick()

    }

    private fun initViewClick() {
        binding.citycons.setOnClickListener {
            binding.regionsRecyclerView.visibility = View.VISIBLE
            binding.serverRecyclerView.visibility=View.GONE
            getVpnPopCallback()
        }
        binding.countrycons.setOnClickListener {
            binding.regionsRecyclerView.visibility = View.GONE
            binding.serverRecyclerView.visibility=View.GONE
        }
    }

    fun getVpnPopCallback(): ICallback<List<VpnPop>>? {
        binding.regionsRecyclerView.layoutManager = LinearLayoutManager(context)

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
            dataList = vpnPopsList
            val countrygroup=vpnPopsList.groupBy { it.countryCode }
Log.e("group","${countrygroup}")
            adapter.itemlist = toRecyclerList ?: listOf()
            adapter.notifyDataSetChanged()                // Manipulate vpnPop List like set it into a Recycler View Adapter
            Log.e("sdfsdfsf", "{$vpnPopsList}")
        }?.onError { throwable ->
            throwable.printStackTrace()
            // Handle any error scenario in here
        }?.subscribe()
    }


}