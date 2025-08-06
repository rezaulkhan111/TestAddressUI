package com.machinecode.testaddressui

import com.google.gson.Gson
import com.machinecode.testaddressui.model.GenericResponse
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

fun getErrorBody(errorBody: ResponseBody?): GenericResponse {
    return if (errorBody != null) {
        Gson().fromJson(
            JSONObject(errorBody.string()).toString(), GenericResponse::class.java
        ) as GenericResponse
    } else {
        Gson().fromJson(
            JSONObject("{}").toString(), GenericResponse::class.java
        ) as GenericResponse
    }
}

fun getFailure(mMessage: String?) = GenericResponse().apply { message = mMessage }

const val internal_server_error = "We’re sorry! Technical difficulties. Please contact support."

private val driver =
    Retrofit.Builder().baseUrl("https://driver-service.ejachai.com/api/v1/")
        .addConverterFactory(GsonConverterFactory.create(Gson()))
        .build()
val driverService = driver.create(IDriverService::class.java)

enum class AddressType {
    COUNTRY,
    STATE,
    CITY,
    AREA,
    UNION
}