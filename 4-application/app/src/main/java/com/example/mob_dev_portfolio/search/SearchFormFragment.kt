package com.example.mob_dev_portfolio.search

import android.content.Intent
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import com.example.mob_dev_portfolio.R
import com.example.mob_dev_portfolio.databinding.FragmentSearchFormBinding

class SearchFormFragment : Fragment() {

    private lateinit var binding: FragmentSearchFormBinding

    private val onClickSearchTrainers = View.OnClickListener {
        binding.locationInput.clearFocus()
        if(binding.locationContainer.helperText != null) {
            Toast.makeText(requireContext(), binding.locationContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
        }
        else{
            val i = Intent(requireContext(), ListTrainersActivity::class.java)
            i.putExtra("postcode", binding.locationInput.text.toString())
            i.putExtra("distance", binding.distanceSpinner.selectedItem.toString())
            i.putExtra("speciality", binding.specialitySpinner.selectedItem.toString())
            i.putExtra("maxPrice", binding.maxPriceSpinner.selectedItem.toString())
            i.putExtra("minPrice", binding.minPriceSpinner.selectedItem.toString())
            startActivity(i)
        }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) : View {
            binding = FragmentSearchFormBinding.inflate(inflater, container, false)
        val distanceItems = resources.getStringArray(R.array.distance_spinner_items).toList()
        val specialityItems = resources.getStringArray(R.array.speciality_spinner_items).toList()
        val maxPriceItems = resources.getStringArray(R.array.max_price_spinner_items).toList()
        val minPriceItems = resources.getStringArray(R.array.min_price_spinner_items).toList()

        val distanceAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, distanceItems)
        val specialityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, specialityItems)
        val maxPriceAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, maxPriceItems)
        val minPriceAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, minPriceItems)

        binding.distanceSpinner.adapter = distanceAdapter
        binding.specialitySpinner.adapter = specialityAdapter
        binding.maxPriceSpinner.adapter = maxPriceAdapter
        binding.minPriceSpinner.adapter = minPriceAdapter

        postcodeFocusListener()
        minPriceSelectionListener()
        maxPriceFocusListener()
        binding.submitSearchFilter.setOnClickListener(onClickSearchTrainers)
            return binding.root
        }
    private fun postcodeFocusListener(){
        Log.d("Test", "This is a debug message")
        binding.locationInput.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.locationContainer.helperText = validPostcode()
            }
        }
    }

    private fun validPostcode(): String? {
        val postcodeText = binding.locationInput.text.toString()
        var cleanPostcodeText = postcodeText.replace("\\s".toRegex(), "")
        val regex = Regex("^([Gg][Ii][Rr] 0[Aa]{2})|((([A-Za-z][0-9]{1,2})|(([A-Za-z][A-Ha-hJ-Yj-y][0-9]{1,2})|(([AZa-z][0-9][A-Za-z])|([A-Za-z][A-Ha-hJ-Yj-y][0-9]?[A-Za-z]))))[0-9][A-Za-z]{2})\$")
        if(!regex.matches(cleanPostcodeText)){
            return "Invalid UK Postcode"
        }
        return null
    }
    private fun minPriceSelectionListener(){
        binding.minPriceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                validPrice()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }
    private fun maxPriceFocusListener(){
        binding.maxPriceSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                validPrice()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun validPrice(){
        Log.d("Debug", "access validPrice fun")
        val selectedMinPrice = binding.minPriceSpinner.selectedItem.toString()
        val selectedMaxPrice = binding.maxPriceSpinner.selectedItem.toString()
        var cleanSelectedMinPrice = 0
        var cleanSelectedMaxPrice = 0
        if(selectedMaxPrice != "No max"){
            cleanSelectedMaxPrice = selectedMaxPrice.replace("[^0-9]".toRegex(), "").toInt()
        }
        if(selectedMinPrice != "No min"){
            cleanSelectedMinPrice = selectedMinPrice.replace("[^0-9]".toRegex(), "").toInt()
        }
        if(cleanSelectedMinPrice != 0 && cleanSelectedMaxPrice !=0){
            if(cleanSelectedMinPrice > cleanSelectedMaxPrice){
                binding.minPriceSpinner.setSelection(cleanSelectedMaxPrice/10)
                binding.maxPriceSpinner.setSelection(cleanSelectedMinPrice/10)
            }
        }
    }
}