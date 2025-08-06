package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

class AdminState : AddressSelection() {
    @SerializedName("state_code")
    var stateCode: String? = null

    @SerializedName("latitude")
    var latitude: String? = null

    @SerializedName("longitude")
    var longitude: String? = null

    @SerializedName("type")
    var type: Any? = null
}