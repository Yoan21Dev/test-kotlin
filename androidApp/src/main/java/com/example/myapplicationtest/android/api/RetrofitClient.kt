package com.example.myapplicationtest.android.api

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import java.security.SecureRandom

object RetrofitClient {
    private const val BASE_URL = "https://arcadia-viajes.com:3001/"
    
    // TrustManager que acepta todos los certificados (solo para desarrollo)
    private val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    })
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    // DNS personalizado para resolver arcadia-viajes.com
    private val customDns = object : okhttp3.Dns {
        override fun lookup(hostname: String): List<java.net.InetAddress> {
            return when (hostname) {
                "arcadia-viajes.com" -> {
                    try {
                        listOf(java.net.InetAddress.getByName("162.0.236.157"))
                    } catch (e: Exception) {
                        Log.e("CustomDNS", "Error resolviendo arcadia-viajes.com: ${e.message}")
                        emptyList()
                    }
                }
                else -> okhttp3.Dns.SYSTEM.lookup(hostname)
            }
        }
    }
    
    // SSLContext que acepta todos los certificados
    private val sslContext = SSLContext.getInstance("TLS").apply {
        init(null, trustAllCerts, SecureRandom())
    }
    
    // HostnameVerifier que acepta todos los hostnames
    private val hostnameVerifier = object : javax.net.ssl.HostnameVerifier {
        override fun verify(hostname: String, session: javax.net.ssl.SSLSession): Boolean {
            return true
        }
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .dns(customDns)
        .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
        .hostnameVerifier(hostnameVerifier)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .build()
    
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}

