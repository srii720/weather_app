package com.example.weatherapp.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.weatherapp.R
import com.example.weatherapp.data.api.RetrofitClient
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: WeatherViewModel
    private lateinit var adapter: ForecastAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupRecyclerView()
        observeViewModel()
        setupListeners()

        // Fetch a default city on start
        viewModel.fetchWeather("London")
        
        startFloatingAnimation()
    }

    private fun startFloatingAnimation() {
        binding.ivWeatherIcon.animate()
            .translationYBy(-20f)
            .setDuration(2000)
            .withEndAction {
                binding.ivWeatherIcon.animate()
                    .translationYBy(20f)
                    .setDuration(2000)
                    .withEndAction { startFloatingAnimation() }
                    .start()
            }.start()
    }

    private fun setupListeners() {
        binding.btnSearch.setOnClickListener {
            performSearch()
        }

        binding.etCity.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun performSearch() {
        val city = binding.etCity.text.toString().trim()
        if (city.isNotEmpty()) {
            viewModel.fetchWeather(city)
            binding.etCity.clearFocus()
        } else {
            Toast.makeText(this, "Please enter a city", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupViewModel() {
        val api = RetrofitClient.getClient()
        val repository = WeatherRepository(api)
        val factory = WeatherViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory).get(WeatherViewModel::class.java)
    }

    private fun setupRecyclerView() {
        adapter = ForecastAdapter(emptyList())
        binding.rvForecast.layoutManager = LinearLayoutManager(this)
        binding.rvForecast.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.weatherData.observe(this) { weather ->
            weather?.let {
                binding.tvCityName.text = it.cityName
                binding.tvTemperature.text = getString(R.string.temp_format, it.main.temp.toInt())
                binding.tvCondition.text = it.weather[0].description.replaceFirstChar { char -> 
                    if (char.isLowerCase()) char.titlecase(Locale.getDefault()) else char.toString() 
                }
                binding.tvHumidity.text = "${it.main.humidity}%"
                binding.tvWindSpeed.text = "${it.wind.speed} m/s"
                binding.tvFeelsLike.text = "${it.main.feelsLike.toInt()}°C"

                // Animate weather icon
                binding.ivWeatherIcon.alpha = 0f
                binding.ivWeatherIcon.scaleX = 0.5f
                binding.ivWeatherIcon.scaleY = 0.5f
                binding.ivWeatherIcon.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(500)
                    .start()

                // Animate temperature text
                binding.tvTemperature.alpha = 0f
                binding.tvTemperature.translationY = 20f
                binding.tvTemperature.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600)
                    .setStartDelay(200)
                    .start()

                val iconUrl = "https://openweathermap.org/img/wn/${it.weather[0].icon}@4x.png"//api for weather app from an open weather api 
                Glide.with(this)
                    .load(iconUrl)
                    .into(binding.ivWeatherIcon)
            }
        }

        viewModel.forecastData.observe(this) { forecast ->
            forecast?.let {
                val dailyForecast = it.list.filterIndexed { index, _ -> index % 8 == 0 }
                adapter.updateData(dailyForecast)
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
