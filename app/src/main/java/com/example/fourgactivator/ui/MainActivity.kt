package com.example.fourgactivator.ui

import android.Manifest
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.drawToBitmap
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.view.GravityCompat
import com.example.fourgactivator.R
import com.example.fourgactivator.databinding.ActivityMainBinding
import com.example.fourgactivator.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private val adapter = HistoryAdapter()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            viewModel.onStartActivation()
        } else {
            Toast.makeText(this, "Permissions required for activation", Toast.LENGTH_SHORT).show()
        }
    }

    private val roleManagerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Check if role is granted?
        checkDefaultDialer()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        setupDrawer()
    }
    
    private fun setupDrawer() {
        binding.btnMenu.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                }
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun setupUI() {
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        binding.btnDefaultDialer.setOnClickListener {
            requestDefaultDialer()
        }

        binding.btnStart.setOnClickListener {
            checkPermissionsAndStart()
        }

        checkDefaultDialer()
    }

    private fun observeViewModel() {
        viewModel.status.observe(this) { status ->
            binding.tvStatus.text = status
        }

        viewModel.progress.observe(this) { progress ->
            binding.progressBar.progress = progress
        }

        lifecycleScope.launch {
            viewModel.history.collect { list ->
                // Group by day logic could be here or in VM, for now simple list
                adapter.submitList(list)
            }
        }

        viewModel.action.observe(this) { action ->
            when (action) {
                is MainViewModel.Action.Dial -> {
                    makeCall(action.code)
                }
                is MainViewModel.Action.ShowCompletion -> {
                    showCompletionDialog()
                }
                is MainViewModel.Action.RequestDefaultDialer -> {
                    requestDefaultDialer()
                }
                null -> {}
            }
        }
    }

    private fun requestDefaultDialer() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(ROLE_SERVICE) as RoleManager
            if (roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                    roleManagerLauncher.launch(intent)
                } else {
                    Toast.makeText(this, "Already Default Dialer", Toast.LENGTH_SHORT).show()
                    binding.btnDefaultDialer.visibility = View.GONE
                }
            }
        } else {
            // Pre-Q logic
            val intent = Intent(android.telecom.TelecomManager.ACTION_CHANGE_DEFAULT_DIALER)
            intent.putExtra(android.telecom.TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                // Device might not support this
            }
        }
    }

    private fun checkDefaultDialer() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(ROLE_SERVICE) as RoleManager
            if (roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                binding.btnDefaultDialer.visibility = View.GONE
            }
        }
    }

    private fun checkPermissionsAndStart() {
        val permissions = mutableListOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_PHONE_NUMBERS,
            Manifest.permission.CALL_PHONE
        )
        
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
             permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            viewModel.onStartActivation()
        } else {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun makeCall(ussdCode: String) {
        try {
            // Encode # as %23 for Intent.ACTION_CALL
            val encodedHash = Uri.encode("#")
            val code = ussdCode.replace("#", encodedHash)
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$code"))
            startActivity(intent)
        } catch (e: SecurityException) {
            Toast.makeText(this, "Permission denied for call", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to call: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showCompletionDialog() {
        AlertDialog.Builder(this)
            .setTitle("Done")
            .setMessage(getString(R.string.activation_done))
            .setPositiveButton("Share WhatsApp") { _, _ ->
                shareScreenOnWhatsApp()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun shareScreenOnWhatsApp() {
        val rootView = window.decorView.rootView
        val bitmap = rootView.drawToBitmap()
        val uri = saveBitmap(bitmap)
        
        if (uri != null) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveBitmap(bitmap: Bitmap): Uri? {
        val imagesFolder = File(cacheDir, "images")
        try {
            imagesFolder.mkdirs()
            val file = File(imagesFolder, "shared_image.jpg")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            stream.flush()
            stream.close()
            return FileProvider.getUriForFile(this, "${applicationContext.packageName}.provider", file)
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        }
    }
}
