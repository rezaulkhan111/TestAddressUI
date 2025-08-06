package com.machinecode.testaddressui

import com.machinecode.testaddressui.model.ResponseCountryStateCity
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.QueryMap

interface IDriverService {
    @GET("admin/country-state/states")
    fun getAdminStates(
        @QueryMap queryParameter: HashMap<String?, Any?>
    ): Call<ResponseCountryStateCity>

    @GET("admin/country-state/cities")
    fun getAdminCities(
        @QueryMap queryParameter: HashMap<String?, Any?>
    ): Call<ResponseCountryStateCity>

    @GET("area/all")
    fun getAdminZoneAreas(
        @QueryMap queryParameter: HashMap<String?, Any?>
    ): Call<ResponseCountryStateCity>

    @GET("suburb/all")
    fun getAdminSubAll(
        @QueryMap queryParameter: HashMap<String?, Any?>
    ): Call<ResponseCountryStateCity>
}