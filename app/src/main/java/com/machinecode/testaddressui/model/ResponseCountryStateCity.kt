package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

class ResponseCountryStateCity : GenericResponse() {
    @SerializedName("countries")
    var countries: List<AdminCountry> = arrayListOf()

    @SerializedName("states")
    var states: List<AdminState> = arrayListOf()

    @SerializedName("cities")
    var cities: List<AdminCity> = arrayListOf()

    @SerializedName("areas")
    var zoneAreas: MutableList<AdminZoneArea> = arrayListOf()

    @SerializedName("suburbs")
    var suburbs: MutableList<AdminSub> = arrayListOf()

    fun setMapData() {
        if (!countries.isNullOrEmpty()) {
            countries.forEach { itCountry ->
                itCountry.phoneCode = "+" + itCountry.phoneCode
            }
        }
    }
}