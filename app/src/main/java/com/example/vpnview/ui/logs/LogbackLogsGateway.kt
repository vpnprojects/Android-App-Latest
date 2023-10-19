package com.example.vpnview.ui.logs

import android.util.Log
import com.example.vpnview.ui.logs.interfaces.LogsGateway
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import io.reactivex.Single
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.IOException


const val LOG_LOCATION = "/log/local_diagnostics.txt"

class LogbackLogsGateway(
    private val localFilesDir: String
) : LogsGateway {

    fun downloadLogsFile(destination: File) {
        try {
            FileInputStream(localFilesDir + LOG_LOCATION).use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
            // Handle the exception appropriately
        }
    }


    override fun getStoredLogs(): Single<String> =
        Single.create {
            try {
                it.onSuccess(
                    FileInputStream(localFilesDir + LOG_LOCATION)
                        .bufferedReader()
                        .use(BufferedReader::readText)
                )

            } catch (e: Exception) {
                it.onError(e)
                Log.e("file not created", "${it}")
                File(localFilesDir, LOG_LOCATION)
                /*if (!file.exists()) {
                    try {
                        file.createNewFile()
                    } catch (e: IOException) {
                        e.printStackTrace()
                        // Handle the exception appropriately
                    }
            }*/
            }

        }
}