package com.example.mob_dev_portfolio.login

import AuthHelper
import android.R
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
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

        val specialityItems = resources.getStringArray(com.example.mob_dev_portfolio.R.array.speciality_spinner_items).toList()
        val priceList = resources.getStringArray(com.example.mob_dev_portfolio.R.array.price_list).toList()

        val specialityAdapter = ArrayAdapter(this, R.layout.simple_spinner_dropdown_item, specialityItems)
        val priceListAdapter = ArrayAdapter(this, R.layout.simple_spinner_dropdown_item, priceList)

        binding.specialtySpinner.adapter = specialityAdapter
        binding.pricePerHour.adapter = priceListAdapter

        postcodeFocusListener()
        emailFocusListener()
        passwordFocusListener()
        confirmPasswordFocusListener()
        usernameFocusListener()

        binding.signupButton.setOnClickListener {
            Log.d("SignUpDebug", "Signup button clicked!")
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()
            val username = binding.username.text.toString().trim()
            val  specialty = binding.specialtySpinner.selectedItem.toString()
            val selectedRoleId = binding.radioGroupRole.checkedRadioButtonId
            val role = if (selectedRoleId != -1) {
                val selectedRadioButton = findViewById<RadioButton>(selectedRoleId)
                selectedRadioButton.text.toString()
            } else {
                "No Role Selected"  // Default message if no role is selected
            }
            val price = binding.pricePerHour.selectedItem.toString().replace("[^0-9]".toRegex(), "")
            val postcode = binding.postcode.text.toString()

            if(binding.emailContainer.helperText != null){
                Toast.makeText(this, binding.emailContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.usernameContainer.helperText != null){
                Toast.makeText(this, binding.usernameContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.postcodeContainer.helperText != null){
                Toast.makeText(this, binding.postcodeContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.passwordContainer.helperText != null){
                Toast.makeText(this, binding.passwordContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.confirmPasswordContainer.helperText != null){
                Toast.makeText(this, binding.confirmPasswordContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else{
                signUpUser(email, password, username, specialty, role, price, postcode)
            }
        }
    }
    //sign up functionality with firebase auth
    private fun signUpUser(email: String, password: String, username: String, specialty: String, role: String, price: String, postcode: String ){
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    val user = hashMapOf(
                        "username" to username,
                        "specialty" to specialty,
                        "role" to role.lowercase(),
                        "price" to price.toLongOrNull(),
                        "postcode" to postcode
                    )
                    db.collection("users").document(userId).set(user)
                        .addOnSuccessListener {
                            Log.d("InsertDataDebug", "Success to add")
                            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                            finish() // Close the signup screen
                        }
                        .addOnFailureListener { e ->
                            Log.d("InsertDataDebug", "Failed to add")
                            Toast.makeText(this, "Failed to save user data: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                }else {
                    Toast.makeText(this, "Sign-up failed: ${task.exception?.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
    }
    private fun postcodeFocusListener(){
        binding.postcode.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.postcodeContainer.helperText = validPostcode()
            }
        }
    }

    private fun validPostcode(): String? {
        val postcodeText = binding.postcode.text.toString()
        var cleanPostcodeText = postcodeText.replace("\\s".toRegex(), "")
        val regex = Regex("^([Gg][Ii][Rr] 0[Aa]{2})|((([A-Za-z][0-9]{1,2})|(([A-Za-z][A-Ha-hJ-Yj-y][0-9]{1,2})|(([AZa-z][0-9][A-Za-z])|([A-Za-z][A-Ha-hJ-Yj-y][0-9]?[A-Za-z]))))[0-9][A-Za-z]{2})\$")
        if(!regex.matches(cleanPostcodeText)){
            return "Invalid UK Postcode"
        }
        return null
    }
    private fun usernameFocusListener(){
        binding.username.setOnFocusChangeListener {_, focused ->
            if(!focused){
                if(binding.username.text.toString().trim().isNotEmpty()){
                   binding.usernameContainer.helperText = null
                }
            }
        }
    }

    private fun emailFocusListener(){
        binding.emailInput.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.emailContainer.helperText = validEmail()
            }
        }
    }

    private fun validEmail(): String? {
        val emailText = binding.emailInput.text.toString()
        if(!isValidEmail(emailText)){
            return "Invalid Email Address"
        }
        return null
    }
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun passwordFocusListener(){
        binding.passwordInput.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.passwordContainer.helperText = validPassword()
            }
        }
    }
    private fun confirmPasswordFocusListener(){
        binding.confirmPassword.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.confirmPasswordContainer.helperText = passwordMatch()
            }
        }
    }
    private fun passwordMatch(): String?{
        val confirmPassword = binding.confirmPassword.text.toString()
        val password = binding.passwordInput.text.toString()
        if(confirmPassword != password){
            return "Passwords don't match"
        }
        return null
    }
    private fun validPassword(): String?{
        val passwordText = binding.passwordInput.text.toString()
        val regex = Regex("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#\$%^&+=!]).{8,}$")
        if(!regex.matches(passwordText)){
            return "Password must be at least 8 characters with uppercase, lowercase, a number and a special character"
        }
        return null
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