package com.example.taskappsfornexus.data.api

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor() : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        val newRequest = originalRequest.newBuilder()
            .addHeader("Authorization", "Bearer dummy_token_12345")
            .addHeader("Content-Type", "application/json")
            .build()
            
        return chain.proceed(newRequest)
    }
}