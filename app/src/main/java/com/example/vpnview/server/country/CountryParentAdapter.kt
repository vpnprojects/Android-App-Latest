package com.example.vpnview.server.country

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.databinding.ItemviewCounrtyParentBinding

class CountryParentAdapter : RecyclerView.Adapter<CountryParentAdapter.ViewHolder>() {

    var dataList = mutableListOf<List<String>>()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemviewCounrtyParentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount() = dataList.size

    override fun onBindViewHolder(holder: CountryParentAdapter.ViewHolder, position: Int) {

        val binding = holder.binding
        val dataItem = dataList[position]



        val itemAdapter = CountryChildAdapter()
        with(binding.parentRecycler) {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(binding.root.context, RecyclerView.VERTICAL, false)
            adapter = itemAdapter
        }
        itemAdapter.initList(dataItem)
        
        itemAdapter.onCLickChild = {

        }
    }

    inner class ViewHolder(val binding: ItemviewCounrtyParentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {


        }
    }


    fun initList(passedDataList: List<List<String>>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

}