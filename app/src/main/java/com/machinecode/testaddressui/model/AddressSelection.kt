package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

open class AddressSelection {
    @SerializedName("id")
    var id: String? = null

    @SerializedName("name")
    var name: String? = null

    var dataTypeCustom: String? = null

    var emoji2: String? = null
}