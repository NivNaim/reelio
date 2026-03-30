package com.example.reelio.ui.feed

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.reelio.R
import com.example.reelio.databinding.ItemReviewBinding
import com.example.reelio.model.Review
import com.squareup.picasso.Picasso

class ReviewAdapter(
    private val onReviewClick: (Review) -> Unit,
    private val onEditClick: ((Review) -> Unit)? = null,
    private val onDeleteClick: ((Review) -> Unit)? = null,
    private val showActions: Boolean = false
) : ListAdapter<Review, ReviewAdapter.ReviewViewHolder>(ReviewDiffCallback()) {

    inner class ReviewViewHolder(
        private val binding: ItemReviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(review: Review) {
            binding.tvUserName.text = review.userName
            binding.tvMovieName.text = "${review.movieName} (${review.movieYear})"
            binding.tvReviewText.text = review.reviewText
            binding.ratingBar.rating = review.rating

            // Load user avatar
            if (review.userPhotoUrl.isNotEmpty()) {
                Picasso.get()
                    .load(review.userPhotoUrl)
                    .placeholder(R.drawable.ic_person_placeholder)
                    .error(R.drawable.ic_person_placeholder)
                    .into(binding.ivAvatar)
            } else {
                binding.ivAvatar.setImageResource(R.drawable.ic_person_placeholder)
            }

            // Load review image
            val imageCard = binding.ivReviewImage.parent as? View
            if (review.imageUrl.isNotEmpty()) {
                imageCard?.visibility = View.VISIBLE
                binding.ivReviewImage.visibility = View.VISIBLE
                Picasso.get()
                    .load(review.imageUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .into(binding.ivReviewImage)
            } else {
                imageCard?.visibility = View.GONE
                binding.ivReviewImage.visibility = View.GONE
            }

            // Show/hide action buttons
            if (showActions) {
                binding.layoutActions.visibility = View.VISIBLE
                binding.btnEdit.setOnClickListener { onEditClick?.invoke(review) }
                binding.btnDelete.setOnClickListener { onDeleteClick?.invoke(review) }
            } else {
                binding.layoutActions.visibility = View.GONE
            }

            binding.root.setOnClickListener { onReviewClick(review) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class ReviewDiffCallback : DiffUtil.ItemCallback<Review>() {
    override fun areItemsTheSame(oldItem: Review, newItem: Review) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Review, newItem: Review) = oldItem == newItem
}
