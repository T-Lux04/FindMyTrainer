package com.example.mob_dev_portfolio.search

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mob_dev_portfolio.databinding.ActivityListTrainersBinding

class ListTrainersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListTrainersBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListTrainersBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        binding.locationText.text = intent.extras?.getString("postcode")
        binding.distanceText.text = intent.extras?.getString("distance")
    }
}