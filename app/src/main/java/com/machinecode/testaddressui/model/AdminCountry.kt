package com.machinecode.testaddressui.model

import com.google.gson.annotations.SerializedName

class AdminCountry : AddressSelection() {

    @SerializedName("countryId")
    var countryId: String? = null

    @SerializedName("iso3")
    var iso3: String? = null

    @SerializedName("iso2")
    var iso2: String? = null

    @SerializedName("numeric_code")
    var numericCode: String? = null

    @SerializedName("phone_code")
    var phoneCode: String? = null

    @SerializedName("capital")
    var capital: String? = null

    @SerializedName("currency")
    var currency: String? = null

    @SerializedName("currency_name")
    var currencyName: String? = null

    @SerializedName("currency_symbol")
    var currencySymbol: String? = null

    @SerializedName("tld")
    var tld: String? = null

    @SerializedName("region")
    var region: String? = null

    @SerializedName("region_id")
    var regionId: String? = null

    @SerializedName("subregion")
    var subregion: String? = null

    @SerializedName("subregion_id")
    var subregionId: String? = null

    @SerializedName("nationality")
    var nationality: String? = null

    @SerializedName("latitude")
    var latitude: String? = null

    @SerializedName("longitude")
    var longitude: String? = null

    @SerializedName("emoji")
    var emoji: String? = null

    @SerializedName("emojiU")
    var emojiU: String? = null

    @SerializedName("native")
    var _native: Any? = null
}