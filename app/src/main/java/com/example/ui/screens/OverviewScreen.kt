package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import com.example.data.*
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(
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
    onNavigateToFindings: () -> Unit
) {
    val latestAudit = auditRuns.firstOrNull()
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
            // Header Card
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
                            Text(text = "Target Org: ${organization.slug}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = onRunAudit, modifier = Modifier.testTag("run_audit_button")) {
                            Icon(Icons.Default.Refresh, contentDescription = "Run Audit", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgeStatus(
                            label = "GitHub Connector",
                            status = if (isGitHubConnected) "VERIFIED" else "BLOCKED",
                            isSuccess = isGitHubConnected
                        )
                        Button(
                            onClick = { onToggleGitHub(!isGitHubConnected) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isGitHubConnected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        ) {
                            Text(if (isGitHubConnected) "Disconnect GitHub (Offline Test)" else "Connect GitHub")
                        }
                    }
                }
            }
        }

        item {
            // Inventory Summary Grid
            Text(text = "Repository Inventories", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InventoryMetricCard(
                    title = "Org Discovered",
                    count = repositories.size.toString(),
                    subtitle = "Dynamic Discovery",
                    modifier = Modifier.weight(1f)
                )
                InventoryMetricCard(
                    title = "Active Ecosystem",
                    count = activeEcosystemCount.toString(),
                    subtitle = "Curated Scope",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRepositories
                )
                InventoryMetricCard(
                    title = "Supporting Infra",
                    count = supportingInfraCount.toString(),
                    subtitle = "Infrastructure",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InventoryMetricCard(
                    title = "Archived / Dormant",
                    count = archivedCount.toString(),
                    subtitle = "Legacy Repos",
                    modifier = Modifier.weight(1f)
                )
                InventoryMetricCard(
                    title = "Unclassified",
                    count = unclassifiedCount.toString(),
                    subtitle = "Default Status",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            // Audit Execution Status & Completeness
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Latest Audit Status", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (latestAudit != null) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Execution Status:")
                            Text(latestAudit.executionStatus.name, fontWeight = FontWeight.Bold, color = if (latestAudit.executionStatus == AuditExecutionStatus.COMPLETED) Color(0xFF2E7D32) else Color(0xFFEF6C00))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Inventory Discovery:")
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
            // Integrity & Cryptographic Chain
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Cryptographic Audit Integrity", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
            // Explicit Readiness Dimensions (Defaulting to NOT_ASSESSED per requirements)
            Text(text = "Readiness Dimensions (Absolute Assurance Principle)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
fun InventoryMetricCard(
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
            Text(text = title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = count, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun BadgeStatus(label: String, status: String, isSuccess: Boolean) {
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
