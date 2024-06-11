package com.view.VPNView.ui.settings.pricing

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.view.VPNView.databinding.ItemViewPurchaseItemBinding

class PricingAdapter : RecyclerView.Adapter<PricingAdapter.ViewHolder>() {
    val paymentDataList = mutableListOf<PlanData>()
    var onItemClick: ((PlanData, Int) -> Unit)? = null
    var selectedItemPos = -1
    var onRadioButtonClicked: ((position: Int) -> Unit)? = null

    inner class ViewHolder(var binding: ItemViewPurchaseItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                selectedItemPos = absoluteAdapterPosition
                onItemClick?.invoke(
                    paymentDataList[absoluteAdapterPosition], absoluteAdapterPosition
                )
            }

            binding.monthlyradio.setOnClickListener {
                selectedItemPos = absoluteAdapterPosition
                onItemClick?.invoke(
                    paymentDataList[absoluteAdapterPosition],
                    absoluteAdapterPosition
                )
                onRadioButtonClicked?.invoke(absoluteAdapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemViewPurchaseItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount() = paymentDataList.size
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val binding = holder.binding
        val dataItem = paymentDataList[position]
        binding.months.text = dataItem.title
        binding.monthsText.text = dataItem.month
        binding.priceTv.text = dataItem.price
        binding.monthlyradio.isChecked = selectedItemPos == position

    }

    fun initData(planList: List<PlanData>) {
        paymentDataList.clear()
        paymentDataList.addAll(planList)
        notifyDataSetChanged()
    }


}