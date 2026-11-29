package com.example.data

import java.util.UUID

// Enums and Data Models for WorthWyl Ecosystem Assurance

enum class RepositoryClassification {
    UNCLASSIFIED_DISCOVERED,
    ACTIVE_ECOSYSTEM,
    SUPPORTING_INFRA,
    ARCHIVED_OR_DORMANT,
    OUT_OF_SCOPE
}

enum class AuditExecutionStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    PARTIALLY_COMPLETED,
    FAILED,
    CANCELLED
}

enum class InventoryDiscoveryStatus {
    COMPLETE,
    INCOMPLETE,
    FAILED
}

enum class CheckStatus {
    PASS,
    FAIL,
    WARN,
    BLOCKED,
    FAILED_TO_RUN,
    TIMED_OUT,
    SKIPPED_BY_PERMISSION,
    NOT_APPLICABLE
}

enum class FindingSeverity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    INFO
}

enum class ObservationState {
    DISCOVERED,
    PERSISTS,
    CHANGED,
    RESOLVED
}

enum class FindingDisposition {
    UNTRIAGED,
    CONFIRMED,
    FALSE_POSITIVE,
    INTENTIONAL_DESIGN,
    ACCEPTED_RISK
}

enum class ClaimScopeType {
    REPOSITORY,
    PRODUCT,
    ECOSYSTEM,
    INVARIANT
}

enum class DeclaredStatus {
    RECORDED,
    NOT_DECLARED
}

enum class SourceEvidenceStatus {
    LOCATED,
    PARTIAL,
    NOT_LOCATED,
    CONTRADICTED
}

enum class BehavioralValidationStatus {
    NOT_ASSESSED,
    PASSED,
    FAILED,
    BLOCKED
}

enum class IndependentVerificationStatus {
    NOT_ESTABLISHED,
    ESTABLISHED
}

enum class ReadinessDimension {
    REPO_HYGIENE,
    RUNTIME_RELIABILITY,
    CROSS_PRODUCT_INTEGRATION,
    ADVERSARIAL_SECURITY,
    PRODUCTION_READINESS,
    ENTERPRISE_INTEGRATION,
    ACQUISITION_READINESS
}

enum class ReadinessStatus {
    ASSESSED_PARTIAL,
    NOT_ASSESSED,
    BLOCKED
}

data class Organization(
    val id: String = "org-worthwyl-hue",
    val slug: String = "worthwylfoundation-hue",
    val displayName: String = "WorthWyl Foundation Hue",
    val createdAt: String = "2026-01-01T00:00:00Z"
)

data class Repository(
    val id: String = UUID.randomUUID().toString(),
    val organizationId: String = "org-worthwyl-hue",
    val githubRepoId: Long = 1001L,
    val name: String,
    val fullName: String,
    val visibility: String = "private", // private or public
    val archived: Boolean = false,
    val defaultBranch: String = "main",
    val htmlUrl: String,
    val ecosystemScope: RepositoryClassification = RepositoryClassification.UNCLASSIFIED_DISCOVERED,
    val declaredRole: String? = null,
    val firstDiscoveredAt: String = "2026-01-10T10:00:00Z",
    val lastSeenAt: String = "2026-11-29T01:00:00Z"
)

data class RepositorySnapshot(
    val id: String = UUID.randomUUID().toString(),
    val repositoryId: String,
    val auditRunId: String,
    val branch: String = "main",
    val headSha: String,
    val headCommitTimestamp: String,
    val lockfileFingerprint: String?,
    val detectedLanguages: List<String>,
    val manifestFiles: List<String>,
    val readmeTitle: String?,
    val openPrCount: Int = 0,
    val latestWorkflowStatus: String = "SUCCESS",
    val isHistorical: Boolean = false,
    val capturedAt: String = "2026-11-29T01:00:00Z"
)

data class AuditCheck(
    val id: String = UUID.randomUUID().toString(),
    val auditRunId: String,
    val repositorySnapshotId: String?,
    val checkCode: String, // e.g. INV-001, DOC-001, DEP-001, CI-001, SEC-001
    val checkName: String,
    val category: String,
    val status: CheckStatus,
    val summary: String,
    val toolName: String = "WorthWyl Deterministic Engine",
    val toolVersion: String = "1.2.0",
    val durationMs: Long = 120,
    val executedAt: String = "2026-11-29T01:00:00Z"
)

data class DependencyEdge(
    val id: String = UUID.randomUUID().toString(),
    val repositorySnapshotId: String,
    val sourceManifestPath: String,
    val ecosystem: String,
    val packageName: String,
    val versionSpec: String,
    val dependencyType: String, // runtime, dev, build, github_action, internal_repo
    val isPinned: Boolean,
    val targetRepositoryId: String?,
    val evidenceId: String?
)

data class WorkflowRunItem(
    val id: String = UUID.randomUUID().toString(),
    val repositorySnapshotId: String,
    val workflowRunId: Long,
    val workflowName: String,
    val workflowPath: String,
    val branch: String,
    val headSha: String,
    val event: String,
    val status: String,
    val conclusion: String,
    val startTime: String,
    val url: String
)

data class PullRequestItem(
    val id: String = UUID.randomUUID().toString(),
    val repositorySnapshotId: String,
    val prNumber: Int,
    val title: String,
    val state: String, // OPEN, MERGED, CLOSED
    val author: String,
    val baseBranch: String,
    val headBranch: String,
    val headSha: String,
    val draft: Boolean,
    val createdAt: String,
    val mergedAt: String?,
    val url: String
)

data class EvidenceRecord(
    val id: String = UUID.randomUUID().toString(),
    val auditRunId: String,
    val repositorySnapshotId: String?,
    val evidenceType: String,
    val repositoryName: String,
    val commitSha: String,
    val sourcePathOrEndpoint: String,
    val lineStart: Int?,
    val lineEnd: Int?,
    val contentSha256: String,
    val safeExcerpt: String,
    val isSensitive: Boolean,
    val toolName: String = "WorthWyl Static Inspector",
    val toolVersion: String = "1.2.0",
    val capturedAt: String = "2026-11-29T01:00:00Z"
)

data class FindingIdentity(
    val id: String = UUID.randomUUID().toString(),
    val stableFindingKey: String,
    val organizationId: String = "org-worthwyl-hue",
    val repositoryId: String,
    val category: String,
    val title: String,
    val isSensitive: Boolean,
    val firstSeenAt: String
)

data class FindingObservation(
    val id: String = UUID.randomUUID().toString(),
    val findingId: String,
    val auditRunId: String,
    val repositorySnapshotId: String,
    val rulesetVersionId: String = "ruleset-v1.2",
    val severity: FindingSeverity,
    val observationState: ObservationState, // DISCOVERED, PERSISTS, CHANGED, RESOLVED
    val disposition: FindingDisposition,
    val dispositionRationale: String?,
    val description: String,
    val remediationGuidance: String,
    val primaryEvidenceId: String?,
    val observedAt: String
)

data class ArchitectureClaim(
    val id: String = UUID.randomUUID().toString(),
    val organizationId: String = "org-worthwyl-hue",
    val claimKey: String,
    val statement: String,
    val scopeType: ClaimScopeType,
    val subjectRef: String,
    val createdAt: String
)

data class ClaimVerification(
    val id: String = UUID.randomUUID().toString(),
    val claimId: String,
    val auditRunId: String,
    val rulesetVersionId: String = "ruleset-v1.2",
    val declaredStatus: DeclaredStatus,
    val sourceEvidenceStatus: SourceEvidenceStatus,
    val behavioralValidationStatus: BehavioralValidationStatus = BehavioralValidationStatus.NOT_ASSESSED,
    val independentVerificationStatus: IndependentVerificationStatus = IndependentVerificationStatus.NOT_ESTABLISHED,
    val uncertaintyNotes: String?,
    val evaluatedAt: String
)

data class ReadinessAssessmentItem(
    val id: String = UUID.randomUUID().toString(),
    val auditRunId: String,
    val dimension: ReadinessDimension,
    val status: ReadinessStatus,
    val rationale: String,
    val assessedAt: String
)

data class AuditIntegrityManifest(
    val id: String = UUID.randomUUID().toString(),
    val auditRunId: String,
    val sequenceNumber: Int,
    val previousManifestHash: String,
    val canonicalAlgorithm: String = "RFC-8785-JCS",
    val repositorySnapshotHashesJson: String,
    val evidenceRecordHashesJson: String,
    val rulesetVersion: String = "1.2.0",
    val architectureManifestVersion: String = "v1",
    val auditorProvenanceHash: String,
    val bundleSha256: String,
    val signingAlgorithm: String = "Ed25519",
    val signingKeyId: String = "key-worthwyl-2026-a",
    val signatureB64: String,
    val createdAt: String,
    val auditExecutionStatus: String
)

data class AuditorProvenance(
    val id: String = UUID.randomUUID().toString(),
    val appVersion: String = "1.2.0-prod",
    val sourceRevisionSha: String = "a1b2c3d4e5f67890",
    val buildTimestamp: String = "2026-11-29T00:00:00Z",
    val rulesetVersionId: String = "ruleset-v1.2",
    val parserVersionsJson: String = "{\"python\": \"3.12\", \"javascript\": \"22.x\", \"gradle\": \"8.10\"}",
    val connectorVersion: String = "GitHub-App-v2",
    val nonSecretConfigFingerprintSha256: String = "9f8e7d6c5b4a3f2e1d0c",
    val externalAiEnabled: Boolean = false,
    val signingKeyId: String = "key-worthwyl-2026-a",
    val recordedAt: String = "2026-11-29T01:00:00Z"
)

data class AuditLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val actor: String = "admin@worthwyl.foundation",
    val action: String,
    val targetType: String,
    val targetId: String,
    val detailsJson: String,
    val createdAt: String
)

data class AuditRun(
    val id: String = UUID.randomUUID().toString(),
    val organizationId: String = "org-worthwyl-hue",
    val manifestId: String = "manifest-v1",
    val rulesetVersionId: String = "ruleset-v1.2",
    val auditorProvenanceId: String,
    val triggerType: String = "MANUAL",
    val executionStatus: AuditExecutionStatus,
    val inventoryDiscoveryStatus: InventoryDiscoveryStatus,
    val discoveredRepoCount: Int,
    val startedAt: String,
    val completedAt: String?,
    val summaryJson: String,
    val errorMessage: String? = null
)

data class ArchitectureManifest(
    val id: String = "manifest-v1",
    val organizationId: String = "org-worthwyl-hue",
    val version: String = "v1",
    val manifestJson: String,
    val createdBy: String = "Chief Architect",
    val createdAt: String = "2026-01-15T00:00:00Z",
    val isActive: Boolean = true
)
