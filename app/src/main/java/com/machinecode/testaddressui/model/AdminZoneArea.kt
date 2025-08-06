package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

class AdminZoneArea : AddressSelection() {
    @SerializedName("countryId")
    var countryId: String? = null

    @SerializedName("countryName")
    var countryName: String? = null

    @SerializedName("cityName")
    var cityName: String? = null

    @SerializedName("stateName")
    var stateName: String? = null

    @SerializedName("stateId")
    var stateId: String? = null

    @SerializedName("cityId")
    var cityId: String? = null

    @SerializedName("latitude")
    var latitude: String? = null

    @SerializedName("longitude")
    var longitude: String? = null

    @SerializedName("isActive")
    var isActive: Boolean? = null

    @SerializedName("deleted")
    var deleted: Boolean? = null

    @SerializedName("createdAt")
    var createdAt: String? = null

    @SerializedName("updatedAt")
    var updatedAt: String? = null
}