package com.example.mob_dev_portfolio.authentication

import AuthHelper
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mob_dev_portfolio.MainActivity
import com.example.mob_dev_portfolio.trainer.TrainerActivity
import com.example.mob_dev_portfolio.databinding.ActivitySigninBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SigninActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySigninBinding
    private lateinit var authHelper: AuthHelper
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        authHelper = AuthHelper(auth, db)
        //Redirects User if already logged in to improve user experience
        val user = auth.currentUser
        if (user != null) {
            val userId = user.uid
            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val role = document.getString("role")
                        navigateToHome(role.toString())
                    }
                }
                .addOnFailureListener {
                    // Handle failure (optional)
                    Log.e("AuthDebug", "Error retrieving user data")
                    navigateToSignin()
                }
            return // If the user is already logged in, don't inflate the layout
        }
        binding = ActivitySigninBinding.inflate(layoutInflater)
        setContentView(binding.root)
            // Login Button
            binding.signInButton.setOnClickListener {
                val email = binding.emailInput.text.toString().trim()
                val password = binding.passwordInput.text.toString().trim()

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, "Enter both an email and password", Toast.LENGTH_SHORT)
                        .show()
                } else {
                    authHelper.login(email, password) { success, message, role ->
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        Log.d("AuthDebug", "Success: $success, Role: $role") // Debugging
                        if (success && role != null) {
                            navigateToHome(role)
                        }
                    }
                }
            }

            // Sign Up Button (Will select role)
            binding.signUp.setOnClickListener {
                val i = Intent(this, SignupActivity::class.java)
                startActivity(i)
            }
            //Skip login if firebase stops working
            binding.skipLogin.setOnClickListener {
                auth.signOut()
                Log.d("userLogged", "${auth.currentUser.toString()}")
                val i = Intent(this, MainActivity::class.java)
                startActivity(i)
            }
    }
    //Navigate to home activity depending on role
    fun navigateToHome(role: String) {
        Log.d("AuthDebug", "Navigating to home with role: $role")
        val intent = when (role) {
            "Trainer" -> Intent(this, TrainerActivity::class.java)
            "Client" -> Intent(this, MainActivity::class.java)
            else -> {
                Log.d("RoleDebug", "Invalid role: $role")

                return}
        }
        try {
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e("AuthDebug", "Error starting activity: ${e.message}")
            Toast.makeText(this, "Error starting activity", Toast.LENGTH_SHORT).show()
        }
    }
    // Navigate back to the SigninActivity
    private fun navigateToSignin() {
        val intent = Intent(this, SigninActivity::class.java)
        startActivity(intent)
        finish()  // Prevent going back to previous activities
    }
}