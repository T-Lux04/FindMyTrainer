package com.example.mob_dev_portfolio.utils

import android.util.Log
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

object RetrofitClient {
    private const val BASE_URL = "https://maps.googleapis.com/maps/api/"

    val geocodingApi: GeocodingApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeocodingApiService::class.java)
    }

    val distanceApi: DistanceMatrixApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DistanceMatrixApiService::class.java)
    }
}

// Geocoding API
interface GeocodingApiService {
    @GET("geocode/json")
    suspend fun getCoordinates(
        @Query("address") address: String,
        @Query("key") apiKey: String
    ): GeocodingResponse
}

// Distance Matrix API
interface DistanceMatrixApiService {
    @GET("distancematrix/json")
    suspend fun getDistance(
        @Query("origins") origins: String,
        @Query("destinations") destinations: String,
        @Query("key") apiKey: String
    ): DistanceMatrixResponse
}

// Response Models
data class GeocodingResponse(val results: List<Result>)
data class Result(val geometry: Geometry)
data class Geometry(val location: Location)
data class Location(val lat: Double, val lng: Double)

data class DistanceMatrixResponse(val rows: List<Row>)
data class Row(val elements: List<Element>)
data class Element(val distance: Distance, val duration: Duration)
data class Distance(val text: String, val value: Int)
data class Duration(val text: String, val value: Int)

object MapsRepository {

    // Retrieves the latitude and longitude of the postcode using geocode google api
    suspend fun getLatLngFromPostcode(postcode: String, apiKey: String): Pair<Double, Double>? {
        return try {
            val response = RetrofitClient.geocodingApi.getCoordinates(postcode, apiKey)
            Log.d("GeocodeResponse", response.toString()) // Log the entire response
            Log.d("API_KEY", "Using API Key: ${apiKey.take(5)}********")
            response.results.firstOrNull()?.geometry?.location?.let {
                Pair(it.lat, it.lng)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Calculates distance between postcodes using the distance matrix api
    suspend fun getDistanceBetweenPostcodes(
        clientPostcode: String, trainerPostcode: String, apiKey: String
    ): String? {
        val clientCoords = getLatLngFromPostcode(clientPostcode.uppercase(), apiKey)
        val trainerCoords = getLatLngFromPostcode(trainerPostcode.uppercase(), apiKey)
        Log.d("LongLat", "$clientPostcode & $trainerPostcode")
        Log.d("LongLats", "$clientCoords & $trainerCoords")

        if (clientCoords != null && trainerCoords != null) {
            val origins = "${clientCoords.first},${clientCoords.second}"
            val destinations = "${trainerCoords.first},${trainerCoords.second}"

            return try {
                val response = RetrofitClient.distanceApi.getDistance(origins, destinations, apiKey)
                Log.d("DistanceResponse", response.toString())
                response.rows.firstOrNull()?.elements?.firstOrNull()?.distance?.text
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
        return null
    }
}
