package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AssuranceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AssuranceAppRoot()
            }
        }
    }
}

@Composable
fun AssuranceAppRoot() {
    val viewModel: AssuranceViewModel = viewModel()
    val navController = rememberNavController()

    val organization by viewModel.organization.collectAsState()
    val repositories by viewModel.repositories.collectAsState()
    val auditRuns by viewModel.auditRuns.collectAsState()
    val checks by viewModel.checks.collectAsState()
    val snapshots by viewModel.snapshots.collectAsState()
    val evidenceList by viewModel.evidence.collectAsState()
    val findings by viewModel.findings.collectAsState()
    val findingObservations by viewModel.findingObservations.collectAsState()
    val claims by viewModel.claims.collectAsState()
    val claimVerifications by viewModel.claimVerifications.collectAsState()
    val readinessItems by viewModel.readinessAssessments.collectAsState()
    val integrityManifests by viewModel.integrityManifests.collectAsState()
    val provenanceList by viewModel.provenanceList.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val manifests by viewModel.manifests.collectAsState()
    val isGitHubConnected by viewModel.isGitHubConnected.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "overview"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!currentRoute.startsWith("repo_detail/") && currentRoute != "audit_report" && currentRoute != "audit_detail" && currentRoute != "readiness_upgrade") {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Overview") },
                        label = { Text("Overview") },
                        selected = currentRoute == "overview",
                        onClick = { navController.navigate("overview") { popUpTo("overview") } }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Folder, contentDescription = "Repos") },
                        label = { Text("Repos") },
                        selected = currentRoute == "repos",
                        onClick = { navController.navigate("repos") { popUpTo("overview") } }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.History, contentDescription = "Audits") },
                        label = { Text("Audits") },
                        selected = currentRoute == "audit_detail",
                        onClick = { navController.navigate("audit_detail") { popUpTo("overview") } }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Warning, contentDescription = "Findings") },
                        label = { Text("Findings") },
                        selected = currentRoute == "findings",
                        onClick = { navController.navigate("findings") { popUpTo("overview") } }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Verified, contentDescription = "Tests") },
                        label = { Text("Tests") },
                        selected = currentRoute == "acceptance_tests",
                        onClick = { navController.navigate("acceptance_tests") { popUpTo("overview") } }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "overview",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("overview") {
                EcosystemOverviewScreen(
                    organization = organization,
                    repositories = repositories,
                    auditRuns = auditRuns,
                    checks = checks,
                    readinessItems = readinessItems,
                    integrityManifests = integrityManifests,
                    isGitHubConnected = isGitHubConnected,
                    onRunAudit = { viewModel.runNewAudit() },
                    onToggleGitHub = { connected -> viewModel.setGitHubConnected(connected) },
                    onNavigateToRepositories = { navController.navigate("repos") },
                    onNavigateToFindings = { navController.navigate("findings") },
                    onNavigateToAuditReport = { navController.navigate("audit_report") },
                    onNavigateToReadiness = { navController.navigate("readiness_upgrade") }
                )
            }
            composable("audit_report") {
                AuditReportExportScreen(
                    organization = organization,
                    repositories = repositories,
                    auditRuns = auditRuns,
                    checks = checks,
                    integrityManifests = integrityManifests,
                    provenanceList = provenanceList,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("audit_detail") {
                AuditDetailScreen(
                    auditRuns = auditRuns,
                    checks = checks,
                    findingObservations = findingObservations,
                    findings = findings,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("readiness_upgrade") {
                ReadinessUpgradeScreen(
                    readinessItems = readinessItems,
                    findings = findings,
                    findingObservations = findingObservations,
                    onUpgradeReadiness = { dimension -> viewModel.upgradeReadiness(dimension) },
                    onResolveAllFindings = { viewModel.resolveAllFindings() },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("repos") {
                RepositoryExplorerScreen(
                    repositories = repositories,
                    onUpdateClassification = { repoId, classification ->
                        viewModel.updateClassification(repoId, classification)
                    },
                    onSelectRepository = { repoId ->
                        navController.navigate("repo_detail/$repoId")
                    }
                )
            }
            composable(
                route = "repo_detail/{repoId}",
                arguments = listOf(navArgument("repoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val repoId = backStackEntry.arguments?.getString("repoId") ?: ""
                RepositoryDetailScreen(
                    repositoryId = repoId,
                    repositories = repositories,
                    snapshots = snapshots,
                    evidenceList = evidenceList,
                    findings = findings,
                    findingObservations = findingObservations,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("architecture") {
                ArchitectureExplorerScreen(
                    claims = claims,
                    claimVerifications = claimVerifications
                )
            }
            composable("findings") {
                FindingsCenterScreen(
                    findings = findings,
                    findingObservations = findingObservations
                )
            }
            composable("diagnostics") {
                DiagnosticsScreen(
                    manifests = manifests,
                    isGitHubConnected = isGitHubConnected
                )
            }
            composable("self_assurance") {
                SelfAssuranceScreen(
                    provenanceList = provenanceList,
                    auditLogs = auditLogs
                )
            }
            composable("acceptance_tests") {
                AcceptanceTestsScreen()
            }
        }
    }
}
