package com.machinecode.testaddressui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.machinecode.testaddressui.databinding.ListItemSelectedAddressBinding
import com.machinecode.testaddressui.model.AddressSelection

class AddressSelectedAdapter  : RecyclerView.Adapter<AddressSelectedAdapter.AddressSelectedVH>() {

    private var lsCommonAmount: MutableList<AddressSelection> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressSelectedVH {
        return AddressSelectedVH(
            ListItemSelectedAddressBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    fun setData(serviceList: MutableList<AddressSelection>) {
        this.lsCommonAmount = serviceList
    }

    override fun getItemCount(): Int {
        return lsCommonAmount.size
    }

    override fun onBindViewHolder(holder: AddressSelectedVH, position: Int) {
        val bookingService = lsCommonAmount[position]
        holder.onBind(bookingService)
    }

    inner class AddressSelectedVH(val binding: ListItemSelectedAddressBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun onBind(dataModel: AddressSelection) {
            binding.tvSelectedItemName.text = dataModel.name
        }
    }
}