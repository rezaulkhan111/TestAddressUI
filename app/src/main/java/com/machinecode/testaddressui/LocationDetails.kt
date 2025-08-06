package com.machinecode.testaddressui

import android.graphics.Bitmap
import com.google.gson.annotations.SerializedName

class LocationDetails {
    var isPickUpLocation: Boolean = false

    var latitude: Double? = null

    var longitude: Double? = null

    @SerializedName("colony")
    var colony: String? = null

    @SerializedName("fullAddress")
    var fullAddress: String? = null

    @SerializedName("fullAddressMap")
    var fullAddressMap: Bitmap? = null

    @SerializedName("houseNo")
    var houseNo: String? = null

    @SerializedName("isDefault")
    var isDefault: Boolean? = null

    @SerializedName("landMark")
    var landMark: String? = null

    @SerializedName("location")
    var favLocation: LocationXY? = null

    @SerializedName("name")
    var name: String? = null

    @SerializedName("phoneNumber")
    var phoneNumber: String? = null

    @SerializedName("placeAPIAddress")
    var placeAPIAddress: String? = null

    @SerializedName("placeId")
    var placeId: String? = null

    @SerializedName("primaryAddress")
    var primaryAddress: String? = null

    @SerializedName("receiverName")
    var receiverName: String? = null

    @SerializedName("region")
    var region: String? = null

    @SerializedName("secondaryAddress")
    var secondaryAddress: String? = null

    @SerializedName("countryId")
    var countryId: String? = null

    @SerializedName("countryName")
    var countryName: String? = null

    @SerializedName("state")
    var stateName: String? = null

    @SerializedName("stateId")
    var stateId: String? = null

    @SerializedName("cityId")
    var cityId: String? = null

    @SerializedName("city")
    var cityName: String? = null

    @SerializedName("areaId")
    var areaId: String? = null

    @SerializedName("area")
    var areaName: String? = null

    @SerializedName("suburbId")
    var suburbId: String? = null

    //    @SerializedName("suburbName")
    var suburbName: String? = null
}

class LocationXY{
    @SerializedName("coordinates")
    val coordinates: List<Double?>? = null

    @SerializedName("type")
    val type: String? = null

    @SerializedName("x")
    val x: Double? = null

    @SerializedName("y")
    val y: Double? = null

    @SerializedName("latitude")
    var latitude: Double? = null

    @SerializedName("longitude")
    var longitude: Double? = null
}