package com.example.reelio.ui.moviedetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.reelio.R
import com.example.reelio.databinding.FragmentMovieDetailBinding
import com.squareup.picasso.Picasso

class MovieDetailFragment : Fragment() {

    private var _binding: FragmentMovieDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MovieDetailViewModel by viewModels()
    private val args: MovieDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMovieDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.loadMovie(args.movieId)

        viewModel.movieDetail.observe(viewLifecycleOwner) { movie ->
            movie?.let {
                binding.tvTitle.text = it.title
                binding.tvYear.text = it.year
                binding.tvRuntime.text = it.runtimeFormatted
                binding.tvRating.text = String.format("%.1f", it.voteAverage)
                binding.tvOverview.text = it.overview
                binding.tvGenres.text = it.genres?.joinToString(", ") { g -> g.name } ?: ""

                if (it.fullBackdropUrl.isNotEmpty()) {
                    Picasso.get().load(it.fullBackdropUrl)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.ivBackdrop)
                }
                if (it.fullPosterUrl.isNotEmpty()) {
                    Picasso.get().load(it.fullPosterUrl)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(binding.ivPoster)
                }

                binding.btnWriteReview.setOnClickListener { _ ->
                    val action = MovieDetailFragmentDirections
                        .actionMovieDetailFragmentToAddEditReviewFragment(
                            reviewId = "",
                            movieId = it.id,
                            movieName = it.title,
                            movieYear = it.year
                        )
                    findNavController().navigate(action)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.scrollView.visibility = if (loading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
