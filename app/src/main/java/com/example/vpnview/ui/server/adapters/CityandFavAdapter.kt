package com.example.vpnview.ui.server.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.vpnview.R
import com.example.vpnview.roomdatabase.VpnPopCustom
import com.example.vpnview.ui.server.forcountryflags.CountryCodeUtility
import com.example.vpnview.ui.server.forcountryflags.CountryImageUtility

class CityandFavAdapter(var itemlist: List<VpnPopCustom>, context: Context) :
    RecyclerView.Adapter<CityandFavAdapter.ViewHolder>() {
    var countrycode: String? = null
    lateinit var context: Context
    var dataList = mutableListOf<com.example.vpnview.roomdatabase.VpnPopCustom>()
    var onCLickChild: ((pos: com.example.vpnview.roomdatabase.VpnPopCustom) -> Unit)? = null
    var onFavclick: ((pop: com.example.vpnview.roomdatabase.VpnPopCustom) -> Unit)? = null
    private var currentCheckedPosition = RecyclerView.NO_POSITION

    init {
        this.context = context
    }

    fun filterList(filterlist: List<com.example.vpnview.roomdatabase.VpnPopCustom>) {

        itemlist = filterlist

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.fragment_citelistitem, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val sharedPreferences = context.getSharedPreferences("userinfo", Context.MODE_PRIVATE)

        // Write data to SharedPreferences
        val editor = sharedPreferences.edit()
        val itemview = itemlist[position]
//        bindImageFromUrl(holder.imageView,itemview.f)
        holder.city.text = itemview.city
        countrycode = itemview.countryCode
        var favselected: Boolean = itemview.isFav
        var isserverconnected: Boolean = itemview.isserverconnected
        if (favselected == false) {

            holder.fav.setImageResource(R.drawable.star1)

        } else {
            holder.fav.setImageResource(R.drawable.star2)


        }
        val coubtrycodetonumeric = CountryCodeUtility.getnumericocde(itemview.countryCode)
        holder.image.setImageDrawable(
            ContextCompat.getDrawable(
                context,
                CountryImageUtility.getImage(coubtrycodetonumeric)
            )
        )
        holder.fav.setOnClickListener {
            if (favselected == false) {
                favselected = true
                itemview.isFav = true
                holder.fav.setImageResource(R.drawable.star2)

            } else {
                favselected = false
                holder.fav.setImageResource(R.drawable.star1)
                itemview.isFav = false


            }


            onFavclick?.invoke(itemview)

        }
        if (isserverconnected) {

            holder.cityradio.isChecked = true


        } else {

            holder.cityradio.isChecked = false


        }
        holder.cityradio.setOnClickListener {
            currentCheckedPosition = if (position == currentCheckedPosition) {
                RecyclerView.NO_POSITION // Uncheck the RadioButton if it's already checked
            } else {
                position // Check the RadioButton
            }
            notifyDataSetChanged()
        }
        holder.citycontrycons.setOnClickListener {
            editor.putString("name", itemview.name)
            editor.putString("city", itemview.city)

            editor.putString("country", itemview.country)
            editor.putString("countryCode", itemview.countryCode)
            editor.putFloat("latitude", itemview.latitude.toFloat())

            editor.putFloat("longitude", itemview.longitude.toFloat())
            editor.putInt("serverCount", itemview.serverCount)
            editor.putBoolean("connectvpn", true)

            editor.apply()
            if (isserverconnected == false) {
                isserverconnected = true
                itemview.isserverconnected = true
                holder.cityradio.isChecked = true


            } else {
                isserverconnected = false
                itemview.isserverconnected = false
                holder.cityradio.isChecked = false


            }
            onCLickChild?.invoke(itemview)

        }


        if (itemview.isFav) {
            holder.fav.setImageDrawable(
                ContextCompat.getDrawable(
                    holder.fav.context,
                    R.drawable.star2
                )
            )
        }
    }

    // Holds the views for adding it to image and text
    class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val city: TextView = itemView.findViewById(R.id.citynamelist)
        val image: ImageView = itemView.findViewById(R.id.flagitem)
        val fav: ImageView = itemView.findViewById(R.id.favbutton)
        val citycontrycons: ConstraintLayout = itemView.findViewById(R.id.root)
        val cityradio: RadioButton = itemView.findViewById(R.id.citylistradio)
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

    fun initList(passedDataList: List<com.example.vpnview.roomdatabase.VpnPopCustom>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()

    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}