package com.example.vpnview.server.country

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.R
import com.example.vpnview.roomdatabase.VpnPopCustom

class Favadapter(var favlist: List<VpnPopCustom>, context: Context) :
    RecyclerView.Adapter<Favadapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.fragment_citelistitem, parent, false)
        return Favadapter.ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return favlist.size   }

    override fun onBindViewHolder(holder: Favadapter.ViewHolder, position: Int) {
        val itemview = favlist[position]
        holder.city.text = itemview.city

    }
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val city: TextView = itemView.findViewById(R.id.citynamelist)
        val image: ImageView = itemView.findViewById(R.id.flagitem)
        val fav: ImageView = itemView.findViewById(R.id.favbutton)
        val root: ConstraintLayout =itemView.findViewById(R.id.root)
    }


}