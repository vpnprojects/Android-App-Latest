package com.viewand.vpnview.ui.server.adapters

import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.viewand.vpnview.R
import com.viewand.vpnview.databinding.ItemviewSplitTunnelAllowedappsBinding
import com.viewand.vpnview.roomdatabaseforapplist.AppCustom

class AppListAdapter(
    var applist: List<AppCustom>
) : RecyclerView.Adapter<AppListAdapter.ViewHolder>() {
    var onSelectedapp: ((app: AppCustom) -> Unit)? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppListAdapter.ViewHolder {
        return ViewHolder(
            ItemviewSplitTunnelAllowedappsBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: AppListAdapter.ViewHolder, position: Int) {
        val dataItem = applist[position]

        holder.binding.appsname.text = dataItem.appName

        val appIcon: Drawable? = try {
            holder.binding.root.context.packageManager.getApplicationIcon(dataItem.packagename)
        } catch (e: PackageManager.NameNotFoundException) {
            // Handle the exception or provide a default icon
            // For example, use a system default icon or a custom default icon
            android.content.res.Resources.getSystem()
                .getDrawable(android.R.drawable.sym_def_app_icon)
        }
        holder.binding.appdlogo.setImageDrawable(appIcon)

        var appselected: Boolean = dataItem.isappselected
        if (appselected) {
            holder.binding.splittunneladd.setImageResource(R.drawable.closecircle)
            holder.binding.appsname.text = dataItem.appName
        } else {
            holder.binding.splittunneladd.setImageResource(R.drawable.addcircle)
        }
    }

    inner class ViewHolder(val binding: ItemviewSplitTunnelAllowedappsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            val country: TextView = binding.appsname

            binding.root.setOnClickListener {
                applist[absoluteAdapterPosition].isappselected =
                    !applist[absoluteAdapterPosition].isappselected
                onSelectedapp?.invoke(applist[absoluteAdapterPosition])
            }

        }
    }

    override fun getItemCount(): Int {
        return applist.size
    }

    fun filterList(filterlist: List<AppCustom>) {
        applist = filterlist
        notifyDataSetChanged()
    }
}