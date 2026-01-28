package com.example.taskappsfornexus.ui.createtask

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.taskappsfornexus.databinding.FragmentCreateTaskBinding
import com.example.taskappsfornexus.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class CreateTaskFragment : Fragment() {
    private var _binding: FragmentCreateTaskBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: CreateTaskViewModel by viewModels()
    
    private var capturedImageUri: Uri? = null
    
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            handleCameraPermissionDenied()
        }
    }
    
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        
        if (fineLocationGranted || coarseLocationGranted) {
            viewModel.getCurrentLocation()
        } else {
            handleLocationPermissionDenied()
        }
    }
    
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri?.let { uri ->
                binding.capturedImage.visibility = View.VISIBLE
                binding.capturedImage.setImageURI(uri)
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateTaskBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupClickListeners()
        setupObservers()
    }
    
    private fun setupClickListeners() {
        binding.apply {
            captureImageButton.setOnClickListener {
                checkCameraPermissionAndCapture()
            }

            getLocationButton.setOnClickListener {
                checkLocationPermissionAndGet()
            }

            createTaskButton.setOnClickListener {
                createTask()
            }
        }
    }
    
    private fun setupObservers() {
        binding.apply {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    launch {
                        viewModel.createTaskResult.collect { resource ->
                            resource?.let {
                                when (it) {
                                    is Resource.Loading -> {
                                        progressBar.visibility = View.VISIBLE
                                        createTaskButton.isEnabled = false
                                    }
                                    is Resource.Success -> {
                                        progressBar.visibility = View.GONE
                                        createTaskButton.isEnabled = true
                                        Toast.makeText(requireContext(), "Task created successfully!", Toast.LENGTH_SHORT).show()
                                        viewModel.clearCreateTaskResult()
                                        findNavController().navigateUp()
                                    }
                                    is Resource.Error -> {
                                        progressBar.visibility = View.GONE
                                        createTaskButton.isEnabled = true
                                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_LONG).show()
                                        viewModel.clearCreateTaskResult()
                                    }
                                }
                            }
                        }
                    }
                    
                    launch {
                        viewModel.currentLocation.collect { locationInfo ->
                            if (locationInfo != null) {
                                locationText.text = "Location: ${locationInfo.locationName}"
                            } else {
                                locationText.text = "Location: Failed to get location"
                            }
                        }
                    }
                }
            }
        }
    }
    
    private fun checkCameraPermissionAndCapture() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showCameraPermissionRationale()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    private fun checkLocationPermissionAndGet() {
        val fineLocationPermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarseLocationPermission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        
        when {
            fineLocationPermission == PackageManager.PERMISSION_GRANTED ||
            coarseLocationPermission == PackageManager.PERMISSION_GRANTED -> {
                viewModel.getCurrentLocation()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) ||
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION) -> {
                showLocationPermissionRationale()
            }
            else -> {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }
    
    private fun handleCameraPermissionDenied() {
        if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            showPermissionPermanentlyDeniedDialog(
                "Camera Permission Required",
                "Camera permission is required to capture images for tasks. Please enable it in app settings."
            )
        } else {
            Toast.makeText(requireContext(), "Camera permission is required to capture images", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun handleLocationPermissionDenied() {
        if (!shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) &&
            !shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)) {
            showPermissionPermanentlyDeniedDialog(
                "Location Permission Required",
                "Location permission is required to add location to tasks. Please enable it in app settings."
            )
        } else {
            Toast.makeText(requireContext(), "Location permission is required to get current location", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun showCameraPermissionRationale() {
        AlertDialog.Builder(requireContext())
            .setTitle("Camera Permission Required")
            .setMessage("This app needs camera permission to capture images for your tasks. Please grant the permission.")
            .setPositiveButton("Grant Permission") { _, _ ->
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showLocationPermissionRationale() {
        AlertDialog.Builder(requireContext())
            .setTitle("Location Permission Required")
            .setMessage("This app needs location permission to add location information to your tasks. Please grant the permission.")
            .setPositiveButton("Grant Permission") { _, _ ->
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showPermissionPermanentlyDeniedDialog(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Open Settings") { _, _ ->
                openAppSettings()
            }
            .setNegativeButton("Cancel", null)
            .setCancelable(false)
            .show()
    }
    
    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", requireContext().packageName, null)
        }
        startActivity(intent)
    }
    
    private fun launchCamera() {
        val photoFile = File(requireContext().cacheDir, "task_image_${System.currentTimeMillis()}.jpg")
        capturedImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            photoFile
        )
        cameraLauncher.launch(capturedImageUri)
    }
    
    private fun createTask() {
        val title = binding.titleEditText.text.toString().trim()
        val description = binding.descriptionEditText.text.toString().trim()
        
        viewModel.createTask(title, description, capturedImageUri?.toString())
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}