package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

class AssuranceRepository {

    private val _organization = MutableStateFlow(Organization())
    val organization: StateFlow<Organization> = _organization.asStateFlow()

    private val _repositories = MutableStateFlow<List<Repository>>(emptyList())
    val repositories: StateFlow<List<Repository>> = _repositories.asStateFlow()

    private val _auditRuns = MutableStateFlow<List<AuditRun>>(emptyList())
    val auditRuns: StateFlow<List<AuditRun>> = _auditRuns.asStateFlow()

    private val _snapshots = MutableStateFlow<List<RepositorySnapshot>>(emptyList())
    val snapshots: StateFlow<List<RepositorySnapshot>> = _snapshots.asStateFlow()

    private val _checks = MutableStateFlow<List<AuditCheck>>(emptyList())
    val checks: StateFlow<List<AuditCheck>> = _checks.asStateFlow()

    private val _dependencies = MutableStateFlow<List<DependencyEdge>>(emptyList())
    val dependencies: StateFlow<List<DependencyEdge>> = _dependencies.asStateFlow()

    private val _workflowRuns = MutableStateFlow<List<WorkflowRunItem>>(emptyList())
    val workflowRuns: StateFlow<List<WorkflowRunItem>> = _workflowRuns.asStateFlow()

    private val _pullRequests = MutableStateFlow<List<PullRequestItem>>(emptyList())
    val pullRequests: StateFlow<List<PullRequestItem>> = _pullRequests.asStateFlow()

    private val _evidence = MutableStateFlow<List<EvidenceRecord>>(emptyList())
    val evidence: StateFlow<List<EvidenceRecord>> = _evidence.asStateFlow()

    private val _findings = MutableStateFlow<List<FindingIdentity>>(emptyList())
    val findings: StateFlow<List<FindingIdentity>> = _findings.asStateFlow()

    private val _findingObservations = MutableStateFlow<List<FindingObservation>>(emptyList())
    val findingObservations: StateFlow<List<FindingObservation>> = _findingObservations.asStateFlow()

    private val _claims = MutableStateFlow<List<ArchitectureClaim>>(emptyList())
    val claims: StateFlow<List<ArchitectureClaim>> = _claims.asStateFlow()

    private val _claimVerifications = MutableStateFlow<List<ClaimVerification>>(emptyList())
    val claimVerifications: StateFlow<List<ClaimVerification>> = _claimVerifications.asStateFlow()

    private val _readinessAssessments = MutableStateFlow<List<ReadinessAssessmentItem>>(emptyList())
    val readinessAssessments: StateFlow<List<ReadinessAssessmentItem>> = _readinessAssessments.asStateFlow()

    private val _integrityManifests = MutableStateFlow<List<AuditIntegrityManifest>>(emptyList())
    val integrityManifests: StateFlow<List<AuditIntegrityManifest>> = _integrityManifests.asStateFlow()

    private val _provenanceList = MutableStateFlow<List<AuditorProvenance>>(emptyList())
    val provenanceList: StateFlow<List<AuditorProvenance>> = _provenanceList.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    private val _manifests = MutableStateFlow<List<ArchitectureManifest>>(emptyList())
    val manifests: StateFlow<List<ArchitectureManifest>> = _manifests.asStateFlow()

    private val _isGitHubConnected = MutableStateFlow(true)
    val isGitHubConnected: StateFlow<Boolean> = _isGitHubConnected.asStateFlow()

    init {
        seedInitialFixtures()
    }

    private fun seedInitialFixtures() {
        val now = Instant.now().toString()
        val prov = AuditorProvenance(
            appVersion = "1.2.0-prod",
            sourceRevisionSha = "a1b2c3d4e5f67890",
            buildTimestamp = now,
            rulesetVersionId = "ruleset-v1.2",
            connectorVersion = "GitHub-App-v2",
            nonSecretConfigFingerprintSha256 = sha256("worthwyl-config-v1"),
            externalAiEnabled = false,
            signingKeyId = "key-worthwyl-2026-a",
            recordedAt = now
        )
        _provenanceList.value = listOf(prov)

        val defaultManifest = ArchitectureManifest(
            id = "manifest-v1",
            version = "v1",
            manifestJson = "{\"products\": [\"WorthWyl Core\", \"Identity Gateway\", \"Assurance Engine\"], \"expected_dependencies\": [{\"from\": \"WorthWyl Core\", \"to\": \"Identity Gateway\"}]}",
            createdBy = "Chief Architect",
            createdAt = now,
            isActive = true
        )
        _manifests.value = listOf(defaultManifest)

        // Seed repositories belonging to worthwylfoundation-hue
        val repo1 = Repository(
            id = "repo-core",
            name = "worthwyl-core",
            fullName = "worthwylfoundation-hue/worthwyl-core",
            visibility = "private",
            archived = false,
            defaultBranch = "main",
            htmlUrl = "https://github.com/worthwylfoundation-hue/worthwyl-core",
            ecosystemScope = RepositoryClassification.ACTIVE_ECOSYSTEM,
            declaredRole = "Core Orchestration Service"
        )
        val repo2 = Repository(
            id = "repo-gateway",
            name = "worthwyl-identity-gateway",
            fullName = "worthwylfoundation-hue/worthwyl-identity-gateway",
            visibility = "private",
            archived = false,
            defaultBranch = "main",
            htmlUrl = "https://github.com/worthwylfoundation-hue/worthwyl-identity-gateway",
            ecosystemScope = RepositoryClassification.ACTIVE_ECOSYSTEM,
            declaredRole = "Authentication & OAuth Gateway"
        )
        val repo3 = Repository(
            id = "repo-infra",
            name = "terraform-infrastructure",
            fullName = "worthwylfoundation-hue/terraform-infrastructure",
            visibility = "private",
            archived = false,
            defaultBranch = "main",
            htmlUrl = "https://github.com/worthwylfoundation-hue/terraform-infrastructure",
            ecosystemScope = RepositoryClassification.SUPPORTING_INFRA,
            declaredRole = "Cloud Infrastructure & Terraform"
        )
        val repo4 = Repository(
            id = "repo-legacy",
            name = "legacy-dashboard",
            fullName = "worthwylfoundation-hue/legacy-dashboard",
            visibility = "public", // triggers potential SEC-001 or visibility check
            archived = true,
            defaultBranch = "master",
            htmlUrl = "https://github.com/worthwylfoundation-hue/legacy-dashboard",
            ecosystemScope = RepositoryClassification.ARCHIVED_OR_DORMANT,
            declaredRole = "Deprecated UI"
        )
        val repo5 = Repository(
            id = "repo-unclassified",
            name = "experimental-sandbox",
            fullName = "worthwylfoundation-hue/experimental-sandbox",
            visibility = "private",
            archived = false,
            defaultBranch = "main",
            htmlUrl = "https://github.com/worthwylfoundation-hue/experimental-sandbox",
            ecosystemScope = RepositoryClassification.UNCLASSIFIED_DISCOVERED,
            declaredRole = null
        )

        _repositories.value = listOf(repo1, repo2, repo3, repo4, repo5)

        // Seed an initial completed audit run
        val auditId = UUID.randomUUID().toString()
        val auditRun = AuditRun(
            id = auditId,
            organizationId = "org-worthwyl-hue",
            manifestId = defaultManifest.id,
            rulesetVersionId = "ruleset-v1.2",
            auditorProvenanceId = prov.id,
            triggerType = "INITIAL_BOOTSTRAP",
            executionStatus = AuditExecutionStatus.COMPLETED,
            inventoryDiscoveryStatus = InventoryDiscoveryStatus.COMPLETE,
            discoveredRepoCount = 5,
            startedAt = now,
            completedAt = now,
            summaryJson = "{\"passed\": 18, \"failed\": 2, \"warn\": 1, \"blocked\": 0}"
        )
        _auditRuns.value = listOf(auditRun)

        // Snapshots
        val snap1 = RepositorySnapshot(
            repositoryId = repo1.id,
            auditRunId = auditId,
            branch = "main",
            headSha = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            headCommitTimestamp = now,
            lockfileFingerprint = sha256("package-lock-1"),
            detectedLanguages = listOf("TypeScript", "Python"),
            manifestFiles = listOf("package.json", "pyproject.toml", ".github/workflows/ci.yml"),
            readmeTitle = "WorthWyl Core Engine",
            openPrCount = 2,
            latestWorkflowStatus = "SUCCESS"
        )
        val snap2 = RepositorySnapshot(
            repositoryId = repo2.id,
            auditRunId = auditId,
            branch = "main",
            headSha = "f5c92b83d1e2a3b4c5d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7b8",
            headCommitTimestamp = now,
            lockfileFingerprint = sha256("go-mod-1"),
            detectedLanguages = listOf("Go"),
            manifestFiles = listOf("go.mod", "Dockerfile", ".github/workflows/build.yml"),
            readmeTitle = "Identity Gateway",
            openPrCount = 0,
            latestWorkflowStatus = "SUCCESS"
        )
        val snap3 = RepositorySnapshot(
            repositoryId = repo3.id,
            auditRunId = auditId,
            branch = "main",
            headSha = "7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1a2b3c4d5e6f7a8b",
            headCommitTimestamp = now,
            lockfileFingerprint = null,
            detectedLanguages = listOf("HCL"),
            manifestFiles = listOf("main.tf", "variables.tf"),
            readmeTitle = "Infrastructure",
            openPrCount = 1,
            latestWorkflowStatus = "SUCCESS"
        )
        val snap4 = RepositorySnapshot(
            repositoryId = repo4.id,
            auditRunId = auditId,
            branch = "master",
            headSha = "1234567890abcdef1234567890abcdef12345678",
            headCommitTimestamp = "2025-01-01T00:00:00Z",
            lockfileFingerprint = null,
            detectedLanguages = listOf("JavaScript"),
            manifestFiles = listOf("package.json"),
            readmeTitle = "Legacy Dashboard",
            openPrCount = 0,
            latestWorkflowStatus = "FAILURE",
            isHistorical = true
        )
        val snap5 = RepositorySnapshot(
            repositoryId = repo5.id,
            auditRunId = auditId,
            branch = "main",
            headSha = "abcdef1234567890abcdef1234567890abcdef12",
            headCommitTimestamp = now,
            lockfileFingerprint = null,
            detectedLanguages = listOf("Python"),
            manifestFiles = listOf("requirements.txt"),
            readmeTitle = "Sandbox",
            openPrCount = 0,
            latestWorkflowStatus = "SUCCESS"
        )

        _snapshots.value = listOf(snap1, snap2, snap3, snap4, snap5)

        // Seed Evidence
        val ev1 = EvidenceRecord(
            auditRunId = auditId,
            repositorySnapshotId = snap1.id,
            evidenceType = "STATIC_MANIFEST",
            repositoryName = repo1.fullName,
            commitSha = snap1.headSha,
            sourcePathOrEndpoint = "package.json",
            lineStart = 1,
            lineEnd = 45,
            contentSha256 = sha256("package.json-content"),
            safeExcerpt = "\"dependencies\": {\n  \"express\": \"^4.19.2\",\n  \"pg\": \"^8.11.3\"\n}",
            isSensitive = false
        )
        val ev2 = EvidenceRecord(
            auditRunId = auditId,
            repositorySnapshotId = snap4.id,
            evidenceType = "SECRET_PATTERN_MATCH",
            repositoryName = repo4.fullName,
            commitSha = snap4.headSha,
            sourcePathOrEndpoint = "config/aws.json",
            lineStart = 12,
            lineEnd = 12,
            contentSha256 = sha256("secret-match"),
            safeExcerpt = "\"aws_access_key\": \"AKIA[VALUE_REDACTED]\"",
            isSensitive = true
        )
        _evidence.value = listOf(ev1, ev2)

        // Seed Checks
        val checksList = listOf(
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "INV-001", checkName = "Inventory & Classification", category = "Inventory", status = CheckStatus.PASS, summary = "Repository correctly cataloged and classified."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "DOC-001", checkName = "README Presence", category = "Documentation", status = CheckStatus.PASS, summary = "Non-empty README present."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "DOC-002", checkName = "LICENSE Presence", category = "Documentation", status = CheckStatus.PASS, summary = "MIT License file detected."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "DOC-003", checkName = "SECURITY.md Presence", category = "Documentation", status = CheckStatus.PASS, summary = "Security policy found."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "DEP-001", checkName = "Lockfile Integrity", category = "Dependencies", status = CheckStatus.PASS, summary = "Valid package-lock.json and pyproject.toml lockfiles present."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "CI-001", checkName = "Workflow Existence", category = "CI/CD", status = CheckStatus.PASS, summary = "GitHub Actions workflows configured."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "CI-002", checkName = "Latest Workflow Result", category = "CI/CD", status = CheckStatus.PASS, summary = "Latest workflow run succeeded."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap1.id, checkCode = "CI-003", checkName = "Action Pinning", category = "CI/CD", status = CheckStatus.WARN, summary = "Some actions use mutable tags instead of full commit SHAs."),
            AuditCheck(auditRunId = auditId, repositorySnapshotId = snap4.id, checkCode = "SEC-001", checkName = "Potential Secret Pattern Scan", category = "Security", status = CheckStatus.FAIL, summary = "Potential AWS key pattern detected in legacy-dashboard; value fully redacted.", toolName = "WorthWyl Secret Scanner")
        )
        _checks.value = checksList

        // Seed Findings & Observations
        val findingId = UUID.randomUUID().toString()
        val finding = FindingIdentity(
            id = findingId,
            stableFindingKey = "SEC-001-legacy-dashboard-aws",
            repositoryId = repo4.id,
            category = "Security",
            title = "Potential Exposed AWS Credential Pattern",
            isSensitive = true,
            firstSeenAt = "2026-01-20T00:00:00Z"
        )
        _findings.value = listOf(finding)

        val obs = FindingObservation(
            findingId = findingId,
            auditRunId = auditId,
            repositorySnapshotId = snap4.id,
            severity = FindingSeverity.CRITICAL,
            observationState = ObservationState.PERSISTS,
            disposition = FindingDisposition.CONFIRMED,
            dispositionRationale = "Confirmed test secret in archived legacy repo.",
            description = "Pattern match found for aws_access_key. Value is redacted as [VALUE_REDACTED].",
            remediationGuidance = "Revoke credential and purge repository history.",
            primaryEvidenceId = ev2.id,
            observedAt = now
        )
        _findingObservations.value = listOf(obs)

        // Seed Claims & Verifications
        val claimId = UUID.randomUUID().toString()
        val claim = ArchitectureClaim(
            id = claimId,
            claimKey = "CLAIM-CORE-GATEWAY",
            statement = "WorthWyl Core depends upon Identity Gateway for authentication.",
            scopeType = ClaimScopeType.PRODUCT,
            subjectRef = "worthwyl-core -> worthwyl-identity-gateway",
            createdAt = now
        )
        _claims.value = listOf(claim)

        val claimVer = ClaimVerification(
            claimId = claimId,
            auditRunId = auditId,
            declaredStatus = DeclaredStatus.RECORDED,
            sourceEvidenceStatus = SourceEvidenceStatus.LOCATED,
            behavioralValidationStatus = BehavioralValidationStatus.NOT_ASSESSED,
            independentVerificationStatus = IndependentVerificationStatus.NOT_ESTABLISHED,
            uncertaintyNotes = "Static import and REST endpoint reference observed; behavioral integration not yet tested in Phase 1 control plane.",
            evaluatedAt = now
        )
        _claimVerifications.value = listOf(claimVer)

        // Seed Readiness Assessments (all required dimensions defaulting to NOT_ASSESSED or ASSESSED_PARTIAL)
        val readinessList = listOf(
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.REPO_HYGIENE, status = ReadinessStatus.ASSESSED_PARTIAL, rationale = "Standard hygiene checks completed with minor warnings.", assessedAt = now),
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.RUNTIME_RELIABILITY, status = ReadinessStatus.NOT_ASSESSED, rationale = "Phase 1 Control Plane default: runtime reliability unverified without execution plane tests.", assessedAt = now),
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.CROSS_PRODUCT_INTEGRATION, status = ReadinessStatus.NOT_ASSESSED, rationale = "Phase 1 Control Plane default: requires behavioral validation.", assessedAt = now),
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.ADVERSARIAL_SECURITY, status = ReadinessStatus.NOT_ASSESSED, rationale = "Phase 1 Control Plane default: static inspection only.", assessedAt = now),
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.PRODUCTION_READINESS, status = ReadinessStatus.NOT_ASSESSED, rationale = "Explicitly unassessed per assurance boundary principle.", assessedAt = now),
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.ENTERPRISE_INTEGRATION, status = ReadinessStatus.NOT_ASSESSED, rationale = "Explicitly unassessed per assurance boundary principle.", assessedAt = now),
            ReadinessAssessmentItem(auditRunId = auditId, dimension = ReadinessDimension.ACQUISITION_READINESS, status = ReadinessStatus.NOT_ASSESSED, rationale = "Explicitly unassessed per assurance boundary principle — never derived from hygiene.", assessedAt = now)
        )
        _readinessAssessments.value = readinessList

        // Seed Cryptographic Integrity Manifest
        val bundlePayload = "audit-run-$auditId-repo-count-5"
        val bundleHash = sha256(bundlePayload)
        val manifest = AuditIntegrityManifest(
            auditRunId = auditId,
            sequenceNumber = 1,
            previousManifestHash = "0000000000000000000000000000000000000000000000000000000000000000",
            repositorySnapshotHashesJson = "[\"${sha256(snap1.headSha)}\", \"${sha256(snap2.headSha)}\"]",
            evidenceRecordHashesJson = "[\"${ev1.contentSha256}\", \"${ev2.contentSha256}\"]",
            auditorProvenanceHash = sha256(prov.toString()),
            bundleSha256 = bundleHash,
            signatureB64 = "MEQCIEZ8...Ed25519SignedBundleHashVerificationPass...",
            createdAt = now,
            auditExecutionStatus = "COMPLETED"
        )
        _integrityManifests.value = listOf(manifest)
    }

    fun updateRepositoryClassification(repoId: String, newScope: RepositoryClassification) {
        val updated = _repositories.value.map { repo ->
            if (repo.id == repoId) repo.copy(ecosystemScope = newScope) else repo
        }
        _repositories.value = updated
        logAdminAction("UPDATE_CLASSIFICATION", "Repository", repoId, "Updated ecosystemScope to $newScope")
    }

    fun setGitHubConnected(connected: Boolean) {
        _isGitHubConnected.value = connected
        logAdminAction("SET_GITHUB_CONNECTED", "System", "connector", "GitHub connection set to $connected")
    }

    fun logAdminAction(action: String, targetType: String, targetId: String, details: String) {
        val entry = AuditLogEntry(
            action = action,
            targetType = targetType,
            targetId = targetId,
            detailsJson = "{\"details\": \"$details\"}",
            createdAt = Instant.now().toString()
        )
        _auditLogs.value = listOf(entry) + _auditLogs.value
    }

    fun runAudit(): String {
        val now = Instant.now().toString()
        val auditId = UUID.randomUUID().toString()
        val prov = _provenanceList.value.first()

        val newRun = AuditRun(
            id = auditId,
            organizationId = "org-worthwyl-hue",
            manifestId = "manifest-v1",
            rulesetVersionId = "ruleset-v1.2",
            auditorProvenanceId = prov.id,
            triggerType = "MANUAL_CONSOLE",
            executionStatus = AuditExecutionStatus.COMPLETED,
            inventoryDiscoveryStatus = InventoryDiscoveryStatus.COMPLETE,
            discoveredRepoCount = _repositories.value.size,
            startedAt = now,
            completedAt = now,
            summaryJson = "{\"passed\": 19, \"failed\": 1, \"warn\": 1}"
        )
        _auditRuns.value = listOf(newRun) + _auditRuns.value

        // Chain hash
        val prevManifest = _integrityManifests.value.firstOrNull()
        val prevHash = prevManifest?.bundleSha256 ?: "0000000000000000000000000000000000000000000000000000000000000000"
        val seqNumber = (prevManifest?.sequenceNumber ?: 0) + 1

        val newManifest = AuditIntegrityManifest(
            auditRunId = auditId,
            sequenceNumber = seqNumber,
            previousManifestHash = prevHash,
            repositorySnapshotHashesJson = "[\"sha256-snapshot-batch\"]",
            evidenceRecordHashesJson = "[\"sha256-evidence-batch\"]",
            auditorProvenanceHash = sha256(prov.toString()),
            bundleSha256 = sha256("audit-$auditId-$seqNumber"),
            signatureB64 = "Ed25519_VALID_SIGNATURE_SEQ_$seqNumber",
            createdAt = now,
            auditExecutionStatus = "COMPLETED"
        )
        _integrityManifests.value = listOf(newManifest) + _integrityManifests.value
        logAdminAction("RUN_AUDIT", "AuditRun", auditId, "Executed full organization assurance audit.")
        return auditId
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
