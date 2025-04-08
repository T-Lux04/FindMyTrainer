package com.example.mob_dev_portfolio.trainer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mob_dev_portfolio.databinding.ItemImagePagerBinding

class ImagePagerAdapter(
    private val imageUrls: List<String>,
    private val onLongClick: (String) -> Unit // Pass the image URL to handle deletion
) : RecyclerView.Adapter<ImagePagerAdapter.ImageViewHolder>() {

    inner class ImageViewHolder(val binding: ItemImagePagerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemImagePagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val imageUrl = imageUrls[position]
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .into(holder.binding.imageItem)

        // Long click listener for image item
        holder.binding.imageItem.setOnLongClickListener {
            onLongClick(imageUrl)  // Trigger the long-click action (delete)
            true
        }
    }

    override fun getItemCount(): Int = imageUrls.size
}
