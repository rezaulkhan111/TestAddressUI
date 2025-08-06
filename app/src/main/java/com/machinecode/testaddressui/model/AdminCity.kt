package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

class AdminCity: AddressSelection() {
    @SerializedName("countryId")
    var countryId: String? = null

    @SerializedName("stateId")
    var stateId: String? = null

    @SerializedName("latitude")
    var latitude: String? = null

    @SerializedName("longitude")
    var longitude: String? = null
}