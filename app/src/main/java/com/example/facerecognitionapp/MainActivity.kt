package com.example.facerecognitionapp

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import com.example.facerecognitionapp.details.DetailActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.facerecognitionapp.databinding.ActivityMainBinding
import com.example.facerecognitionapp.uitls.PermissionUtils
import com.example.ui.viewmodels.GalleryViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.ui.adapters.GalleryAdapter
import com.example.ui.gallery.GalleryFilter
import com.example.ui.gallery.GalleryUiState
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val galleryViewModel: GalleryViewModel by viewModel()

    private val galleryAdapter = GalleryAdapter(
        onImageClick = { image ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_IMAGE_URI, image.uriString)
            }
            startActivity(intent)
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        setupRecyclerView()
        observeUiState()
        checkAndRequestPermission()
        setupFilterToggle()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 3) // 3 columns
            adapter = galleryAdapter
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                galleryViewModel.uiState.collect { state ->
                    binding.progressBar.visibility =
                        if (state is GalleryUiState.Loading) android.view.View.VISIBLE else android.view.View.GONE

                    binding.emptyStateText.visibility =
                        if (state is GalleryUiState.Empty) android.view.View.VISIBLE else android.view.View.GONE

                    if (state is GalleryUiState.Success) {
                        galleryAdapter.submitList(state.images)
                    }

                    if (state is GalleryUiState.Error) {
                        // simplest handling for now
                        android.widget.Toast.makeText(
                            this@MainActivity, state.message, android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // Tracks whether we've already asked once in THIS app install,
    // so we can distinguish "first time" from "permanently denied"
    private val prefs by lazy {
        getSharedPreferences("permission_prefs", MODE_PRIVATE)
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (PermissionUtils.isImagePermissionGranted(this)) {
                onPermissionGranted()
            } else {
                handlePermissionDenied()
            }
        }

    private fun checkAndRequestPermission() {
        val permission = PermissionUtils.getRequiredImagePermission()

        when {
            PermissionUtils.isImagePermissionGranted(this) -> {
                onPermissionGranted()
            }

            shouldShowRequestPermissionRationale(permission) -> {
                // User denied once but didn't check "don't ask again"
                showRationaleDialog(permission)
            }

            prefs.getBoolean("asked_before", false) -> {
                showGoToSettingsDialog()
            }

            else -> {
                // First time ever asking
                prefs.edit { putBoolean("asked_before", true) }
                requestPermissionLauncher.launch(permission)
            }
        }
    }

    private fun handlePermissionDenied() {
        val permission = PermissionUtils.getRequiredImagePermission()
        if (shouldShowRequestPermissionRationale(permission)) {
            showRationaleDialog(permission)
        } else {
            showGoToSettingsDialog()
        }
    }

    private fun showRationaleDialog(permission: String) {
        AlertDialog.Builder(this)
            .setTitle("Permission needed")
            .setMessage("We need access to your photos to display and scan them for faces.")
            .setPositiveButton("Grant") { _, _ ->
                requestPermissionLauncher.launch(permission)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showGoToSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Permission required")
            .setMessage("Photo access was permanently denied. Please enable it in Settings.")
            .setPositiveButton("Open Settings") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun onPermissionGranted() {
        val hasFullAccess = ContextCompat.checkSelfPermission(
            this, PermissionUtils.getRequiredImagePermission()
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFullAccess) {
            AlertDialog.Builder(this)
                .setTitle("Scanning photos")
                .setMessage("Processing time may increase depending on the number of photos in your gallery." +
                        "Try with Limited Access in case of Too many photos")
                .setPositiveButton("OK", null)
                .show()
        }
        galleryViewModel.retryLoadImages()
    }

    private fun setupFilterToggle() {
        binding.filterToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener // ignore the "unchecked" callback fire

            val filter = when (checkedId) {
                binding.btnFacesOnly.id -> GalleryFilter.FACES_ONLY
                else -> GalleryFilter.ALL
            }
            galleryViewModel.setFilter(filter)
        }
    }


}