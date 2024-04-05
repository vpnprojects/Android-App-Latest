package com.viewand.vpnview.ui.server.adapters

import android.app.AlertDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.viewand.vpnview.R
import com.viewand.vpnview.roomdatabase.VpnPopCustom
import com.viewand.vpnview.ui.server.forcountryflags.CountryCodeUtility
import com.viewand.vpnview.ui.server.forcountryflags.CountryImageUtility
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class Favadapter(var itemlist: List<VpnPopCustom>, context: Context) :
    RecyclerView.Adapter<Favadapter.ViewHolder>() {
    var countrycode: String? = null


    var dataList = mutableListOf<com.viewand.vpnview.roomdatabase.VpnPopCustom>()
    var onCLickChild: ((pos: com.viewand.vpnview.roomdatabase.VpnPopCustom) -> Unit)? = null
    var onFavclick: ((pop: com.viewand.vpnview.roomdatabase.VpnPopCustom) -> Unit)? = null
    private var currentCheckedPosition = RecyclerView.NO_POSITION
    lateinit var context: Context

    init {
        this.context = context
    }

    fun filterList(filterlist: List<com.viewand.vpnview.roomdatabase.VpnPopCustom>) {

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
        holder.city.text = itemview.country
        countrycode = itemview.countryCode
        var favselected: Boolean = itemview.iscountryFav
        var isconnected = itemview.isserverconnected
        if (isconnected) {
            holder.citycontrycons.setBackgroundColor(
                ContextCompat.getColor(
                    holder.citycontrycons.context, R.color.itembg
                )
            )
        } else {
            holder.citycontrycons.setBackgroundColor(
                ContextCompat.getColor(
                    holder.citycontrycons.context, R.color.white
                )
            )
        }

        if (favselected == false) {

            holder.fav.setImageResource(R.drawable.star1)

        } else {
            holder.fav.setImageResource(R.drawable.star2)


        }
        val coubtrycodetonumeric = CountryCodeUtility.getnumericocde(itemview.countryCode)
        holder.image.setImageDrawable(
            ContextCompat.getDrawable(
                context, CountryImageUtility.getImage(coubtrycodetonumeric)
            )
        )
        holder.favselectedbutton.setOnClickListener {
            if (favselected == false) {
                favselected = true
                itemview.iscountryFav = true
                holder.fav.setImageResource(R.drawable.star2)

            } else {
                favselected = false
                holder.fav.setImageResource(R.drawable.star1)
                itemview.iscountryFav = false


            }


            onFavclick?.invoke(itemview)

        }
        holder.cityradio.isChecked = itemview.isserverconnected
        holder.cityradio.setOnClickListener {

            showConfirmationDialog(itemview, holder, isconnected)


        }
        holder.connectbutton.setOnClickListener {


            showConfirmationDialog(itemview, holder, isconnected)
            holder.citycontrycons.setBackgroundColor(
                ContextCompat.getColor(
                    holder.citycontrycons.context, R.color.unselectedbutton
                )
            )

        }


        if (itemview.iscountryFav) {
            holder.fav.setImageDrawable(
                ContextCompat.getDrawable(
                    holder.fav.context, R.drawable.star2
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
        val connectbutton: ConstraintLayout = itemView.findViewById(R.id.cityconstraint)
        val favselectedbutton: ConstraintLayout = itemView.findViewById(R.id.favselectedbutton)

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

    fun initList(passedDataList: List<com.viewand.vpnview.roomdatabase.VpnPopCustom>) {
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

    /*
        private fun showConfirmationDialog(item: VpnPopCustom, holer: ViewHolder) {
            val alertDialogBuilder = AlertDialog.Builder(context)
            alertDialogBuilder.setTitle("Connect to ${item.city}?")

            alertDialogBuilder.setPositiveButton("Connect") { _, _ ->
                // Handle "Yes" button click
                item.isserverconnected = true

                holer.cityradio.isChecked = true
                onCLickChild?.invoke(item)
                notifyDataSetChanged()
            }

            alertDialogBuilder.setNegativeButton("Cancel") { _, _ ->
                // Handle "No" button click'
                item.isserverconnected = false
                holer.cityradio.isChecked = false

                notifyDataSetChanged() // You may need to update this based on your specific logic
            }

            alertDialogBuilder.setOnCancelListener {
                // Handle dialog cancellation
                notifyDataSetChanged() // You may need to update this based on your specific logic
            }

            val alertDialog = alertDialogBuilder.create()

            // Set canceledOnTouchOutside to false
            alertDialog.setCanceledOnTouchOutside(false)

            // Set an OnShowListener to ensure the canceledOnTouchOutside behavior
            alertDialog.setOnShowListener {
                alertDialog.setCanceledOnTouchOutside(false)
            }

            alertDialog.show()
        }
    */
    private fun showConfirmationDialog(
        item: VpnPopCustom,
        holder: ViewHolder,
        isconnected: Boolean
    ) {
        val builder = MaterialAlertDialogBuilder(context, R.style.MaterialAlertDialog_rounded)
        val inflater = LayoutInflater.from(context)
        val customTitleView = inflater.inflate(R.layout.custom_title_layout, null)

        // Set custom title properties if needed
        val customTitleTextView = customTitleView.findViewById<TextView>(R.id.customTitleTextView)
        customTitleTextView.text = "Connect to ${item.country}"

        // Set the custom title
        builder.setCustomTitle(customTitleView)

        // Inflate the custom layout for buttons
        val customView = inflater.inflate(R.layout.custom_dialouge_button, null)

        val positiveButton = customView.findViewById<Button>(R.id.customPositiveButton)
        val negativeButton = customView.findViewById<Button>(R.id.customNegativeButton)

        // Set button text or any other customization as needed
        positiveButton.text = "Connect"
        negativeButton.text = "Cancel"

        // Set background color for positive button
        positiveButton.setBackgroundColor(ContextCompat.getColor(context, R.color.warngreen))

        // Set background color for negative button
        negativeButton.setBackgroundColor(ContextCompat.getColor(context, R.color.button))

//        builder.setTitle("Connect to ${item.city}?")
        builder.setView(customView)

        val alertDialog = builder.create()
        negativeButton.setOnClickListener {
            // Handle "Cancel" button click
//            item.isserverconnected = false
            Log.e("dff", "${isconnected}")

            if (isconnected) {
                Log.e("ins", "${isconnected}")

                holder.citycontrycons.setBackgroundColor(
                    ContextCompat.getColor(
                        holder.citycontrycons.context, R.color.itembg
                    )
                )
            } else {
                Log.e("indjn", "${isconnected}")

                holder.citycontrycons.setBackgroundColor(
                    ContextCompat.getColor(
                        holder.citycontrycons.context, R.color.white
                    )
                )
            }

            holder.cityradio.isChecked = false
            notifyDataSetChanged()
            alertDialog.dismiss()
        }

        positiveButton.setOnClickListener {
            // Handle "Connect" button click
            item.isserverconnected = true
            holder.cityradio.isChecked = true
            holder.citycontrycons.setBackgroundColor(
                ContextCompat.getColor(
                    holder.citycontrycons.context, R.color.itembg
                )
            )
            onCLickChild?.invoke(item)
            notifyDataSetChanged()
            alertDialog.dismiss()
        }


        alertDialog.show()
    }

}