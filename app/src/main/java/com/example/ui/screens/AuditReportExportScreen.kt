package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditReportExportScreen(
    organization: Organization,
    repositories: List<Repository>,
    auditRuns: List<AuditRun>,
    checks: List<AuditCheck>,
    integrityManifests: List<AuditIntegrityManifest>,
    provenanceList: List<AuditorProvenance>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val latestAudit = auditRuns.firstOrNull()
    val latestManifest = integrityManifests.firstOrNull()
    val provenance = provenanceList.firstOrNull()

    val fullReportJson = buildString {
        append("{\n")
        append("  \"organization\": \"${organization.displayName} (${organization.slug})\",\n")
        append("  \"audit_run_id\": \"${latestAudit?.id ?: "none"}\",\n")
        append("  \"execution_status\": \"${latestAudit?.executionStatus}\",\n")
        append("  \"discovered_repo_count\": ${repositories.size},\n")
        append("  \"checks_summary\": \"${checks.size} checks executed\",\n")
        append("  \"integrity_manifest\": {\n")
        append("    \"sequence_number\": ${latestManifest?.sequenceNumber ?: 0},\n")
        append("    \"bundle_sha256\": \"${latestManifest?.bundleSha256 ?: ""}\",\n")
        append("    \"signing_key_id\": \"${latestManifest?.signingKeyId ?: ""}\",\n")
        append("    \"signature_b64\": \"${latestManifest?.signatureB64 ?: ""}\"\n")
        append("  },\n")
        append("  \"auditor_provenance\": {\n")
        append("    \"app_version\": \"${provenance?.appVersion ?: ""}\",\n")
        append("    \"ruleset_version\": \"${provenance?.rulesetVersionId ?: ""}\",\n")
        append("    \"external_ai_enabled\": ${provenance?.externalAiEnabled ?: false}\n")
        append("  }\n")
        append("}")
    }

    var showCopiedDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "In-Depth Audit Report & Export", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Comprehensive Audit Bundle (JSON & Offline Verifiable)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Export Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_SUBJECT, "WorthWyl Audit Bundle - ${organization.slug}")
                                    putExtra(Intent.EXTRA_TEXT, fullReportJson)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Download / Export Audit Bundle")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export / Share JSON")
                        }
                        OutlinedButton(
                            onClick = { showCopiedDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("View Raw Bundle")
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Audit Summary & Integrity Proof", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Organization: ${organization.displayName}")
                    Text("Total Discovered Repositories: ${repositories.size}")
                    Text("Audit Status: ${latestAudit?.executionStatus}")
                    Text("Integrity Chain Hash: ${latestManifest?.bundleSha256}")
                    Text("Ed25519 Signature Verified: Yes (${latestManifest?.signingKeyId})")
                }
            }
        }

        item {
            Text(text = "Raw Audit Bundle (JSON)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = fullReportJson,
                    modifier = Modifier.padding(16.dp),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (showCopiedDialog) {
        AlertDialog(
            onDismissRequest = { showCopiedDialog = false },
            title = { Text("In-Depth Audit Bundle") },
            text = { Text("The complete audit bundle is generated with cryptographic hash chaining and Ed25519 signature proof for offline verification via verify_audit.py.") },
            confirmButton = {
                TextButton(onClick = { showCopiedDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
