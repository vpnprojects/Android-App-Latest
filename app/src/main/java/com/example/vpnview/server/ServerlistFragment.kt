package com.example.vpnview.server

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentHomeBinding
import com.example.vpnview.databinding.FragmentServerlistBinding
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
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
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentServerlistBinding.inflate(inflater,container,false)
        return binding.root    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(ServerlistViewModel::class.java)
        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getVpnPopCallback()
    }
    fun getVpnPopCallback(): ICallback<List<VpnPop>>? {
        binding.regionsRecyclerView.layoutManager=LinearLayoutManager(context)

        adapter = ServerAdapter(emptyList()) // Initially, the adapter is empty
        binding.regionsRecyclerView.adapter = adapter
        return ViewVpnApplication.vpnSdk
            ?.fetchAllPops(SortPop(SortPopOption.COUNTRY, SortOrder.DESC))
            ?.onNext { vpnPopsList ->
dataList=vpnPopsList

                adapter.itemlist = dataList ?: listOf()
                adapter.notifyDataSetChanged()                // Manipulate vpnPop List like set it into a Recycler View Adapter
                Log.e("sdfsdfsf", "{$vpnPopsList}")
            }
            ?.onError { throwable ->
                throwable.printStackTrace()
                // Handle any error scenario in here
            }
            ?.subscribe()
    }

}