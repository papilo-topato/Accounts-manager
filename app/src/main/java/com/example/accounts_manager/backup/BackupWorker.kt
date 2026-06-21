package com.example.accounts_manager.backup

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.accounts_manager.AccountsApplication
import kotlinx.coroutines.flow.first
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting database backup process...")
        return try {
            val repository = (applicationContext as AccountsApplication).container.accountsRepository
            val projects = repository.getAllProjects().first()

            if (projects.isEmpty()) {
                Log.d(TAG, "No projects found to backup.")
                return Result.success()
            }

            cleanOldBackups()

            val csvFiles = mutableMapOf<String, String>()
            val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.US)

            for (project in projects) {
                val transactions = repository.getTransactionsForProject(project.id).first()
                val csvBuilder = StringBuilder()

                // CSV Header
                csvBuilder.append("Date,Transaction Name,Type,Amount,Notes\n")

                // CSV Rows
                for (transaction in transactions) {
                    val dateStr = dateFormatter.format(Date(transaction.dateMillis))
                    val escapedTitle = "\"${transaction.title.replace("\"", "\"\"")}\""
                    val typeStr = if (transaction.type == 1) "Income" else "Expense"
                    val amountStr = transaction.amount.toString()
                    val escapedNotes = "\"${(transaction.notes ?: "").replace("\"", "\"\"")}\""

                    csvBuilder.append("$dateStr,$escapedTitle,$typeStr,$amountStr,$escapedNotes\n")
                }

                // Sanitize project name for filename safety
                val sanitizedProjectName = project.name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
                val fileName = "${sanitizedProjectName}_Transactions.csv"
                csvFiles[fileName] = csvBuilder.toString()
            }

            // ZIP compression
            val zipBytes = compressToZip(csvFiles)

            // Save to Downloads folder
            val backupFileName = "AccountsBackup_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())}.zip"
            saveZipToDownloads(backupFileName, zipBytes)

            Log.d(TAG, "Database backup completed successfully. File: $backupFileName")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Error performing database backup", e)
            Result.failure()
        }
    }

    private fun cleanOldBackups() {
        try {
            @Suppress("DEPRECATION")
            val baseDownloadDir = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS
            )
            val downloadDir = File(baseDownloadDir, "AccountsManager")
            if (downloadDir.exists() && downloadDir.isDirectory) {
                val files = downloadDir.listFiles()
                files?.forEach { file ->
                    val name = file.name
                    if (name.startsWith("AccountsBackup_") && name.endsWith(".zip") && !name.endsWith(".csv")) {
                        try {
                            file.delete()
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to delete file: ${file.name}", e)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clean old backups", e)
        }
    }

    private fun compressToZip(csvFiles: Map<String, String>): ByteArray {
        val byteArrayOutputStream = ByteArrayOutputStream()
        ZipOutputStream(byteArrayOutputStream).use { zipOut ->
            for ((fileName, csvContent) in csvFiles) {
                val zipEntry = ZipEntry(fileName)
                zipOut.putNextEntry(zipEntry)
                zipOut.write(csvContent.toByteArray(Charsets.UTF_8))
                zipOut.closeEntry()
            }
        }
        return byteArrayOutputStream.toByteArray()
    }

    private fun saveZipToDownloads(fileName: String, zipBytes: ByteArray) {
        val resolver = applicationContext.contentResolver

        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/AccountsManager")
            }
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        } else {
            @Suppress("DEPRECATION")
            val baseDownloadDir = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS
            )
            val downloadDir = File(baseDownloadDir, "AccountsManager")
            if (!downloadDir.exists()) {
                downloadDir.mkdirs()
            }
            val file = File(downloadDir, fileName)
            android.net.Uri.fromFile(file)
        }

        if (uri != null) {
            val outputStream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                resolver.openOutputStream(uri)
            } else {
                FileOutputStream(File(uri.path ?: ""))
            }
            outputStream?.use { out ->
                out.write(zipBytes)
            } ?: throw Exception("Failed to open output stream for URI: $uri")
        } else {
            throw Exception("Failed to create MediaStore entry or file URI")
        }
    }

    companion object {
        private const val TAG = "BackupWorker"
    }
}
