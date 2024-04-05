package com.viewand.vpnview.ui.server.adapters

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.viewand.vpnview.databinding.ItemviewSplitTunnelAllowedappsBinding
import com.viewand.vpnview.databinding.ItemviewSplitTunnelDisallowedappsBinding
import com.viewand.vpnview.roomdatabaseforapplist.AppCustom
import java.io.ByteArrayInputStream

class DisSelectedAppListAdapter(var disselectedapplist: List<AppCustom>, context: Context) :
    RecyclerView.Adapter<DisSelectedAppListAdapter.ViewHolder>() {
    var ondisSelectedapp: ((app: AppCustom) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DisSelectedAppListAdapter.ViewHolder {
        return ViewHolder(
            ItemviewSplitTunnelDisallowedappsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dataItem = disselectedapplist[position]
        val appIcon: Drawable? = try {
            holder.binding.root.context.packageManager.getApplicationIcon(dataItem.packagename)
        } catch (e: PackageManager.NameNotFoundException) {
            // Handle the exception or provide a default icon
            // For example, use a system default icon or a custom default icon
            android.content.res.Resources.getSystem()
                .getDrawable(android.R.drawable.sym_def_app_icon)
        }
        holder.binding.appdlogo.setImageDrawable(appIcon)
        holder.binding.appsname.text = dataItem.appName
        var appdisselected: Boolean = dataItem.isappselected
        holder.binding.root.setOnClickListener {
            if (appdisselected == false) {
                appdisselected = true
                dataItem.isappselected = true

            } else {
                appdisselected = false
                dataItem.isappselected = false


            }


            ondisSelectedapp?.invoke(dataItem)
        }
    }

    fun stringToDrawable(drawableString: String): Drawable? {
        try {
            // Parse the string and create a Drawable
            val bytes = Base64.decode(drawableString, Base64.DEFAULT)
            val inputStream = ByteArrayInputStream(bytes)
            return Drawable.createFromStream(inputStream, null)
        } catch (e: Exception) {
            // Handle any exceptions or return a default Drawable on failure
            return null
        }
    }

    override fun getItemCount(): Int {
        return disselectedapplist.size
    }


    inner class ViewHolder(val binding: ItemviewSplitTunnelDisallowedappsBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {

            val country: TextView = binding.appsname
        }
    }
}