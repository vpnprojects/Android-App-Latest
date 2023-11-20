package com.example.vpnview.ui.server.adapters

import android.app.AlertDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.vpnview.R
import com.example.vpnview.roomdatabase.VpnPopCustom

class CountryChildAdapter(context: Context) :
    RecyclerView.Adapter<CountryChildAdapter.ViewHolder>() {

    var dataList = mutableListOf<VpnPopCustom>()
    var oncityCLickChild: ((pos: com.example.vpnview.roomdatabase.VpnPopCustom) -> Unit)? = null
    var onFavclick: ((pop: com.example.vpnview.roomdatabase.VpnPopCustom) -> Unit)? = null
    private var currentCheckedPosition = RecyclerView.NO_POSITION
    lateinit var context: Context

    init {
        this.context = context
    }

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.itemview_country_child, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dataList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dataItem = dataList[position]
        holder.city.text = dataItem.city
        var favselected: Boolean = dataItem.isFav
        Log.e("fav selected", "${favselected}")
        if (favselected == false) {

            holder.fav.setImageResource(R.drawable.star1)

        } else {
            holder.fav.setImageResource(R.drawable.star2)


        }
        holder.cityradio.setOnClickListener {
            currentCheckedPosition = if (position == currentCheckedPosition) {
                RecyclerView.NO_POSITION // Uncheck the RadioButton if it's already checked
            } else {
                position // Check the RadioButton
            }
            notifyDataSetChanged()
        }
        holder.fav.setOnClickListener {
            if (favselected == false) {
                favselected = true
                dataItem.isFav = true
                holder.fav.setImageResource(R.drawable.star2)

            } else {
                favselected = false
                holder.fav.setImageResource(R.drawable.star1)
                dataItem.isFav = false


            }


            onFavclick?.invoke(dataItem)

        }
        holder.cityradio.isChecked = dataItem.isserverconnected
        holder.cityradio.setOnClickListener {

            showConfirmationDialog(dataItem, holder)


        }
        holder.countryconstraint.setOnClickListener {

            showConfirmationDialog(dataItem, holder)


        }
        /*   holder.countryconstraint.setOnClickListener {
               if (dataItem.isserverconnected == false) {
                   dataItem.isserverconnected = true
                   oncityCLickChild?.invoke(dataItem)


               } else {
                   dataItem.isserverconnected = false


               }

           }*/

    }

    inner class ViewHolder(ItemView: View) : RecyclerView.ViewHolder(ItemView) {

        val city: TextView = ItemView.findViewById(R.id.citynamelist)
        val cityradio: RadioButton = ItemView.findViewById(R.id.citylistradio)
        val countryconstraint: ConstraintLayout = ItemView.findViewById(R.id.root)
        val fav: ImageView = itemView.findViewById(R.id.favbuttonchild)

//            ItemView.root.setOnClickListener {
//                onCLickChild?.invoke(adapterPosition)
//            }


    }


    fun initList(passedDataList: List<VpnPopCustom>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

    private fun showConfirmationDialog(item: VpnPopCustom, holer: CountryChildAdapter.ViewHolder) {
        val alertDialogBuilder = AlertDialog.Builder(context)
        alertDialogBuilder.setTitle("Do you want to connect to ${item.city}?")

        alertDialogBuilder.setPositiveButton("Yes") { _, _ ->
            // Handle "Yes" button click
            item.isserverconnected = true

            holer.cityradio.isChecked = true
            oncityCLickChild?.invoke(item)
            notifyDataSetChanged()
        }

        alertDialogBuilder.setNegativeButton("No") { _, _ ->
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


}
