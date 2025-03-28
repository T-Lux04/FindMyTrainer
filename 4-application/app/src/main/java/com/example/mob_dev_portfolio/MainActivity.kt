package com.example.mob_dev_portfolio

import AuthHelper
import KeystoreHelper
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.example.mob_dev_portfolio.databinding.ActivityMainBinding
import com.example.mob_dev_portfolio.home.HomeFragment
import com.example.mob_dev_portfolio.savedTrainers.SavedTrainersFragment
import com.example.mob_dev_portfolio.search.SearchFormFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var authHelper: AuthHelper
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }  // Make sure db is initialized

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        authHelper = AuthHelper(auth, db)

        val apiUrl = KeystoreHelper.retrieveApiKey(this)
        if (apiUrl == null) {
            KeystoreHelper.storeApiKey(this, "AIzaSyBCd2SoL-EqDDeRSKkQ7_EZ7N-3g1G6X2k")
        }

        // Set up BottomNavigationView
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    setFragment(HomeFragment())
                    true
                }

                R.id.nav_search -> {
                    setFragment(SearchFormFragment())
                    true
                }

                R.id.nav_saved -> {
                    setFragment(SavedTrainersFragment())
                    true
                }
                R.id.nav_logout ->{
                    authHelper.logout(this)
                    true
                }

                else -> false
            }
        }

        // Set default fragment
        if (savedInstanceState == null) {
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }
    }
    // Set Fragment
    private fun setFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainerView.id, fragment)
            .commit()
    }
}




