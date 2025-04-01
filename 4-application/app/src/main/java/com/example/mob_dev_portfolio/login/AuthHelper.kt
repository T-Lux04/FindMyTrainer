import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat.startActivity
import com.example.mob_dev_portfolio.MainActivity
import com.example.mob_dev_portfolio.login.SigninActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthHelper(private val auth: FirebaseAuth, private val db: FirebaseFirestore) {

    // Sign Up Function (with Role)
    fun signUp(email: String, password: String, role: String, onResult: (Boolean, String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    val userData = hashMapOf(
                        "email" to email,
                        "role" to role
                    )
                    db.collection("users").document(userId).set(userData)
                        .addOnSuccessListener {
                            onResult(true, "Account created as $role!")
                        }
                        .addOnFailureListener { e ->
                            onResult(false, "Error saving role: ${e.localizedMessage}")
                        }
                } else {
                    onResult(false, "Sign-up failed: ${task.exception?.localizedMessage}")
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
    fun logout(context: Context) {
        auth.signOut()  // Sign out from Firebase
        val intent = Intent(context, SigninActivity::class.java)  // Use context passed as parameter
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)  // Use context to start the activity

        (context as? Activity)?.finish()  // Ensure the current activity is closed
    }

}
