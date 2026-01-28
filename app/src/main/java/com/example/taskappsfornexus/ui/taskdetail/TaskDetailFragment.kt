package com.example.taskappsfornexus.ui.taskdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.taskappsfornexus.databinding.FragmentTaskDetailBinding
import com.example.taskappsfornexus.utils.LocationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TaskDetailFragment : Fragment() {
    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!
    private val args: TaskDetailFragmentArgs by navArgs()
    
    @Inject
    lateinit var locationHelper: LocationHelper
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        displayTaskDetails()
    }
    
    private fun displayTaskDetails() {
        binding.apply {
            val task = args.task

            titleText.text = task.title
            descriptionText.text = task.description

            task.imageUrl?.let { imageUrl ->
                taskImage.visibility = View.VISIBLE
                Glide.with(this@TaskDetailFragment)
                    .load(imageUrl)
                    .into(taskImage)
            }

            if (task.latitude != null && task.longitude != null) {
                locationLabel.visibility = View.VISIBLE
                locationText.visibility = View.VISIBLE
                
                locationText.text = "Loading location..."
                
                lifecycleScope.launch {
                    val locationName = locationHelper.getLocationNameFromCoordinates(
                        task.latitude, 
                        task.longitude
                    )
                    locationText.text = locationName
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}