package com.machinecode.testaddressui

object HttpStatusCode {
    const val HTTP_OK = 200

    private const val HTTP_BAD_REQUEST = 400
    const val HTTP_UNAUTHORIZED = 401
    private const val HTTP_FORBIDDEN = 403
    private const val HTTP_NOT_FOUND = 404
    private const val HTTP_METHOD_NOT_ALLOWED = 405
    private const val HTTP_NOT_ACCEPTABLE = 406
    private const val HTTP_PROXY_AUTHENTICATION_REQUIRED = 407
    private const val HTTP_REQUEST_TIME_OUT = 408
    private const val HTTP_CONFLICT = 409
    private const val HTTP_GONE = 410
    private const val HTTP_LENGTH_REQUIRED = 411
    private const val HTTP_PRECONDITION_FAILED = 412

    const val HTTP_INTERNAL_SERVER_ERROR = 500

    val errorStatusCodes400_412 = setOf(
        HTTP_BAD_REQUEST,
        HTTP_UNAUTHORIZED,
        HTTP_FORBIDDEN,
        HTTP_NOT_FOUND,
        HTTP_METHOD_NOT_ALLOWED,
        HTTP_NOT_ACCEPTABLE,
        HTTP_PROXY_AUTHENTICATION_REQUIRED,
        HTTP_REQUEST_TIME_OUT,
        HTTP_CONFLICT,
        HTTP_GONE,
        HTTP_LENGTH_REQUIRED,
        HTTP_PRECONDITION_FAILED
    )
}