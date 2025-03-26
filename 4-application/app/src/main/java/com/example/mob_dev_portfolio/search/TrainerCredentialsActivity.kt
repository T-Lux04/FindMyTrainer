package com.example.mob_dev_portfolio.search

import AuthHelper
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.mob_dev_portfolio.databinding.ActivityTrainerCredentialsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TrainerCredentialsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTrainerCredentialsBinding
    private lateinit var authHelper: AuthHelper
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrainerCredentialsBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        val trainer = intent.getParcelableExtra("trainer", Trainer::class.java)


        authHelper = AuthHelper(auth, db)

        trainer?.let {
            binding.title.text = it.name
        }

    }
}
