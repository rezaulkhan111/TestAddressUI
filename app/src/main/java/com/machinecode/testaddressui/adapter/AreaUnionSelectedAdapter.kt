package com.machinecode.testaddressui.adapter

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.machinecode.testaddressui.databinding.ListItemAreaUnionBinding
import com.machinecode.testaddressui.model.AddressSelection

class AreaUnionSelectedAdapter(private val mInteraction: AUSInteraction) :
    RecyclerView.Adapter<AreaUnionSelectedAdapter.AreaUnionSelectedVH>() {
    private var lsCommonAmount: MutableList<AddressSelection> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AreaUnionSelectedVH {
        return AreaUnionSelectedVH(
            ListItemAreaUnionBinding.inflate(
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

    override fun onBindViewHolder(holder: AreaUnionSelectedVH, position: Int) {
        val bookingService = lsCommonAmount[position]
        holder.apply {
            onBind(bookingService)
            itemView.setOnClickListener {
                mInteraction.onClickAreaUnion(bookingService)
            }
        }
    }

    inner class AreaUnionSelectedVH(val binding: ListItemAreaUnionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun onBind(dataModel: AddressSelection) {

            Log.e("AUSA", "onBind " + itemCount + " " + adapterPosition)
            binding.apply {
                tvSelectedItemName.text = dataModel.name
                if (adapterPosition == 1) {
                    ivSelectedItemNext.visibility = View.GONE
                }
            }

        }
    }
}

interface AUSInteraction {
    fun onClickAreaUnion(dataModel: AddressSelection)
}