package com.example.weather

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var cityEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var cityTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var conditionTextView: TextView
    private lateinit var weatherIconImageView: ImageView

    private val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityEditText = findViewById(R.id.cityEditText)
        searchButton = findViewById(R.id.searchButton)
        cityTextView = findViewById(R.id.cityTextView)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        conditionTextView = findViewById(R.id.conditionTextView)
        weatherIconImageView = findViewById(R.id.weatherIconImageView)

        searchButton.setOnClickListener {
            val cityName = cityEditText.text.toString()
            if (cityName.isNotEmpty()) {
                fetchWeatherData(cityName)
            } else {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }

        fetchWeatherData("London") // Load default city on startup
    }

    private fun fetchWeatherData(city: String) {
        val call = apiService.getWeatherData(city, BuildConfig.API_KEY)

        call.enqueue(object : Callback<WeatherData> {
            override fun onResponse(call: Call<WeatherData>, response: Response<WeatherData>) {
                if (response.isSuccessful) {
                    val weatherData = response.body()
                    if (weatherData != null) {
                        Log.d("WeatherApp", "Response successful! Data received.")
                        cityTextView.text = weatherData.name
                        temperatureTextView.text = "${weatherData.main.temp}°C"
                        val condition = weatherData.weather.firstOrNull()?.description ?: ""
                        conditionTextView.text = condition
                        updateWeatherIcon(condition)
                    } else {
                        Log.e("WeatherApp", "Response successful but body is null.")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("WeatherApp", "Response unsuccessful. Code: ${response.code()}, Error: $errorBody")
                    if(response.code() == 404){
                        Toast.makeText(this@MainActivity, "City not found", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<WeatherData>, t: Throwable) {
                Log.e("WeatherApp", "API call failed: ${t.message}", t)
                Toast.makeText(this@MainActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateWeatherIcon(condition: String) {
        val drawableId = when {
            condition.contains("clear", true) -> R.drawable.ic_sunny
            condition.contains("cloud", true) -> R.drawable.ic_cloudy
            condition.contains("rain", true) -> R.drawable.ic_rainy
            condition.contains("snow", true) -> R.drawable.ic_snowy
            else -> R.drawable.ic_unknown
        }
        weatherIconImageView.setImageResource(drawableId)
    }
}