package com.example.mob_dev_portfolio.login

import AuthHelper
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mob_dev_portfolio.MainActivity
import com.example.mob_dev_portfolio.TrainerActivity
import com.example.mob_dev_portfolio.databinding.ActivitySignupBinding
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

        authHelper = AuthHelper(auth, db)

        // Login Button
        binding.signupButton.setOnClickListener {
            val email = binding.emailInput.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            authHelper.login(email, password) { success, message, role ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                Log.d("AuthDebug", "Success: $success, Role: $role") // Debugging
                if (success && role != null) {
                    navigateToHome(role)
                }
            }
        }

        // Sign Up Button (Will select role)
//        binding.signUp.setOnClickListener {
//            val email = binding.emailInput.text.toString().trim()
//            val password = binding.passwordInput.text.toString().trim()
//            val role = if (binding.radioTrainer.isChecked) "Trainer" else "Client"
//
//            authHelper.signUp(email, password, role) { success, message ->
//                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
//                if (success) navigateToHome(role)
//            }
//        }
    }

    private fun navigateToHome(role: String) {
        val intent = when (role) {
            "Trainer" -> Intent(this, TrainerActivity::class.java)
            "client" -> Intent(this, MainActivity::class.java)
            else -> return
        }
        startActivity(intent)
        finish()
    }
}