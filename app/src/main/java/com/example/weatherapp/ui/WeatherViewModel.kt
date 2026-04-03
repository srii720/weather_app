package com.example.weatherapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.model.ForecastResponse
import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _weatherData = MutableLiveData<WeatherResponse?>()
    val weatherData: LiveData<WeatherResponse?> = _weatherData

    private val _forecastData = MutableLiveData<ForecastResponse?>()
    val forecastData: LiveData<ForecastResponse?> = _forecastData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val apiKey = "94014dd3ec75ae2361a258f95afb2411"

    fun fetchWeather(city: String) {
        if (city.isEmpty()) {
            _errorMessage.value = "Please enter a city name"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val weatherResponse = repository.getCurrentWeather(city, apiKey)
                if (weatherResponse.isSuccessful) {
                    _weatherData.value = weatherResponse.body()
                    fetchForecast(city)
                } else {
                    _errorMessage.value = "City not found or error occurred"
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network failure: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    private suspend fun fetchForecast(city: String) {
        try {
            val forecastResponse = repository.getForecast(city, apiKey)
            if (forecastResponse.isSuccessful) {
                _forecastData.value = forecastResponse.body()
            } else {
                _errorMessage.value = "Could not fetch forecast"
            }
        } catch (e: Exception) {
            _errorMessage.value = "Network failure: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }
}
