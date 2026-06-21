package com.example.accounts_manager.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.accounts_manager.AccountsApplication
import com.example.accounts_manager.data.local.entity.TransactionType
import com.example.accounts_manager.ui.dashboard.DashboardScreen
import com.example.accounts_manager.ui.projectdetail.ProjectDetailScreen
import com.example.accounts_manager.ui.viewmodel.AppViewModelProvider
import com.example.accounts_manager.ui.viewmodel.DashboardViewModel
import com.example.accounts_manager.ui.viewmodel.ProjectDetailViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@Composable
fun AccountsNavHost(
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "dashboard",
        modifier = modifier
    ) {
        composable("dashboard") {
            val viewModel: DashboardViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val state by viewModel.state.collectAsState()

            DashboardScreen(
                state = state,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onAddProject = { name -> viewModel.addProject(name) },
                onUpdateProject = { project, name -> viewModel.updateProject(project, name) },
                onProjectClick = { projectId ->
                    navController.navigate("project_detail/$projectId")
                },
                onSearchQueryChange = { query ->
                    viewModel.updateSearchQuery(query)
                },
                onGlobalExportClick = {
                    coroutineScope.launch {
                        try {
                            val repository = (context.applicationContext as AccountsApplication).container.accountsRepository
                            val projects = repository.getAllProjects().first()

                            if (projects.isEmpty()) {
                                Toast.makeText(context, "No projects to export", Toast.LENGTH_SHORT).show()
                                return@launch
                            }

                            val csvFiles = mutableMapOf<String, String>()
                            val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.US)

                            for (project in projects) {
                                val transactions = repository.getTransactionsForProject(project.id).first()
                                val csvBuilder = StringBuilder()
                                csvBuilder.append("Date,Transaction Name,Type,Amount,Notes\n")
                                for (transaction in transactions) {
                                    val dateStr = dateFormatter.format(Date(transaction.dateMillis))
                                    val escapedTitle = "\"${transaction.title.replace("\"", "\"\"")}\""
                                    val typeStr = if (transaction.type == TransactionType.INCOME) "Income" else "Expense"
                                    val amountStr = transaction.amount.toString()
                                    val escapedNotes = "\"${(transaction.notes ?: "").replace("\"", "\"\"")}\""
                                    csvBuilder.append("$dateStr,$escapedTitle,$typeStr,$amountStr,$escapedNotes\n")
                                }
                                val sanitizedName = project.name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
                                csvFiles["${sanitizedName}_Transactions.csv"] = csvBuilder.toString()
                            }

                            val zipBytes = compressToZip(csvFiles)
                            val fileName = "AccountsBackup_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())}.zip"

                            // Write to cache for FileProvider sharing
                            val cacheFile = File(context.cacheDir, fileName)
                            cacheFile.writeBytes(zipBytes)

                            // Save to Downloads directory
                            saveZipToDownloads(context, fileName, zipBytes)

                            // Print Toast
                            Toast.makeText(context, "Saved to Downloads/$fileName", Toast.LENGTH_LONG).show()

                            // Share zip
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                cacheFile
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/zip"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Global Backup"))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            e.printStackTrace()
                        }
                    }
                }
            )
        }

        composable(
            route = "project_detail/{projectId}",
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: -1L
            val viewModel: ProjectDetailViewModel = viewModel(
                factory = AppViewModelProvider.projectDetailFactory(projectId)
            )
            val state by viewModel.state.collectAsState()

            val dashboardViewModel: DashboardViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val dashboardState by dashboardViewModel.state.collectAsState()
            val projectName = dashboardState.projects.find { it.id == projectId }?.name ?: "Project Details"

            ProjectDetailScreen(
                projectName = projectName,
                state = state,
                onBack = { navController.popBackStack() },
                onAddTransaction = { title, amount, type, dateMillis, notes ->
                    viewModel.addTransaction(title, amount, type, dateMillis, notes)
                },
                onUpdateTransaction = { transaction, title, amount, type, dateMillis, notes ->
                    viewModel.updateTransaction(transaction, title, amount, type, dateMillis, notes)
                },
                onDeleteTransaction = { transaction ->
                    viewModel.deleteTransaction(transaction)
                },
                onDeleteProject = {
                    viewModel.deleteCurrentProject()
                },
                onSearchQueryChange = { query ->
                    viewModel.updateSearchQuery(query)
                },
                onSortToggle = {
                    viewModel.toggleSortOrder()
                },
                onExportClick = {
                    try {
                        val cacheDir = context.cacheDir
                        val sanitizedName = projectName.replace(Regex("[\\\\/:*?\"<>|]"), "_")
                        val csvFile = File(cacheDir, "${sanitizedName}_Transactions.csv")

                        csvFile.bufferedWriter().use { writer ->
                            writer.write("Date,Transaction Name,Type,Amount,Notes\n")
                            val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.US)
                            for (transaction in state.transactions) {
                                val dateStr = dateFormatter.format(Date(transaction.dateMillis))
                                val escapedTitle = "\"${transaction.title.replace("\"", "\"\"")}\""
                                val typeStr = if (transaction.type == TransactionType.INCOME) "Income" else "Expense"
                                val amountStr = transaction.amount.toString()
                                val escapedNotes = "\"${(transaction.notes ?: "").replace("\"", "\"\"")}\""
                                writer.write("$dateStr,$escapedTitle,$typeStr,$amountStr,$escapedNotes\n")
                            }
                        }

                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            csvFile
                        )

                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export $projectName Transactions"))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            )
        }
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

private fun saveZipToDownloads(context: Context, fileName: String, zipBytes: ByteArray) {
    val resolver = context.contentResolver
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
        }
    }
}
