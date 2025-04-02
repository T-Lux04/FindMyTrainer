package com.example.mob_dev_portfolio.trainerProfile

import AuthHelper
import ViewPagerAdapter
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.mob_dev_portfolio.R
import com.example.mob_dev_portfolio.databinding.ActivityTrainerCredentialsBinding
import com.example.mob_dev_portfolio.search.Trainer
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
        setContentView(binding.root)

        // Get trainer object from intent
        val trainer = intent.getParcelableExtra("trainer", Trainer::class.java)
        authHelper = AuthHelper(auth, db)

        trainer?.let {
            //Populating layout with binding
            binding.txtTrainerName.text = it.name
            binding.txtTrainerPrice.text = binding.root.context.getString(R.string.price_per_hour, it.pricePerHour)
            binding.txtTrainerBio.text = it.bio
            binding.txtTrainerSpecialty.text = binding.root.context.getString(R.string.certified_specialist_in, it.specialty)

            // Ensure the image is cleared first
            Glide.with(binding.imgTrainerProfile.context)
                .clear(binding.imgTrainerProfile)
            // Set profile image
            if(trainer.profileImage.isNotEmpty()){
                Glide.with(binding.imgTrainerProfile.context)
                    .load(trainer.profileImage)
                    .circleCrop()// URL or path of the image
                    .into(binding.imgTrainerProfile)
            }else{
                binding.imgTrainerProfile.setImageResource(R.drawable.placeholder)
            }
            // Load images into ViewPager2
            val imageUrls: List<String> = it.imageUrls ?: emptyList()
            // If there aren't any images display message else display images
            if (imageUrls.isEmpty()) {
                binding.viewPagerGallery.visibility = android.view.View.GONE
                binding.txtNoImages.visibility = android.view.View.VISIBLE
            } else {
                binding.viewPagerGallery.adapter = ViewPagerAdapter(imageUrls)
                binding.viewPagerGallery.visibility = android.view.View.VISIBLE
                binding.txtNoImages.visibility = android.view.View.GONE
            }

            // Set up email button
            binding.btnEmailTrainer.setOnClickListener {
                sendEmail(trainer.email)
            }
        }
    }
    // Intent to send email to trainer
    private fun sendEmail(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Training Inquiry")
            putExtra(Intent.EXTRA_TEXT, "Hello, I'm interested in your training program!")
        }
        startActivity(intent)
    }
}
