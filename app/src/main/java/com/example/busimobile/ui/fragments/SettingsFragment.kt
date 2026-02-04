package com.example.busimobile.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.busimobile.R
import com.example.busimobile.databinding.FragmentSettingsBinding
import com.example.busimobile.util.PreferencesManager
import com.example.busimobile.worker.DelayNotificationManager
import com.google.android.material.snackbar.Snackbar

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var preferencesManager: PreferencesManager

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            enableDelayNotifications()
        } else {
            binding.switchDelayNotifications.isChecked = false
            preferencesManager.delayNotificationsEnabled = false
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferencesManager = PreferencesManager.getInstance(requireContext())

        setupUI()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updateAccountUI()
        setupDropdowns()
    }

    private fun setupUI() {
        updateAccountUI()

        binding.switchNotifications.isChecked = preferencesManager.notificationsEnabled

        binding.switchDelayNotifications.isChecked = preferencesManager.delayNotificationsEnabled

        setupDropdowns()
    }

    private fun setupDropdowns() {
        /* ---------- THEME ---------- */

        val themeOptions = arrayOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark)
        )

        val themeAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            themeOptions
        )

        binding.autoCompleteTheme.apply {
            setAdapter(null)
            setAdapter(themeAdapter)
            clearFocus()

            val currentThemeIndex = when (preferencesManager.themeMode) {
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> 0
                AppCompatDelegate.MODE_NIGHT_NO -> 1
                AppCompatDelegate.MODE_NIGHT_YES -> 2
                else -> 0
            }

            setText(themeOptions[currentThemeIndex], false)
        }


        val languageOptions = arrayOf(
            getString(R.string.language_slovenian),
            getString(R.string.language_english)
        )

        val languageAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            languageOptions
        )

        binding.autoCompleteLanguage.apply {
            setAdapter(null)
            setAdapter(languageAdapter)
            clearFocus()

            val currentLanguageIndex = when (preferencesManager.language) {
                PreferencesManager.LANGUAGE_SLOVENIAN -> 0
                PreferencesManager.LANGUAGE_ENGLISH -> 1
                else -> 0
            }

            setText(languageOptions[currentLanguageIndex], false)
        }
    }

    private fun updateAccountUI() {
        if (preferencesManager.isLoggedIn) {
            binding.cardAccountLoggedIn.visibility = View.VISIBLE
            binding.cardAccountLoggedOut.visibility = View.GONE

            binding.textViewUsername.text = preferencesManager.username ?: ""
            binding.textViewUserEmail.text = preferencesManager.userEmail ?: ""
        } else {
            binding.cardAccountLoggedIn.visibility = View.GONE
            binding.cardAccountLoggedOut.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        binding.buttonLogin.setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_loginFragment)
        }

        binding.buttonLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            preferencesManager.notificationsEnabled = isChecked
        }

        binding.switchDelayNotifications.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                handleDelayNotificationsEnable()
            } else {
                disableDelayNotifications()
            }
        }

        binding.autoCompleteTheme.setOnItemClickListener { parent, _, position, _ ->
            binding.autoCompleteTheme.clearFocus()
            binding.autoCompleteTheme.dismissDropDown()

            val themeMode = when (position) {
                0 -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                1 -> AppCompatDelegate.MODE_NIGHT_NO
                2 -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }

            if (preferencesManager.themeMode != themeMode) {
                preferencesManager.themeMode = themeMode
            }
        }

        binding.autoCompleteLanguage.setOnItemClickListener { _, _, position, _ ->
            val language = when (position) {
                0 -> PreferencesManager.LANGUAGE_SLOVENIAN
                1 -> PreferencesManager.LANGUAGE_ENGLISH
                else -> PreferencesManager.LANGUAGE_SLOVENIAN
            }
            if (preferencesManager.language != language) {
                preferencesManager.language = language

                requireActivity().recreate()
            }
        }

        binding.buttonClearData.setOnClickListener {
            showClearDataConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirm)
            .setPositiveButton(R.string.yes) { _, _ ->
                preferencesManager.logout()
                updateAccountUI()
                Snackbar.make(binding.root, R.string.logged_out, Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun showClearDataConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.clear_data)
            .setMessage(R.string.clear_data_confirm)
            .setPositiveButton(R.string.yes) { _, _ ->
                preferencesManager.clearAllData()
                setupUI() // Refresh UI
                Snackbar.make(binding.root, R.string.data_cleared, Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun handleDelayNotificationsEnable() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    enableDelayNotifications()
                }
                else -> {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            enableDelayNotifications()
        }
    }

    private fun enableDelayNotifications() {
        preferencesManager.delayNotificationsEnabled = true
        preferencesManager.lastSeenDelayIds = emptySet()
        DelayNotificationManager.startPeriodicDelayNotifications(requireContext())
        DelayNotificationManager.triggerImmediateDelayCheck(requireContext())
    }

    private fun disableDelayNotifications() {
        preferencesManager.delayNotificationsEnabled = false
        DelayNotificationManager.stopPeriodicDelayNotifications(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
