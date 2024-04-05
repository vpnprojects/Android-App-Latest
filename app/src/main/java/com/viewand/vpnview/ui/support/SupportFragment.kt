package com.viewand.vpnview.ui.support

import android.content.ClipData
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.viewand.vpnview.databinding.FragmentSupportBinding
import com.viewand.vpnview.ui.logs.LogbackLogsGateway
import com.viewand.vpnview.utils.SessionManager
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import dagger.hilt.android.AndroidEntryPoint
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import javax.inject.Inject

private const val MAILTO = "mailto:"

@AndroidEntryPoint

class SupportFragment : Fragment() {
    private lateinit var binding: FragmentSupportBinding

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSupportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initClick()

    }
    /*  private fun initClick() {
          binding.serverinfo.setOnClickListener {
              // Get the content for the email body
              val content = initData()

              // Specify the path to the downloaded file
              val destinationFile = File(context?.filesDir, "downloaded_diagnostics_log.txt")

              if (destinationFile.exists()) {
                  // Create an email intent
                  val emailIntent = Intent(Intent.ACTION_SENDTO)
                  emailIntent.type = "message/rfc822" // Use this MIME type for email
                  emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf("support@vpnview.com"))
                  emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Support ViewVpn")
                  emailIntent.putExtra(Intent.EXTRA_TEXT, content)

                  // Specify the URI of the downloaded file as the email attachment
                  val fileUri = FileProvider.getUriForFile(requireContext(), "com.viewand.vpnview.fileprovider", destinationFile)
                  emailIntent.putExtra(Intent.EXTRA_STREAM, fileUri)
  Log.e("fileuri","${fileUri}")
                  emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                  if (emailIntent.resolveActivity(requireActivity().application.packageManager) != null) {
                      startActivity(emailIntent)
                  } else {
                      // Handle the case where no email app is installed
                      // Display a message or prompt the user to install an email app
                  }
              } else {
                  // Handle the case where the downloaded file doesn't exist
                  // Display an error message or take appropriate action
                  Log.e("error","file not exist")
              }
          }
      }*/


    private fun initClick() {

        binding.serverinfo.setOnClickListener {
            sendMail()
        }
    }

    private fun sendMail() {

        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse(MAILTO)

            addFlags(FLAG_ACTIVITY_NEW_TASK)
            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@vpnview.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Support ViewVpn")
            putExtra(Intent.EXTRA_TEXT, "UserName: " + "${sessionManager.getUserName()}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            resolveActivity(requireActivity().application.packageManager)?.let {
                startActivity(this)
            }
        }
    }

    private fun initData(): String {
        val destinationFile =
            File(requireActivity().application.filesDir, "downloaded_diagnostics_log.pdf")

        try {
            val fileReader = FileReader(destinationFile)

            val bufferedReader = BufferedReader(fileReader)

            var line: String?
            val content = StringBuilder()
            while (bufferedReader.readLine().also { line = it } != null) {
                content.append(line).append('\n')
            }

            bufferedReader.close()

            val fileContent = content.toString()
            return fileContent

        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }


    }

}