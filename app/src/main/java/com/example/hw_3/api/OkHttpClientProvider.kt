package com.example.hw_3.api

import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.net.InetAddress
import java.util.concurrent.TimeUnit

object OkHttpClientProvider {
    // DNS resolver, который предпочитает IPv4
    private val dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val addresses = InetAddress.getAllByName(hostname)
            // Сортируем: сначала IPv4, потом IPv6
            return addresses.sortedBy { it.hostAddress.contains(":") }
        }
    }
    
    val client: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY // Включаем логирование для отладки
        }
        
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .dns(dns) // Используем кастомный DNS для приоритета IPv4
            .addInterceptor(loggingInterceptor)
            .build()
    }
}

