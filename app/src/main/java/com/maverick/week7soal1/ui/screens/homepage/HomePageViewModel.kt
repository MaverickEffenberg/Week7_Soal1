package com.maverick.week7soal1.ui.screens.homepage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maverick.week7soal1.model.WeatherData
import com.maverick.week7soal1.repository.WeatherRepository
import com.maverick.week7soal1.repository.WeatherResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomePageViewModel(
    private val repository: WeatherRepository = WeatherRepository()
) : ViewModel() {

    // State yang akan diobservasi oleh View
    var city by mutableStateOf("")
        private set

    var weatherData by mutableStateOf<WeatherData?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Fungsi untuk memperbarui input kota
    fun updateCity(newCity: String) {
        city = newCity
    }

    // Fungsi untuk melakukan pencarian cuaca
    fun fetchWeather() {
        val cityName = city.trim()
        if (cityName.isBlank()) {
            errorMessage = "Please enter a city name."
            weatherData = null
            return
        }

        isLoading = true
        errorMessage = null
        weatherData = null

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.fetchWeather(cityName)
            }

            when (result) {
                is WeatherResult.Success -> {
                    weatherData = result.data
                    errorMessage = null
                }
                is WeatherResult.Error -> {
                    weatherData = null
                    errorMessage = result.message
                }
            }
            isLoading = false
        }
    }
}