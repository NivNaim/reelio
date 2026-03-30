package com.example.reelio.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.reelio.R
import com.example.reelio.databinding.ItemMovieSearchBinding
import com.example.reelio.model.TmdbMovie
import com.squareup.picasso.Picasso

class MovieAdapter(
    private val onMovieClick: (TmdbMovie) -> Unit
) : ListAdapter<TmdbMovie, MovieAdapter.MovieViewHolder>(MovieDiffCallback()) {

    inner class MovieViewHolder(
        private val binding: ItemMovieSearchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: TmdbMovie) {
            binding.tvTitle.text = movie.title
            binding.tvYear.text = movie.year
            binding.tvRating.text = "⭐ ${String.format("%.1f", movie.voteAverage)} / 10"

            if (movie.fullPosterUrl.isNotEmpty()) {
                Picasso.get()
                    .load(movie.fullPosterUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .into(binding.ivPoster)
            } else {
                binding.ivPoster.setImageResource(R.drawable.ic_image_placeholder)
            }

            binding.root.setOnClickListener { onMovieClick(movie) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieSearchBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class MovieDiffCallback : DiffUtil.ItemCallback<TmdbMovie>() {
    override fun areItemsTheSame(oldItem: TmdbMovie, newItem: TmdbMovie) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: TmdbMovie, newItem: TmdbMovie) = oldItem == newItem
}
