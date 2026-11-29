package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.AssuranceRepository
import com.example.data.RepositoryClassification
import kotlinx.coroutines.flow.StateFlow

class AssuranceViewModel : ViewModel() {
    private val repository = AssuranceRepository()

    val organization = repository.organization
    val repositories = repository.repositories
    val auditRuns = repository.auditRuns
    val snapshots = repository.snapshots
    val checks = repository.checks
    val dependencies = repository.dependencies
    val workflowRuns = repository.workflowRuns
    val pullRequests = repository.pullRequests
    val evidence = repository.evidence
    val findings = repository.findings
    val findingObservations = repository.findingObservations
    val claims = repository.claims
    val claimVerifications = repository.claimVerifications
    val readinessAssessments = repository.readinessAssessments
    val integrityManifests = repository.integrityManifests
    val provenanceList = repository.provenanceList
    val auditLogs = repository.auditLogs
    val manifests = repository.manifests
    val isGitHubConnected = repository.isGitHubConnected

    fun updateClassification(repoId: String, newScope: RepositoryClassification) {
        repository.updateRepositoryClassification(repoId, newScope)
    }

    fun setGitHubConnected(connected: Boolean) {
        repository.setGitHubConnected(connected)
    }

    fun runNewAudit(): String {
        return repository.runAudit()
    }

    fun resolveAllFindings() {
        repository.resolveAllFindings()
    }

    fun upgradeReadiness(dimension: com.example.data.ReadinessDimension) {
        repository.upgradeReadiness(dimension)
    }
}
