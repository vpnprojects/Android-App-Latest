package com.example.vpnview.ui.server

import android.app.AlertDialog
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
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vpnview.R
import com.example.vpnview.ViewVpnApplication
import com.example.vpnview.databinding.FragmentServerlistBinding
import com.example.vpnview.roomdatabase.PopViewModal
import com.example.vpnview.roomdatabase.VpnPopCustom
import com.example.vpnview.ui.server.adapters.CityandFavAdapter
import com.example.vpnview.ui.server.adapters.CountryParentAdapter
import com.example.vpnview.ui.server.adapters.Favadapter
import com.example.vpnview.utils.SessionManager
import com.gentlebreeze.vpn.sdk.callback.ICallback
import com.gentlebreeze.vpn.sdk.model.VpnPop
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import dagger.hilt.android.AndroidEntryPoint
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
        ViewVpnApplication.vpnSdk?.fetchAllPops(
            SortPop(
                SortPopOption.COUNTRY, SortOrder.DESC
            )
        )?.onNext { vpnPopList ->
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

        }?.onError { throwable ->
            throwable.printStackTrace()
        }?.subscribe()
    }

    override fun onDestroy() {
        vpnPopCallback?.unsubscribe()
        super.onDestroy()
    }

    private fun initView() {
        isFavSelected = false
        viewModel.getPops()

        cityAndFavAdapter = CityandFavAdapter(emptyList(), requireContext())
        with(binding.cityAndFavRecycler) {
            layoutManager = LinearLayoutManager(context)
            adapter = cityAndFavAdapter
        }

        countryFavAdapter = Favadapter(emptyList(), requireContext())
        with(binding.favrecylerview) {
            layoutManager = LinearLayoutManager(context)
            adapter = countryFavAdapter
        }
        countrydadapter = CountryParentAdapter(emptyList(), requireContext())
        binding.countryRecycler.layoutManager = LinearLayoutManager(context)/* binding.countryRecycler.addItemDecoration(
             DividerItemDecoration(
                 binding.countryRecycler.getContext(),
                 DividerItemDecoration.VERTICAL
             )
         )*/
        binding.cityAndFavRecycler.addItemDecoration(
            DividerItemDecoration(
                binding.countryRecycler.getContext(), DividerItemDecoration.VERTICAL
            )
        )
        binding.favrecylerview.addItemDecoration(
            DividerItemDecoration(
                binding.favrecylerview.getContext(), DividerItemDecoration.VERTICAL
            )
        )

        binding.countryRecycler.adapter = countrydadapter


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
                countrydadapter.notifyDataSetChanged()/*binding.countryRecycler.post {
                    binding.countryRecycler.smoothScrollToPosition(countrydadapter.itemCount)
                }
*/
                dataList = dataList?.sortedBy { it.city }

                cityAndFavAdapter.itemlist = dataList!!
                cityAndFavAdapter.initList(dataList!!)
//                Log.e("list", "${poplist}")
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
        getVpnPopCallback()

        binding.citycons.setOnClickListener {
            binding.cityAndFavRecycler.visibility = View.VISIBLE
            binding.favrecylerview.visibility = View.GONE
            binding.citytitle.visibility = View.GONE
            binding.countrytitle.visibility = View.GONE


            binding.countryRecycler.visibility = View.GONE
            binding.citytext.setTextColor(ContextCompat.getColor(requireContext(), R.color.bwgrey))
            binding.countrytext.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.menuicon
                )
            )
            binding.favtext.setTextColor(ContextCompat.getColor(requireContext(), R.color.menuicon))
            binding.citycons.setBackgroundResource(R.drawable.selectedbutton)
            binding.countrycons.setBackgroundResource(R.drawable.button)
            binding.favcons.setBackgroundResource(R.drawable.button)

            /* binding.cityview.setBackgroundColor(
                 ContextCompat.getColor(
                     requireContext(),
                     R.color.bwgrey
                 )
             )
             binding.countryview.setBackgroundColor(
                 ContextCompat.getColor(
                     requireContext(),
                     R.color.white
                 )
             )*/
            binding.favview.setBackgroundColor(
                ContextCompat.getColor(
                    requireContext(), R.color.white
                )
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
                ContextCompat.getColor(
                    requireContext(), R.color.menuicon
                )
            )
            binding.countrytext.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.menuicon
                )
            )
            binding.favtext.setTextColor(ContextCompat.getColor(requireContext(), R.color.bwgrey))
            binding.favcons.setBackgroundResource(R.drawable.selectedbutton)
            binding.countrycons.setBackgroundResource(R.drawable.button)
            binding.citycons.setBackgroundResource(R.drawable.button)

            /*    binding.favview.setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.bwgrey
                    )
                )
                binding.countryview.setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )
                binding.cityview.setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.white
                    )
                )*/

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
                ContextCompat.getColor(
                    requireContext(), R.color.menuicon
                )
            )
            binding.countrytext.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.bwgrey
                )
            )
            binding.favtext.setTextColor(ContextCompat.getColor(requireContext(), R.color.menuicon))
            binding.countrycons.setBackgroundResource(R.drawable.selectedbutton)
            binding.favcons.setBackgroundResource(R.drawable.button)
            binding.citycons.setBackgroundResource(R.drawable.button)

            /*  binding.countryview.setBackgroundColor(
                  ContextCompat.getColor(
                      requireContext(),
                      R.color.bwgrey
                  )
              )
              binding.favview.setBackgroundColor(
                  ContextCompat.getColor(
                      requireContext(),
                      R.color.white
                  )
              )
              binding.cityview.setBackgroundColor(
                  ContextCompat.getColor(
                      requireContext(),
                      R.color.white
                  )
              )*/
            countrydadapter.notifyDataSetChanged()
        }
        binding.quickconnect.setOnClickListener {
            ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({


            }) { throwable ->
                Log.e("connect problem", "not disconnected, ${throwable.message}")
            }
            findNavController().popBackStack()
            findNavController().navigate(
                R.id.homeFragment, bundleOf(
                    "connecttonearest" to true,

                    )
            )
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
                                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({


                                }) { throwable ->
                                    Log.e(
                                        "connect problem", "not disconnected, ${throwable.message}"
                                    )
                                }
                                Handler(Looper.getMainLooper()).postDelayed({
                                    findNavController().popBackStack()
                                    findNavController().navigate(
                                        R.id.homeFragment, bundleOf(
                                            "connect" to true,

                                            )
                                    )
                                }, 500)

                            } else {

                            }

                        }
                    }
                }
            }


            Log.e("pop true", "${pop}")

            countrydadapter.notifyDataSetChanged()
        }
        cityAndFavAdapter.onCLickChild = { pop ->
            /*  if (sessionManager.getconnecting()) {
                  Toast.makeText(
                      requireContext(),
                      "A Connection is already in progress,Please wait",
                      Toast.LENGTH_SHORT
                  ).show()

              }*/
//            else {
//                showPopupDialog(pop)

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
                                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({


                                }) { throwable ->
                                    Log.e(
                                        "connect problem", "not disconnected, ${throwable.message}"
                                    )
                                }
                                Handler(Looper.getMainLooper()).postDelayed({
                                    findNavController().popBackStack()
                                    findNavController().navigate(
                                        R.id.homeFragment, bundleOf(
                                            "connect" to true,

                                            )
                                    )
                                }, 500)

                            } else {

                            }

                        }
                    }
                }
            }


            Log.e("pop true", "${pop}")


//            }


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
            /*  if (sessionManager.getconnecting()) {
                  Toast.makeText(
                      requireContext(),
                      "A Connection is already in progress,Please wait",
                      Toast.LENGTH_SHORT
                  ).show()

              }*/
//            else {
//                showPopupDialog(pop)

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
                                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({


                                }) { throwable ->
                                    Log.e(
                                        "connect problem", "not disconnected, ${throwable.message}"
                                    )
                                }
                                Handler(Looper.getMainLooper()).postDelayed({
                                    findNavController().popBackStack()
                                    findNavController().navigate(
                                        R.id.homeFragment, bundleOf(
                                            "connect" to true,

                                            )
                                    )
                                }, 500)

                            } else {

                            }

                        }
                    }
                }
            }


            Log.e("pop true", "${pop}")


//            }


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
        }
    }

    fun getVpnPopCallback() {


        /*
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



        //            adapter.onCLickChild = {
        //                findNavController().popBackStack()
        //                findNavController().navigate(R.id.homeFragment, bundleOf("connect" to true))
        //            }


                    Log.e("poplist", "{${toRecyclerList}}")

                }?.onError { throwable ->
                    throwable.printStackTrace()
                    // Handle any error scenario in here
                    Log.e("error in recyle", "${throwable.message}")
                }?.subscribe()*/
    }

    private fun filter(text: String) {
        val filteredlist = mutableListOf<VpnPopCustom>()
        var filteredlist2 =
            mutableListOf<Pair<String, List<com.example.vpnview.roomdatabase.VpnPopCustom>>>()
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
        if (filteredlist.isEmpty()) {

        } else {

            cityAndFavAdapter.filterList(filteredlist)
        }
        if (filteredlist2.isEmpty()) {

        } else {

            countrydadapter.filterList(filteredlist2)
        }
    }

    private fun showPopupDialog(pop: VpnPopCustom) {
        val alertDialogBuilder = AlertDialog.Builder(context)
        alertDialogBuilder.setTitle("Do you want to  connect to " + pop.city)

        alertDialogBuilder.setPositiveButton("Yes") { _, _ ->
            viewModel.updateallpoptofalse()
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
            Log.e("pop false", "${pop}")
            viewModel.updatepop(popentity)
            Log.e("pop true", "${pop}")

            if (pop.isserverconnected) {
                ViewVpnApplication.vpnSdk?.disconnect()?.subscribe({


                }) { throwable ->
                    Log.e("connect problem", "not disconnected, ${throwable.message}")
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    findNavController().popBackStack()
                    findNavController().navigate(
                        R.id.homeFragment, bundleOf(
                            "connect" to true,

                            )
                    )
                }, 500)

            } else {

            }
            countrydadapter.notifyDataSetChanged()

        }

        alertDialogBuilder.setNegativeButton("No") { _, _ ->


        }



        alertDialogBuilder.setOnCancelListener {

        }

        val alertDialog = alertDialogBuilder.create()

        // Set canceledOnTouchOutside to false
        alertDialog.setCanceledOnTouchOutside(false)

        // Set an OnShowListener to ensure the canceledOnTouchOutside behavior
        alertDialog.setOnShowListener {
            alertDialog.setCanceledOnTouchOutside(false)
        }

        alertDialog.show()

    }


}