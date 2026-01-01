package com.android.shared.presentation.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding

abstract class BaseFragment<T : ViewBinding>(val bindingFactory: (LayoutInflater) -> T) : Fragment() {

    private var _binding: T? = null
    protected val binding get() = _binding  ?: throw IllegalStateException("Accessing binding outside of view lifecycle")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = bindingFactory(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        onViewCreated(savedInstanceState)
        setupUI()
        observeData()
    }

    /**
     *  @since : Start code...
     */
    open fun onViewCreated(savedInstanceState: Bundle?) {}
    abstract fun setupUI()
    abstract fun observeData()

    protected fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}