package com.example.fitnessmealtracker.data.repository

import com.example.fitnessmealtracker.data.remote.OpenFoodFactsApi
import com.example.fitnessmealtracker.data.remote.dto.ProductDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class FoodRepository(
    private val api: OpenFoodFactsApi = Retrofit.Builder()
        .baseUrl(OpenFoodFactsApi.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenFoodFactsApi::class.java)
) {

    suspend fun getProductByBarcode(barcode: String): ProductDto? = withContext(Dispatchers.IO) {
        val response = api.getProductByBarcode(barcode)
        response.product
    }

    suspend fun searchProducts(query: String): List<ProductDto> = withContext(Dispatchers.IO) {
        var success = false
        var attempts = 0
        var results: List<ProductDto> = emptyList()

        while (!success && attempts < 3) {
            attempts++
            try {
                val response = api.searchProducts(query)
                results = response.products ?: emptyList()
                if (results.isNotEmpty()) {
                    success = true
                } else {
                    delay(1000)
                }
            } catch (e: Exception) {
                if (attempts >= 3) {
                    throw e
                } else {
                    delay(1000)
                }
            }
        }
        results
    }
}
