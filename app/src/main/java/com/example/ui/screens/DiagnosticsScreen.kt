package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArchitectureManifest

@Composable
fun DiagnosticsScreen(
    manifests: List<ArchitectureManifest>,
    isGitHubConnected: Boolean
) {
    val activeManifest = manifests.firstOrNull { it.isActive }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Manifest & Connector Diagnostics", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "GitHub App Connectivity, Permissions & Architecture Manifests",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "GitHub App Connector State", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Connection Status: " + if (isGitHubConnected) "VERIFIED (Connected)" else "BLOCKED (Disconnected / Offline Mode)", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Required Read-Only Permissions:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("• Metadata: Read\n• Contents: Read\n• Pull requests: Read\n• Actions: Read\n• Checks: Read\n• Commit statuses: Read\n• Issues: Read", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "External AI Enabled: false (Deterministic Local Execution)", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Active Architecture Manifest", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (activeManifest != null) {
                        Text(text = "Version: ${activeManifest.version}", fontWeight = FontWeight.Bold)
                        Text(text = "Created By: ${activeManifest.createdBy}", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = activeManifest.manifestJson, fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    } else {
                        Text("No active manifest.")
                    }
                }
            }
        }
    }
}
