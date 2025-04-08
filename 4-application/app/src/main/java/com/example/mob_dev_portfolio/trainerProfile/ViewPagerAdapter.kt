package com.example.mob_dev_portfolio.trainerProfile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mob_dev_portfolio.databinding.ItemPagerBinding

//Adapter for ViewPager to display trainers images for advertisement
class ViewPagerAdapter(private val imageUrls: List<String>) :
    RecyclerView.Adapter<ViewPagerAdapter.ViewHolder>() {
    inner class ViewHolder(private val binding: ItemPagerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(imageUrl: String) {
            // Display images in imagePagerItem layout
            Glide.with(binding.root.context)
                .load(imageUrl)
                .into(binding.imagePagerItem)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(imageUrls[position])
    }

    override fun getItemCount(): Int = imageUrls.size
}
