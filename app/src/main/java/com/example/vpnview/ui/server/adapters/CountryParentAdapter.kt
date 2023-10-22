package com.example.vpnview.ui.server.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.databinding.ItemviewCounrtyParentBinding
import com.example.vpnview.roomdatabase.VpnPopCustom
import com.example.vpnview.ui.server.forcountryflags.CountryCodeUtility
import com.example.vpnview.ui.server.forcountryflags.CountryImageUtility

class CountryParentAdapter(
    var itemlist: List<Pair<String, List<com.example.vpnview.roomdatabase.VpnPopCustom>>>,
    context: Context
) : RecyclerView.Adapter<CountryParentAdapter.ViewHolder>() {
    var isVisible: Boolean = false
    var dataList = mutableListOf<List<com.example.vpnview.roomdatabase.VpnPopCustom>>()
    var onClickParent: ((pos: VpnPopCustom) -> Unit)? =
        null
    var onClickParentfav: ((pos: VpnPopCustom) -> Unit)? =
        null
    var context: Context

    init {
        this.context = context
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemviewCounrtyParentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    fun filterList(filterlist: List<Pair<String, List<com.example.vpnview.roomdatabase.VpnPopCustom>>>) {

        itemlist = filterlist

        notifyDataSetChanged()
    }
    override fun getItemCount() = itemlist.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val binding = holder.binding
        val dataItem = itemlist[position]
        var coubtrycodetonumeric: String? = null
        holder.binding.countryname.text = dataItem.first
        val itemAdapter = CountryChildAdapter()

        with(binding.parentRecycler) {
            layoutManager = LinearLayoutManager(binding.root.context, RecyclerView.VERTICAL, false)

            adapter = itemAdapter
        }
        itemAdapter.initList(dataItem.second)


        for (i in dataItem.second) {
            coubtrycodetonumeric = CountryCodeUtility.getnumericocde(i.countryCode)

        }

        holder.binding.flagitemcountry.setImageDrawable(
            ContextCompat.getDrawable(
                context,
                CountryImageUtility.getImage(coubtrycodetonumeric)
            )
        )

        holder.binding.button.setOnClickListener {
            if (isVisible) {
                binding.parentRecycler.visibility = View.GONE
                isVisible = false
            } else {
                binding.parentRecycler.visibility = View.VISIBLE
                binding.parentRecycler.scrollToPosition(itemAdapter.itemCount - 1)

                isVisible = true
            }
        }
//        binding.parentRecycler.smoothScrollToPosition(itemAdapter.itemCount-1)
//        holder.binding.root.setOnClickListener {
//                onCLickChild?.invoke(dataItem)
//            }
        itemAdapter.oncityCLickChild = {
            Log.e("child","child clicked")
            onClickParent?.invoke(it)

        }
        itemAdapter.onFavclick={
          onClickParentfav?.invoke(it)
        }

    }


    inner class ViewHolder(val binding: ItemviewCounrtyParentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {

            val country: TextView = binding.countryname
        }
    }


    fun initList(passedDataList: List<List<com.example.vpnview.roomdatabase.VpnPopCustom>>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

}