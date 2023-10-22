package com.example.vpnview.ui.settings

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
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
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import java.io.File
import java.lang.ref.WeakReference


private const val MAILTO = "mailto:"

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
        PDFBoxResourceLoader.init(requireContext())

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
        val pdfDestinationFile =
            File(context?.filesDir, "downloaded_diagnostics_log.pdf") // PDF destination file
        val destinationFile = File(context?.filesDir, "downloaded_diagnostics_log.txt")
        logGateWay.downloadLogsFile(destinationFile)

        try {
            val downloadedContent = destinationFile.readText()
            val lines = downloadedContent.split("\n")

            // Create a PDF document
            val document = PDDocument()
            val fontSize = 12f
            val font = PDType1Font.TIMES_ROMAN

            var currentPage: PDPage? = null
            var contentStream: PDPageContentStream? = null
            var yPosition = 750f // Set the starting Y position

            for (line in lines) {
                if (currentPage == null || yPosition < 40f) {
                    // Create a new page when the current page is full
                    currentPage = PDPage(PDRectangle.A4)
                    document.addPage(currentPage)
                    yPosition = 750f
                    contentStream?.close()
                    contentStream = PDPageContentStream(document, currentPage)
                    contentStream.setFont(font, fontSize)
                }

                contentStream?.beginText()
                contentStream?.newLineAtOffset(50f, yPosition)
                contentStream?.showText(line)
                contentStream?.endText()
                yPosition -= fontSize // Move to the next line
            }

            contentStream?.close()
            document.save(pdfDestinationFile) // Save the PDF to the destination file
            document.close()
            sendMail(pdfDestinationFile)
            showDownloadCompleteNotification(pdfDestinationFile)
            Log.e("downloaded path", "${context?.filesDir}")

        } catch (e: Exception) {
            Log.e("Error reading downloaded file", e.toString())
        }
    }

    private fun sendMail(destinationFile: File) {
        val fileUri = FileProvider.getUriForFile(
            requireActivity().application, "com.example.vpnview.fileprovider", destinationFile
        )

        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse(MAILTO)
            clipData = ClipData.newUri(
                requireActivity().application.contentResolver,
                "\"downloaded_diagnostics_log.pdf\"",
                fileUri
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@vpnview.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Support ViewVpn")
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            resolveActivity(requireActivity().application.packageManager)?.let {
                startActivity(this)
            }
        }
    }


    private fun showDownloadCompleteNotification(downloadedFile: File) {
        val notificationId = 1009
        val notificationTitle = "Download Complete"
        val notificationContent = "Click to open the downloaded file"
        val notificationChannelId =
            "download_notifications" // Replace with your notification channel ID

        val notificationIntent = Intent(Intent.ACTION_VIEW)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "download_notifications"
            val channelName = "Download Notifications"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channelDescription = "Channel for download notifications"

            val notificationChannel = NotificationChannel(channelId, channelName, importance)
            notificationChannel.description = channelDescription

            val notificationManager =
                requireContext().getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(notificationChannel)
        }
        val fileUri = FileProvider.getUriForFile(
            requireContext()!!, "com.example.vpnview.fileprovider", downloadedFile
        )
        notificationIntent.setDataAndType(fileUri, "text/plain")
        notificationIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        val pendingIntent =
            TaskStackBuilder.create(requireContext()).addNextIntent(notificationIntent)
                .getPendingIntent(
                    0,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )

        val notification = NotificationCompat.Builder(requireContext(), notificationChannelId)
            .setSmallIcon(R.drawable.notification).setContentTitle(notificationTitle)
            .setContentText(notificationContent).setContentIntent(pendingIntent).setAutoCancel(true)
            .build()

        val notificationManager = NotificationManagerCompat.from(requireContext())
        if (ActivityCompat.checkSelfPermission(
                requireContext(), Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        notificationManager.notify(notificationId, notification)
    }

    fun createNotificationChannel(
        context: Context, channelId: String, channelName: String, channelDescription: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel("1001", channelName, NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = channelDescription

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.createNotificationChannel(channel)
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