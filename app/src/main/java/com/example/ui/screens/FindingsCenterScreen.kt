package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FindingIdentity
import com.example.data.FindingObservation

@Composable
fun FindingsCenterScreen(
    findings: List<FindingIdentity>,
    findingObservations: List<FindingObservation>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Findings Center", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Immutable Findings & Historical Observations (Secret Detection SEC-001 Redaction enforced)",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(findingObservations) { obs ->
            val finding = findings.find { it.id == obs.findingId }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = finding?.title ?: "Finding",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Surface(
                            color = when (obs.severity) {
                                com.example.data.FindingSeverity.CRITICAL -> Color(0xFFFFCDD2)
                                com.example.data.FindingSeverity.HIGH -> Color(0xFFFFE0B2)
                                else -> Color(0xFFFFF9C4)
                            },
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = obs.severity.name,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = obs.description, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Disposition: ${obs.disposition.name} | State: ${obs.observationState.name}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Text(text = "Remediation: ${obs.remediationGuidance}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
