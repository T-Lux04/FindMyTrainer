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
    //Set search button to trigger intent if helperTexts are null
    private val onClickSearchTrainers = View.OnClickListener {
        binding.locationInput.clearFocus()
        if(binding.locationContainer.helperText != null) {
            Toast.makeText(requireContext(), binding.locationContainer.helperText.toString(), Toast.LENGTH_SHORT).show()
        }
        else{
            val i = Intent(requireContext(), ListTrainersActivity::class.java)
            i.putExtra("postcode", binding.locationInput.text.toString())
            startActivity(i)
        }
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) : View {
        binding = FragmentSearchFormBinding.inflate(inflater, container, false)
        //Calls postcode Focus Listener
        postcodeFocusListener()
        //Sets onClickListener
        binding.submitSearchFilter.setOnClickListener(onClickSearchTrainers)
        return binding.root
    }

    //Sets helperText for postcode once unfocused
    private fun postcodeFocusListener(){
        binding.locationInput.setOnFocusChangeListener{_, focused ->
            if(!focused){
                binding.locationContainer.helperText = validPostcode()
            }
        }
    }
    //Checks if postcode is valid and sets helperText according
    private fun validPostcode(): String? {
        val postcodeText = binding.locationInput.text.toString()
        var cleanPostcodeText = postcodeText.replace("\\s".toRegex(), "")
        val regex = Regex("^([Gg][Ii][Rr] 0[Aa]{2})|((([A-Za-z][0-9]{1,2})|(([A-Za-z][A-Ha-hJ-Yj-y][0-9]{1,2})|(([AZa-z][0-9][A-Za-z])|([A-Za-z][A-Ha-hJ-Yj-y][0-9]?[A-Za-z]))))[0-9][A-Za-z]{2})\$")
        if(!regex.matches(cleanPostcodeText)){
            return "Invalid UK Postcode"
        }
        return null
    }
}