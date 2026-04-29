package com.example.weatherapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.weatherapp.data.model.ForecastItem
import com.example.weatherapp.databinding.ItemForecastBinding
import java.text.SimpleDateFormat
import java.util.*

class ForecastAdapter(private var forecastItems: List<ForecastItem>) :
    RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {

    class ForecastViewHolder(val binding: ItemForecastBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastViewHolder {
        val binding = ItemForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ForecastViewHolder, position: Int) {
        val item = forecastItems[position]
        
        // Add entry animation
        holder.itemView.alpha = 0f
        holder.itemView.translationX = 100f
        holder.itemView.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(400)
            .setStartDelay(position * 50L)
            .start()

        holder.binding.apply {
            // Format date: "2023-10-27 12:00:00" -> "Mon, 12:00"
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("EEE, HH:mm", Locale.getDefault())
            try {
                val date = inputFormat.parse(item.dtTxt)
                tvDate.text = date?.let { outputFormat.format(it) } ?: item.dtTxt
            } catch (e: Exception) {
                tvDate.text = item.dtTxt
            }

            tvForecastTemp.text = "${item.main.temp.toInt()}°C"
            tvForecastCondition.text = item.weather[0].description.replaceFirstChar { it.uppercase() }
            
            val iconUrl = "https://openweathermap.org/img/wn/${item.weather[0].icon}@2x.png"
            Glide.with(ivForecastIcon.context)
                .load(iconUrl)
                .into(ivForecastIcon)
        }
    }

    override fun getItemCount() = forecastItems.size

    fun updateData(newForecast: List<ForecastItem>) {
        forecastItems = newForecast
        notifyDataSetChanged()
    }
}
