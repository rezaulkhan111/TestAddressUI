package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

open class GenericResponse {
    @SerializedName("message")
    var message: String? = null

    @SerializedName("statusCode")
    var statusCode: Int = 0

    @SerializedName("first")
    var first: Boolean? = null

    @SerializedName("last")
    var last: Boolean? = null

    @SerializedName("totalPages")
    var totalPages: Int? = null

    @SerializedName("totalElements")
    var totalElements: Int? = null

    @SerializedName("numberOfElements")
    var numberOfElements: Int? = null

    @SerializedName("currentPageNumber")
    var currentPageNumber: Int? = null

    var errorType: Int? = null
}