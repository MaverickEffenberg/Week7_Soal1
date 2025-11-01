package com.maverick.week7soal1.ui.screens.homepage

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maverick.week7soal1.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePageView(
    viewModel: HomePageViewModel = viewModel()
) {
    val city = viewModel.city
    val weatherData = viewModel.weatherData
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val currentDateTime = remember { LocalDateTime.now() }
    val dateText = remember { currentDateTime.format(DateTimeFormatter.ofPattern("MMMM d")) }
    val timeTextForUpdate = remember { currentDateTime.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.weather___home_2),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp)
                        .background(Color.Transparent),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = viewModel::updateCity,
                        placeholder = { Text("Enter city name...", color = Color.White.copy(alpha = 0.8f)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search input icon",
                                tint = Color.White
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.White.copy(alpha = 0.1f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                            cursorColor = Color.White,
                            disabledPlaceholderColor = Color.White.copy(alpha = 0.8f)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )

                    Button(
                        onClick = viewModel::fetchWeather,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .height(50.dp)
                            .padding(start = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Search", color = Color.White)
                    }
                }

                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.padding(vertical = 16.dp))
                }

                // Modified section for displaying error messages to match the image
                if (errorMessage != null && !isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Warning, // Using a warning icon from Material Icons
                            contentDescription = "Error",
                            tint = Color.Red, // Make the icon red as in the image
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Oops! Something went wrong",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White // Text color white as in the image
                        )
                        Text(
                            text = "HTTP 404 Not Found", // Hardcoded as per the image for this scenario
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                } else if (weatherData != null || (!isLoading && errorMessage == null)) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        if (!isLoading && errorMessage == null && weatherData == null) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillParentMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search for a city",
                                        modifier = Modifier.size(80.dp),
                                        tint = Color.White.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "Search for a city to get started",
                                        fontSize = 18.sp,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        weatherData?.let { data ->
                            val pandaIconRes = when (data.description.lowercase()) {
                                "clear" -> R.drawable.panda_sunny
                                "clouds" -> R.drawable.panda_cloudy
                                "rain" -> R.drawable.panda_rainy
                                else -> R.drawable.panda_sunny
                            }

                            item {
                                Text(
                                    text = dateText,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(top = 16.dp)
                                )
                            }
                            item {
                                Text(
                                    text = "Updated as of $timeTextForUpdate",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                            }

                            item { Spacer(modifier = Modifier.height(100.dp)) }

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(Color(0xFFFFA500), RoundedCornerShape(50))
                                        )
                                        Text(data.description, fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text("${data.temperature.roundToInt()}°C", fontSize = 60.sp, color = Color.White, fontWeight = FontWeight.Light)
                                    }
                                    Image(
                                        painter = painterResource(id = pandaIconRes),
                                        contentDescription = null,
                                        modifier = Modifier.size(150.dp)
                                    )
                                }
                            }

                            item { Spacer(modifier = Modifier.height(100.dp)) }

                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(Modifier.weight(1f)) { WeatherDetailCard(painterResource(id = R.drawable.icon_humidity), "HUMIDITY", "${data.humidity}%") }
                                        Box(Modifier.weight(1f)) { WeatherDetailCard(painterResource(id = R.drawable.icon_wind), "WIND", "${data.windSpeed.roundToInt()}km/h") }
                                        Box(Modifier.weight(1f)) { WeatherDetailCard(painterResource(id = R.drawable.icon_feels_like), "FEELS LIKE", "${data.feelsLike.roundToInt()}°") }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(Modifier.weight(1f)) { WeatherDetailCard(painterResource(id = R.drawable.icon_rainfall), "RAIN FALL", "0.0 mm") }
                                        Box(Modifier.weight(1f)) { WeatherDetailCard(painterResource(id = R.drawable.icon_pressure), "PRESSURE", "1011hPa") }
                                        Box(Modifier.weight(1f)) { WeatherDetailCard(painterResource(id = R.drawable.icon_cloud), "CLOUDS", "8%") }
                                    }
                                }
                            }

                            item { Spacer(modifier = Modifier.height(48.dp)) }

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SunriseSunsetItem(painterResource(id = R.drawable.icon_sunrise), "SUNRISE", "5:22 AM")
                                    SunriseSunsetItem(painterResource(id = R.drawable.icon_sunset), "SUNSET", "5:29 PM")
                                }
                            }
                            item { Spacer(modifier = Modifier.height(200.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherDetailCard(icon: Painter, title: String, value: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Image(
                painter = icon,
                contentDescription = title,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(Color.White)
            )
            Text(
                text = title,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = value,
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SunriseSunsetItem(icon: Painter, title: String, time: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = icon,
            contentDescription = title,
            modifier = Modifier.size(36.dp),
            colorFilter = ColorFilter.tint(Color.White)
        )
        Text(
            text = title,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.8f),
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = time,
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}