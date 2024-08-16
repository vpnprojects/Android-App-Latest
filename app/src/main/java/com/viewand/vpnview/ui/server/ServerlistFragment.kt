package com.view.VPNView.ui.server

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView.VERTICAL
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentServerlistBinding
import com.view.VPNView.roomdatabase.PopViewModal
import com.view.VPNView.roomdatabase.VpnPopCustom
import com.view.VPNView.ui.server.adapters.CityandFavAdapter
import com.view.VPNView.ui.server.adapters.CountryParentAdapter
import com.view.VPNView.ui.server.adapters.Favadapter
import com.view.VPNView.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint

class ServerlistFragment : Fragment() {
    private lateinit var binding: FragmentServerlistBinding
    private lateinit var cityAndFavAdapter: CityandFavAdapter
    private lateinit var countryFavAdapter: Favadapter

    private var dataList: List<VpnPopCustom>? = null
    private var favdatalist: List<VpnPopCustom>? = null
    private lateinit var countrydadapter: CountryParentAdapter
    private val vpnPopCallback: ICallback<List<VpnPop>>? = null

    @Inject
    lateinit var sessionManager: SessionManager
//barbar fragment e call hobe as a result database o barbar call hobe

    val viewModel: PopViewModal by viewModels()
    var isFavSelected = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentServerlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initdata()
        initViewClick()
        initObserver()
    }


    private fun initdata() {
        ViewVpnApplication.vpnSdk?.fetchAllPops(SortPop(SortPopOption.COUNTRY, SortOrder.DESC))
            ?.onNext { vpnPopList ->
            val popentity = vpnPopList.map { pop ->
                VpnPopCustom(
                    name = pop.name,
                    city = pop.city,
                    country = pop.country,
                    countryCode = pop.countryCode,
                    latitude = pop.latitude,
                    longitude = pop.longitude,
                    serverCount = pop.serverCount,
                    isFav = false,
                    iscountryFav = false,
                    isserverconnected = false
                )
            }
            viewModel.insert(popentity)
            }
    }

    override fun onDestroy() {
        vpnPopCallback?.unsubscribe()
        super.onDestroy()
    }

    private fun initView() {
        isFavSelected = false
        viewModel.getPops()

        cityAndFavAdapter = CityandFavAdapter(emptyList(), requireContext())
        countryFavAdapter = Favadapter(emptyList(), requireContext())
        countrydadapter = CountryParentAdapter(emptyList())
        with(binding.cityAndFavRecycler) {
            layoutManager = LinearLayoutManager(context)
            adapter = cityAndFavAdapter
        }
        with(binding.favrecylerview) {
            layoutManager = LinearLayoutManager(context)
            adapter = countryFavAdapter
        }
        with(binding.countryRecycler) {
            layoutManager = LinearLayoutManager(requireContext(), VERTICAL, false)
            adapter = countrydadapter
            setHasFixedSize(true)
            isNestedScrollingEnabled = false
        }
        binding.cityAndFavRecycler.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        binding.favrecylerview.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
    }

    private fun initObserver() {
        viewModel.favservercountrylist.observe(viewLifecycleOwner) { favpoplist ->
            requireActivity().runOnUiThread {
                if (isFavSelected) {
                    if (favpoplist.isEmpty()) {
                        binding.countrytitle.visibility = View.GONE
                    } else {
                        binding.countrytitle.visibility = View.VISIBLE
                    }
                    favdatalist = favpoplist
                    countryFavAdapter.itemlist = favdatalist!!
                    countryFavAdapter.notifyDataSetChanged()
                }
            }
        }
        viewModel.favserverlist.observe(viewLifecycleOwner) { favpoplist ->
            requireActivity().runOnUiThread {
                if (isFavSelected) {
                    if (favpoplist.isEmpty()) {
                        binding.citytitle.visibility = View.GONE
                    } else {
                        binding.citytitle.visibility = View.VISIBLE
                    }
                    favdatalist = favpoplist
                    cityAndFavAdapter.itemlist = favdatalist!!
                    cityAndFavAdapter.notifyDataSetChanged()
                }
            }
        }
        viewModel.serverList.observe(viewLifecycleOwner) { poplist ->
            if (!isFavSelected) {
                binding.countrytitle.visibility = View.GONE
                binding.citytitle.visibility = View.GONE
                dataList = poplist
                val countrygroup = dataList!!.groupBy { it.country }
                countrydadapter.itemlist = countrygroup.toList()
                countrydadapter.notifyDataSetChanged()
                dataList = dataList?.sortedBy { it.city }
                cityAndFavAdapter.itemlist = dataList!!
                cityAndFavAdapter.initList(dataList!!)
            }
        }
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
        binding.citycons.setOnClickListener {
            binding.cityAndFavRecycler.visibility = View.VISIBLE
            binding.favrecylerview.visibility = View.GONE
            binding.citytitle.visibility = View.GONE
            binding.countrytitle.visibility = View.GONE
            binding.countryRecycler.visibility = View.GONE
            binding.citytext.setTextColor(ContextCompat.getColor(requireContext(), R.color.bwgrey))
            binding.countrytext.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.menuicon)
            )
            binding.favtext.setTextColor(ContextCompat.getColor(requireContext(), R.color.menuicon))
            binding.citycons.setBackgroundResource(R.drawable.selectedbutton)
            binding.countrycons.setBackgroundResource(R.drawable.button)
            binding.favcons.setBackgroundResource(R.drawable.button)
            binding.favview.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.white)
            )
            isFavSelected = false
            viewModel.getPops()
        }
        binding.favcons.setOnClickListener {
            binding.cityAndFavRecycler.visibility = View.VISIBLE
            binding.favrecylerview.visibility = View.VISIBLE
            binding.countrytitle.visibility = View.VISIBLE
            binding.citytitle.visibility = View.VISIBLE
            binding.countryRecycler.visibility = View.GONE
            isFavSelected = true
            binding.citytext.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.menuicon)
            )
            binding.countrytext.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.menuicon)
            )
            binding.favtext.setTextColor(ContextCompat.getColor(requireContext(), R.color.bwgrey))
            binding.favcons.setBackgroundResource(R.drawable.selectedbutton)
            binding.countrycons.setBackgroundResource(R.drawable.button)
            binding.citycons.setBackgroundResource(R.drawable.button)
            viewModel.getfavPops()
            viewModel.getfavcountryPops()
        }
        binding.countrycons.setOnClickListener {
            isFavSelected = false
            viewModel.getPops()
            viewModel.getfavcountryPops()

            binding.cityAndFavRecycler.visibility = View.GONE
            binding.citytitle.visibility = View.GONE
            binding.favrecylerview.visibility = View.GONE
            binding.countrytitle.visibility = View.GONE

            binding.countryRecycler.visibility = View.VISIBLE
            binding.citytext.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.menuicon)
            )
            binding.countrytext.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.bwgrey)
            )
            binding.favtext.setTextColor(ContextCompat.getColor(requireContext(), R.color.menuicon))
            binding.countrycons.setBackgroundResource(R.drawable.selectedbutton)
            binding.favcons.setBackgroundResource(R.drawable.button)
            binding.citycons.setBackgroundResource(R.drawable.button)
            countrydadapter.notifyDataSetChanged()
        }
        binding.quickconnect.setOnClickListener {
            ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({
                CoroutineScope(Dispatchers.Main).launch {
                    findNavController().popBackStack()
                    findNavController().navigate(
                        R.id.homeFragment, bundleOf("connectToNearest" to true)
                    )
                }
            }, {  })
        }
        countrydadapter.onClickParentfav = { pop ->

            val popentity = VpnPopCustom(
                name = pop.name,
                city = pop.city,
                country = pop.country,
                countryCode = pop.countryCode,
                latitude = pop.latitude,
                longitude = pop.longitude,
                serverCount = pop.serverCount,
                isFav = pop.isFav,
                iscountryFav = pop.iscountryFav,
                isserverconnected = pop.isserverconnected
            )
            viewModel.updatepop(popentity)
            viewModel.getfavPops()
            viewModel.getfavcountryPops()
        }
        countrydadapter.onFavclick = { pop ->

            val popentity = VpnPopCustom(
                name = pop.name,
                city = pop.city,
                country = pop.country,
                countryCode = pop.countryCode,
                latitude = pop.latitude,
                longitude = pop.longitude,
                serverCount = pop.serverCount,
                isFav = pop.isFav,
                iscountryFav = pop.iscountryFav,
                isserverconnected = pop.isserverconnected
            )
            viewModel.updatepop(popentity)
            viewModel.getfavPops()
            viewModel.getfavcountryPops()
        }
        countrydadapter.onClickParent = { pop ->
            viewLifecycleOwner?.let { lifecycleOwner ->
                viewModel.updateallpoptofalse().observe(lifecycleOwner) {
                    if (it == true) {
                        val popentity = VpnPopCustom(
                            name = pop.name,
                            city = pop.city,
                            country = pop.country,
                            countryCode = pop.countryCode,
                            latitude = pop.latitude,
                            longitude = pop.longitude,
                            serverCount = pop.serverCount,
                            isFav = pop.isFav,
                            iscountryFav = pop.iscountryFav,
                            isserverconnected = true
                        )
                        viewModel.updatepop(popentity).observe(viewLifecycleOwner) {
                            if (it == true) {
                                if (pop.isserverconnected) {
                                    ViewVpnApplication.vpnSdk?.disconnect()
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        findNavController().popBackStack()
                                        findNavController().navigate(
                                            R.id.homeFragment, bundleOf("connect" to true)
                                        )
                                    }, 500)
                                }
                            }
                        }
                    }
                }
                countrydadapter.notifyDataSetChanged()
            }
        }
        cityAndFavAdapter.onCLickChild = { pop ->
            viewModel.updateallpoptofalse().observe(viewLifecycleOwner) {
                if (it == true) {
                    val popentity = VpnPopCustom(
                        name = pop.name,
                        city = pop.city,
                        country = pop.country,
                        countryCode = pop.countryCode,
                        latitude = pop.latitude,
                        longitude = pop.longitude,
                        serverCount = pop.serverCount,
                        isFav = pop.isFav,
                        iscountryFav = pop.iscountryFav,

                        isserverconnected = true
                    )
                    viewModel.updatepop(popentity).observe(viewLifecycleOwner) {
                        if (it == true) {
                            if (pop.isserverconnected) {
                                ViewVpnApplication.vpnSdk?.disconnect()
                                Handler(Looper.getMainLooper()).postDelayed({
                                    findNavController().popBackStack()
                                    findNavController().navigate(
                                        R.id.homeFragment, bundleOf("connect" to true)
                                    )
                                }, 500)
                            }
                        }
                    }
                }
            }
        }
        cityAndFavAdapter.onFavclick = { pop ->
            val popentity = VpnPopCustom(
                name = pop.name,
                city = pop.city,
                country = pop.country,
                countryCode = pop.countryCode,
                latitude = pop.latitude,
                longitude = pop.longitude,
                serverCount = pop.serverCount,
                isFav = pop.isFav,
                iscountryFav = pop.iscountryFav,
                isserverconnected = pop.isserverconnected
            )
            viewModel.updatepop(popentity)
            viewModel.getfavcountryPops()
            viewModel.getfavPops()
        }
        countryFavAdapter.onCLickChild = { pop ->
            viewModel.updateallpoptofalse().observe(viewLifecycleOwner) {
                if (it == true) {
                    val popentity = VpnPopCustom(
                        name = pop.name,
                        city = pop.city,
                        country = pop.country,
                        countryCode = pop.countryCode,
                        latitude = pop.latitude,
                        longitude = pop.longitude,
                        serverCount = pop.serverCount,
                        isFav = pop.isFav,
                        iscountryFav = pop.iscountryFav,
                        isserverconnected = true
                    )
                    viewModel.updatepop(popentity).observe(viewLifecycleOwner) {
                        if (it == true) {
                            if (pop.isserverconnected) {
                                ViewVpnApplication.vpnSdk?.disconnect()
                                Handler(Looper.getMainLooper()).postDelayed({
                                    findNavController().popBackStack()
                                    findNavController().navigate(
                                        R.id.homeFragment, bundleOf("connect" to true)
                                    )
                                }, 500)
                            }
                        }
                    }
                }
            }
        }
        countryFavAdapter.onFavclick = { pop ->
            val popentity = VpnPopCustom(
                name = pop.name,
                city = pop.city,
                country = pop.country,
                countryCode = pop.countryCode,
                latitude = pop.latitude,
                longitude = pop.longitude,
                serverCount = pop.serverCount,
                isFav = pop.isFav,
                iscountryFav = pop.iscountryFav,
                isserverconnected = pop.isserverconnected
            )
            viewModel.updatepop(popentity)
            viewModel.getfavPops()
            viewModel.getfavcountryPops()
        }/*
        countrydadapter.onLastItemExpandClicked = {
            *//* val scrollAmountInDp = 900
             val scrollAmountInPixels = TypedValue.applyDimension(
                 TypedValue.COMPLEX_UNIT_DIP, scrollAmountInDp.toFloat(), resources.displayMetrics
             ).toInt()
             binding.countryRecycler.post {
                 countrydadapter.notifyItemChanged(dataList!!.groupBy { it.country }.size - 1)
                 Handler(Looper.getMainLooper()).postDelayed({
                     binding.countryRecycler.smoothScrollBy(80, scrollAmountInPixels)
                 }, 300)
             }*//*
            Handler(Looper.getMainLooper()).postDelayed({
                binding.countryRecycler.smoothScrollBy(8000, 900)*//*      val smoothScroller = CustomSmoothScroller(context)
                      smoothScroller.targetPosition = dataList!!.groupBy { it.country }.size - 1;
                      binding.countryRecycler.layoutManager?.startSmoothScroll(smoothScroller);*//*
            }, 500)
        }*/
    }

    private fun filter(text: String) {
        val filteredlist = mutableListOf<VpnPopCustom>()
        var filteredlist2 = mutableListOf<Pair<String, List<VpnPopCustom>>>()
        val group = dataList!!.groupBy { it.country }
        for (item in group.toList()) {
            if (item.first.toLowerCase().contains(text.toLowerCase())) {
                filteredlist2.add(item)
            }
        }
        if (isFavSelected) {
            for (item in favdatalist ?: listOf()) {
                if (item.name!!.toLowerCase().contains(text.toLowerCase())) {
                    filteredlist.add(item)
                }
            }
        } else {
            for (item in dataList ?: listOf()) {
                if (item.name!!.toLowerCase().contains(text.toLowerCase())) {
                    filteredlist.add(item)
                }
            }
        }
        if (filteredlist.isNotEmpty()) {
            cityAndFavAdapter.filterList(filteredlist)
        }
        if (filteredlist2.isNotEmpty()) {
            countrydadapter.filterList(filteredlist2)
        }
    }
}