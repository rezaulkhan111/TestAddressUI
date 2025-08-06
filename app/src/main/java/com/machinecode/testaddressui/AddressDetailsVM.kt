package com.machinecode.testaddressui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.machinecode.testaddressui.model.AdminCity
import com.machinecode.testaddressui.model.AdminState
import com.machinecode.testaddressui.model.AdminSub
import com.machinecode.testaddressui.model.AdminZoneArea
import com.machinecode.testaddressui.model.GenericResponse
import com.machinecode.testaddressui.model.ResponseCountryStateCity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddressDetailsVM(application: Application) : AndroidViewModel(application) {

    var successResponseStateLD = MutableLiveData<List<AdminState>?>()
    var successResponseCityLD = MutableLiveData<MutableList<AdminCity>?>()
    var successResponseZoneAreaLD = MutableLiveData<MutableList<AdminZoneArea>?>()
    var successResponseSubLD = MutableLiveData<MutableList<AdminSub>?>()

    var failedCommonLD = MutableLiveData<GenericResponse?>()

    var callCountryStateCity: Call<ResponseCountryStateCity>? = null

    var pageLimit = 20

    private var totalPages: Int = Int.MAX_VALUE

    fun fetchStates(countryId: String? = null, searchKey: String? = null) {
        val mParameters = HashMap<String?, Any?>()
        if (!searchKey.isNullOrEmpty()) {
            mParameters["key"] = searchKey
        }

        if (!countryId.isNullOrEmpty()) {
            mParameters["countryId"] = countryId
        }
//            mParameters["key"] = ""
        mParameters["page"] = 0
        mParameters["limit"] = 400

        callCountryStateCity = driverService.getAdminStates(mParameters)
        callCountryStateCity?.enqueue(object : Callback<ResponseCountryStateCity> {
            override fun onResponse(
                call: Call<ResponseCountryStateCity>,
                response: Response<ResponseCountryStateCity>
            ) {
                callCountryStateCity = null
                when (response.code()) {
                    HttpStatusCode.HTTP_OK -> {
                        successResponseStateLD.value = response.body()?.states
                    }

                    in HttpStatusCode.errorStatusCodes400_412 -> {
                        failedCommonLD.value = getErrorBody(response.errorBody())
                    }

                    HttpStatusCode.HTTP_INTERNAL_SERVER_ERROR -> {
                        failedCommonLD.value =
                            getFailure(internal_server_error)
                    }

                    else -> {
                        failedCommonLD.value = getFailure(response.message())
                    }
                }
            }

            override fun onFailure(call: Call<ResponseCountryStateCity>, t: Throwable) {
                callCountryStateCity = null
                failedCommonLD.value = getFailure(t.message)
            }
        })
    }

    private var currentPageCity = 0

    fun resetCityPagination() {
        currentPageCity = 0
    }

    var isCityLastPage = false

    fun fetchCities(stateId: String? = null, searchKey: String? = null) {

        val mParameters = HashMap<String?, Any?>()
        if (!searchKey.isNullOrEmpty()) {
            mParameters["key"] = searchKey
        }
        mParameters["stateId"] = stateId
//            mParameters["key"] = ""
        mParameters["page"] = currentPageCity
        mParameters["limit"] = pageLimit

        callCountryStateCity = driverService.getAdminCities(mParameters)
        callCountryStateCity?.enqueue(object : Callback<ResponseCountryStateCity> {
            override fun onResponse(
                call: Call<ResponseCountryStateCity>,
                response: Response<ResponseCountryStateCity>
            ) {
                callCountryStateCity = null
                when (response.code()) {
                    HttpStatusCode.HTTP_OK -> {
                        val responseBody = response.body()
                        val newData = responseBody?.cities ?: mutableListOf()
                        val currentData = successResponseCityLD.value ?: mutableListOf()
                        currentData.addAll(newData.filterNot { newItem ->
                            currentData.any { it.id == newItem.id }
                        })

                        successResponseCityLD.value = currentData

                        currentPageCity =
                            responseBody?.currentPageNumber?.plus(1) ?: currentPageCity
                        totalPages = responseBody?.totalPages ?: totalPages

                        isCityLastPage = currentPageCity > totalPages
                    }

                    in HttpStatusCode.errorStatusCodes400_412 -> {
                        failedCommonLD.value = getErrorBody(response.errorBody())
                    }

                    HttpStatusCode.HTTP_INTERNAL_SERVER_ERROR -> {
                        failedCommonLD.value =
                            getFailure(internal_server_error)
                    }

                    else -> {
                        failedCommonLD.value = getFailure(response.message())
                    }
                }
            }

            override fun onFailure(call: Call<ResponseCountryStateCity>, t: Throwable) {
                callCountryStateCity = null
                failedCommonLD.value = getFailure(t.message)
            }
        })
    }

    private var currentPageZoneArea = 0

    fun resetZoneAreaPagination() {
        currentPageZoneArea = 0
    }

    var isZoneAreaLastPage = false

    fun fetchZoneAreas(
        cityId: String? = null,
        searchKey: String? = null
    ) {

        val mParameters = HashMap<String?, Any?>()
        if (!searchKey.isNullOrEmpty()) {
            mParameters["key"] = searchKey
        }
//        if (!countryId.isNullOrEmpty()) {
//            mParameters["countryId"] = countryId
//        }
//        if (!stateId.isNullOrEmpty()) {
//            mParameters["stateId"] = stateId
//        }
        mParameters["cityId"] = cityId
//            mParameters["key"] = ""
        mParameters["page"] = currentPageZoneArea
        mParameters["limit"] = pageLimit

        callCountryStateCity = driverService.getAdminZoneAreas(mParameters)
        callCountryStateCity?.enqueue(object : Callback<ResponseCountryStateCity> {
            override fun onResponse(
                call: Call<ResponseCountryStateCity>,
                response: Response<ResponseCountryStateCity>
            ) {
                callCountryStateCity = null
                when (response.code()) {
                    HttpStatusCode.HTTP_OK -> {
                        val responseBody = response.body()
                        val newData = responseBody?.zoneAreas ?: mutableListOf()
                        val currentData = successResponseZoneAreaLD.value ?: mutableListOf()
                        currentData.addAll(newData.filterNot { newItem ->
                            currentData.any { it.id == newItem.id }
                        })

                        successResponseZoneAreaLD.value = currentData

                        currentPageZoneArea =
                            responseBody?.currentPageNumber?.plus(1) ?: currentPageZoneArea
                        totalPages = responseBody?.totalPages ?: totalPages

                        isZoneAreaLastPage = currentPageZoneArea > totalPages
//                            currentPage++
                    }

                    in HttpStatusCode.errorStatusCodes400_412 -> {
                        failedCommonLD.value = getErrorBody(response.errorBody())
                    }

                    HttpStatusCode.HTTP_INTERNAL_SERVER_ERROR -> {
                        failedCommonLD.value =
                            getFailure(internal_server_error)
                    }

                    else -> {
                        failedCommonLD.value = getFailure(response.message())
                    }
                }
            }

            override fun onFailure(call: Call<ResponseCountryStateCity>, t: Throwable) {
                callCountryStateCity = null
                failedCommonLD.value = getFailure(t.message)
            }
        })
    }

    private var currentPageSub = 0
    fun resetSubPagination() {
        currentPageSub = 0
    }

    var isSubLastPage = false
    fun fetchSubAll(
        countryId: String? = null,
        stateId: String? = null,
        cityId: String? = null,
        areaId: String? = null,
        searchKey: String? = null
    ) {

        val mParameters = HashMap<String?, Any?>()
        if (!searchKey.isNullOrEmpty()) {
            mParameters["key"] = searchKey
        }
        if (!countryId.isNullOrEmpty()) {
            mParameters["countryId"] = countryId
        }
        if (!stateId.isNullOrEmpty()) {
            mParameters["stateId"] = stateId
        }
        if (!cityId.isNullOrEmpty()) {
            mParameters["cityId"] = cityId
        }
        if (!areaId.isNullOrEmpty()) {
            mParameters["areaId"] = areaId
        }
//            mParameters["key"] = ""
        mParameters["page"] = currentPageSub
        mParameters["limit"] = pageLimit

        callCountryStateCity = driverService.getAdminSubAll(mParameters)
        callCountryStateCity?.enqueue(object : Callback<ResponseCountryStateCity> {
            override fun onResponse(
                call: Call<ResponseCountryStateCity>,
                response: Response<ResponseCountryStateCity>
            ) {
                callCountryStateCity = null
                when (response.code()) {
                    HttpStatusCode.HTTP_OK -> {
                        val responseBody = response.body()
                        val newData = responseBody?.suburbs ?: mutableListOf()
                        val currentData = successResponseSubLD.value ?: mutableListOf()
                        currentData.addAll(newData.filterNot { newItem ->
                            currentData.any { it.id == newItem.id }
                        })

                        successResponseSubLD.value = currentData

                        currentPageSub =
                            responseBody?.currentPageNumber?.plus(1) ?: currentPageSub
                        totalPages = responseBody?.totalPages ?: totalPages

                        isSubLastPage = currentPageSub > totalPages
                    }

                    in HttpStatusCode.errorStatusCodes400_412 -> {
                        failedCommonLD.value = getErrorBody(response.errorBody())
                    }

                    HttpStatusCode.HTTP_INTERNAL_SERVER_ERROR -> {
                        failedCommonLD.value =
                            getFailure(internal_server_error)
                    }

                    else -> {
                        failedCommonLD.value = getFailure(response.message())
                    }
                }
            }

            override fun onFailure(call: Call<ResponseCountryStateCity>, t: Throwable) {
                callCountryStateCity = null
                failedCommonLD.value = getFailure(t.message)
            }
        })
    }

    val internal_server_error = "We’re sorry! Technical difficulties. Please contact support."
}