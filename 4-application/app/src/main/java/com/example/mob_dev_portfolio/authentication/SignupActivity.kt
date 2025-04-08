package com.example.mob_dev_portfolio.authentication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mob_dev_portfolio.databinding.ActivitySignupBinding


class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // Set fragment to home
                com.example.mob_dev_portfolio.R.id.nav_client -> {
                    setFragment(ClientSignupFragment())
                    true
                }
                // Set fragment to search
                com.example.mob_dev_portfolio.R.id.nav_trainer -> {
                    setFragment(TrainerSignupFragment())
                    true
                }
                else -> false
            }
        }
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = com.example.mob_dev_portfolio.R.id.nav_client
        }
    }

    // Set Fragment
    private fun setFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.signupFragment.id, fragment)
            .commit()
    }
}