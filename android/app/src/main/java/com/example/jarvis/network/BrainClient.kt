package com.example.jarvis.network

import android.content.Context
import android.hardware.usb.UsbManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object BrainClient {

    // ---- URLs ----
    private const val USB_URL = "http://127.0.0.1:8000/"
    private const val WIFI_URL = "http://10.113.125.11:8000/" // your PC Wi-Fi IP

    // ---- HTTP CLIENT (THIS WAS MISSING ❗) ----
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    // ---- MODE DETECTION ----
    private fun isUsbConnected(context: Context): Boolean {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        return usbManager.deviceList.isNotEmpty()
    }

    private fun resolveBaseUrl(context: Context): String {
        return if (isUsbConnected(context)) USB_URL else WIFI_URL
    }

    // ---- RETROFIT SERVICE ----
    fun getService(context: Context): BrainService {
        return Retrofit.Builder()
            .baseUrl(resolveBaseUrl(context)) // MUST end with /
            .client(okHttpClient)             // ✅ now resolved
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BrainService::class.java)
    }
}