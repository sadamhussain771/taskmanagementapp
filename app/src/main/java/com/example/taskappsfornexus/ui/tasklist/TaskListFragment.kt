package com.example.taskappsfornexus.ui.tasklist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskappsfornexus.databinding.FragmentTaskListBinding
import com.example.taskappsfornexus.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TaskListFragment : Fragment() {
    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskListViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter { task ->
            val action = TaskListFragmentDirections.actionTaskListToTaskDetail(task)
            findNavController().navigate(action)
        }

        binding.recyclerView.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(activity)
        }
    }

    private fun setupObservers() {
        binding.apply {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.tasks.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                progressBar.visibility = View.VISIBLE
                                errorText.visibility = View.GONE
                                swipeRefresh.isRefreshing = false
                            }

                            is Resource.Success -> {
                                progressBar.visibility = View.GONE
                                errorText.visibility = View.GONE
                                swipeRefresh.isRefreshing = false
                                taskAdapter.submitList(resource.data)
                            }

                            is Resource.Error -> {
                                progressBar.visibility = View.GONE
                                swipeRefresh.isRefreshing = false
                                errorText.visibility = View.VISIBLE
                                errorText.text = resource.message
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.apply {
            fabAdd.setOnClickListener {
                findNavController().navigate(
                    TaskListFragmentDirections.actionTaskListToCreateTask()
                )
            }

            swipeRefresh.setOnRefreshListener {
                viewModel.refreshTasks()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}