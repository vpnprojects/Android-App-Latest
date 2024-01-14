package com.example.vpnview.ui.server.adapters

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
import com.example.vpnview.R
import com.example.vpnview.roomdatabase.VpnPopCustom
import com.google.android.material.dialog.MaterialAlertDialogBuilder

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
        var isconnected = dataItem.isserverconnected
        /*  if (dataItem==dataList.lastOrNull()){
              holder.view.visibility=View.GONE
          }*/
        if (isconnected) {
            holder.countryconstraint.setBackgroundColor(
                ContextCompat.getColor(
                    holder.countryconstraint.context, R.color.itembg
                )
            )
            holder.view.visibility = View.VISIBLE
        } else {
            holder.countryconstraint.setBackgroundColor(
                ContextCompat.getColor(
                    holder.countryconstraint.context, R.color.white
                )
            )
            holder.view.visibility = View.VISIBLE
        }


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
        holder.selectfav.setOnClickListener {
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
        holder.clickbutton.setOnClickListener {
            holder.countryconstraint.setBackgroundColor(
                ContextCompat.getColor(
                    holder.countryconstraint.context, R.color.unselectedbutton
                )
            )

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
        val clickbutton: ConstraintLayout = ItemView.findViewById(R.id.countryconstraint)

        val fav: ImageView = itemView.findViewById(R.id.favbuttonchild)
        val selectfav: ConstraintLayout = ItemView.findViewById(R.id.selectfav)
        val view: View = itemView.findViewById(R.id.viewinchildrecyler)

//            ItemView.root.setOnClickListener {
//                onCLickChild?.invoke(adapterPosition)
//            }


    }


    fun initList(passedDataList: List<VpnPopCustom>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

    private fun showConfirmationDialog(item: VpnPopCustom, holder: CountryChildAdapter.ViewHolder) {
        val builder = MaterialAlertDialogBuilder(context, R.style.MaterialAlertDialog_rounded)
        val inflater = LayoutInflater.from(context)
        val customTitleView = inflater.inflate(R.layout.custom_title_layout, null)

        // Set custom title properties if needed
        val customTitleTextView = customTitleView.findViewById<TextView>(R.id.customTitleTextView)
        customTitleTextView.text = "Connect to ${item.city}"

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
            holder.cityradio.isChecked = false
            holder.countryconstraint.setBackgroundColor(
                ContextCompat.getColor(
                    holder.countryconstraint.context, R.color.white
                )
            )
            holder.view.visibility = View.VISIBLE
            notifyDataSetChanged()
            alertDialog.dismiss()
        }

        positiveButton.setOnClickListener {
            // Handle "Connect" button click
            item.isserverconnected = true
            holder.cityradio.isChecked = true
            holder.countryconstraint.setBackgroundColor(
                ContextCompat.getColor(
                    holder.countryconstraint.context, R.color.itembg
                )
            )
            holder.view.visibility = View.VISIBLE
            oncityCLickChild?.invoke(item)
            notifyDataSetChanged()
            alertDialog.dismiss()
        }


        alertDialog.show()
    }

    /*
        private fun showConfirmationDialog(item: VpnPopCustom, holer: CountryChildAdapter.ViewHolder) {
            val alertDialogBuilder = AlertDialog.Builder(context)
            alertDialogBuilder.setTitle("Connect to ${item.city}?")

            alertDialogBuilder.setPositiveButton("Connect") { _, _ ->
                // Handle "Yes" button click
                item.isserverconnected = true

                holer.cityradio.isChecked = true
                oncityCLickChild?.invoke(item)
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


}
