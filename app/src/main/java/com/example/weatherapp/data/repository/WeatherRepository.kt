package com.example.weatherapp.data.repository

import com.example.weatherapp.data.api.WeatherApi
import com.example.weatherapp.data.model.ForecastResponse
import com.example.weatherapp.data.model.WeatherResponse
import retrofit2.Response

class WeatherRepository(private val api: WeatherApi) {
    suspend fun getCurrentWeather(city: String, apiKey: String): Response<WeatherResponse> {
        return api.getCurrentWeather(city, apiKey)
    }

    suspend fun getForecast(city: String, apiKey: String): Response<ForecastResponse> {
        return api.getForecast(city, apiKey)
    }
}
