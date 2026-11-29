package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArchitectureClaim
import com.example.data.ClaimVerification

@Composable
fun ArchitectureExplorerScreen(
    claims: List<ArchitectureClaim>,
    claimVerifications: List<ClaimVerification>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Architecture & Claims Explorer", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Three-Tier Architecture Evidence Model (Declared, Observed, Verified)",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Evidence Model Rules", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• DECLARED: What the active Architecture Manifest says should exist.", fontSize = 13.sp)
                    Text("• OBSERVED: What deterministic inspection of static content reveals.", fontSize = 13.sp)
                    Text("• VERIFIED: What passed behavioral integration testing (Default: NOT_ASSESSED in Phase 1).", fontSize = 13.sp)
                }
            }
        }

        item {
            Text(text = "Claims & Verification Ledger", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        items(claims) { claim ->
            val verification = claimVerifications.find { it.claimId == claim.id }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = claim.claimKey, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = claim.statement, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    if (verification != null) {
                        VerificationStageRow(label = "Declared Status", value = verification.declaredStatus.name, isOk = true)
                        VerificationStageRow(label = "Source Evidence", value = verification.sourceEvidenceStatus.name, isOk = verification.sourceEvidenceStatus.name == "LOCATED")
                        VerificationStageRow(label = "Behavioral Validation", value = verification.behavioralValidationStatus.name, isOk = false)
                        VerificationStageRow(label = "Independent Verification", value = verification.independentVerificationStatus.name, isOk = false)
                        if (verification.uncertaintyNotes != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Notes: ${verification.uncertaintyNotes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VerificationStageRow(label: String, value: String, isOk: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(
            color = if (isOk) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = value,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOk) Color(0xFF2E7D32) else Color(0xFFEF6C00)
            )
        }
    }
}
