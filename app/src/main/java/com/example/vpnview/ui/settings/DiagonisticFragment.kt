package com.example.vpnview.ui.settings

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vpnview.BuildConfig
import com.example.vpnview.R
import com.example.vpnview.databinding.FragmentDiagonisticBinding
import com.example.vpnview.ui.logs.EncryptedSharedPrefsCredentialsRepository
import com.example.vpnview.ui.logs.LogCallBack
import com.example.vpnview.ui.logs.LogbackLogsGateway
import com.example.vpnview.ui.logs.SharedPrefGeneralConnectionSettingsRepository
import com.example.vpnview.ui.logs.dataclasses.SystemInformation
import com.google.gson.Gson
import java.io.File
import java.lang.ref.WeakReference

class DiagonisticFragment : Fragment() {
    private lateinit var binding: FragmentDiagonisticBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentDiagonisticBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.backbutton.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }

        initData()
        initView()
        initClick()
    }

    private fun initClick() {
        binding.logexport.setOnClickListener {
            initiateDownload()
        }
    }

    private fun initView() {

    }

    private fun initiateDownload() {
        val logGateWay = LogbackLogsGateway(context?.filesDir?.path!!)

        val destinationFile = File(context?.filesDir, "downloaded_diagnostics_log.txt")
        logGateWay.downloadLogsFile(destinationFile)

        try {
            val downloadedContent = destinationFile.readText()
            Log.e("Downloaded Content", downloadedContent)

            Log.e("downloaded path", "${context?.filesDir}")

        } catch (e: Exception) {
            Log.e("Error reading downloaded file", e.toString())
        }
    }

    private fun initData() {
        val systemInfo = SystemInformation(
            appVersionName = BuildConfig.VERSION_NAME,
            model = Build.MODEL,
            manufacturer = Build.MANUFACTURER,
            osVersion = Build.VERSION.RELEASE,
            sdkLevel = Build.VERSION.SDK_INT.toString(),
            board = Build.BOARD,
            brand = Build.BRAND
        )
        val preferences = requireActivity().application.getSharedPreferences(
            requireActivity().application.packageName + "COMMON_SHARED_PREFERENCES",
            Context.MODE_PRIVATE
        )
        val gson = Gson()
        val packageName = requireActivity().application.packageName
        val settingsRepository = SharedPrefGeneralConnectionSettingsRepository(
            packageName, preferences, gson
        )

        val logGateWay = LogbackLogsGateway(context?.filesDir?.path!!)

        val credentialRepo = EncryptedSharedPrefsCredentialsRepository(
            packageName, preferences, gson, WeakReference(requireActivity().application)
        )
        LogCallBack.providesLogsInteractor(
            systemInfo = systemInfo,
            application = requireActivity().application,
            logsGateway = logGateWay,
            settingsRepository = settingsRepository,
            credentialsRepository = credentialRepo
        ).execute().subscribe({
            binding.diagonisticdescription.text = it
            Log.e("log", "${it}")
        }) {
            Log.e("error in log", "${it}")

        }


        /*.subscribe({
                binding.diagonisticdescription.text = it
                Log.e("log", "${it}")

            }) {

                Log.e("error in log", "${it}")
            }*/


    }
}