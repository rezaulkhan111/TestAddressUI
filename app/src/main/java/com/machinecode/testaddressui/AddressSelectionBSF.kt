package com.machinecode.testaddressui

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.machinecode.testaddressui.adapter.ASNInteraction
import com.machinecode.testaddressui.adapter.AUSInteraction
import com.machinecode.testaddressui.adapter.AddressSelectedAdapter
import com.machinecode.testaddressui.adapter.AddressSelectionAdapter
import com.machinecode.testaddressui.adapter.AreaUnionSelectedAdapter
import com.machinecode.testaddressui.databinding.BottomSheetAddressSelectionDetailsBinding
import com.machinecode.testaddressui.model.AddressSelection
import pl.utkala.searchablespinner.BuildConfig

class AddressSelectionBSF() : BottomSheetDialogFragment(), ASNInteraction, AUSInteraction {

    private lateinit var binding: BottomSheetAddressSelectionDetailsBinding

    private lateinit var adapterAddressSelected: AddressSelectedAdapter
    private var lsAllAddressSelected: MutableList<AddressSelection> = mutableListOf()

    private lateinit var adapterAddressSelection: AddressSelectionAdapter
    private lateinit var adapterAreaUnionSelected: AreaUnionSelectedAdapter

    private val viewModel: AddressDetailsVM by viewModels()
    private var mLocationDetails: LocationDetails = LocationDetails()
    private var lsZoneSubData: MutableList<AddressSelection> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = BottomSheetAddressSelectionDetailsBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        subscribeObservers()
    }

    private fun initView() {
        adapterAddressSelected = AddressSelectedAdapter()
        adapterAreaUnionSelected = AreaUnionSelectedAdapter(this)

        mLocationDetails.countryId = "65bccb6ab0a4b0fd8029ed12"
        viewModel.fetchStates(mLocationDetails.countryId)

        binding.apply {
            tvToolBarHeader.text = "Select Address"
            ivClosePromotion.setOnClickListener {
                dismiss()
            }

            rvAddressSelected.apply {
                layoutManager =
                    LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                adapter = adapterAddressSelected
            }

            etSearchBox.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int
                ) {
                }

                override fun onTextChanged(
                    searchChar: CharSequence?, start: Int, before: Int, count: Int
                ) {
                    if (adapterAddressSelection != null) {
                        if (!adapterAddressSelection.lsFilterAddressData.isNullOrEmpty()) {
                            if (!searchChar.isNullOrEmpty()) {
                                adapterAddressSelection?.filter?.filter(searchChar)
                            }
                        } else {
                            if (!searchChar.isNullOrEmpty()) {
                                val mMainData = adapterAddressSelection.lsMainData.first()
                                when (mMainData.dataTypeCustom) {

                                    AddressType.STATE.name -> {
                                        viewModel.fetchStates(
                                            countryId = mLocationDetails.countryId,
                                            searchKey = searchChar.toString()
                                        )
                                    }

                                    AddressType.CITY.name -> {
                                        viewModel.fetchCities(
                                            stateId = mLocationDetails.stateId,
                                            searchKey = searchChar.toString()
                                        )
                                    }

                                    AddressType.AREA.name -> {
                                        viewModel.fetchZoneAreas(
                                            cityId = mLocationDetails.cityId,
                                            searchKey = searchChar.toString()
                                        )
                                    }

                                    AddressType.UNION.name -> {
                                        viewModel.fetchSubAll(
                                            areaId = mLocationDetails.areaId,
                                            searchKey = searchChar.toString()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                override fun afterTextChanged(s: Editable?) {
                }
            })
        }
    }

    private fun subscribeObservers() {
        viewModel.successResponseStateLD.observe(viewLifecycleOwner) { itAState ->
            if (!itAState.isNullOrEmpty()) {
                val aaaState = mutableListOf<AddressSelection>()
                itAState.forEach { itSta ->
                    aaaState.add(AddressSelection().apply {
                        id = itSta.id
                        name = itSta.name
                        dataTypeCustom = AddressType.STATE.name
                    })
                }

                adapterAddressSelection = AddressSelectionAdapter(this).apply {
                    setData(aaaState)
                }
                binding.apply {
                    rvAddressState.apply {
                        layoutManager = LinearLayoutManager(
                            requireContext(), LinearLayoutManager.VERTICAL, false
                        )
                        adapter = adapterAddressSelection
                    }
                }
            } else {
//                bsCollapsed()
            }
        }

        viewModel.successResponseCityLD.observe(viewLifecycleOwner) { itACity ->
            if (!itACity.isNullOrEmpty()) {
                val aaaCity = mutableListOf<AddressSelection>()
                itACity.forEach { itCit ->
                    aaaCity.add(AddressSelection().apply {
                        id = itCit.id
                        name = itCit.name
                        dataTypeCustom = AddressType.CITY.name
                    })
                }

                adapterAddressSelection = AddressSelectionAdapter(this).apply {
                    setData(aaaCity)
                }
                binding.apply {
                    rvAddressCity.apply {
                        layoutManager = LinearLayoutManager(
                            requireContext(), LinearLayoutManager.VERTICAL, false
                        )
                        adapter = adapterAddressSelection
                    }
                }
            } else {
//                bsCollapsed()
            }
        }

        viewModel.successResponseZoneAreaLD.observe(viewLifecycleOwner) { itAZoneArea ->
            if (!itAZoneArea.isNullOrEmpty()) {
                val aaaZoneArea = mutableListOf<AddressSelection>()
                itAZoneArea.forEach { itZoAr ->
                    aaaZoneArea.add(AddressSelection().apply {
                        id = itZoAr.id
                        name = itZoAr.name
                        dataTypeCustom = AddressType.AREA.name
                    })
                }

                adapterAddressSelection = AddressSelectionAdapter(this).apply {
                    setData(aaaZoneArea)
                }
                binding.apply {
                    rvAddressZoneArea.apply {
                        layoutManager = LinearLayoutManager(
                            requireContext(), LinearLayoutManager.VERTICAL, false
                        )
                        adapter = adapterAddressSelection
                    }
                }
            } else {
//                bsCollapsed()
            }
        }

        viewModel.successResponseSubLD.observe(viewLifecycleOwner) { itSubArea ->
            if (!itSubArea.isNullOrEmpty()) {
                val aaaSubAre = mutableListOf<AddressSelection>()
                itSubArea.forEach { itSubAr ->
                    aaaSubAre.add(AddressSelection().apply {
                        id = itSubAr.id
                        name = itSubAr.name
                        dataTypeCustom = AddressType.UNION.name
                    })
                }

                adapterAddressSelection = AddressSelectionAdapter(this).apply {
                    setData(aaaSubAre)
                }
                binding.apply {
                    rvAddressSub.apply {
                        layoutManager = LinearLayoutManager(
                            requireContext(), LinearLayoutManager.VERTICAL, false
                        )
                        adapter = adapterAddressSelection
                    }
                }
            } else {
//                bsCollapsed()
            }
        }

        viewModel.failedCommonLD.observe(viewLifecycleOwner) { itGen ->
            if (BuildConfig.DEBUG) {
            } else {

            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onClickItem(dataModel: AddressSelection) {
        binding.etSearchBox.setText("")

        when (dataModel.dataTypeCustom) {
            AddressType.COUNTRY.name -> {
                lsAllAddressSelected.clear()

                apply {
                    mLocationDetails.apply {
                        countryId = dataModel.id
                        countryName = dataModel.name

                        stateId = null
                        stateName = null

                        areaId = null
                        areaName = null
                        suburbId = null
                        suburbName = null
                    }
                }

                viewModel.fetchStates(dataModel.id)
            }

            AddressType.STATE.name -> {
                lsZoneSubData.clear()


                mLocationDetails.apply {
                    stateId = dataModel.id
                    stateName = dataModel.name

                    areaId = null
                    areaName = null
                    suburbId = null
                    suburbName = null
                }
                viewModel.fetchCities(dataModel.id)
            }

            AddressType.CITY.name -> {
                lsZoneSubData.clear()


                mLocationDetails.apply {
                    cityId = dataModel.id
                    cityName = dataModel.name
                }

                val isExistArea =
                    lsAllAddressSelected.find { itAS -> itAS.dataTypeCustom == AddressType.AREA.name }
                if (isExistArea != null) {
                    lsAllAddressSelected.remove(isExistArea)

                    mLocationDetails.apply {
                        areaId = null
                        areaName = null
                        suburbId = null
                        suburbName = null
                    }
                }

                val isExistUnion =
                    lsAllAddressSelected.find { itAS -> itAS.dataTypeCustom == AddressType.UNION.name }
                if (isExistUnion != null) {
                    lsAllAddressSelected.remove(isExistUnion)

                    mLocationDetails.apply {
                        suburbId = null
                        suburbName = null
                    }
                }

                viewModel.fetchZoneAreas(cityId = dataModel.id)
            }

            AddressType.AREA.name -> {
                lsZoneSubData.clear()

                val isExistArea =
                    lsZoneSubData.any { itAS -> itAS.dataTypeCustom == dataModel.dataTypeCustom }

                if (isExistArea) {
                    lsZoneSubData.find { itAS -> itAS.dataTypeCustom == dataModel.dataTypeCustom }
                        ?.apply {
                            id = dataModel.name
                            name = dataModel.name
                            dataTypeCustom = dataModel.dataTypeCustom
                        }
                } else {
                    lsZoneSubData.add(dataModel)
                }
                mLocationDetails.apply {
                    areaId = dataModel.id
                    areaName = dataModel.name
                    suburbId = null
                    suburbName = null
                }

                viewModel.fetchSubAll(areaId = dataModel.id)
            }

            AddressType.UNION.name -> {
                val isExistArea =
                    lsZoneSubData.any { itAS -> itAS.dataTypeCustom == dataModel.dataTypeCustom }

                if (isExistArea) {
                    lsZoneSubData.find { itAS -> itAS.dataTypeCustom == dataModel.dataTypeCustom }
                        ?.apply {
                            id = dataModel.name
                            name = dataModel.name
                            dataTypeCustom = dataModel.dataTypeCustom
                        }
                } else {
                    lsZoneSubData.add(dataModel)
                }

                mLocationDetails.apply {
                    suburbId = dataModel.id
                    suburbName = dataModel.name
                }
            }
        }

        val existArea =
            lsAllAddressSelected.any { itAS -> itAS.dataTypeCustom == AddressType.AREA.name }

        val existUnion =
            lsAllAddressSelected.find { itAS -> itAS.dataTypeCustom == AddressType.UNION.name }

        if (existUnion != null) {
            val unionPosition = lsAllAddressSelected.indexOf(existUnion)
            lsAllAddressSelected.removeAt(unionPosition)
        }

        val isExist =
            lsAllAddressSelected.any { itAS -> itAS.dataTypeCustom == dataModel.dataTypeCustom }

        lsAllAddressSelected.find { itAS -> itAS.dataTypeCustom == dataModel.dataTypeCustom }
            ?.apply {
                id = dataModel.name
                name = dataModel.name
                dataTypeCustom = dataModel.dataTypeCustom
            }

        if (dataModel.dataTypeCustom == AddressType.AREA.name) {
            binding.apply {

            }
        }

        if (isExist) {
//            if (lsAllAddressSelected.size == 4) {
//                bsCollapsed()
//            }
        } else {
            lsAllAddressSelected.add(dataModel)

            if (lsAllAddressSelected.size == 4) {
//                bsCollapsed()
            }
        }

        adapterAddressSelected.setData(lsAllAddressSelected)
        adapterAddressSelected.notifyDataSetChanged()

        adapterAreaUnionSelected.setData(lsZoneSubData)
        adapterAreaUnionSelected.notifyDataSetChanged()
    }

    override fun onClickAreaUnion(dataModel: AddressSelection) {
        when (dataModel.dataTypeCustom) {
            AddressType.AREA.name -> {
                viewModel.fetchZoneAreas(cityId = mLocationDetails.cityId)
            }

            AddressType.UNION.name -> {
                viewModel.fetchSubAll(areaId = mLocationDetails.areaId)
            }
        }

        binding.apply {
            tvToolBarHeader.text = "Zone/Area"
            ivClosePromotion.setOnClickListener {
//                    bsCollapsed()
            }
        }
//        bsCollapsedExpend()
    }

    override fun onStart() {
        super.onStart()
        dialog?.let { dia ->
            val bottomSheet =
                dia.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet.let { sheet ->
                val params = sheet.layoutParams
                params.height = (getScreenHeight() * 0.8).toInt()
                sheet.layoutParams = params
                val behavior = BottomSheetBehavior.from(sheet)
                behavior.peekHeight = params.height
            }
        }
    }

    private fun getScreenHeight(): Int {
        val metrics = DisplayMetrics()
        requireActivity().windowManager.defaultDisplay.getMetrics(metrics)
        return metrics.heightPixels
    }
}