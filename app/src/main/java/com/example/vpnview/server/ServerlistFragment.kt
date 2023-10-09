package com.example.vpnview.server

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentServerlistBinding
import com.example.vpnview.roomdatabase.PopViewModal
import com.example.vpnview.roomdatabase.VpnPopCustom
import com.example.vpnview.server.country.CountryParentAdapter
import com.example.vpnview.server.country.Favadapter
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint

class ServerlistFragment : Fragment() {
    private lateinit var binding: FragmentServerlistBinding
    private lateinit var adapter: ServerAdapter
    private var dataList: List<VpnPopCustom>? = null
    private var favdatalist: List<VpnPopCustom>? = null
    private lateinit var countrydadapter: CountryParentAdapter
    private lateinit var favadapter: Favadapter
    private var serverlist: List<List<VpnPop>>? = null
    private var isfavselected: Boolean = false
    val viewModel: PopViewModal by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentServerlistBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.e("group", "in server fragment")

        initViewClick()
    }

    private fun initViewClick() {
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
        getVpnPopCallback()

        binding.citycons.setOnClickListener {
            binding.regionsRecyclerView.visibility = View.VISIBLE
            binding.serverRecyclerView.visibility = View.GONE
            binding.favrecylerview.visibility = View.GONE

        }
        binding.favcons.setOnClickListener {
            binding.favrecylerview.visibility = View.VISIBLE
            binding.serverRecyclerView.visibility = View.GONE
            binding.regionsRecyclerView.visibility = View.GONE
        }
        binding.countrycons.setOnClickListener {
            binding.regionsRecyclerView.visibility = View.GONE
            binding.serverRecyclerView.visibility = View.VISIBLE
            binding.favrecylerview.visibility = View.GONE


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

    fun getVpnPopCallback() {
        binding.regionsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.serverRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.favrecylerview.layoutManager = LinearLayoutManager(context)
        countrydadapter = CountryParentAdapter(emptyList(), requireContext())

        binding.serverRecyclerView.adapter = countrydadapter
        favadapter = Favadapter(emptyList(), requireContext())
        binding.favrecylerview.adapter = favadapter
        adapter = ServerAdapter(emptyList(), requireContext()) // Initially, the adapter is empty
        binding.regionsRecyclerView.adapter = adapter
        val sharedPreferences =
            requireContext().getSharedPreferences("userinfo", Context.MODE_PRIVATE)

        // Write data to SharedPreferences
        val editor = sharedPreferences.edit()
        ViewVpnApplication.vpnSdk?.fetchAllPops(
            SortPop(
                SortPopOption.COUNTRY, SortOrder.DESC
            )
        )?.onNext { vpnPopsList ->

            val toRecyclerList = mutableListOf<com.example.vpnview.roomdatabase.VpnPopCustom>()
            vpnPopsList.forEach { item ->
                val tempItem = com.example.vpnview.roomdatabase.VpnPopCustom(
                    name = item.name,
                    city = item.city,
                    country = item.country,
                    countryCode = item.countryCode,
                    latitude = item.latitude,
                    longitude = item.longitude,
                    serverCount = item.serverCount,
                    isFav = false
                )
                toRecyclerList.add(tempItem)
            }
            //room database e insert
            viewModel.getPops()
            viewModel.getfavPops()

            viewModel.serverList.observe(viewLifecycleOwner) { poplist ->
                dataList = poplist

                val countrygroup = dataList!!.groupBy { it.country }
                countrydadapter.itemlist = countrygroup.toList()
                countrydadapter.notifyDataSetChanged()

                adapter.itemlist = dataList!!
                adapter.initList(dataList!!)

                Log.e("updated poplist", "{${poplist}}")


            }

            viewModel.favserverlist.observe(viewLifecycleOwner) { favpoplist ->
                requireActivity().runOnUiThread  {
                    favdatalist = favpoplist
                    favadapter.favlist = favdatalist!!
                    favadapter.notifyDataSetChanged()
                    Log.e("fav list", "${favpoplist}")
                }
            }

            adapter.onFavclick = { pop ->

                val popentity = VpnPopCustom(
                    id = pop.id,
                    name = pop.name,
                    city = pop.city,
                    country = pop.country,
                    countryCode = pop.countryCode,
                    latitude = pop.latitude,
                    longitude = pop.longitude,
                    serverCount = pop.serverCount,
                    isFav = pop.isFav
                )

                viewModel.updatepop(
                    popentity
                )
                Log.e("updated pop", "{${pop}}")


            }
//            adapter.onCLickChild = {
//                findNavController().popBackStack()
//                findNavController().navigate(R.id.homeFragment, bundleOf("connect" to true))
//            }


            Log.e("poplist", "{${toRecyclerList}}")

        }?.onError { throwable ->
            throwable.printStackTrace()
            // Handle any error scenario in here
            Log.e("error in recyle", "${throwable.message}")
        }?.subscribe()
    }

    private fun filter(text: String) {
        val filteredlist = mutableListOf<VpnPopCustom>()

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