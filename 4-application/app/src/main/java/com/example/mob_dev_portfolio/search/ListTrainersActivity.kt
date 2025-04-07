package com.example.mob_dev_portfolio.search

import com.example.mob_dev_portfolio.utils.KeystoreHelper
import TrainerPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mob_dev_portfolio.R
import com.example.mob_dev_portfolio.databinding.ActivityListTrainersBinding
import com.example.mob_dev_portfolio.databinding.FilterPopupBinding
import com.example.mob_dev_portfolio.utils.MapsRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class ListTrainersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListTrainersBinding
    private lateinit var trainerAdapter: TrainerAdapter
    private val trainerRepository = TrainerRepository(this)
    private lateinit var trainerPreferences: TrainerPreferences
    private val trainersList = mutableListOf<Trainer>()
    private val filteredList = mutableListOf<Trainer>()
    private var savedTrainers = setOf<String>()
    private var selectedDistance: String = "National"
    private var selectedSpecialty: String = "Not selected"
    private var selectedMinPrice: String = "No min"
    private var selectedMaxPrice: String = "No max"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListTrainersBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val location = intent.getStringExtra("postcode")
        Log.d("Debug", "${location.toString()}")

        // Initialize DataStore
        trainerPreferences = TrainerPreferences(this)

        // Fetch trainers from Firebase
        fetchTrainers()

        // Setup RecyclerView
        binding.recyclerViewTrainers.layoutManager = LinearLayoutManager(this)
        trainerAdapter = TrainerAdapter(filteredList, savedTrainers, trainerPreferences,
            location.toString()
        )
        binding.recyclerViewTrainers.adapter = trainerAdapter

        // Observe saved trainers from DataStore
        lifecycleScope.launch {
            trainerPreferences.savedTrainers.collect { saved ->
                savedTrainers = saved
                trainerAdapter.updateSavedTrainers(savedTrainers)
            }
        }
        // Set filter button click listener
        binding.filterButton.setOnClickListener { showFilterPopup() }
    }

    //Set filter popup using AlertDialog API
    private fun showFilterPopup() {
        val dialogBuilder = AlertDialog.Builder(this)
        val filterBinding = FilterPopupBinding.inflate(LayoutInflater.from(this))
        dialogBuilder.setView(filterBinding.root)
        val alertDialog = dialogBuilder.create()
        alertDialog.show()

        // Prepare the adapters for the spinners
        val distanceItems = resources.getStringArray(R.array.distance_spinner_items).toList()
        val specialityItems = resources.getStringArray(R.array.speciality_spinner_items).toList()
        val maxPriceItems = resources.getStringArray(R.array.max_price_spinner_items).toList()
        val minPriceItems = resources.getStringArray(R.array.min_price_spinner_items).toList()

        val distanceAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, distanceItems)
        val specialityAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, specialityItems)
        val maxPriceAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, maxPriceItems)
        val minPriceAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, minPriceItems)

        // Set adapters to the spinners
        filterBinding.distanceSpinner.adapter = distanceAdapter
        filterBinding.specialitySpinner.adapter = specialityAdapter
        filterBinding.maxPriceSpinner.adapter = maxPriceAdapter
        filterBinding.minPriceSpinner.adapter = minPriceAdapter

        // Restore previously selected values
        filterBinding.distanceSpinner.setSelection(distanceItems.indexOf(selectedDistance))
        filterBinding.specialitySpinner.setSelection(specialityItems.indexOf(selectedSpecialty))
        filterBinding.minPriceSpinner.setSelection(minPriceItems.indexOf(selectedMinPrice))
        filterBinding.maxPriceSpinner.setSelection(maxPriceItems.indexOf(selectedMaxPrice))


        // Apply Validation when a user selects a min price
        filterBinding.minPriceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                validPrice(filterBinding) // Pass binding reference
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        // Apply Validation when a user selects a max price
        filterBinding.maxPriceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                validPrice(filterBinding) // Pass binding reference
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        //Binding submit filter button with an onClickListener
        filterBinding.submitSearchFilter.setOnClickListener {
            // Save selected values
            selectedDistance = filterBinding.distanceSpinner.selectedItem.toString()
            selectedSpecialty = filterBinding.specialitySpinner.selectedItem.toString()
            selectedMinPrice = filterBinding.minPriceSpinner.selectedItem.toString()
            selectedMaxPrice = filterBinding.maxPriceSpinner.selectedItem.toString()

            // Apply filters
            applyFilters(
                distance = selectedDistance.replace("[^0-9]".toRegex(), ""),
                speciality = selectedSpecialty,
                minPrice = selectedMinPrice.replace("[^0-9]".toRegex(), ""),
                maxPrice = selectedMaxPrice.replace("[^0-9]".toRegex(), "")
            )
            alertDialog.dismiss()
        }
        filterBinding.resetFilterButton.setOnClickListener {
            // Reset stored selections to defaults
            selectedDistance = "National"
            selectedSpecialty = "Not selected"
            selectedMinPrice = "No min"
            selectedMaxPrice = "No max"

            // Reset spinners to default positions
            filterBinding.distanceSpinner.setSelection(0)
            filterBinding.specialitySpinner.setSelection(0)
            filterBinding.minPriceSpinner.setSelection(0)
            filterBinding.maxPriceSpinner.setSelection(0)

            //Clear filters and show all trainers again
            filteredList.clear()
            filteredList.addAll(trainersList)
            trainerAdapter.notifyDataSetChanged()

            binding.recyclerViewTrainers.visibility = View.VISIBLE
            binding.emptyMessage.visibility = View.GONE

            alertDialog.dismiss()
        }
    }
    //Checks if price is valid
    private fun validPrice(filterBinding: FilterPopupBinding) {
        Log.d("Debug", "Access validPrice function")

        val selectedMinPrice = filterBinding.minPriceSpinner.selectedItem.toString()
        val selectedMaxPrice = filterBinding.maxPriceSpinner.selectedItem.toString()

        var cleanSelectedMinPrice = 0
        var cleanSelectedMaxPrice = Int.MAX_VALUE // Default to highest possible

        // Convert selections to integers, ignoring "No min" or "No max"
        if (selectedMinPrice != "No min") {
            cleanSelectedMinPrice = selectedMinPrice.replace("[^0-9]".toRegex(), "").toInt()
        }
        if (selectedMaxPrice != "No max") {
            cleanSelectedMaxPrice = selectedMaxPrice.replace("[^0-9]".toRegex(), "").toInt()
        }

        // Validation: Ensure Min Price is not greater than Max Price
        if (cleanSelectedMinPrice > cleanSelectedMaxPrice) {
            Log.d("Debug", "Min price is greater than max price, resetting selection")

            // Find correct index in the spinner
            val minPriceIndex = (filterBinding.minPriceSpinner.adapter as ArrayAdapter<String>)
                .getPosition(selectedMaxPrice)
            val maxPriceIndex = (filterBinding.maxPriceSpinner.adapter as ArrayAdapter<String>)
                .getPosition(selectedMinPrice)

            // Update UI
            filterBinding.minPriceSpinner.setSelection(minPriceIndex)
            filterBinding.maxPriceSpinner.setSelection(maxPriceIndex)
        }
    }

    //Apply filter when submit button is selected
    private fun applyFilters(location: String = "", distance: String, speciality: String, minPrice: String, maxPrice: String) {
        filteredList.clear()
        filteredList.addAll(trainersList)
        Log.d("distance", "$distance")
        Log.d("distance1", "$filteredList")

        //Check if a filter has been selected and if so filters the list accordingly
        if (distance != "National") {
            val maxDistance = distance.toIntOrNull() ?: Int.MAX_VALUE
            filteredList.removeAll { it.distance > maxDistance }
        }

        if (speciality != "Not selected") {
            filteredList.removeAll { !it.specialty.equals(speciality, ignoreCase = true) }
        }

        if (minPrice != "No min") {
            val min = minPrice.toIntOrNull() ?: 0
            filteredList.removeAll { it.pricePerHour < min }
        }

        if (maxPrice != "No max") {
            val max = maxPrice.toIntOrNull() ?: Int.MAX_VALUE
            filteredList.removeAll { it.pricePerHour > max }
        }
        //Checks lists and displays the list accordingly
        runOnUiThread {
            if (filteredList.isEmpty()) {
                binding.recyclerViewTrainers.visibility = View.GONE
                binding.emptyMessage.visibility = View.VISIBLE
            } else {
                binding.recyclerViewTrainers.visibility = View.VISIBLE
                binding.emptyMessage.visibility = View.GONE
            }
            //Notify trainer adapter if change in data
            trainerAdapter.notifyDataSetChanged()
        }
    }
    //Fetch trainers
    private fun fetchTrainers() {
        // Show the loading spinner
        binding.loadingSpinner.visibility = View.VISIBLE
        binding.recyclerViewTrainers.visibility = View.GONE
        binding.emptyMessage.visibility = View.GONE

        // Fetch trainers asynchronously using coroutine
        lifecycleScope.launch {
            val trainers = trainerRepository.fetchTrainers()
            trainersList.clear()
            trainersList.addAll(trainers)
            //Retrieve API key from Keystore for security
            val apiKey = KeystoreHelper.retrieveApiKey(this@ListTrainersActivity) ?: ""
            Log.d("API_Test", "$apiKey")
            val clientPostcode = intent.getStringExtra("postcode") ?: ""

            // Compute distances for each trainer before filtering
            // Make distance calls concurrently
            val distanceJobs = trainersList.map { trainer ->
                async {
                    val distanceStr = MapsRepository.getDistanceBetweenPostcodes(clientPostcode, trainer.location, apiKey) ?: "9999 km"
                    trainer.distance = distanceStr.replace("[^0-9.]".toRegex(), "").toDoubleOrNull() ?: Double.MAX_VALUE
                    trainer
                }
            }

            // Wait for all distances to be calculated
            val trainersWithDistance = distanceJobs.awaitAll()
            filteredList.clear()
            filteredList.addAll(trainersWithDistance)
            trainerAdapter.notifyDataSetChanged()

            // Hide spinner when done
            binding.loadingSpinner.visibility = View.GONE

            // Show message if empty, else show list
            if (filteredList.isEmpty()) {
                binding.recyclerViewTrainers.visibility = View.GONE
                binding.emptyMessage.visibility = View.VISIBLE
            } else {
                binding.recyclerViewTrainers.visibility = View.VISIBLE
                binding.emptyMessage.visibility = View.GONE
            }
        }
    }
}
