package com.example.fourgactivator.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourgactivator.databinding.ActivitySettingsBinding
import com.example.fourgactivator.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: UssdAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        title = "Manage USSD Codes"

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        adapter = UssdAdapter { code ->
            viewModel.deleteUssdCode(code)
        }
        
        binding.rvUssdCodes.layoutManager = LinearLayoutManager(this)
        binding.rvUssdCodes.adapter = adapter

        binding.btnAddCode.setOnClickListener {
            val newCode = binding.etNewCode.text.toString().trim()
            if (newCode.isNotEmpty()) {
                viewModel.addUssdCode(newCode)
                binding.etNewCode.text.clear()
            } else {
                Toast.makeText(this, "Please enter a code", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSaveUrl.setOnClickListener {
            val url = binding.etDownloadUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                viewModel.updateDownloadUrl(url)
                Toast.makeText(this, "URL Saved", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.ussdCodes.collect { codes: List<com.example.fourgactivator.data.UssdCode> ->
                adapter.submitList(codes)
            }
        }
        
        viewModel.downloadUrl.observe(this) { url ->
            if (binding.etDownloadUrl.text.toString() != url) {
                binding.etDownloadUrl.setText(url)
            }
        }
    }
}
