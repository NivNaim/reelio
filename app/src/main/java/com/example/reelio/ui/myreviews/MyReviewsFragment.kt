package com.example.reelio.ui.myreviews

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reelio.databinding.FragmentMyReviewsBinding
import com.example.reelio.model.Review
import com.example.reelio.ui.feed.ReviewAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MyReviewsFragment : Fragment() {

    private var _binding: FragmentMyReviewsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyReviewsViewModel by viewModels()
    private lateinit var adapter: ReviewAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyReviewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ReviewAdapter(
            onReviewClick = { review ->
                val action = MyReviewsFragmentDirections
                    .actionMyReviewsFragmentToMovieDetailFragment(review.movieId)
                findNavController().navigate(action)
            },
            onEditClick = { review ->
                val action = MyReviewsFragmentDirections
                    .actionMyReviewsFragmentToAddEditReviewFragment(
                        reviewId = review.id,
                        movieId = review.movieId,
                        movieName = review.movieName,
                        movieYear = review.movieYear
                    )
                findNavController().navigate(action)
            },
            onDeleteClick = { review -> showDeleteDialog(review) },
            showActions = true
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.myReviews.observe(viewLifecycleOwner) { reviews ->
            adapter.submitList(reviews)
            binding.tvEmpty.visibility = if (reviews.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.deleteState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is MyReviewsViewModel.DeleteState.Success -> {
                    Toast.makeText(requireContext(), "Review deleted", Toast.LENGTH_SHORT).show()
                    viewModel.clearDeleteState()
                }
                is MyReviewsViewModel.DeleteState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    viewModel.clearDeleteState()
                }
                null -> {}
            }
        }
    }

    private fun showDeleteDialog(review: Review) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Review")
            .setMessage("Are you sure you want to delete this review?")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteReview(review) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
