package com.view.VPNView.ui.server.adapters

import android.content.Context
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.view.VPNView.R
import com.view.VPNView.databinding.ItemviewCounrtyParentBinding
import com.view.VPNView.roomdatabase.VpnPopCustom
import com.view.VPNView.ui.server.forcountryflags.CountryCodeUtility
import com.view.VPNView.ui.server.forcountryflags.CountryImageUtility


class CountryParentAdapter(
    var itemlist: List<Pair<String, List<com.view.VPNView.roomdatabase.VpnPopCustom>>>,
    context: Context
) : RecyclerView.Adapter<CountryParentAdapter.ViewHolder>() {
    var isVisible: Boolean = false
    var dataList = mutableListOf<List<com.view.VPNView.roomdatabase.VpnPopCustom>>()
    var onClickParent: ((pos: VpnPopCustom) -> Unit)? = null
    var onClickParentfav: ((pos: VpnPopCustom) -> Unit)? = null
    var onFavclick: ((pop: com.view.VPNView.roomdatabase.VpnPopCustom) -> Unit)? = null
    var onLastItemExpandClicked: (() -> Unit)? = null
    var context: Context

    init {
        this.context = context
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemviewCounrtyParentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    fun filterList(filterlist: List<Pair<String, List<com.view.VPNView.roomdatabase.VpnPopCustom>>>) {

        itemlist = filterlist

        notifyDataSetChanged()
    }

    override fun getItemCount() = itemlist.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val binding = holder.binding
        val dataItem = itemlist[position]
        var coubtrycodetonumeric: String? = null
        holder.binding.countryname.text = dataItem.first
        val itemAdapter = CountryChildAdapter(context)
        var citylist = dataItem.second
        var randomcity = citylist.random()



        with(binding.parentRecycler) {
            layoutManager = LinearLayoutManager(binding.root.context, RecyclerView.VERTICAL, false)

            adapter = itemAdapter
        }
        itemAdapter.initList(dataItem.second)
        val randomModel = dataItem.second.get(0)
        var isfav = dataItem.second.any { it.iscountryFav }
        var isconnected = dataItem.second.any { it.isserverconnected }
        if (isconnected == false) {
            binding.countryselectedid.setBackgroundColor(
                ContextCompat.getColor(
                    binding.root.context, R.color.white
                )
            )
            binding.viewinparentecyler.visibility = View.VISIBLE
        } else {
            binding.countryselectedid.setBackgroundColor(
                ContextCompat.getColor(
                    binding.root.context, R.color.itembg
                )
            )
            binding.viewinparentecyler.visibility = View.VISIBLE
        }

        /*if (position == itemlist.size - 1) {
            holder.binding.parentRecycler.visibility = View.VISIBLE
        }*/
        holder.binding.selecfav.setOnClickListener {
            if (isfav == false) {
                isfav = true
                randomModel.iscountryFav = true

                holder.binding.favbutton.setImageResource(R.drawable.star2)

            } else {
                isfav = false
                randomModel.iscountryFav = false

                holder.binding.favbutton.setImageResource(R.drawable.star1)
            }

            Log.e("dataitem", "${dataItem.second}")

            onFavclick?.invoke(randomModel)

        }

        coubtrycodetonumeric = CountryCodeUtility.getnumericocde(randomModel.countryCode)


        if (isfav == false) {

            holder.binding.favbutton.setImageResource(R.drawable.star1)

        } else {
            holder.binding.favbutton.setImageResource(R.drawable.star2)


        }

        holder.binding.flagitemcountry.setImageDrawable(
            ContextCompat.getDrawable(
                context, CountryImageUtility.getImage(coubtrycodetonumeric)
            )
        )
        binding.button.setOnClickListener {
            Log.e("randomcity", "${randomcity}")
            binding.countryselectedid.setBackgroundColor(
                ContextCompat.getColor(
                    binding.root.context, R.color.unselectedbutton
                )
            )
            showConfirmationDialog(randomcity, holder)

        }

        //it was used when there is city recyler now city recyler is not visible


        binding.showrecyler.setOnClickListener {
            if (isVisible) {
                binding.parentRecycler.visibility = View.GONE
                binding.arrowdown.setImageResource(R.drawable.arrow)
                if (isconnected) {
                    binding.countryselectedid.setBackgroundColor(
                        ContextCompat.getColor(
                            binding.root.context, R.color.itembg
                        )
                    )
                } else {
                    binding.countryselectedid.setBackgroundColor(
                        ContextCompat.getColor(
                            binding.root.context, R.color.white
                        )
                    )
                }
                isVisible = false
            } else {
                if (isconnected) {
                    binding.countryselectedid.setBackgroundColor(
                        ContextCompat.getColor(
                            binding.root.context, R.color.itembg
                        )
                    )
                } else {
                    binding.countryselectedid.setBackgroundColor(
                        ContextCompat.getColor(
                            binding.root.context, R.color.unselectedbutton
                        )
                    )
                }
                binding.arrowdown.setImageResource(R.drawable.arroddown)

                binding.parentRecycler.visibility = View.VISIBLE
                if (position == itemlist.size - 1) {
                    Handler().postDelayed({
                        onLastItemExpandClicked?.invoke()
                    }, 300L)
                }
                isVisible = true
            }
        }


        itemAdapter.oncityCLickChild = {
            Log.e("child", "child clicked")

            onClickParent?.invoke(it)

        }
        itemAdapter.onFavclick = {
            onClickParentfav?.invoke(it)
        }

    }
    inner class ViewHolder(val binding: ItemviewCounrtyParentBinding) :

        RecyclerView.ViewHolder(binding.root) {
        init {
            val country: TextView = binding.countryname
        }

        fun scrollToLastInnerItem() {
            val lastItemPosition: Int =
                (binding.parentRecycler.getAdapter()?.getItemCount() ?: 0) - 1

            // Scroll to the last item
            binding.parentRecycler.scrollToPosition(lastItemPosition)
        }
    }

    fun initList(passedDataList: List<List<com.view.VPNView.roomdatabase.VpnPopCustom>>) {
        dataList.clear()
        dataList.addAll(passedDataList)
        notifyDataSetChanged()
    }

    private fun showConfirmationDialog(
        item: VpnPopCustom,
        holder: CountryParentAdapter.ViewHolder
    ) {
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
            /*holder.countryconstraint.setBackgroundColor(
                ContextCompat.getColor(
                    holder.countryconstraint.context, R.color.white
                )
            )
            holder.view.visibility=View.VISIBLE*/
            notifyDataSetChanged()
            alertDialog.dismiss()
        }

        positiveButton.setOnClickListener {
            // Handle "Connect" button click
            item.isserverconnected = true
            /* holder.countryconstraint.setBackgroundColor(
                 ContextCompat.getColor(
                     holder.countryconstraint.context, R.color.itembg
                 )
             )
             holder.view.visibility=View.VISIBLE*/
            onClickParent?.invoke(item)
            notifyDataSetChanged()
            alertDialog.dismiss()
        }


        alertDialog.show()
    }

}