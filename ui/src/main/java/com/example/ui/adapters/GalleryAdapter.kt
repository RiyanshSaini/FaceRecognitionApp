package com.example.ui.adapters


import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.domain.model.GalleryImage
import com.example.ui.databinding.ItemGalleryImageBinding

class GalleryAdapter(
    private val onImageClick: (GalleryImage) -> Unit
) : ListAdapter<GalleryImage, GalleryAdapter.GalleryViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val binding = ItemGalleryImageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GalleryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GalleryViewHolder(
        private val binding: ItemGalleryImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(image: GalleryImage) {
            Glide.with(binding.imageView.context)
                .load(Uri.parse(image.uriString))
                .centerCrop()
                .into(binding.imageView)

            binding.faceBadge.visibility =
                if (image.hasFace == true) android.view.View.VISIBLE else android.view.View.GONE

            binding.root.setOnClickListener {
                onImageClick(image)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<GalleryImage>() {
        override fun areItemsTheSame(oldItem: GalleryImage, newItem: GalleryImage): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: GalleryImage, newItem: GalleryImage): Boolean {
            return oldItem == newItem
        }
    }
}