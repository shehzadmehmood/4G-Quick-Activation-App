package com.example.fourgactivator.viewmodel

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.telephony.TelephonyManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.fourgactivator.data.AppDatabase
import com.example.fourgactivator.data.SimEntry
import com.example.fourgactivator.data.UssdCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).simHistoryDao()
    private val ussdDao = AppDatabase.getDatabase(application).ussdCodeDao()
    
    val history: Flow<List<SimEntry>> = dao.getAllHistory()
    val ussdCodes: Flow<List<UssdCode>> = ussdDao.getAllCodes()

    private val _status = MutableLiveData<String>()
    val status: LiveData<String> = _status

    private val _progress = MutableLiveData<Int>()
    val progress: LiveData<Int> = _progress

    private val _action = MutableLiveData<Action?>()
    val action: LiveData<Action?> = _action

    private var downloadId: Long = -1
    
    init {
        initializeDefaultCodes()
    }
    
    private fun initializeDefaultCodes() {
        viewModelScope.launch {
            if (ussdDao.getCount() == 0) {
                ussdDao.insert(UssdCode(code = "*1000*2*1#", sequenceOrder = 1))
                ussdDao.insert(UssdCode(code = "*180#", sequenceOrder = 2))
                ussdDao.insert(UssdCode(code = "*124#", sequenceOrder = 3))
            }
        }
    }
    
    fun addUssdCode(code: String) {
        viewModelScope.launch {
            val count = ussdDao.getCount()
            ussdDao.insert(UssdCode(code = code, sequenceOrder = count + 1))
        }
    }
    
    fun deleteUssdCode(code: UssdCode) {
        viewModelScope.launch {
            ussdDao.delete(code)
        }
    }

    sealed class Action {
        data class Dial(val code: String) : Action()
        object ShowCompletion : Action()
        object RequestDefaultDialer : Action()
    }

    fun onStartActivation() {
        viewModelScope.launch {
            // 1. Detect SIM
            _status.value = "Checking SIM..."
            val simInfo = getSimInfo()
            if (simInfo != null) {
                dao.insert(simInfo)
                _status.value = "SIM Saved: ${simInfo.phoneNumber}"
            } else {
                _status.value = "SIM not detected or phone number unavailable"
            }
            
            delay(1000)

            // 2. Start Dialing Sequence
            startDialingSequence()
        }
    }

    private suspend fun startDialingSequence() {
        // Fetch codes from DB
        val codes = ussdDao.getAllCodesList()
        
        if (codes.isEmpty()) {
            _status.value = "No USSD codes configured."
        } else {
            for (ussd in codes) {
                _status.value = "Dialing ${ussd.code}..."
                _action.value = Action.Dial(ussd.code)
                // Wait for call to "complete".
                delay(8000) 
                _action.value = null // Reset action
            }
        }

        // 3. Download File
        startDownload()
    }

    private fun getSimInfo(): SimEntry? {
        val context = getApplication<Application>()
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        
        // Note: Permissions should be checked in Activity before calling this
        return try {
            if (telephonyManager.simState == TelephonyManager.SIM_STATE_READY) {
                val number = telephonyManager.line1Number ?: "Unknown"
                val carrier = telephonyManager.simOperatorName ?: "Unknown"
                SimEntry(phoneNumber = number, carrierName = carrier, timestamp = System.currentTimeMillis())
            } else {
                null
            }
        } catch (e: SecurityException) {
            null
        }
    }

    private val _downloadUrl = MutableLiveData<String>("https://drive.google.com/uc?export=download&id=1dJF2NTkdqbDa20-5npTo51OAP2DtRv2m")
    val downloadUrl: LiveData<String> = _downloadUrl

    fun updateDownloadUrl(url: String) {
        _downloadUrl.value = url
    }

    private fun startDownload() {
        _status.value = "Downloading 18MB file..."
        val context = getApplication<Application>()
        val url = _downloadUrl.value ?: "https://drive.google.com/uc?export=download&id=1dJF2NTkdqbDa20-5npTo51OAP2DtRv2m"
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle("4G Activation Test File")
            .setDescription("Downloading test file...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "4g_test_file.dat")
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadId = downloadManager.enqueue(request)

        // Monitor progress
        viewModelScope.launch(Dispatchers.IO) {
            var downloading = true
            while (downloading) {
                val query = DownloadManager.Query().setFilterById(downloadId)
                val cursor = downloadManager.query(query)
                if (cursor.moveToFirst()) {
                    val bytesDownloaded = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    val bytesTotal = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                    val status = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_STATUS))

                    if (bytesTotal > 0) {
                        val p = ((bytesDownloaded * 100L) / bytesTotal).toInt()
                        _progress.postValue(p)
                    }

                    if (status == DownloadManager.STATUS_SUCCESSFUL || status == DownloadManager.STATUS_FAILED) {
                        downloading = false
                        if (status == DownloadManager.STATUS_SUCCESSFUL) {
                            // Delete the file after successful download
                            delay(1000) // Small delay to ensure system handles completion
                            downloadManager.remove(downloadId)
                        }
                    }
                }
                cursor.close()
                delay(1000)
            }
            
            viewModelScope.launch(Dispatchers.Main) {
                _status.value = "Download Completed"
                _action.value = Action.ShowCompletion
            }
        }
    }
    
    fun clearAction() {
        _action.value = null
    }
}
