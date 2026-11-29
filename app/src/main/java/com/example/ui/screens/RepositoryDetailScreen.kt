package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositoryDetailScreen(
    repositoryId: String,
    repositories: List<Repository>,
    snapshots: List<RepositorySnapshot>,
    evidenceList: List<EvidenceRecord>,
    findings: List<FindingIdentity>,
    findingObservations: List<FindingObservation>,
    onBack: () -> Unit
) {
    val repo = repositories.find { it.id == repositoryId }
    val repoSnapshots = snapshots.filter { it.repositoryId == repositoryId }
    val activeSnapshot = repoSnapshots.firstOrNull()
    val repoEvidence = evidenceList.filter { it.repositorySnapshotId == activeSnapshot?.id }
    val repoFindings = findingObservations.filter { it.repositorySnapshotId == activeSnapshot?.id }

    if (repo == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Repository not found.")
        }
        return
    }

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
                    Text(text = repo.fullName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Classification: ${repo.ecosystemScope.name}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Latest Repository Snapshot", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (activeSnapshot != null) {
                        Text("Default Branch: ${activeSnapshot.branch}")
                        Text("HEAD SHA: ${activeSnapshot.headSha.take(16)}...", fontSize = 13.sp)
                        Text("Detected Languages: ${activeSnapshot.detectedLanguages.joinToString(", ")}")
                        Text("Manifest Files: ${activeSnapshot.manifestFiles.joinToString(", ")}")
                        Text("Open PR Count: ${activeSnapshot.openPrCount}")
                        Text("CI Status: ${activeSnapshot.latestWorkflowStatus}", fontWeight = FontWeight.Bold)
                        if (activeSnapshot.isHistorical) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(color = Color(0xFFFFCCBC), shape = MaterialTheme.shapes.small) {
                                Text("HISTORICAL SNAPSHOT", modifier = Modifier.padding(4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text("No snapshot captured.")
                    }
                }
            }
        }

        item {
            Text(text = "Captured Evidence Records", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(repoEvidence) { evidence ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = evidence.sourcePathOrEndpoint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        if (evidence.isSensitive) {
                            Surface(color = Color(0xFFFFCDD2), shape = MaterialTheme.shapes.small) {
                                Text("SENSITIVE / REDACTED", modifier = Modifier.padding(4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = evidence.safeExcerpt, fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Text(text = "Findings & Observations", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(repoFindings) { obs ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = obs.severity.name, fontWeight = FontWeight.Bold, color = Color.Red)
                        Text(text = obs.disposition.name, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = obs.description, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Remediation: ${obs.remediationGuidance}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}
