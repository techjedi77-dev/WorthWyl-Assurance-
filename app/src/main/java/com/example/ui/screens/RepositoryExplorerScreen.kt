package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Repository
import com.example.data.RepositoryClassification

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepositoryExplorerScreen(
    repositories: List<Repository>,
    onUpdateClassification: (String, RepositoryClassification) -> Unit,
    onSelectRepository: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedClassificationFilter by remember { mutableStateOf<RepositoryClassification?>(null) }

    val filteredRepositories = repositories.filter { repo ->
        val matchesSearch = repo.name.contains(searchQuery, ignoreCase = true) ||
                repo.fullName.contains(searchQuery, ignoreCase = true)
        val matchesClassification = selectedClassificationFilter == null || repo.ecosystemScope == selectedClassificationFilter
        matchesSearch && matchesClassification
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(text = "Repository Explorer", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "Organization Discovery & Active Ecosystem Inventory",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search repositories...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filters row
        ScrollableTabRow(
            selectedTabIndex = if (selectedClassificationFilter == null) 0 else RepositoryClassification.entries.indexOf(selectedClassificationFilter!!) + 1,
            edgePadding = 0.dp
        ) {
            Tab(
                selected = selectedClassificationFilter == null,
                onClick = { selectedClassificationFilter = null },
                text = { Text("All (${repositories.size})") }
            )
            RepositoryClassification.entries.forEach { classification ->
                Tab(
                    selected = selectedClassificationFilter == classification,
                    onClick = { selectedClassificationFilter = classification },
                    text = { Text(classification.name.replace("_", " ")) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredRepositories) { repo ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectRepository(repo.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = repo.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Surface(
                                color = when (repo.ecosystemScope) {
                                    RepositoryClassification.ACTIVE_ECOSYSTEM -> Color(0xFFC8E6C9)
                                    RepositoryClassification.SUPPORTING_INFRA -> Color(0xFFBBDEFB)
                                    RepositoryClassification.ARCHIVED_OR_DORMANT -> Color(0xFFFFCCBC)
                                    RepositoryClassification.OUT_OF_SCOPE -> Color(0xFFE0E0E0)
                                    RepositoryClassification.UNCLASSIFIED_DISCOVERED -> Color(0xFFFFF9C4)
                                },
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = repo.ecosystemScope.name,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Visibility: ${repo.visibility} | Branch: ${repo.defaultBranch}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (repo.declaredRole != null) {
                            Text(text = "Declared Role: ${repo.declaredRole}", fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Classification change dropdown action
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Classify:", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            // Simple toggle or buttons for classification
                            RepositoryClassification.entries.forEach { classification ->
                                if (classification != repo.ecosystemScope) {
                                    TextButton(
                                        onClick = { onUpdateClassification(repo.id, classification) },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                    ) {
                                        Text(classification.name.take(4), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
