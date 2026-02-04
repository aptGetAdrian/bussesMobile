package com.example.busimobile.ui.fragments

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.busimobile.R
import com.example.busimobile.databinding.FragmentRegisterBinding
import com.example.busimobile.ui.viewmodel.AuthViewModel
import com.example.busimobile.util.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.buttonRegister.setOnClickListener {
            val username = binding.editTextUsername.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()
            val password = binding.editTextPassword.text.toString()
            val confirmPassword = binding.editTextConfirmPassword.text.toString()

            if (validateInput(username, email, password, confirmPassword)) {
                viewModel.register(username, email, password)
            }
        }

        binding.textViewLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun validateInput(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        var isValid = true

        if (username.isEmpty()) {
            binding.textInputLayoutUsername.error = getString(R.string.field_required)
            isValid = false
        } else {
            binding.textInputLayoutUsername.error = null
        }

        if (email.isEmpty()) {
            binding.textInputLayoutEmail.error = getString(R.string.field_required)
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.textInputLayoutEmail.error = getString(R.string.invalid_email)
            isValid = false
        } else {
            binding.textInputLayoutEmail.error = null
        }

        if (password.isEmpty()) {
            binding.textInputLayoutPassword.error = getString(R.string.field_required)
            isValid = false
        } else if (password.length < 6) {
            binding.textInputLayoutPassword.error = getString(R.string.password_too_short)
            isValid = false
        } else {
            binding.textInputLayoutPassword.error = null
        }

        if (confirmPassword.isEmpty()) {
            binding.textInputLayoutConfirmPassword.error = getString(R.string.field_required)
            isValid = false
        } else if (password != confirmPassword) {
            binding.textInputLayoutConfirmPassword.error = getString(R.string.passwords_not_match)
            isValid = false
        } else {
            binding.textInputLayoutConfirmPassword.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.registerResult.collectLatest { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            showLoading(true)
                        }
                        is Resource.Success -> {
                            showLoading(false)
                            Toast.makeText(context, getString(R.string.register_success), Toast.LENGTH_SHORT).show()
                            // Navigate back to login
                            findNavController().popBackStack()
                        }
                        is Resource.Error -> {
                            showLoading(false)
                            Toast.makeText(
                                context,
                                "${getString(R.string.register_error)}: ${resource.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        null -> {
                            // Initial state, do nothing
                        }
                    }
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.buttonRegister.visibility = if (isLoading) View.INVISIBLE else View.VISIBLE
        binding.buttonRegister.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
