package com.example.mob_dev_portfolio.authentication

import AuthHelper
import android.R
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mob_dev_portfolio.databinding.ActivitySignupBinding
import com.example.mob_dev_portfolio.home.HomeFragment
import com.example.mob_dev_portfolio.savedTrainers.SavedTrainersFragment
import com.example.mob_dev_portfolio.search.SearchFormFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var authHelper: AuthHelper
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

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