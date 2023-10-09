package com.example.vpnview.server.country

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.R
import com.example.vpnview.roomdatabase.VpnPopCustom

class CountryChildAdapter : RecyclerView.Adapter<CountryChildAdapter.ViewHolder>() {

    var dataList = mutableListOf<VpnPopCustom>()
    var onCLickChild: ((pos: Int) -> Unit)? = null
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.itemview_country_child, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dataList.size

    override fun onBindViewHolder(holder: CountryChildAdapter.ViewHolder, position: Int) {
        val dataItem = dataList[position]
        holder.city.text=dataItem.city
    }

    inner class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {

         val city:TextView=   ItemView.findViewById(R.id.citynamelist)

//            ItemView.root.setOnClickListener {
//                onCLickChild?.invoke(adapterPosition)
//            }


    }


    fun initList(passedDataList: List<VpnPopCustom>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

}