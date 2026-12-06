package com.aedev.treep.partner

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aedev.treep.core.designsystem.TreepIcons
import com.aedev.treep.core.designsystem.TreepTextField
import com.aedev.treep.core.designsystem.TreepTheme
import com.aedev.treep.core.identity.R as IdentityR
import com.aedev.treep.core.identity.auth.GoogleCredentialManager
import com.aedev.treep.core.identity.auth.IdentityErrorMapper
import com.aedev.treep.core.identity.auth.UnavailableIdentityAuthRepository
import com.aedev.treep.core.identity.data.IdentityProfileRepository
import com.aedev.treep.core.identity.domain.IdentityUseCases
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.model.NotificationPreferences
import com.aedev.treep.core.identity.model.PartnerType
import com.aedev.treep.core.identity.model.PolicyDocuments
import com.aedev.treep.core.identity.model.SignedInUser
import com.aedev.treep.core.identity.model.UserProfile
import com.aedev.treep.core.identity.model.VerificationStatus
import com.aedev.treep.core.identity.model.VerificationSummary
import com.aedev.treep.core.identity.session.IdentityAppMode
import com.aedev.treep.core.identity.session.IdentitySessionManager
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.AccountSettingsScreen
import com.aedev.treep.core.identity.ui.AccountTypeSelection
import com.aedev.treep.core.identity.ui.AssignedDriverInvitationScreen
import com.aedev.treep.core.identity.ui.InviteAssignedDriverScreen
import com.aedev.treep.core.identity.ui.PartnerOnboardingScreen
import com.aedev.treep.core.identity.ui.VerificationStatusScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

private object PartnerPreviewFixtures {
    val profile = UserProfile.previewSample(
        uid = "preview-partner",
        displayName = "Maria Santos",
        email = "maria@operator.test",
        phoneNumber = "+639181234567",
    )

    val populatedSummary = OperationsSummary(
        vehicles = 4,
        drivers = 6,
        routes = 3,
        scheduled = 12,
        published = 8,
        bookings = 47,
        available = 65,
        hasTurnaround = true,
    )

    val emptySummary = OperationsSummary(
        vehicles = 0,
        drivers = 0,
        routes = 0,
        scheduled = 0,
        published = 0,
        bookings = 0,
        available = 0,
        hasTurnaround = false,
    )

    val localities = listOf(
        Locality("loc-1", "Sablayan"),
        Locality("loc-2", "Santa Cruz"),
        Locality("loc-3", "Mamburao"),
        Locality("loc-4", "Abra de Ilog"),
        Locality("loc-5", "San Jose"),
    )

    val sampleRoutes = listOf(
        Route(
            id = "route-1",
            name = "Sablayan – Santa Cruz – Mamburao",
            stops = listOf(
                Stop(localities[0], "Sablayan Terminal"),
                Stop(localities[1], "Santa Cruz Crossing"),
                Stop(localities[2], "Mamburao Plaza"),
            ),
            fares = listOf(
                Fare(0, 1, 15000),
                Fare(1, 2, 10000),
                Fare(0, 2, 25000),
            ),
            active = true,
            revision = 2,
        ),
        Route(
            id = "route-2",
            name = "Mamburao – Abra de Ilog Express",
            stops = listOf(
                Stop(localities[2], "Mamburao Plaza"),
                Stop(localities[3], "Abra de Ilog Port"),
            ),
            fares = listOf(Fare(0, 1, 12550)),
            active = false,
            revision = 1,
        ),
    )

    val tripOptions = listOf(
        TripOption(
            id = "route-1",
            label = "Sablayan – Santa Cruz – Mamburao",
            revision = 2,
            stops = listOf("Sablayan Terminal", "Santa Cruz Crossing", "Mamburao Plaza"),
            fareLabels = listOf(
                "Sablayan Terminal → Santa Cruz Crossing · PHP 150.00",
                "Santa Cruz Crossing → Mamburao Plaza · PHP 100.00",
                "Sablayan Terminal → Mamburao Plaza · PHP 250.00",
            ),
        ),
        TripOption(
            id = "route-2",
            label = "Mamburao – Abra de Ilog Express",
            revision = 1,
            stops = listOf("Mamburao Plaza", "Abra de Ilog Port"),
            fareLabels = listOf("Mamburao Plaza → Abra de Ilog Port · PHP 125.50"),
        ),
    )

    val assignmentOptions = listOf(
        TripOption(id = "asgn-1", label = "Juan Dela Cruz · ABC 1234"),
        TripOption(id = "asgn-2", label = "Elena Reyes · XYZ 5678"),
    )

    val trips = listOf(
        TripRow(
            id = "trip-1",
            routeId = "route-1",
            routeName = "Sablayan – Santa Cruz – Mamburao",
            routeRevision = 2,
            assignmentId = "asgn-1",
            driver = "Juan Dela Cruz",
            plate = "ABC 1234",
            departure = requireNotNull(parseTripTime("2026-12-10 06:30")),
            arrival = requireNotNull(parseTripTime("2026-12-10 09:00")),
            cutoff = requireNotNull(parseTripTime("2026-12-10 06:00")),
            capacity = 14,
            status = "PUBLISHED",
            revision = 2,
        ),
        TripRow(
            id = "trip-2",
            routeId = "route-1",
            routeName = "Sablayan – Santa Cruz – Mamburao",
            routeRevision = 2,
            assignmentId = "asgn-2",
            driver = "Elena Reyes",
            plate = "XYZ 5678",
            departure = requireNotNull(parseTripTime("2026-12-10 13:00")),
            arrival = requireNotNull(parseTripTime("2026-12-10 15:30")),
            cutoff = requireNotNull(parseTripTime("2026-12-10 12:30")),
            capacity = 12,
            status = "DRAFT",
            revision = 1,
        ),
    )

    val vehicles = listOf(
        Vehicle(plate = "ABC 1234", label = "Toyota Hiace Commuter", seats = 14, revision = 2, active = true),
        Vehicle(plate = "XYZ 5678", label = "Nissan NV350 Urvan", seats = 12, revision = 1, active = false),
    )

    val drivers = listOf(
        Driver(uid = "drv-1", name = "Juan Dela Cruz", isMember = true, active = true, eligible = true, revision = 2),
        Driver(uid = "drv-2", name = "Elena Reyes", isMember = true, active = false, eligible = false, revision = 1),
        Driver(uid = "drv-3", name = "Carlos Mendoza", isMember = false, active = false, eligible = false, revision = 3),
    )

    val assignments = AssignmentPage(
        rows = listOf(
            Assignment(id = "asgn-1", driver = "Juan Dela Cruz", plate = "ABC 1234", revision = 1, active = true),
            Assignment(id = "asgn-2", driver = "Elena Reyes", plate = "XYZ 5678", revision = 2, active = false),
        ),
    )

    val manualBookingPage = ManualBookingPage(
        name = "Sablayan – Santa Cruz – Mamburao",
        available = 9,
        capacity = 14,
        editable = true,
        fares = listOf(
            ManualFare(0, 1, "Sablayan Terminal", "Santa Cruz Crossing", 15000),
            ManualFare(0, 2, "Sablayan Terminal", "Mamburao Plaza", 25000),
        ),
        bookings = listOf(
            ManualBooking(
                id = "mb-1",
                revision = 1,
                name = "Ana Bautista",
                contact = "09171234567",
                pickup = "Sablayan Public Market",
                dropoff = "Mamburao Capitol",
                from = 0,
                to = 2,
                seats = "3",
                totalFare = 75000,
                cancelled = false,
            ),
            ManualBooking(
                id = "mb-2",
                revision = 2,
                name = "Marco Villanueva",
                contact = "09189876543",
                pickup = "Sablayan Terminal",
                dropoff = "Santa Cruz Crossing",
                from = 0,
                to = 1,
                seats = "2",
                totalFare = 30000,
                cancelled = true,
            ),
        ),
        next = null,
    )

    val manifest = Manifest(
        name = "Sablayan – Santa Cruz – Mamburao",
        driver = "Juan Dela Cruz",
        plate = "ABC 1234",
        departure = requireNotNull(parseTripTime("2026-12-10 06:30")),
        booked = 5,
        available = 9,
        passengers = listOf(
            ManifestPassenger("p-1", "Ana Bautista", 3, "Sablayan Public Market", "Mamburao Capitol", false),
            ManifestPassenger("p-2", "Jose Rizalino", 2, "Sablayan Terminal", "Santa Cruz Crossing", false),
            ManifestPassenger("p-3", "Marco Villanueva", 2, "Sablayan Terminal", "Santa Cruz Crossing", true),
        ),
        next = null,
    )

    fun previewIdentityViewModel(context: Context): IdentityViewModel {
        val authRepo = UnavailableIdentityAuthRepository()
        val profileRepo = object : IdentityProfileRepository {
            override suspend fun ensureProfile(user: SignedInUser) = Unit
            override suspend fun getPolicyDocuments() = PolicyDocuments("v1", "v1", "Terms", "", "Privacy", "")
            override fun observeProfile(uid: String): Flow<UserProfile?> = flowOf(profile)
            override fun observeLatestVerification(uid: String): Flow<VerificationSummary?> = flowOf(null)
            override suspend fun updateProfile(displayName: String, preferredLanguage: String) = Unit
            override suspend fun acceptPolicies(termsVersion: String, privacyVersion: String) = Unit
            override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) = Unit
            override suspend fun requestAccountDeletion() = Unit
            override suspend fun uploadProfilePhoto(uri: android.net.Uri, onProgress: (Int) -> Unit) = Unit
            override suspend fun uploadVerificationDocument(uri: android.net.Uri, requestId: String, category: String, onProgress: (Int) -> Unit) = Unit
            override suspend fun invoke(functionName: String, payload: Map<String, Any?>): Map<String, Any?> = emptyMap()
        }
        val sessionManager = IdentitySessionManager(false, IdentityErrorMapper, authRepo, profileRepo, IdentityAppMode.PARTNER)
        val useCases = IdentityUseCases(authRepo, GoogleCredentialManager(context, authRepo), profileRepo)
        return IdentityViewModel(sessionManager, useCases)
    }
}

@Preview(name = "01 Dashboard Populated - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(name = "01 Dashboard Populated - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, widthDp = 390, heightDp = 844)
@Preview(name = "01 Dashboard Populated - Large Font", fontScale = 1.3f, showBackground = true, widthDp = 390, heightDp = 844)
@Preview(name = "01 Dashboard Populated - Filipino", locale = "fil", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDashboardPopulated() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            operationsSummary = {
                PartnerOperationsSummaryContent(
                    summary = PartnerPreviewFixtures.populatedSummary,
                    loading = false,
                    error = false,
                    onRefresh = {},
                )
            },
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
        )
    }
}

@Preview(name = "02 Dashboard Loading", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDashboardLoading() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            operationsSummary = {
                PartnerOperationsSummaryContent(summary = null, loading = true, error = false, onRefresh = {})
            },
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
        )
    }
}

@Preview(name = "03 Dashboard Empty Setup", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDashboardEmptySetup() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            operationsSummary = {
                PartnerOperationsSummaryContent(
                    summary = PartnerPreviewFixtures.emptySummary,
                    loading = false,
                    error = false,
                    onRefresh = {},
                    onVehicles = {},
                    onDrivers = {},
                    onRoutes = {},
                )
            },
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
        )
    }
}

@Preview(name = "04 Dashboard Refresh Error", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDashboardRefreshError() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            operationsSummary = {
                PartnerOperationsSummaryContent(
                    summary = PartnerPreviewFixtures.populatedSummary,
                    loading = false,
                    error = true,
                    onRefresh = {},
                )
            },
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
        )
    }
}

@Preview(name = "05 Manage Tab", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewManageTab() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
            initialTab = PartnerTabs.MANAGE,
        )
    }
}

@Preview(name = "06 Trips List", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewTripsList() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            tripsContent = { _ ->
                TripManagementContent(
                    trips = PartnerPreviewFixtures.trips,
                    routes = PartnerPreviewFixtures.tripOptions,
                    assignments = PartnerPreviewFixtures.assignmentOptions,
                    nextTrip = null,
                    nextRoute = null,
                    nextAssignment = null,
                    draft = null,
                    step = 0,
                    routeQuery = "",
                    confirmDiscard = false,
                    cancelling = null,
                    cancelReason = "",
                    loading = false,
                    error = false,
                    saved = false,
                    canManage = true,
                    embedded = true,
                    onBack = {},
                    onRefreshTrips = {},
                    onLoadMoreTrips = {},
                    onOpenDraft = {},
                    onDraftChange = {},
                    onStepChange = {},
                    onRouteQueryChange = {},
                    onDismissDiscard = {},
                    onConfirmDiscard = {},
                    onRequestCancel = {},
                    onDismissCancel = {},
                    onCancelReasonChange = {},
                    onConfirmCancel = {},
                    onPublishTrip = {},
                    onSaveDraft = { _, _, _, _, _ -> },
                    onRefreshResources = {},
                    onLoadMoreRoutes = {},
                    onLoadMoreAssignments = {},
                    onManifest = {},
                    onBookings = {},
                    onManageRoutes = {},
                    onManageAssignments = {},
                )
            },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
            initialTab = PartnerTabs.TRIPS,
        )
    }
}

@Preview(name = "07 Trip Draft Step 1", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewTripDraftStep1() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            tripsContent = { _ ->
                TripManagementContent(
                    trips = PartnerPreviewFixtures.trips,
                    routes = PartnerPreviewFixtures.tripOptions,
                    assignments = PartnerPreviewFixtures.assignmentOptions,
                    nextTrip = null,
                    nextRoute = null,
                    nextAssignment = null,
                    draft = TripDraft(routeId = "route-1", routeRevision = 2, assignmentId = "asgn-1"),
                    step = 0,
                    routeQuery = "",
                    confirmDiscard = false,
                    cancelling = null,
                    cancelReason = "",
                    loading = false,
                    error = false,
                    saved = false,
                    canManage = true,
                    embedded = true,
                    onBack = {},
                    onRefreshTrips = {},
                    onLoadMoreTrips = {},
                    onOpenDraft = {},
                    onDraftChange = {},
                    onStepChange = {},
                    onRouteQueryChange = {},
                    onDismissDiscard = {},
                    onConfirmDiscard = {},
                    onRequestCancel = {},
                    onDismissCancel = {},
                    onCancelReasonChange = {},
                    onConfirmCancel = {},
                    onPublishTrip = {},
                    onSaveDraft = { _, _, _, _, _ -> },
                    onRefreshResources = {},
                    onLoadMoreRoutes = {},
                    onLoadMoreAssignments = {},
                    onManifest = {},
                    onBookings = {},
                    onManageRoutes = {},
                    onManageAssignments = {},
                )
            },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
            initialTab = PartnerTabs.TRIPS,
        )
    }
}

@Preview(name = "08 Trip Draft Step 2 Schedule", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewTripDraftStep2() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            tripsContent = { _ ->
                TripManagementContent(
                    trips = PartnerPreviewFixtures.trips,
                    routes = PartnerPreviewFixtures.tripOptions,
                    assignments = PartnerPreviewFixtures.assignmentOptions,
                    nextTrip = null,
                    nextRoute = null,
                    nextAssignment = null,
                    draft = TripDraft(
                        routeId = "route-1",
                        routeRevision = 2,
                        assignmentId = "asgn-1",
                        departure = "2026-12-10 06:30",
                        arrival = "2026-12-10 09:00",
                        cutoff = "2026-12-10 06:00",
                        capacity = "14",
                    ),
                    step = 1,
                    routeQuery = "",
                    confirmDiscard = false,
                    cancelling = null,
                    cancelReason = "",
                    loading = false,
                    error = false,
                    saved = false,
                    canManage = true,
                    embedded = true,
                    onBack = {},
                    onRefreshTrips = {},
                    onLoadMoreTrips = {},
                    onOpenDraft = {},
                    onDraftChange = {},
                    onStepChange = {},
                    onRouteQueryChange = {},
                    onDismissDiscard = {},
                    onConfirmDiscard = {},
                    onRequestCancel = {},
                    onDismissCancel = {},
                    onCancelReasonChange = {},
                    onConfirmCancel = {},
                    onPublishTrip = {},
                    onSaveDraft = { _, _, _, _, _ -> },
                    onRefreshResources = {},
                    onLoadMoreRoutes = {},
                    onLoadMoreAssignments = {},
                    onManifest = {},
                    onBookings = {},
                    onManageRoutes = {},
                    onManageAssignments = {},
                )
            },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
            initialTab = PartnerTabs.TRIPS,
        )
    }
}

@Preview(name = "09 Trip Draft Step 3 Review", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewTripDraftStep3() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            tripsContent = { _ ->
                TripManagementContent(
                    trips = PartnerPreviewFixtures.trips,
                    routes = PartnerPreviewFixtures.tripOptions,
                    assignments = PartnerPreviewFixtures.assignmentOptions,
                    nextTrip = null,
                    nextRoute = null,
                    nextAssignment = null,
                    draft = TripDraft(
                        routeId = "route-1",
                        routeRevision = 2,
                        assignmentId = "asgn-1",
                        departure = "2026-12-10 06:30",
                        arrival = "2026-12-10 09:00",
                        cutoff = "2026-12-10 06:00",
                        capacity = "14",
                    ),
                    step = 2,
                    routeQuery = "",
                    confirmDiscard = false,
                    cancelling = null,
                    cancelReason = "",
                    loading = false,
                    error = false,
                    saved = false,
                    canManage = true,
                    embedded = true,
                    onBack = {},
                    onRefreshTrips = {},
                    onLoadMoreTrips = {},
                    onOpenDraft = {},
                    onDraftChange = {},
                    onStepChange = {},
                    onRouteQueryChange = {},
                    onDismissDiscard = {},
                    onConfirmDiscard = {},
                    onRequestCancel = {},
                    onDismissCancel = {},
                    onCancelReasonChange = {},
                    onConfirmCancel = {},
                    onPublishTrip = {},
                    onSaveDraft = { _, _, _, _, _ -> },
                    onRefreshResources = {},
                    onLoadMoreRoutes = {},
                    onLoadMoreAssignments = {},
                    onManifest = {},
                    onBookings = {},
                    onManageRoutes = {},
                    onManageAssignments = {},
                )
            },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
            initialTab = PartnerTabs.TRIPS,
        )
    }
}

@Preview(name = "10 Vehicles List", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewVehiclesList() {
    TreepTheme {
        VehicleManagementContent(
            vehicles = PartnerPreviewFixtures.vehicles,
            nextCursor = null,
            loading = false,
            failed = false,
            saved = false,
            editing = false,
            plate = "",
            label = "",
            capacity = "",
            revision = 0,
            active = true,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onStartEdit = {},
            onPlateChange = {},
            onLabelChange = {},
            onCapacityChange = {},
            onToggleActive = {},
            onCancelEdit = {},
            onSave = {},
        )
    }
}

@Preview(name = "10b Vehicles Fetching Skeleton", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewVehiclesLoadingSkeleton() {
    TreepTheme {
        VehicleManagementContent(
            vehicles = null,
            nextCursor = null,
            loading = true,
            failed = false,
            saved = false,
            editing = false,
            plate = "",
            label = "",
            capacity = "",
            revision = 0,
            active = true,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onStartEdit = {},
            onPlateChange = {},
            onLabelChange = {},
            onCapacityChange = {},
            onToggleActive = {},
            onCancelEdit = {},
            onSave = {},
        )
    }
}

@Preview(name = "11 Vehicle Registration Form", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewVehicleEditForm() {
    TreepTheme {
        VehicleManagementContent(
            vehicles = PartnerPreviewFixtures.vehicles,
            nextCursor = null,
            loading = false,
            failed = false,
            saved = false,
            editing = true,
            plate = "ABC 1234",
            label = "Toyota Hiace Commuter",
            capacity = "14",
            revision = 2,
            active = true,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onStartEdit = {},
            onPlateChange = {},
            onLabelChange = {},
            onCapacityChange = {},
            onToggleActive = {},
            onCancelEdit = {},
            onSave = {},
        )
    }
}

@Preview(name = "11b Vehicle Saving Overlay", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewVehicleSavingOverlay() {
    TreepTheme {
        VehicleManagementContent(
            vehicles = PartnerPreviewFixtures.vehicles,
            nextCursor = null,
            loading = false,
            mutation = PartnerMutationState(R.string.partner_saving),
            failed = false,
            saved = false,
            editing = true,
            plate = "ABC 1234",
            label = "Toyota Hiace Commuter",
            capacity = "14",
            revision = 0,
            active = true,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onStartEdit = {},
            onPlateChange = {},
            onLabelChange = {},
            onCapacityChange = {},
            onToggleActive = {},
            onCancelEdit = {},
            onSave = {},
        )
    }
}

@Preview(name = "12 Drivers List", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDriversList() {
    TreepTheme {
        DriverManagementContent(
            drivers = PartnerPreviewFixtures.drivers,
            cursor = null,
            loading = false,
            error = false,
            saved = false,
            changing = null,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onRequestToggle = {},
            onDismissToggle = {},
            onConfirmToggle = {},
        )
    }
}

@Preview(name = "13 Assignments List", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewAssignmentsList() {
    TreepTheme {
        DriverAssignmentContent(
            canManage = true,
            assignments = PartnerPreviewFixtures.assignments,
            drivers = AssignmentPage(),
            vehicles = AssignmentPage(),
            creating = false,
            selectedDriver = null,
            selectedPlate = null,
            ending = null,
            loading = false,
            error = false,
            saved = false,
            onBack = {},
            onRefresh = {},
            onStartCreate = {},
            onSelectDriver = {},
            onSelectPlate = {},
            onMoreDrivers = {},
            onMoreVehicles = {},
            onMoreAssignments = {},
            onCancelCreate = {},
            onConfirmCreate = {},
            onRequestEnd = {},
            onDismissEnd = {},
            onConfirmEnd = {},
        )
    }
}

@Preview(name = "14 Assignment Creation", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewAssignmentCreate() {
    TreepTheme {
        DriverAssignmentContent(
            canManage = true,
            assignments = PartnerPreviewFixtures.assignments,
            drivers = AssignmentPage(listOf(AssignmentChoice("drv-1", "Juan Dela Cruz"), AssignmentChoice("drv-2", "Elena Reyes"))),
            vehicles = AssignmentPage(listOf(AssignmentChoice("ABC 1234", "Toyota Hiace · ABC 1234", 14))),
            creating = true,
            selectedDriver = "drv-1",
            selectedPlate = "ABC 1234",
            ending = null,
            loading = false,
            error = false,
            saved = false,
            onBack = {},
            onRefresh = {},
            onStartCreate = {},
            onSelectDriver = {},
            onSelectPlate = {},
            onMoreDrivers = {},
            onMoreVehicles = {},
            onMoreAssignments = {},
            onCancelCreate = {},
            onConfirmCreate = {},
            onRequestEnd = {},
            onDismissEnd = {},
            onConfirmEnd = {},
        )
    }
}

@Preview(name = "15 Routes and Fares List", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewRoutesList() {
    TreepTheme {
        RouteManagementContent(
            routes = PartnerPreviewFixtures.sampleRoutes,
            localities = PartnerPreviewFixtures.localities,
            nextRoute = null,
            nextLocality = null,
            draft = null,
            choosingStop = false,
            localityQuery = "",
            start = null,
            end = null,
            amount = "",
            loading = false,
            error = false,
            saved = false,
            onBack = {},
            onRefresh = {},
            onLoadMoreRoutes = {},
            onStartEdit = {},
            onDraftChange = {},
            onResetFareSelection = {},
            onOpenLocalityPicker = {},
            onDismissLocalityPicker = {},
            onLocalityQueryChange = {},
            onSelectLocality = {},
            onLoadMoreLocalities = {},
            onSelectStart = {},
            onSelectEnd = {},
            onAmountChange = {},
            onApplyFare = { _, _, _ -> },
            onSaveRoute = {},
        )
    }
}

@Preview(name = "16 Route Editor", showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun PreviewRouteEditor() {
    TreepTheme {
        RouteManagementContent(
            routes = PartnerPreviewFixtures.sampleRoutes,
            localities = PartnerPreviewFixtures.localities,
            nextRoute = null,
            nextLocality = null,
            draft = PartnerPreviewFixtures.sampleRoutes.first(),
            choosingStop = false,
            localityQuery = "",
            start = 0,
            end = 2,
            amount = "250.00",
            loading = false,
            error = false,
            saved = false,
            onBack = {},
            onRefresh = {},
            onLoadMoreRoutes = {},
            onStartEdit = {},
            onDraftChange = {},
            onResetFareSelection = {},
            onOpenLocalityPicker = {},
            onDismissLocalityPicker = {},
            onLocalityQueryChange = {},
            onSelectLocality = {},
            onLoadMoreLocalities = {},
            onSelectStart = {},
            onSelectEnd = {},
            onAmountChange = {},
            onApplyFare = { _, _, _ -> },
            onSaveRoute = {},
        )
    }
}

@Preview(name = "17 Locality Search Sheet", showBackground = true, widthDp = 390, heightDp = 560)
@Composable
private fun PreviewLocalitySearchSheet() {
    TreepTheme {
        Surface {
            Box(modifier = Modifier.padding(top = 16.dp)) {
                LocalitySelectionSheetContent(
                    query = "Sa",
                    localities = PartnerPreviewFixtures.localities,
                    selectedIds = setOf("loc-1"),
                    nextLocality = null,
                    loading = false,
                    onQueryChange = {},
                    onSelectLocality = {},
                    onLoadMore = {},
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "18 Date Picker Dialog", showBackground = true, widthDp = 390, heightDp = 640)
@Preview(
    name = "18 Date Picker Dialog - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 640,
)
@Composable
private fun PreviewTripDatePicker() {
    TreepTheme {
        Surface(color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f)) {
            Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                val dateState = rememberDatePickerState(
                    initialSelectedDateMillis = 1796860800000L, // 2026-12-10 UTC
                )
                PartnerDatePickerSurface(
                    label = stringResource(R.string.trip_departure),
                    state = dateState,
                    confirmText = stringResource(R.string.trip_choose_time),
                    dismissText = stringResource(R.string.vehicle_cancel),
                    onDismiss = {},
                    onConfirm = {},
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "19 Time Picker Dialog", showBackground = true, widthDp = 390, heightDp = 640)
@Preview(
    name = "19 Time Picker Dialog - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    widthDp = 390,
    heightDp = 640,
)
@Composable
private fun PreviewTripTimePicker() {
    TreepTheme {
        Surface(color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f)) {
            Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                val timeState = rememberTimePickerState(initialHour = 6, initialMinute = 30, is24Hour = true)
                PartnerTimePickerSurface(
                    label = stringResource(R.string.trip_departure),
                    state = timeState,
                    confirmText = stringResource(R.string.trip_set_time),
                    dismissText = stringResource(R.string.vehicle_cancel),
                    onDismiss = {},
                    onConfirm = {},
                )
            }
        }
    }
}

@Preview(name = "19b Cancel Trip Dialog", showBackground = true, widthDp = 390, heightDp = 420)
@Composable
private fun PreviewTripCancelDialog() {
    TreepTheme {
        Surface(color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f)) {
            Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                PartnerMinimalDialogSurface(
                    title = stringResource(R.string.trip_cancel),
                    description = "Sablayan – Santa Cruz – Mamburao",
                    icon = TreepIcons.AlertCircle,
                    destructive = true,
                    confirmText = stringResource(R.string.trip_cancel),
                    onConfirm = {},
                    dismissText = stringResource(R.string.vehicle_back),
                    onDismiss = {},
                ) {
                    TreepTextField(
                        value = "Weather advisory",
                        onValueChange = {},
                        label = stringResource(R.string.trip_cancel_reason),
                        singleLine = false,
                        maxLines = 3,
                    )
                }
            }
        }
    }
}

@Preview(name = "20 Manual Bookings List", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewManualBookingsList() {
    TreepTheme {
        ManualBookingContent(
            page = PartnerPreviewFixtures.manualBookingPage,
            draft = null,
            cancelling = null,
            loading = false,
            error = false,
            saved = false,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onStartEdit = {},
            onDraftChange = {},
            onCancelEdit = {},
            onSaveBooking = { _, _ -> },
            onRequestCancel = {},
            onDismissCancel = {},
            onConfirmCancel = {},
        )
    }
}

@Preview(name = "21 Manual Booking Form", showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun PreviewManualBookingForm() {
    TreepTheme {
        ManualBookingContent(
            page = PartnerPreviewFixtures.manualBookingPage,
            draft = ManualBooking(
                name = "Rosa Dimaculangan",
                contact = "09175551234",
                pickup = "Sablayan Terminal",
                dropoff = "Mamburao Plaza",
                from = 0,
                to = 2,
                seats = "2",
            ),
            cancelling = null,
            loading = false,
            error = false,
            saved = false,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
            onStartEdit = {},
            onDraftChange = {},
            onCancelEdit = {},
            onSaveBooking = { _, _ -> },
            onRequestCancel = {},
            onDismissCancel = {},
            onConfirmCancel = {},
        )
    }
}

@Preview(name = "22 Passenger Manifest", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewPassengerManifest() {
    TreepTheme {
        TripManifestContent(
            manifest = PartnerPreviewFixtures.manifest,
            loading = false,
            error = false,
            onBack = {},
            onRefresh = {},
            onLoadMore = {},
        )
    }
}

@Preview(name = "23 Profile Tab", showBackground = true, widthDp = 390, heightDp = 1100)
@Preview(name = "23 Profile Tab - Filipino", locale = "fil", showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun PreviewProfileTabFull() {
    TreepTheme {
        PartnerWorkspaceShell(
            profile = PartnerPreviewFixtures.profile,
            approved = true,
            membershipRole = "OPERATOR_OWNER",
            onSettings = {},
            onInvite = {},
            tripsContent = { _ -> },
            onRoutes = {},
            onAssignments = {},
            onDrivers = {},
            onVehicles = {},
            initialTab = PartnerTabs.PROFILE,
        )
    }
}

@Preview(name = "24 Profile Language Dialog", showBackground = true, widthDp = 390, heightDp = 420)
@Composable
private fun PreviewProfileLanguageDialog() {
    TreepTheme {
        Surface(color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f)) {
            Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                PartnerMinimalDialogSurface(
                    title = stringResource(IdentityR.string.identity_language),
                    icon = TreepIcons.Globe,
                    dismissText = stringResource(IdentityR.string.identity_cancel),
                    onDismiss = {},
                ) {
                    LanguageSelectionOptions(
                        currentLanguage = "en",
                        onSelect = {},
                    )
                }
            }
        }
    }
}

@Preview(name = "25 Account Settings", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewAccountSettings() {
    val context = LocalContext.current
    TreepTheme {
        AccountSettingsScreen(
            session = IdentitySession(
                status = IdentityStatus.VERIFICATION_APPROVED,
                user = SignedInUser(
                    uid = "preview-partner",
                    displayName = "Maria Santos",
                    email = "maria@operator.test",
                    phoneNumber = "+639181234567",
                    emailVerified = true,
                    phoneVerified = true,
                    photoUrl = null,
                ),
                profile = PartnerPreviewFixtures.profile,
            ),
            viewModel = PartnerPreviewFixtures.previewIdentityViewModel(context),
            onChangePhoto = {},
            onLinkPhone = {},
            onBack = {},
            webClientId = "preview-client-id",
            isPartner = true,
        )
    }
}

@Preview(name = "26 Verification and Onboarding", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewVerificationStatus() {
    TreepTheme {
        VerificationStatusScreen(
            session = IdentitySession(
                status = IdentityStatus.VERIFICATION_REJECTED,
                latestVerification = VerificationSummary(
                    requestId = "preview-request",
                    status = VerificationStatus.ADDITIONAL_INFORMATION_REQUIRED,
                    partnerType = PartnerType.INDEPENDENT_DRIVER,
                    additionalInformation = "Please upload a clearer photo of your driver's license.",
                ),
            ),
            onStartApplication = {},
            onEditApplication = {},
            onOpenSettings = {},
        )
    }
}

@Preview(name = "27 Partner Onboarding", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewPartnerOnboarding() {
    val context = LocalContext.current
    TreepTheme {
        PartnerOnboardingScreen(
            viewModel = PartnerPreviewFixtures.previewIdentityViewModel(context),
            requestId = "preview-request",
            partnerType = PartnerType.INDEPENDENT_DRIVER,
            userPhoneNumber = "+639181234567",
            initialData = mapOf(
                "legalName" to "Maria Santos",
                "email" to "maria@operator.test",
                "addressLine" to "42 Provincial Highway",
                "barangay" to "San Isidro",
                "cityOrMunicipality" to "Calamba",
                "province" to "Laguna",
            ),
            requiredDocuments = listOf("DRIVERS_LICENSE", "AUTHORITY_TO_OPERATE"),
            uploadedCategoriesForRevision = listOf("DRIVERS_LICENSE"),
            startResubmission = false,
            onSubmitted = {},
            onBack = {},
        )
    }
}

@Preview(name = "28 Driver Invitations", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewDriverInvitations() {
    val context = LocalContext.current
    TreepTheme {
        InviteAssignedDriverScreen(
            viewModel = PartnerPreviewFixtures.previewIdentityViewModel(context),
            operatorId = "preview-op",
            onBack = {},
        )
    }
}

@Preview(name = "29 Assigned Driver Invitation", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewAssignedDriverInvitation() {
    val context = LocalContext.current
    TreepTheme {
        AssignedDriverInvitationScreen(
            viewModel = PartnerPreviewFixtures.previewIdentityViewModel(context),
            onBack = {},
            onAccepted = {},
        )
    }
}

@Preview(name = "30 Account Type Selection", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PreviewAccountTypeSelection() {
    TreepTheme {
        AccountTypeSelection(
            onIndependentDriver = {},
            onFleetOperator = {},
            onAssignedDriver = {},
            onOpenSettings = {},
        )
    }
}
