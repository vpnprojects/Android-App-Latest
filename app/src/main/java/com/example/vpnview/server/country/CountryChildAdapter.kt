package com.example.vpnview.server.country

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.databinding.ItemviewCountryChildBinding

class CountryChildAdapter : RecyclerView.Adapter<CountryChildAdapter.ViewHolder>() {

    var dataList = mutableListOf<String>()
    var onCLickChild: ((pos: Int) -> Unit)? = null
    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): CountryChildAdapter.ViewHolder {
        return ViewHolder(
            ItemviewCountryChildBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount() = dataList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }

    inner class ViewHolder(binding: ItemviewCountryChildBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                onCLickChild?.invoke(adapterPosition)
            }
        }

    }


    fun initList(passedDataList: List<String>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

}