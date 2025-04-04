package com.example.mob_dev_portfolio.authentication

import AuthHelper
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mob_dev_portfolio.databinding.FragmentSignupClientBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ClientSignupFragment : Fragment() {
    private lateinit var binding: FragmentSignupClientBinding
    private lateinit var authHelper: AuthHelper
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) : View {
        super.onCreate(savedInstanceState)
        binding = FragmentSignupClientBinding.inflate(inflater, container, false)

        authHelper = AuthHelper(auth, db)
        //Set focus listeners
        emailFocusListener()
        passwordFocusListener()
        confirmPasswordFocusListener()
        usernameFocusListener()
        binding.signupButton.setOnClickListener {
            //Retrieve inputs from textInputs
            Log.d("SignUpDebug", "Signup button clicked!")
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()
            val username = binding.username.text.toString().trim()
            //Unfocused containers to activate validation before submission
            binding.emailContainer.clearFocus()
            binding.usernameContainer.clearFocus()
            binding.passwordContainer.clearFocus()
            binding.confirmPasswordContainer.clearFocus()

            //Check if there is a helperText
            if(binding.emailContainer.helperText != null){
                Toast.makeText(requireContext(), binding.emailContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.usernameContainer.helperText != null){
                Toast.makeText(requireContext(), binding.usernameContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.passwordContainer.helperText != null){
                Toast.makeText(requireContext(), binding.passwordContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else if(binding.confirmPasswordContainer.helperText != null){
                Toast.makeText(requireContext(), binding.confirmPasswordContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
            }else{
                authHelper.signUpUser(requireContext(), email, password, username, "Client", activity = requireActivity())
            }
        }
        return binding.root
    }
    //Set helperText for username when unfocused
    private fun usernameFocusListener(){
        binding.username.setOnFocusChangeListener {_, focused ->
            if(!focused){
                if(binding.username.text.toString().trim().isNotEmpty()){
                    binding.usernameContainer.helperText = null
                }
            }
        }
    }
    //Set helperText for email when unfocused
    private fun emailFocusListener(){
        binding.emailInput.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.emailContainer.helperText = validEmail()
            }
        }
    }
    //Checks if email input is valid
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

    //Set helperText for password when unfocused
    private fun passwordFocusListener(){
        binding.passwordInput.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.passwordContainer.helperText = validPassword()
            }
        }
    }
    //Set helperText for confirming password when unfocused
    private fun confirmPasswordFocusListener(){
        binding.confirmPassword.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.confirmPasswordContainer.helperText = passwordMatch()
            }
        }
    }
    //Checks if passwords match
    private fun passwordMatch(): String?{
        val confirmPassword = binding.confirmPassword.text.toString()
        val password = binding.passwordInput.text.toString()
        if(confirmPassword != password){
            return "Passwords don't match"
        }
        return null
    }
    //Checks if password is valid
    private fun validPassword(): String?{
        val passwordText = binding.passwordInput.text.toString()
        val regex = Regex("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#\$%^&+=!]).{8,}$")
        if(!regex.matches(passwordText)){
            return "Password must be at least 8 characters with uppercase, lowercase, a number and a special character"
        }
        return null
    }
}