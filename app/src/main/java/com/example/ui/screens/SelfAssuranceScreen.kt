package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditLogEntry
import com.example.data.AuditorProvenance

@Composable
fun SelfAssuranceScreen(
    provenanceList: List<AuditorProvenance>,
    auditLogs: List<AuditLogEntry>
) {
    val prov = provenanceList.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Auditor Self-Assurance", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Engine Provenance, Cryptographic Integrity & Administrative Audit Trail",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Engine Provenance", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (prov != null) {
                        Text("Application Version: ${prov.appVersion}")
                        Text("Source Revision SHA: ${prov.sourceRevisionSha}")
                        Text("Ruleset Version: ${prov.rulesetVersionId}")
                        Text("Connector Version: ${prov.connectorVersion}")
                        Text("External AI Enabled: ${prov.externalAiEnabled}")
                        Text("Signing Key ID: ${prov.signingKeyId}")
                        Text("Config Fingerprint: ${prov.nonSecretConfigFingerprintSha256.take(20)}...")
                    } else {
                        Text("No provenance record.")
                    }
                }
            }
        }

        item {
            Text(text = "Append-Only Administrative Audit Log", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        items(auditLogs) { log ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = log.action, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = log.createdAt.take(19), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Target: ${log.targetType} (${log.targetId})", fontSize = 13.sp)
                    Text(text = log.detailsJson, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}
