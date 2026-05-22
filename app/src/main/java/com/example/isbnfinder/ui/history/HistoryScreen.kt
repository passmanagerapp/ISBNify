package com.example.isbnfinder.ui.history

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.isbnfinder.data.db.entity.ScanSession
import com.example.isbnfinder.utils.ExportUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateBack: () -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()
    val booksForExport by viewModel.booksForExport.collectAsState()
    val exportReady by viewModel.exportReady.collectAsState()
    val context = LocalContext.current

    var exportTargetSession by remember { mutableStateOf<ScanSession?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<ScanSession?>(null) }

    LaunchedEffect(exportReady) {
        if (exportReady && exportTargetSession != null && booksForExport.isNotEmpty()) {
            showExportDialog = true
        }
    }

    if (showExportDialog && exportTargetSession != null) {
        ExportDialog(
            sessionName = exportTargetSession!!.sessionName,
            onDismiss = {
                showExportDialog = false
                viewModel.resetExportReady()
                exportTargetSession = null
            },
            onExportCsv = {
                val uri = ExportUtils.exportToCsv(context, booksForExport, exportTargetSession!!.sessionName)
                shareFile(context, uri, "text/csv")
                showExportDialog = false
                viewModel.resetExportReady()
                exportTargetSession = null
            },
            onExportExcel = {
                val uri = ExportUtils.exportToExcel(context, booksForExport, exportTargetSession!!.sessionName)
                shareFile(context, uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                showExportDialog = false
                viewModel.resetExportReady()
                exportTargetSession = null
            },
            onExportPdf = {
                val uri = ExportUtils.exportToPdf(context, booksForExport, exportTargetSession!!.sessionName)
                shareFile(context, uri, "application/pdf")
                showExportDialog = false
                viewModel.resetExportReady()
                exportTargetSession = null
            }
        )
    }

    showDeleteDialog?.let { session ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Session") },
            text = { Text("Delete \"${session.sessionName}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSession(session)
                    showDeleteDialog = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No saved sessions yet.\nScan books and press Save Session.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    SessionItem(
                        session = session,
                        onExport = {
                            exportTargetSession = session
                            viewModel.loadBooksForExport(session.id)
                        },
                        onDelete = { showDeleteDialog = session }
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionItem(
    session: ScanSession,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(session.savedAt) {
        SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault()).format(Date(session.savedAt))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(session.sessionName, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(dateStr, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "${session.bookCount} book${if (session.bookCount != 1) "s" else ""}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onExport) {
                Icon(Icons.Default.Share, contentDescription = "Export", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ExportDialog(
    sessionName: String,
    onDismiss: () -> Unit,
    onExportCsv: () -> Unit,
    onExportExcel: () -> Unit,
    onExportPdf: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose export format for \"$sessionName\":")
                Button(onClick = onExportCsv, modifier = Modifier.fillMaxWidth()) { Text("CSV (.csv)") }
                Button(onClick = onExportExcel, modifier = Modifier.fillMaxWidth()) { Text("Excel (.xlsx)") }
                Button(onClick = onExportPdf, modifier = Modifier.fillMaxWidth()) { Text("PDF (.pdf)") }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun shareFile(context: android.content.Context, uri: Uri, mimeType: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}
