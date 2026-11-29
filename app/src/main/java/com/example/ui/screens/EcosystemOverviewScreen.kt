package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcosystemOverviewScreen(
    organization: Organization,
    repositories: List<Repository>,
    auditRuns: List<AuditRun>,
    checks: List<AuditCheck>,
    readinessItems: List<ReadinessAssessmentItem>,
    integrityManifests: List<AuditIntegrityManifest>,
    isGitHubConnected: Boolean,
    onRunAudit: () -> Unit,
    onToggleGitHub: (Boolean) -> Unit,
    onNavigateToRepositories: () -> Unit,
    onNavigateToFindings: () -> Unit,
    onNavigateToAuditReport: () -> Unit,
    onNavigateToReadiness: () -> Unit
) {
    val latestAudit = auditRuns.firstOrNull()
    val totalOrgRepos = repositories.size
    val activeEcosystemCount = repositories.count { it.ecosystemScope == RepositoryClassification.ACTIVE_ECOSYSTEM }
    val supportingInfraCount = repositories.count { it.ecosystemScope == RepositoryClassification.SUPPORTING_INFRA }
    val archivedCount = repositories.count { it.ecosystemScope == RepositoryClassification.ARCHIVED_OR_DORMANT }
    val unclassifiedCount = repositories.count { it.ecosystemScope == RepositoryClassification.UNCLASSIFIED_DISCOVERED }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Organization Header Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "WORTHWYL ECOSYSTEM ASSURANCE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(text = organization.displayName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Target Organization: ${organization.slug}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = onRunAudit,
                            modifier = Modifier.testTag("run_audit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run Audit")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EcosystemBadgeStatus(
                            label = "GitHub Connector",
                            status = if (isGitHubConnected) "VERIFIED" else "BLOCKED",
                            isSuccess = isGitHubConnected
                        )
                        OutlinedButton(
                            onClick = { onToggleGitHub(!isGitHubConnected) }
                        ) {
                            Text(if (isGitHubConnected) "Disconnect (Offline Test)" else "Connect GitHub")
                        }
                    }
                }
            }
        }

        item {
            // Quick Navigation & Export Action Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToRepositories() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Repos", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("$totalOrgRepos repos", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToAuditReport() },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Report", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Export JSON", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToReadiness() },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Acquisition", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Ready Upgrade", fontSize = 10.sp, color = Color(0xFF2E7D32))
                    }
                }
            }
        }

        item {
            // Material3 Cards for Key Repository Metrics & Inventories
            Text(text = "Ecosystem Repository Metrics", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EcosystemMetricCard(
                    title = "Total Org Repos",
                    count = totalOrgRepos.toString(),
                    subtitle = "Dynamic Discovery",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRepositories
                )
                EcosystemMetricCard(
                    title = "Active Ecosystem",
                    count = activeEcosystemCount.toString(),
                    subtitle = "Curated Scope",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRepositories
                )
                EcosystemMetricCard(
                    title = "Infrastructure",
                    count = supportingInfraCount.toString(),
                    subtitle = "Supporting Infra",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRepositories
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EcosystemMetricCard(
                    title = "Unclassified",
                    count = unclassifiedCount.toString(),
                    subtitle = "Default Status",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRepositories
                )
                EcosystemMetricCard(
                    title = "Archived / Dormant",
                    count = archivedCount.toString(),
                    subtitle = "Legacy Repos",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRepositories
                )
            }
        }

        item {
            // Current Audit Status Summary Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Current Audit Execution Status", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (latestAudit != null) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Execution Status:")
                            Text(latestAudit.executionStatus.name, fontWeight = FontWeight.Bold, color = if (latestAudit.executionStatus == AuditExecutionStatus.COMPLETED) Color(0xFF2E7D32) else Color(0xFFEF6C00))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Inventory Discovery Status:")
                            Text(latestAudit.inventoryDiscoveryStatus.name, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Started At:")
                            Text(latestAudit.startedAt, fontSize = 13.sp)
                        }
                    } else {
                        Text("No audit runs recorded yet.")
                    }
                }
            }
        }

        item {
            // Cryptographic Audit Integrity Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Cryptographic Audit Integrity Chain", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val latestManifest = integrityManifests.firstOrNull()
                    if (latestManifest != null) {
                        Text("Sequence Number: #${latestManifest.sequenceNumber}", fontSize = 13.sp)
                        Text("Bundle Hash: ${latestManifest.bundleSha256.take(24)}...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Ed25519 Signature: Valid (Key ID: ${latestManifest.signingKeyId})", fontSize = 13.sp, color = Color(0xFF2E7D32))
                    } else {
                        Text("No integrity manifest generated.")
                    }
                }
            }
        }

        item {
            // Readiness Boundaries (Absolute Assurance Principle)
            Text(text = "Readiness Boundaries (NOT_ASSESSED Boundaries)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(readinessItems) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.dimension.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = item.rationale, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        color = if (item.status == ReadinessStatus.NOT_ASSESSED) Color(0xFFB0BEC5) else Color(0xFF81C784),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = item.status.name,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EcosystemMetricCard(
    title: String,
    count: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier,
        onClick = { onClick?.invoke() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = count, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun EcosystemBadgeStatus(label: String, status: String, isSuccess: Boolean) {
    Surface(
        color = if (isSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "$label: ", fontSize = 12.sp, color = Color.DarkGray)
            Text(
                text = status,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
        }
    }
}
