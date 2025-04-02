import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat.startActivity
import com.example.mob_dev_portfolio.MainActivity
import com.example.mob_dev_portfolio.login.SigninActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthHelper(private val auth: FirebaseAuth, private val db: FirebaseFirestore) {

    // Sign Up Function
    fun signUpUser(context: Context, email: String, password: String, username: String, specialty: String, role: String, price: String, postcode: String, activity: Activity ){
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    val user = hashMapOf(
                        "username" to username,
                        "specialty" to specialty,
                        "role" to role,
                        "price" to price.toLongOrNull(),
                        "postcode" to postcode
                    )
                    db.collection("users").document(userId).set(user)
                        .addOnSuccessListener {
                            Log.d("InsertDataDebug", "Success to add")
                            Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                            activity.finish() // Close the signup screen
                        }
                        .addOnFailureListener { e ->
                            Log.d("InsertDataDebug", "Failed to add")
                            Toast.makeText(context, "Failed to save user data: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                }else {
                    Toast.makeText(context, "Sign-up failed: ${task.exception?.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Login Function (Fetch User Role)
    fun login(email: String, password: String, onResult: (Boolean, String, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    db.collection("users").document(userId).get()
                        .addOnSuccessListener { document ->
                            val role = document.getString("role")
                            onResult(true, "Login successful!", role)
                        }
                        .addOnFailureListener {
                            onResult(false, "Failed to fetch role", null)
                        }
                } else {
                    onResult(false, "Login failed: ${task.exception?.localizedMessage}", null)
                }
            }
    }
    //Function to logout and remove back stack
    fun logout(context: Context) {
        auth.signOut()  // Sign out from Firebase
        val intent = Intent(context, SigninActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
        (context as? Activity)?.finish()  // Ensure the current activity is closed
    }

}
