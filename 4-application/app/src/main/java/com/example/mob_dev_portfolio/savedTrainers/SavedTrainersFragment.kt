package com.example.mob_dev_portfolio.savedTrainers

import TrainerPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mob_dev_portfolio.databinding.FragmentSavedTrainersBinding
import com.example.mob_dev_portfolio.search.Trainer
import com.example.mob_dev_portfolio.search.TrainerAdapter
import com.example.mob_dev_portfolio.search.TrainerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SavedTrainersFragment : Fragment() {
    private lateinit var binding: FragmentSavedTrainersBinding
    private lateinit var trainerPreferences: TrainerPreferences
    private lateinit var trainerAdapter: TrainerAdapter
    private lateinit var trainerRepository: TrainerRepository
    private var allTrainers = mutableListOf<Trainer>()
    private val savedTrainersList = mutableListOf<Trainer>()
    private var savedTrainers = setOf<String>()  // Set of saved trainer names

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentSavedTrainersBinding.inflate(inflater, container, false)
        //Instantiate trainerPreference and trainer repository
        trainerPreferences = TrainerPreferences(requireContext())
        trainerRepository = TrainerRepository(requireContext())

        val location = ""

        // Setup RecyclerView
        binding.recyclerViewTrainers.layoutManager = LinearLayoutManager(requireContext())
        trainerAdapter = TrainerAdapter(savedTrainersList, savedTrainers, trainerPreferences, location)
        binding.recyclerViewTrainers.adapter = trainerAdapter

        // Fetch all trainers (or pass them from another fragment)
        fetchAllTrainers()

        // Observe saved trainers from DataStore and update UI
        lifecycleScope.launch {
            trainerPreferences.savedTrainers.collect { saved ->
                savedTrainers = saved
                filterSavedTrainers()
            }
        }
        return binding.root
    }
    //Fetch all trainers
    private fun fetchAllTrainers() {
        lifecycleScope.launch {
            val trainers = trainerRepository.fetchTrainers()
            Log.d("TrainersList", "Fetched trainers: $trainers")  // Log trainers
            allTrainers.clear()
            allTrainers.addAll(trainers)
            filterSavedTrainers()
            Log.d("allTrainersList", "$allTrainers")
        }
    }
    //Display saved trainers
    private fun filterSavedTrainers() {
        savedTrainersList.clear()
        Log.d("TrainerListName", "$savedTrainers")
        savedTrainersList.addAll(allTrainers.filter { it.name in savedTrainers })
        Log.d("savedTrainersList", "Fetched trainers: $savedTrainersList")  // Log trainers

        lifecycleScope.launch(Dispatchers.Main) {
            //Display list empty message if Empty
            if (savedTrainersList.isEmpty()) {
                binding.recyclerViewTrainers.visibility = View.GONE
                binding.emptyMessage.visibility = View.VISIBLE
            } else {
                //Display saved trainers
                binding.recyclerViewTrainers.visibility = View.VISIBLE
                binding.emptyMessage.visibility = View.GONE
            }

            // Update the adapter with the saved trainers list
            trainerAdapter.updateSavedTrainers(savedTrainers)
            trainerAdapter.notifyDataSetChanged()
        }
    }
}