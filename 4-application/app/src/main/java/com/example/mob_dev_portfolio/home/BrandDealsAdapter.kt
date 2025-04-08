package com.example.mob_dev_portfolio.home

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mob_dev_portfolio.databinding.ItemBrandDealBinding
import android.content.Context


class BrandDealsAdapter(
    private val context: Context,
    private val deals: List<BrandDeal>
) : RecyclerView.Adapter<BrandDealsAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemBrandDealBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(deal: BrandDeal) {
            // Load image using Glide
            Glide.with(context)
                .load(deal.imageUrl)
                .fitCenter()
                .into(binding.brandItem)

            // Set click listener to open webpage
            binding.brandItem.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deal.dealUrl))
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBrandDealBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val deal = deals[position]
        holder.bind(deal)
    }

    override fun getItemCount(): Int = deals.size
}
