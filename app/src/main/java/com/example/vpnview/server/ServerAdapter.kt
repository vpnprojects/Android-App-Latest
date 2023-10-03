package com.example.vpnview.server

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.vpnview.R
import com.gentlebreeze.vpn.sdk.model.VpnPop

class ServerAdapter(var itemlist:List<VpnPop>): RecyclerView.Adapter<ServerAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServerAdapter.ViewHolder {
val view=LayoutInflater.from(parent.context)
    .inflate(R.layout.fragment_citelistitem, parent, false)
return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {


        val itemview=itemlist[position]
//        bindImageFromUrl(holder.imageView,itemview.f)
        holder.city.text=itemview.city
    }

    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val city: TextView = itemView.findViewById(R.id.citynamelist)
    }
    override fun getItemCount(): Int {
        return itemlist.size
    }

    private fun bindImageFromUrl(
        view: ImageView,
        imageUrl: String?,
    ) {
        Glide.with(view).load(imageUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(view)
    }
}