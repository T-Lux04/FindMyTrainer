package com.example.mob_dev_portfolio.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mob_dev_portfolio.R
import com.example.mob_dev_portfolio.databinding.FragmentHomeBinding
import com.example.mob_dev_portfolio.home.BrandDeal
import com.example.mob_dev_portfolio.home.BrandDealsAdapter
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private lateinit var adapter: BrandDealsAdapter
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        val brandDeals = listOf(
            BrandDeal(
                "https://www.fr.de/assets/images/35/778/35778679-ein-maennliches-und-weibliches-model-mit-gymshark-kleidung-darueber-ein-grosses-gymshark-logo-5fe.jpg",
                "https://uk.gymshark.com/"
            ),
            BrandDeal(
                "https://spyholly.com/wp-content/uploads/2023/02/myprotein-discount-code.jpg",
                "https://www.myprotein.com/"
            ),
            BrandDeal(
                "https://images.hollandandbarrettimages.co.uk/promotionuploads_new/hb/atg/p_1819/p11/engage/home_vhms6.png",
                "https://www.hollandandbarrett.com/"
            )
        )

        // Set up ViewPager2 with adapter
        adapter = BrandDealsAdapter(requireContext(), brandDeals)
        binding.viewPager.adapter = adapter

        return binding.root
    }
}
