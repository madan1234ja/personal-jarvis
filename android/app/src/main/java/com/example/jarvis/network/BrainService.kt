package com.example.jarvis.network

import retrofit2.http.Body
import retrofit2.http.POST

interface BrainService {

    @POST("v1/chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}