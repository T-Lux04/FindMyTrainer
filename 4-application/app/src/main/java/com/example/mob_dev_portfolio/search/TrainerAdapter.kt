package com.example.mob_dev_portfolio.search

import TrainerPreferences
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mob_dev_portfolio.R
import com.example.mob_dev_portfolio.databinding.ListItemTrainerBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TrainerAdapter(
    private val trainers: List<Trainer>,
    private var savedTrainers: Set<String>,
    private val trainerPreferences: TrainerPreferences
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

    // Update savedTrainers list and refresh UI when DataStore changes
    fun updateSavedTrainers(newSavedTrainers: Set<String>) {
        savedTrainers = newSavedTrainers

        // Ensure this is done on the main thread
        CoroutineScope(Dispatchers.Main).launch {
            notifyDataSetChanged() // Refresh the entire list
        }
    }

    inner class TrainerViewHolder(
        private val binding: ListItemTrainerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(trainer: Trainer, isSaved: Boolean) {
            binding.txtName.text = trainer.name
            binding.txtSpecialties.text = trainer.specialty
            binding.txtPrice.text = "£${trainer.pricePerHour}/hour"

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