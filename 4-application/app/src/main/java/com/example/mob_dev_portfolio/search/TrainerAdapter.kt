package com.example.mob_dev_portfolio.search

import TrainerPreferences
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mob_dev_portfolio.R
import com.example.mob_dev_portfolio.databinding.ListItemTrainerBinding
import com.example.mob_dev_portfolio.trainerProfile.TrainerCredentialsActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TrainerAdapter(
    private val trainers: List<Trainer>,
    private var savedTrainers: Set<String>,
    private val trainerPreferences: TrainerPreferences,
    private val clientPostcode: String
) : RecyclerView.Adapter<TrainerAdapter.TrainerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainerViewHolder {
        val binding = ListItemTrainerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrainerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrainerViewHolder, position: Int) {
        val trainer = trainers[position]
        val isSaved = trainer.name in savedTrainers
        holder.bind(trainer, isSaved)
    }

    override fun getItemCount() = trainers.size

    // Update savedTrainers list and refresh UI when Data changes
    fun updateSavedTrainers(newSavedTrainers: Set<String>) {
        savedTrainers = newSavedTrainers
        CoroutineScope(Dispatchers.Main).launch {
            // Refresh the entire list
            notifyDataSetChanged()
        }
    }
    inner class TrainerViewHolder(
        private val binding: ListItemTrainerBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(trainer: Trainer, isSaved: Boolean) {
            val context = itemView.context

            // Ensure the image is cleared first
            Glide.with(binding.imgProfile.context)
                .clear(binding.imgProfile)
            //Set profileImage if not empty and crop image to be circular
            if(trainer.profileImage.isNotEmpty()){
                Glide.with(binding.imgProfile.context)
                    .load(trainer.profileImage)
                    .circleCrop()// URL or path of the image
                    .into(binding.imgProfile)
            }else{
                //If empty set profile picture as a placeholder
                binding.imgProfile.setImageResource(R.drawable.placeholder)
            }
            //Display trainers name
            binding.txtName.text = trainer.name
            //Display trainers speciality
            binding.txtSpecialties.text = trainer.specialty
            //Display trainers price per hour
            binding.txtPrice.text = context.getString(R.string.hour, trainer.pricePerHour)
            //Display distance if distance is valid
            if(trainer.distance == -1.0){
                binding.txtDistance.text = ""
            }else {
                binding.txtDistance.text = context.getString(R.string.km_away, trainer.distance.toString())
            }
            Log.d("LocDebugTLss", "${trainer.distance}")

            // Set heart icon based on saved state
            binding.saveButton.setImageResource(
                if (isSaved) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
            )

            // Open Trainer Details
            binding.trainerCredentials.setOnClickListener {
                val intent = Intent(binding.root.context, TrainerCredentialsActivity::class.java)
                intent.putExtra("trainer", trainer)
                binding.root.context.startActivity(intent)
            }

            // Handle Save Button Click
            binding.saveButton.setOnClickListener {
                CoroutineScope(Dispatchers.IO).launch {
                    trainerPreferences.toggleTrainer(trainer)

                    // Update the adapter after saving the trainer
                    trainerPreferences.savedTrainers.collect { newSavedTrainers ->
                        // Ensure the update happens on the main thread
                        withContext(Dispatchers.Main) {
                            updateSavedTrainers(newSavedTrainers)
                        }
                    }
                }
            }
        }
    }
}