package com.example.niftynightshift

import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("/")
    suspend fun getUserById(): JsonObject
}