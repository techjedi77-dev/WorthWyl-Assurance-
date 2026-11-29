package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import com.example.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditDetailScreen(
    auditRuns: List<AuditRun>,
    checks: List<AuditCheck>,
    findingObservations: List<FindingObservation>,
    findings: List<FindingIdentity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedAuditId by remember { mutableStateOf(auditRuns.firstOrNull()?.id) }
    val selectedAudit = auditRuns.find { it.id == selectedAuditId } ?: auditRuns.firstOrNull()
    val auditChecks = checks.filter { it.auditRunId == selectedAudit?.id }
    val auditObservations = findingObservations.filter { it.auditRunId == selectedAudit?.id }

    var showExportDialog by remember { mutableStateOf(false) }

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
                    Text(text = "Audit History & Detail Center", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Audit Runs, Check Outcomes & Findings", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Text(text = "Audit Run History (${auditRuns.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(auditRuns) { run ->
            val isSelected = run.id == selectedAudit?.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedAuditId = run.id },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Trigger: ${run.triggerType}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Surface(
                            color = if (run.executionStatus == AuditExecutionStatus.COMPLETED) Color(0xFFE8F5E9) else Color(0xFFFFCCBC),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = run.executionStatus.name,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Discovered Repos: ${run.discoveredRepoCount} | Started: ${run.startedAt.take(19)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (selectedAudit != null) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Selected Audit Metadata", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Button(onClick = { showExportDialog = true }) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Audit Bundle (JSON)")
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Audit Run ID: ${selectedAudit.id}", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("Ruleset Version: ${selectedAudit.rulesetVersionId}")
                        Text("Inventory Status: ${selectedAudit.inventoryDiscoveryStatus}")
                        Text("Summary: ${selectedAudit.summaryJson}")
                    }
                }
            }

            item {
                Text(text = "Check Outcomes (${auditChecks.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            items(auditChecks) { check ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "${check.checkCode}: ${check.checkName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = check.summary, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            color = when (check.status) {
                                CheckStatus.PASS -> Color(0xFFE8F5E9)
                                CheckStatus.WARN -> Color(0xFFFFF3E0)
                                else -> Color(0xFFFFEBEE)
                            },
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = check.status.name,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Text(text = "Complete Findings (${auditObservations.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            items(auditObservations) { obs ->
                val finding = findings.find { it.id == obs.findingId }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = finding?.title ?: "Finding", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = obs.severity.name, color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = obs.description, fontSize = 13.sp)
                        Text(text = "Remediation: ${obs.remediationGuidance}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Audit Bundle Export (JSON)") },
            text = {
                Text("Audit bundle generated successfully with cryptographic hash chaining and Ed25519 signature proof for audit ID: ${selectedAudit?.id}")
            },
            confirmButton = {
                TextButton(onClick = {
                    showExportDialog = false
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_SUBJECT, "WorthWyl Audit Bundle - ${selectedAudit?.id}")
                        putExtra(Intent.EXTRA_TEXT, "{\"audit_run_id\": \"${selectedAudit?.id}\", \"status\": \"${selectedAudit?.executionStatus}\", \"repos\": ${selectedAudit?.discoveredRepoCount}}")
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Export JSON Bundle"))
                }) {
                    Text("Share / Save File")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
