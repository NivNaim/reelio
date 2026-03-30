package com.example.reelio.ui.review

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.reelio.databinding.FragmentAddEditReviewBinding
import com.squareup.picasso.Picasso
import java.io.File

class AddEditReviewFragment : Fragment() {

    private var _binding: FragmentAddEditReviewBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddEditReviewViewModel by viewModels()
    private val args: AddEditReviewFragmentArgs by navArgs()
    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivSelectedImage.setImageURI(it)
            binding.ivSelectedImage.visibility = View.VISIBLE
            binding.layoutUpload.visibility = View.GONE
        }
    }

    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && cameraImageUri != null) {
            selectedImageUri = cameraImageUri
            binding.ivSelectedImage.setImageURI(cameraImageUri)
            binding.ivSelectedImage.visibility = View.VISIBLE
            binding.layoutUpload.visibility = View.GONE
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isEditing = args.reviewId.isNotBlank()

        binding.tvMovieInfo.text = "${args.movieName} (${args.movieYear})"
        binding.toolbar.title = if (isEditing) "עריכת ביקורת" else "ביקורת חדשה"

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        if (isEditing) {
            viewModel.loadExistingReview(args.reviewId)
        }

        binding.btnPickGallery.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnTakePhoto.setOnClickListener {
            val photoFile = File.createTempFile(
                "review_", ".jpg",
                requireContext().cacheDir
            )
            cameraImageUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                photoFile
            )
            takePhoto.launch(cameraImageUri)
        }

        binding.btnSave.setOnClickListener {
            viewModel.saveReview(
                reviewId = if (isEditing) args.reviewId else null,
                movieId = args.movieId,
                movieName = args.movieName,
                movieYear = args.movieYear,
                reviewText = binding.etReviewText.text.toString().trim(),
                rating = binding.ratingBar.rating,
                imageUri = selectedImageUri
            )
        }

        viewModel.existingReview.observe(viewLifecycleOwner) { review ->
            review?.let {
                binding.etReviewText.setText(it.reviewText)
                binding.ratingBar.rating = it.rating
                if (it.imageUrl.isNotEmpty()) {
                    binding.ivSelectedImage.visibility = View.VISIBLE
                    binding.layoutUpload.visibility = View.GONE
                    Picasso.get().load(it.imageUrl).into(binding.ivSelectedImage)
                }
            }
        }

        viewModel.saveState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AddEditReviewViewModel.SaveState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSave.isEnabled = false
                }
                is AddEditReviewViewModel.SaveState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "הביקורת נשמרה!", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
                is AddEditReviewViewModel.SaveState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
