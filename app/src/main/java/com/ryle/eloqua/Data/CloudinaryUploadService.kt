package com.ryle.eloqua.Data

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.Executors

object CloudinaryUploadService {

    private const val CLOUD_NAME = "df6i1qmm"
    private const val UPLOAD_PRESET = "yehoz0ih"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun uploadImage(
        context: Context,
        imageUri: Uri,
        onResult: (Result<String>) -> Unit
    ) {
        executor.execute {
            val result = try {
                val boundary = "ELOQUA_${UUID.randomUUID()}"

                val connection = URL(
                    "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
                ).openConnection() as HttpURLConnection

                try {
                    connection.requestMethod = "POST"
                    connection.doOutput = true
                    connection.connectTimeout = 30000
                    connection.readTimeout = 60000
                    connection.setRequestProperty(
                        "Content-Type",
                        "multipart/form-data; boundary=$boundary"
                    )

                    DataOutputStream(connection.outputStream).use { output ->

                        fun writeField(name: String, value: String) {
                            output.writeBytes("--$boundary\r\n")
                            output.writeBytes(
                                "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                            )
                            output.writeBytes("$value\r\n")
                        }

                        writeField("upload_preset", UPLOAD_PRESET)
                        writeField("folder", "eloqua/custom-expressions")

                        val contentType = context.contentResolver
                            .getType(imageUri) ?: "image/jpeg"

                        output.writeBytes("--$boundary\r\n")
                        output.writeBytes(
                            "Content-Disposition: form-data; name=\"file\"; filename=\"eloqua_image\"\r\n"
                        )
                        output.writeBytes(
                            "Content-Type: $contentType\r\n\r\n"
                        )

                        val input = context.contentResolver
                            .openInputStream(imageUri)
                            ?: throw Exception("Unable to read selected image.")

                        input.use {
                            it.copyTo(output)
                        }

                        output.writeBytes("\r\n--$boundary--\r\n")
                        output.flush()
                    }

                    val responseCode = connection.responseCode

                    val responseStream = if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                    val responseText = responseStream?.bufferedReader()?.use {
                        it.readText()
                    } ?: throw Exception("Cloudinary returned an empty response.")

                    val json = JSONObject(responseText)

                    if (responseCode in 200..299) {
                        val imageUrl = json.optString("secure_url")

                        if (imageUrl.isBlank()) {
                            throw Exception("Cloudinary did not return an image URL.")
                        }

                        Result.success(imageUrl)
                    } else {
                        val message = json.optJSONObject("error")
                            ?.optString("message")
                            ?: "Image upload failed."

                        Result.failure(Exception(message))
                    }

                } finally {
                    connection.disconnect()
                }

            } catch (exception: Exception) {
                Result.failure(exception)
            }

            mainHandler.post {
                onResult(result)
            }
        }
    }
}
