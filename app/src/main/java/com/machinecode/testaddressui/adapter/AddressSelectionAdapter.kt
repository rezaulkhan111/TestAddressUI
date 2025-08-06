package com.machinecode.testaddressui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.machinecode.testaddressui.databinding.ListItemAddressSelectionItemBinding
import com.machinecode.testaddressui.model.AddressSelection

class AddressSelectionAdapter(private val mInteraction: ASNInteraction) :
    RecyclerView.Adapter<AddressSelectionAdapter.AddressSelectionVH>(), Filterable {

    var lsMainData: MutableList<AddressSelection> = mutableListOf()
    var lsFilterAddressData: MutableList<AddressSelection> = mutableListOf()

    private var filterAddSelList: AddressSelectionFilter? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressSelectionVH {
        return AddressSelectionVH(
            ListItemAddressSelectionItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    fun setData(serviceList: MutableList<AddressSelection>) {
        lsMainData = serviceList
        lsFilterAddressData = lsMainData
    }

    override fun onBindViewHolder(holder: AddressSelectionVH, position: Int) {
        val itemDataService = lsFilterAddressData[position]
        holder.apply {
            onBind(itemDataService)

            itemView.setOnClickListener {
                mInteraction.onClickItem(itemDataService)
            }
        }
    }

    override fun getItemCount(): Int {
        return if (!lsFilterAddressData.isNullOrEmpty()) {
            lsFilterAddressData.size
        } else {
            0
        }
    }

    override fun getFilter(): Filter {
        if (filterAddSelList == null && !lsFilterAddressData.isNullOrEmpty()) {
            filterAddSelList = AddressSelectionFilter(lsFilterAddressData.toMutableList(), this)
        }
        return filterAddSelList!!
    }

    inner class AddressSelectionVH(val binding: ListItemAddressSelectionItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun onBind(dataModel: AddressSelection) {
            binding.apply {
                tvAddressItemName.text = if (!dataModel.emoji2.isNullOrEmpty()) {
                    dataModel.emoji2 + " "
                } else {
                    ""
                } + dataModel.name
            }
        }
    }
}

interface ASNInteraction {
    fun onClickItem(dataModel: AddressSelection)
}

class AddressSelectionFilter(
    private val lsFilterData: MutableList<AddressSelection>,
    private val adapterAddress: AddressSelectionAdapter
) : Filter() {

    override fun performFiltering(constraint: CharSequence?): FilterResults {
        return FilterResults().apply {

            if (!constraint.isNullOrEmpty()) {
                val mConstraint = constraint.toString().lowercase()

                val filterData = mutableListOf<AddressSelection?>()
                lsFilterData.forEach { iteBrand ->
                    if (!iteBrand.name.isNullOrEmpty()) {
                        if (iteBrand.name!!.lowercase().contains(mConstraint)) {
                            filterData.add(iteBrand)
                        }
                    }
                }

                count = filterData.size
                values = filterData
            } else {

                count = lsFilterData.size
                values = lsFilterData
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
        if (results != null) {
            adapterAddress.lsFilterAddressData = results.values as MutableList<AddressSelection>
            adapterAddress.notifyDataSetChanged()
        }
    }
}