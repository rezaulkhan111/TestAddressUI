package com.machinecode.testaddressui

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.gson.Gson
import com.machinecode.testaddressui.adapter.ASNInteraction
import com.machinecode.testaddressui.adapter.AUSInteraction
import com.machinecode.testaddressui.adapter.AddressSelectedAdapter
import com.machinecode.testaddressui.adapter.AddressSelectionAdapter
import com.machinecode.testaddressui.adapter.AreaUnionSelectedAdapter
import com.machinecode.testaddressui.databinding.FragmentAddressDetailsBinding
import com.machinecode.testaddressui.model.AddressSelection
import com.machinecode.testaddressui.model.AdminCountry
import pl.utkala.searchablespinner.BuildConfig

class AddressDetailsFragment : Fragment(), ASNInteraction, AUSInteraction {

    private lateinit var binding: FragmentAddressDetailsBinding
    private val viewModel: AddressDetailsVM by viewModels()

    private lateinit var bsAddressSelection: BottomSheetBehavior<View>

    private lateinit var adapterAddressSelected: AddressSelectedAdapter
    private var lsAllAddressSelected: MutableList<AddressSelection> = mutableListOf()

    private lateinit var adapterAddressSelection: AddressSelectionAdapter
    private lateinit var adapterAreaUnionSelected: AreaUnionSelectedAdapter

    private var isScrolling = false
    private var itemCountry = ArrayList<String>()
    private var globalCountryData: MutableList<AdminCountry>? = null

    private var lsZoneSubData: MutableList<AddressSelection> = mutableListOf()

    var mLocationDetails: LocationDetails = LocationDetails()

//    var dialogBSD: BottomSheetDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddressDetailsBinding.inflate(layoutInflater)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        dialogBSD = BottomSheetDialog(requireContext())
//        val viewBott = layoutInflater.inflate(R.layout.bottom_sheet_address_selection_details, null)
//        dialogBSD?.setContentView(viewBott)
//        val bottomSheet =
//            dialogBSD?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
//
//        bottomSheet?.let {
//            bsAddressSelection = BottomSheetBehavior.from(it)
//            it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
////            it.requestLayout()
//            bsAddressSelection.state = BottomSheetBehavior.STATE_EXPANDED
//            bsAddressSelection.isHideable = false
//        }

        bsAddressSelection =
            BottomSheetBehavior.from(binding.includeAddressSelection.cvAddressSelection)

        initView()
        subscribeObservers()
    }

    @SuppressLint("SetTextI18n", "UseCompatLoadingForDrawables", "NotifyDataSetChanged")
    fun initView() {
        adapterAddressSelected = AddressSelectedAdapter()
        adapterAreaUnionSelected = AreaUnionSelectedAdapter(this)
        mLocationDetails.countryId = "65bccb6ab0a4b0fd8029ed12"
        viewModel.fetchStates(mLocationDetails.countryId)

        binding.apply {
            title.text = "Save Address"

            tvCountryHeader.text =
                Html.fromHtml("<font color='#3A494E'>Country</font><font color='#FF0000'>*</font>")

            tvStateHeader.text =
                Html.fromHtml("<font color='#3A494E'>State/Province</font><font color='#FF0000'>*</font>")

            tvCityHeader.text =
                Html.fromHtml("<font color='#3A494E'>Town/City</font><font color='#FF0000'>*</font>")

            tvZoneAreaHeader.text =
                Html.fromHtml("<font color='#3A494E'>Zone/Area</font><font color='#FF0000'>*</font>")

            tvSubAreaHeader.text =
                Html.fromHtml("<font color='#3A494E'>Union</font><font color='#FF0000'>*</font>")


            if (mLocationDetails.fullAddress.isNullOrEmpty()) {
                clGoToMapSection.visibility = View.VISIBLE
            } else {
                clMapPointSection.visibility = View.VISIBLE
            }

            tvDeliveryAddress.text = if (!mLocationDetails.fullAddress.isNullOrEmpty()) {
                mLocationDetails.fullAddress.toString()
            } else {
                ""
            }

            mLocationDetails.apply {
                ivDeliveryMapPhoto.setImageBitmap(
                    if (fullAddressMap != null) {
//                        BitmapFactory.decodeByteArray(
//                            Base64.decode(fullAddressMap, Base64.DEFAULT),
//                            0,
//                            fullAddressMap!!.length
//                        )!!
                        fullAddressMap
                    } else {
                        null
                    }
                )
            }


            tietInputAddress.setText(
                if (!mLocationDetails.fullAddress.isNullOrEmpty()) {
                    mLocationDetails.fullAddress.toString()
                } else {
                    ""
                }
            )

            searchSpiCountry.onItemSelectedListener = object : OnItemSelectedListener {
                override fun onItemSelected(
                    adView: AdapterView<*>?, p1: View?, position: Int, p3: Long
                ) {
                    if (position >= 0) {
                        if (!itemCountry.isNullOrEmpty() && !globalCountryData.isNullOrEmpty()) {
                            val existCountryData = globalCountryData!![position]
                            mLocationDetails.apply {
                                countryId = existCountryData.id
                                countryName = existCountryData.name
                            }

                            viewModel.fetchStates(existCountryData.id.toString())
                        }
                    } else {
                        mLocationDetails.apply {
                            countryId = null
                            countryName = null
                        }
                    }
                }

                override fun onNothingSelected(p0: AdapterView<*>?) {
                    mLocationDetails.apply {
                        countryId = null
                        countryName = null
                    }
                }
            }

            clSpiState.setOnClickListener {
                if (!mLocationDetails.countryId.isNullOrEmpty()) {
                    viewModel.fetchStates(mLocationDetails.countryId)

                    binding.includeAddressSelection.apply {
                        rvAddressState.visibility = View.GONE
                        rvAddressCity.visibility = View.GONE
                        rvAddressZoneArea.visibility = View.GONE
                        rvAddressSub.visibility = View.GONE
                    }

                    includeAddressSelection.apply {
                        tvToolBarHeader.apply {
                            text = "State/District"
                            gravity = Gravity.START
                        }
                        ivClosePromotion.setOnClickListener {
                            bsCollapsed()
                        }
                    }

                    bsCollapsedExpend()
                } else {
                }
//                viewModel.fetchCities(existStateData.id.toString())
            }

            clSpiCity.setOnClickListener {
                if (!mLocationDetails.stateId.isNullOrEmpty()) {
                    viewModel.apply {
                        resetCityPagination()
                        fetchCities(mLocationDetails.stateId)
                    }

                    binding.includeAddressSelection.apply {
                        rvAddressState.visibility = View.GONE
                        rvAddressCity.visibility = View.GONE
                        rvAddressZoneArea.visibility = View.GONE
                        rvAddressSub.visibility = View.GONE
                    }

                    includeAddressSelection.apply {
                        tvToolBarHeader.text = "Town/City"
                        ivClosePromotion.setOnClickListener {
                            bsCollapsed()
                        }
                    }

                    bsCollapsedExpend()
                } else {
                }
            }
            clSpiZoneArea.setOnClickListener {
                if (!mLocationDetails.cityId.isNullOrEmpty()) {
                    viewModel.apply {
                        resetZoneAreaPagination()
                        fetchZoneAreas(cityId = mLocationDetails.cityId)
                    }

                    binding.includeAddressSelection.apply {
                        rvAddressState.visibility = View.GONE
                        rvAddressCity.visibility = View.GONE
                        rvAddressZoneArea.visibility = View.GONE
                        rvAddressSub.visibility = View.GONE
                    }

                    includeAddressSelection.apply {
                        tvToolBarHeader.text = "Zone/Area"
                        ivClosePromotion.setOnClickListener {
                            bsCollapsed()
                        }
                    }

                    bsCollapsedExpend()
                } else {
                }
            }

            ivSpZoneArea.setOnClickListener {
                binding.includeAddressSelection.apply {
                    rvAddressState.visibility = View.GONE
                    rvAddressCity.visibility = View.GONE
                    rvAddressZoneArea.visibility = View.GONE
                    rvAddressSub.visibility = View.GONE
                }

                if (!lsZoneSubData.isNullOrEmpty()) {
                    lsZoneSubData.clear()

                    adapterAreaUnionSelected.setData(lsZoneSubData)
                    adapterAreaUnionSelected.notifyDataSetChanged()

                    val isExistArea =
                        lsAllAddressSelected.find { itAS -> itAS.dataTypeCustom == AddressType.AREA.name }
                    if (isExistArea != null) {
                        lsAllAddressSelected.remove(isExistArea)

                        mLocationDetails.apply {
                            areaId = null
                            areaName = null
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

                    adapterAddressSelected.setData(lsAllAddressSelected)
                    adapterAddressSelected.notifyDataSetChanged()
                } else {
                    if (!mLocationDetails.cityId.isNullOrEmpty()) {
                        viewModel.apply {
                            resetZoneAreaPagination()
                            fetchZoneAreas(cityId = mLocationDetails.cityId)
                        }

                        includeAddressSelection.apply {
                            tvToolBarHeader.text = "Zone/Area"
                            ivClosePromotion.setOnClickListener {
                                bsCollapsed()
                            }
                        }
                    } else {
                    }
                }

                if (!lsZoneSubData.isNullOrEmpty()) {
                    tvSpZoneArea.visibility = View.GONE
                    rvZoneArea.visibility = View.VISIBLE
                } else {
                    rvZoneArea.visibility = View.GONE
                    tvSpZoneArea.visibility = View.VISIBLE
                }

                ivSpZoneArea.setImageDrawable(
                    if (!lsZoneSubData.isNullOrEmpty()) {
                        resources.getDrawable(R.drawable.ic_close)
                    } else {
//                        resources.getDrawable(R.drawable.ic_arrow_down)
                        resources.getDrawable(R.drawable.ic_close)
                    }
                )
            }

            btnConfirm.setOnClickListener {
                val mCheckId = rgAddressType.checkedRadioButtonId
                val rb = view?.findViewById<RadioButton>(mCheckId)
                val tempAddress = tietInputAddress.text.toString()
                if (tempAddress.isNullOrEmpty()) {
                    tilInputAddressHeader.error = "Please enter your address"

                    return@setOnClickListener
                } else {
                    tilInputAddressHeader.error = null

                    mLocationDetails.fullAddress = tempAddress
                }

                mLocationDetails.apply {
                    landMark = tietLandmark.text.toString()
                    name = rb?.text.toString()
                    receiverName = tietReceiverName.text.toString()
                    phoneNumber = tietReceiverNumber.text.toString()
                }
                val favLocation = LocationXY().apply {
                    latitude = mLocationDetails.latitude
                    longitude = mLocationDetails.longitude
                }
//                mLocationDetails.favLocation = favLocation

                //Todo comment

//                mLocationDetails.primaryAddress = apartmentNo.text.toString()
//                mLocationDetails.secondaryAddress = streetNo.text.toString()

            }

            includeAddressSelection.apply {
                rvAddressSelected.apply {
                    layoutManager = LinearLayoutManager(
                        requireContext(), LinearLayoutManager.HORIZONTAL, false
                    )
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
                                            viewModel.apply {
                                                resetCityPagination()
                                                fetchCities(
                                                    stateId = mLocationDetails.stateId,
                                                    searchKey = searchChar.toString()
                                                )
                                            }
                                        }

                                        AddressType.AREA.name -> {
                                            viewModel.apply {
                                                resetZoneAreaPagination()
                                                fetchZoneAreas(
                                                    cityId = mLocationDetails.cityId,
                                                    searchKey = searchChar.toString()
                                                )
                                            }
                                        }

                                        AddressType.UNION.name -> {
                                            viewModel.apply {
                                                resetSubPagination()
                                                fetchSubAll(
                                                    areaId = mLocationDetails.areaId,
                                                    searchKey = searchChar.toString()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    override fun afterTextChanged(s: Editable?) {
                    }
                })

                rvZoneArea.apply {
                    layoutManager =
                        LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                    adapter = adapterAreaUnionSelected
                }

                tvToolBarHeader.apply {
                    text = ""
                    gravity = Gravity.START
                }
                ivClosePromotion.setOnClickListener {
                    bsCollapsed()
                }
            }
        }
    }

    @SuppressLint("SetTextI18n", "UseCompatLoadingForDrawables", "NotifyDataSetChanged")
    fun subscribeObservers() {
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
                    includeAddressSelection.apply {
                        rvAddressState.apply {
                            isNestedScrollingEnabled = true
                            visibility = View.VISIBLE
                            layoutManager = LinearLayoutManager(
                                requireContext(), RecyclerView.VERTICAL, false
                            )
                            adapter = adapterAddressSelection
                        }
                    }
                }
            } else {
                binding.apply {
                    includeAddressSelection.apply {
                        rvAddressState.apply {
                            visibility = View.GONE
                        }
                    }
                }
                bsCollapsed()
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
                    includeAddressSelection.apply {
                        rvAddressState.visibility = View.GONE

                        rvAddressCity.apply {
                            isNestedScrollingEnabled = true
                            visibility = View.VISIBLE
                            layoutManager = LinearLayoutManager(
                                requireContext(), RecyclerView.VERTICAL, false
                            )
                            adapter = adapterAddressSelection
                            this.addOnScrollListener(object : RecyclerView.OnScrollListener() {

                                override fun onScrolled(
                                    recyclerView: RecyclerView, dx: Int, dy: Int
                                ) {
                                    super.onScrolled(recyclerView, dx, dy)
                                    val layoutManager =
                                        recyclerView.layoutManager as LinearLayoutManager

                                    val visibleItemCount = layoutManager.childCount
                                    val totalItemCount = layoutManager.itemCount

                                    val firstVisibleItemPosition =
                                        layoutManager.findFirstVisibleItemPosition()

                                    val isAtLastItem =
                                        firstVisibleItemPosition + visibleItemCount >= totalItemCount
                                    val isNotAtBeginning = firstVisibleItemPosition >= 0
                                    val isTotalMoreThanVisible =
                                        totalItemCount >= viewModel.pageLimit

                                    if (isAtLastItem && isNotAtBeginning && isTotalMoreThanVisible && !viewModel.isCityLastPage && isScrolling) {
                                        isScrolling = false
                                        viewModel.fetchCities(mLocationDetails.stateId)
                                    }
                                    Log.e("ADF", "rvAddressZoneArea onScrolled")
                                }

                                override fun onScrollStateChanged(
                                    recyclerView: RecyclerView, newState: Int
                                ) {
                                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                                        isScrolling = true
//                                        onScrolledCustom(recyclerView)
                                    }
                                }

                                fun onScrolledCustom(recyclerView: RecyclerView) {

                                }
                            })
                        }
                    }
                }
            } else {
                binding.apply {
                    includeAddressSelection.apply {
                        rvAddressCity.apply {
                            visibility = View.GONE
                        }
                    }
                }
                bsCollapsed()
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
                    includeAddressSelection.apply {
                        rvAddressCity.visibility = View.GONE

                        rvAddressZoneArea.apply {
                            isNestedScrollingEnabled = true
                            visibility = View.VISIBLE
                            layoutManager =
                                LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
                            adapter = adapterAddressSelection
                            this.addOnScrollListener(object : RecyclerView.OnScrollListener() {

                                override fun onScrolled(
                                    recyclerView: RecyclerView, dx: Int, dy: Int
                                ) {
//                                    super.onScrolled(recyclerView, dx, dy)
                                    Log.e(
                                        "ADF", "rvAddressZoneArea onScrolled dx" + dx + " dy " + dy
                                    )
                                }

                                override fun onScrollStateChanged(
                                    recyclerView: RecyclerView, newState: Int
                                ) {
                                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                                        isScrolling = true
                                        onScrolledCustom(recyclerView)
                                    }
                                }

                                fun onScrolledCustom(recyclerView: RecyclerView) {
                                    val layoutManager =
                                        recyclerView.layoutManager as LinearLayoutManager

                                    val visibleItemCount = layoutManager.childCount
                                    val totalItemCount = layoutManager.itemCount

                                    val firstVisibleItemPosition =
                                        layoutManager.findFirstVisibleItemPosition()

                                    val isAtLastItem =
                                        firstVisibleItemPosition + visibleItemCount >= totalItemCount
                                    val isNotAtBeginning = firstVisibleItemPosition >= 0
                                    val isTotalMoreThanVisible =
                                        totalItemCount >= viewModel.pageLimit

                                    if (isAtLastItem && isNotAtBeginning && isTotalMoreThanVisible && !viewModel.isZoneAreaLastPage && isScrolling) {
                                        isScrolling = false
                                        viewModel.fetchZoneAreas(cityId = mLocationDetails.cityId)
                                    }
                                }
                            })
                        }
                    }
                }
            } else {
                binding.apply {
                    includeAddressSelection.apply {
                        rvAddressZoneArea.apply {
                            visibility = View.GONE
                        }
                    }
                }
                bsCollapsed()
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
                    includeAddressSelection.apply {
                        rvAddressZoneArea.visibility = View.GONE

                        rvAddressSub.apply {
                            isNestedScrollingEnabled = true
                            visibility = View.VISIBLE
                            layoutManager = LinearLayoutManager(
                                requireContext(), RecyclerView.VERTICAL, false
                            )
                            adapter = adapterAddressSelection
                            this.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                                override fun onScrolled(
                                    recyclerView: RecyclerView, dx: Int, dy: Int
                                ) {
                                    super.onScrolled(recyclerView, dx, dy)
//                                    Log.e("ADF", "rvAddressSub onScrolled: dx" + dx + " dy " + dy)
                                }

                                override fun onScrollStateChanged(
                                    recyclerView: RecyclerView, newState: Int
                                ) {
                                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                                        isScrolling = true
                                        onScrolledCustom(recyclerView)
                                    }
                                }

                                fun onScrolledCustom(recyclerView: RecyclerView) {
                                    val layoutManager =
                                        recyclerView.layoutManager as LinearLayoutManager

                                    val visibleItemCount = layoutManager.childCount
                                    val totalItemCount = layoutManager.itemCount

                                    val firstVisibleItemPosition =
                                        layoutManager.findFirstVisibleItemPosition()

                                    val isAtLastItem =
                                        firstVisibleItemPosition + visibleItemCount >= totalItemCount
                                    val isNotAtBeginning = firstVisibleItemPosition >= 0
                                    val isTotalMoreThanVisible =
                                        totalItemCount >= viewModel.pageLimit

                                    if (isAtLastItem && isNotAtBeginning && isTotalMoreThanVisible && !viewModel.isSubLastPage) {
                                        isScrolling = false
                                        viewModel.fetchSubAll(areaId = mLocationDetails.areaId)
                                    }
                                }
                            })
                        }
                    }
                }
            } else {
                binding.apply {
                    includeAddressSelection.apply {
                        rvAddressSub.apply {
                            visibility = View.GONE
                        }
                    }
                }
                bsCollapsed()
            }
        }

        viewModel.failedCommonLD.observe(viewLifecycleOwner) { itGen ->
            if (BuildConfig.DEBUG) {
            } else {

            }
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables", "NotifyDataSetChanged")
    override fun onClickItem(dataModel: AddressSelection) {
        binding.includeAddressSelection.etSearchBox.setText("")

        when (dataModel.dataTypeCustom) {
            AddressType.STATE.name -> {
                lsAllAddressSelected.clear()
                lsZoneSubData.clear()

                mLocationDetails.apply {
                    stateId = dataModel.id
                    stateName = dataModel.name

                    areaId = null
                    areaName = null
                    suburbId = null
                    suburbName = null
                }

                binding.apply {
                    tvSpState.text = dataModel.name
                    tvSpCity.text = "Select Your City"
//                    tvSpZoneArea.text = "Select Zone/Area"
                }
                viewModel.apply {
                    resetCityPagination()
                    viewModel.fetchCities(dataModel.id)
                }
            }

            AddressType.CITY.name -> {
                lsZoneSubData.clear()
                Log.e("ADF", "onClickItem CITY: " + Gson().toJson(dataModel))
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

                binding.apply {
                    tvSpCity.text = dataModel.name
                }
                viewModel.apply {
                    resetZoneAreaPagination()
                    fetchZoneAreas(cityId = dataModel.id)
                }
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
                Log.e("ADF", "onClickItem: " + Gson().toJson(dataModel))
                mLocationDetails.apply {
                    areaId = dataModel.id
                    areaName = dataModel.name
                    suburbId = null
                    suburbName = null
                }
                viewModel.apply {
                    resetSubPagination()
                    fetchSubAll(areaId = dataModel.id)
                }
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

        if (isExist) {
            if (lsAllAddressSelected.size == 4) {
                bsCollapsed()
            }
        } else {
            lsAllAddressSelected.add(dataModel)

            if (lsAllAddressSelected.size == 4) {
                bsCollapsed()
            }
        }

        adapterAddressSelected.setData(lsAllAddressSelected)
        adapterAddressSelected.notifyDataSetChanged()

        binding.apply {
            if (!lsZoneSubData.isNullOrEmpty()) {
                tvSpZoneArea.visibility = View.GONE
                rvZoneArea.visibility = View.VISIBLE
            } else {
                rvZoneArea.visibility = View.GONE
                tvSpZoneArea.visibility = View.VISIBLE
            }

            ivSpZoneArea.setImageDrawable(
                if (!lsZoneSubData.isNullOrEmpty()) {
                    resources.getDrawable(R.drawable.ic_close)
                } else {
                    resources.getDrawable(R.drawable.ic_arrow_down)
                }
            )
        }

        adapterAreaUnionSelected.setData(lsZoneSubData)
        adapterAreaUnionSelected.notifyDataSetChanged()
    }

    override fun onClickAreaUnion(dataModel: AddressSelection) {
        when (dataModel.dataTypeCustom) {
            AddressType.AREA.name -> {
                viewModel.apply {
                    resetZoneAreaPagination()
                    fetchZoneAreas(cityId = mLocationDetails.cityId)
                }
            }

            AddressType.UNION.name -> {
                viewModel.apply {
                    resetSubPagination()
                    fetchSubAll(areaId = mLocationDetails.areaId)
                }
            }
        }

        binding.includeAddressSelection.apply {
            rvAddressState.visibility = View.GONE
            rvAddressCity.visibility = View.GONE
            rvAddressZoneArea.visibility = View.GONE
            rvAddressSub.visibility = View.GONE
        }

        binding.apply {
            includeAddressSelection.apply {
                tvToolBarHeader.text = "Zone/Area"
                ivClosePromotion.setOnClickListener {
                    bsCollapsed()
                }
            }
        }

        bsCollapsedExpend()
    }

    private fun bsCollapsed() {
        if (bsAddressSelection.state == BottomSheetBehavior.STATE_EXPANDED) {
            bsAddressSelection.state = BottomSheetBehavior.STATE_COLLAPSED

            binding.includeAddressSelection.apply {
                rvAddressState.visibility = View.GONE
                rvAddressCity.visibility = View.GONE
                rvAddressZoneArea.visibility = View.GONE
                rvAddressSub.visibility = View.GONE
            }
        }
    }

//    private fun bsCollapsedExpend() {
//        if (bsAddressSelection.state == BottomSheetBehavior.STATE_COLLAPSED) {
//            val screenHeight = resources.displayMetrics.heightPixels
//            val expandedHeight = (screenHeight * 0.7).toInt()
//
//            binding.includeAddressSelection.cvAddressSelection.layoutParams.height = expandedHeight
//            bsAddressSelection.state = BottomSheetBehavior.STATE_EXPANDED
//        } else if (bsAddressSelection.state == BottomSheetBehavior.STATE_EXPANDED) {
//            bsAddressSelection.state = BottomSheetBehavior.STATE_COLLAPSED
//
//            binding.includeAddressSelection.apply {
//                rvAddressState.visibility = View.GONE
//                rvAddressCity.visibility = View.GONE
//                rvAddressZoneArea.visibility = View.GONE
//                rvAddressSub.visibility = View.GONE
//            }
//        }
//    }

    private fun bsCollapsedExpend() {
        if (bsAddressSelection.state == BottomSheetBehavior.STATE_COLLAPSED) {
            val bottomSheet = binding.includeAddressSelection.cvAddressSelection
            bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
            bottomSheet.requestLayout()
            bsAddressSelection.state = BottomSheetBehavior.STATE_EXPANDED
        } else {
            bsCollapsed()
        }
    }
}