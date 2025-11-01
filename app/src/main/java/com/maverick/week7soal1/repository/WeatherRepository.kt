package com.maverick.week7soal1.repository

import com.maverick.week7soal1.model.WeatherData
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed class WeatherResult {
    data class Success(val data: WeatherData) : WeatherResult()
    data class Error(val message: String) : WeatherResult()
}

class WeatherRepository {

    private val apiKey = "26687aa71111ffccf978388c9d924d9b"

    fun fetchWeather(city: String): WeatherResult {
        val trimmed = city.trim()
        if (trimmed.isEmpty()) return WeatherResult.Error("City name is empty")

        val urlString =
            "https://api.openweathermap.org/data/2.5/weather?q=${trimmed}&appid=${apiKey}&units=metric"

        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
            }

            val code = connection.responseCode
            val responseText = if (code == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                // read error stream (API often returns JSON error body)
                connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            }

            if (responseText.isBlank()) {
                return WeatherResult.Error("Empty response (HTTP $code)")
            }

            val json = JSONObject(responseText)

            // "cod" can be number or string in OpenWeather responses
            val cod = try {
                json.optInt("cod", code)
            } catch (e: Exception) {
                // fallback if cod is string
                json.optString("cod").toIntOrNull() ?: code
            }

            if (cod != 200) {
                val msg = json.optString("message", "HTTP $code")
                return WeatherResult.Error("API error: $msg (cod=$cod)")
            }

            // parse the expected fields
            val main = json.getJSONObject("main")
            val wind = json.optJSONObject("wind") ?: JSONObject().put("speed", 0.0)
            val weather = json.getJSONArray("weather").getJSONObject(0)

            val weatherData = WeatherData(
                temperature = main.getDouble("temp"),
                feelsLike = main.getDouble("feels_like"),
                humidity = main.getInt("humidity"),
                windSpeed = wind.optDouble("speed", 0.0),
                description = weather.optString("main", "Unknown")
            )

            WeatherResult.Success(weatherData)
        } catch (e: Exception) {
            e.printStackTrace()
            WeatherResult.Error("Network/parsing error: ${e.localizedMessage ?: e.toString()}")
        } finally {
            connection?.disconnect()
        }
    }
}
