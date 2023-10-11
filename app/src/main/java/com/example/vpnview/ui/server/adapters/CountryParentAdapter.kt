package com.example.vpnview.ui.server.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.databinding.ItemviewCounrtyParentBinding

class CountryParentAdapter(
    var itemlist: List<Pair<String, List<com.example.vpnview.roomdatabase.VpnPopCustom>>>,
    context: Context
) : RecyclerView.Adapter<CountryParentAdapter.ViewHolder>() {
    var isVisible: Boolean = false
    var dataList = mutableListOf<List<com.example.vpnview.roomdatabase.VpnPopCustom>>()
    var onCLickChild: ((pos: Pair<String, List<com.example.vpnview.roomdatabase.VpnPopCustom>>) -> Unit)? =
        null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemviewCounrtyParentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount() = itemlist.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val binding = holder.binding
        val dataItem = itemlist[position]

        holder.binding.countryname.text = dataItem.first
        val itemAdapter = CountryChildAdapter()

        with(binding.parentRecycler) {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(binding.root.context, RecyclerView.VERTICAL, false)
            adapter = itemAdapter
        }
        itemAdapter.initList(dataItem.second)
        holder.binding.button.setOnClickListener {
            if (isVisible) {
                binding.parentRecycler.visibility = View.GONE
                isVisible = false

            } else {
                binding.parentRecycler.visibility = View.VISIBLE
                isVisible = true
            }
        }
//        holder.binding.root.setOnClickListener {
//                onCLickChild?.invoke(dataItem)
//            }
        itemAdapter.onCLickChild = {
/*if (isVisible)    {
    binding.parentRecycler.visibility= View.GONE
    isVisible=false

}
            else{
    binding.parentRecycler.visibility= View.VISIBLE
isVisible=true
}*/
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