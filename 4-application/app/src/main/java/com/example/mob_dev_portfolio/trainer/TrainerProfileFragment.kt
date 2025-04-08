package com.example.mob_dev_portfolio.trainer

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.mob_dev_portfolio.databinding.FragmentTrainerProfileViewBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.example.mob_dev_portfolio.R
import com.google.firebase.firestore.FieldValue

class TrainerProfileFragment : Fragment() {

    private var _binding: FragmentTrainerProfileViewBinding? = null
    private val binding get() = _binding!!

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    private lateinit var imageUrls: MutableList<String>
    private lateinit var imagePickerLauncher: ActivityResultLauncher<Intent>
    private lateinit var profileImagePickerLauncher: ActivityResultLauncher<Intent>

    // This variable is used to determine if the image being uploaded is a profile image or a post image
    private var isProfileImage: Boolean = false
    // This variable is used to determine if the bio is being edited
    private var isEditingBio = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrainerProfileViewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Initialize the trainer's profile
        loadTrainerProfile()

        // Initialize the image picker launcher for posts
        imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                imageUri?.let {
                    if (isProfileImage) {
                        uploadProfileImageToFirebaseStorage(it)
                    } else {
                        uploadPostImage(it)
                    }
                }
            }
        }

        // Initialize the image picker launcher for profile image
        profileImagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                imageUri?.let {
                    isProfileImage = true
                    uploadProfileImageToFirebaseStorage(it)
                }
            }
        }

        // Setup the onclick listener for changing profile image
        binding.profileImage.setOnClickListener {
            isProfileImage = true
            openImagePicker()
        }
        // Setup the onclick listener for editing bio
        binding.btnEditBio.setOnClickListener {
            if (!isEditingBio) {
                // Enter edit mode
                binding.editBio.setText(binding.trainerBio.text.toString())
                binding.trainerBio.visibility = View.GONE
                binding.editBio.visibility = View.VISIBLE
                binding.btnEditBio.setImageResource(R.drawable.ic_save) // temp save icon
                isEditingBio = true
            } else {
                // Save the new bio to Firestore
                val newBio = binding.editBio.text.toString().trim()
                val userId = auth.currentUser?.uid ?: return@setOnClickListener

                db.collection("users").document(userId)
                    .update("bio", newBio)
                    .addOnSuccessListener {
                        binding.trainerBio.text = newBio
                        binding.trainerBio.visibility = View.VISIBLE
                        binding.editBioContainer.visibility = View.GONE
                        binding.btnEditBio.setImageResource(R.drawable.ic_edit) // revert back to edit icon
                        isEditingBio = false
                        Toast.makeText(requireContext(), "Bio updated!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Error updating bio", Toast.LENGTH_SHORT).show()
                    }
            }
        }



        // Setup the button for uploading a post
        binding.btnUploadPost.setOnClickListener {
            isProfileImage = false // Set flag to indicate post image upload
            openImagePicker()
        }
    }
    // Function to upload profile image to Firebase Storage
    private fun uploadProfileImageToFirebaseStorage(imageUri: Uri) {
        val userId = auth.currentUser?.uid ?: return
        val storageRef: StorageReference = storage.reference.child("profile_images/$userId.jpg")

        storageRef.putFile(imageUri)
            .addOnSuccessListener {
                Log.d("TrainerProfileFragment", "Image uploaded successfully")

                // Get the URL of the uploaded image
                storageRef.downloadUrl.addOnSuccessListener { uri ->
                    val profileImageUrl = uri.toString()

                    // Save the image URL to Firestore
                    updateProfileImageUrl(profileImageUrl)
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Image upload failed", Toast.LENGTH_SHORT).show()
                Log.e("TrainerProfileFragment", "Error uploading image: ${it.message}")
            }
    }

    // Function to update the profile image URL in Firestore
    private fun updateProfileImageUrl(profileImageUrl: String) {
        val userId = auth.currentUser?.uid ?: return
        val userRef = db.collection("users").document(userId)

        userRef.update("profileImage", profileImageUrl)
            .addOnSuccessListener {
                Log.d("TrainerProfileFragment", "Profile image URL updated in Firestore")
                // Update UI with the new image
                Glide.with(this)
                    .load(profileImageUrl)
                    .circleCrop()
                    .into(binding.profileImage)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to update profile image URL", Toast.LENGTH_SHORT).show()
                Log.e("TrainerProfileFragment", "Error updating Firestore: ${it.message}")
            }
    }
    // Function to upload post image to Firebase Storage
    private fun uploadPostImage(imageUri: Uri) {
        val userId = auth.currentUser?.uid ?: return
        val storageRef = storage.reference.child("post_images/$userId/${imageUri.lastPathSegment}")
        Log.d("TrainerProfileFragment", "Uploading post image: ${imageUri.lastPathSegment}")
        // Upload image to Firebase Storage
        storageRef.putFile(imageUri)
            .addOnSuccessListener {
                Log.d("TrainerProfileFragment", "Post image uploaded successfully")

                // Get the download URL of the uploaded image
                storageRef.downloadUrl.addOnSuccessListener { uri ->
                    val imageUrl = uri.toString()

                    // Save the image URL to Firestore
                    addPostImageUrl(imageUrl)
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Post image upload failed", Toast.LENGTH_SHORT).show()
                Log.e("TrainerProfileFragment", "Error uploading post image: ${it.message}")
            }
    }
    // Function to add post image URL to Firestore
    private fun addPostImageUrl(imageUrl: String) {
        val userId = auth.currentUser?.uid ?: return
        val userRef = db.collection("users").document(userId)

        // Add the image URL to Firestore
        userRef.update("imageUrls", FieldValue.arrayUnion(imageUrl))
            .addOnSuccessListener {
                Log.d("TrainerProfileFragment", "Image URL added to Firestore")
                imageUrls.add(imageUrl)
                displayPosts() // Refresh the posts
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to add image URL", Toast.LENGTH_SHORT).show()
                Log.e("TrainerProfileFragment", "Error updating Firestore: ${it.message}")
            }
    }

    // Function to open image picker
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        // open image picker for either profile image or post image
        if (isProfileImage) {
            profileImagePickerLauncher.launch(intent)  // Use the profile image picker
        } else {
            imagePickerLauncher.launch(intent)  // Use the post image picker
        }
    }
    // Function to load trainer profile from Firestore
    private fun loadTrainerProfile() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val name = document.getString("username") ?: "Trainer"
                val bio = document.getString("bio") ?: "No bio available."
                val profileImageUrl = document.getString("profileImage")

                // Fetch image URLs (posts)
                imageUrls = (document.get("imageUrls") as? List<String>)?.toMutableList() ?: mutableListOf()
                // Populate the UI with trainer's profile data
                binding.trainerName.text = name
                binding.trainerBio.text = bio

                if (!profileImageUrl.isNullOrEmpty()) {
                    Glide.with(this)
                        .load(profileImageUrl)
                        .circleCrop()
                        .into(binding.profileImage)
                }

                // Show the images in RecyclerView
                displayPosts()
            }
    }
    // Function to display posts in ViewPager
    private fun displayPosts() {
        val adapter = ImagePagerAdapter(imageUrls) { imageUrl ->
            showDeleteConfirmationDialog(imageUrl) // Show dialog on long click
        }
        binding.viewPagerPosts.adapter = adapter
    }
    // Function to show delete confirmation dialog
    private fun showDeleteConfirmationDialog(imageUrl: String) {
        AlertDialog.Builder(requireContext())
            .setMessage("Are you sure you want to delete this post?")
            .setPositiveButton("Yes") { _, _ -> deletePost(imageUrl) }
            .setNegativeButton("No", null)
            .show()
    }
    // Function to delete post image from Firestore and Firebase Storage
    private fun deletePost(imageUrl: String) {
        val userId = auth.currentUser?.uid ?: return

        // Remove image URL from Firestore
        val userRef = db.collection("users").document(userId)
        userRef.update("imageUrls", FieldValue.arrayRemove(imageUrl))
            .addOnSuccessListener {
                Log.d("TrainerProfileFragment", "Image URL removed from Firestore")
                // Delete the image from Firebase Storage
                val storageRef = storage.reference.child("${Uri.parse(imageUrl).lastPathSegment}")
                storageRef.delete()
                    .addOnSuccessListener {
                        Log.d("TrainerProfileFragment", "Image deleted from Firebase Storage")
                        imageUrls.remove(imageUrl)
                        displayPosts() // Refresh the posts

                    }
                    .addOnFailureListener {
                        Log.e("TrainerProfileFragment", "Error deleting image from Firebase Storage: ${it.message}")
                    }
            }
            .addOnFailureListener {
                Log.e("TrainerProfileFragment", "Error removing image URL from Firestore: ${it.message}")
            }

    }
    // Function to destroy the view
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


