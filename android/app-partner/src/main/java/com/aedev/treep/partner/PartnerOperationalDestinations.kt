package com.aedev.treep.partner

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.aedev.treep.core.identity.model.IdentitySession
import com.aedev.treep.core.identity.model.IdentityStatus
import com.aedev.treep.core.identity.session.IdentityViewModel
import com.aedev.treep.core.identity.ui.IdentityLoadingScreen

internal fun NavGraphBuilder.partnerOperationalDestinations(
    session: IdentitySession,
    identityViewModel: IdentityViewModel,
    vehicleOperatorId: String?,
    membershipOperatorId: String?,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
        composable("${PartnerRoutes.MANIFEST}/{tripId}") { entry ->
            val id = vehicleOperatorId ?: membershipOperatorId
            val tripId = entry.arguments?.getString("tripId")
            if (id != null && tripId != null && !session.user?.phoneNumber.isNullOrBlank()) {
                TripManifestScreen(id, tripId, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable("${PartnerRoutes.MANUAL_BOOKINGS}/{tripId}") { entry ->
            val id = vehicleOperatorId
            val tripId = entry.arguments?.getString("tripId")
            if (id != null && tripId != null && !session.user?.phoneNumber.isNullOrBlank()) {
                ManualBookingScreen(id, tripId, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.TRIPS) {
            val id = vehicleOperatorId ?: membershipOperatorId
            if (id != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                TripManagementScreen(
                    id, identityViewModel, canManage = vehicleOperatorId == id,
                    onManifest = { tripId -> onNavigate("${PartnerRoutes.MANIFEST}/$tripId") },
                    onBookings = { tripId ->
                        onNavigate("${PartnerRoutes.MANUAL_BOOKINGS}/$tripId")
                    },
                ) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.ROUTES) {
            val id = vehicleOperatorId
            if (id != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                RouteManagementScreen(id, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.ASSIGNMENTS) {
            val id = vehicleOperatorId ?: membershipOperatorId
            if (id != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                DriverAssignmentScreen(id, vehicleOperatorId == id, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.DRIVERS) {
            val operatorId = vehicleOperatorId
            if (operatorId != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                DriverManagementScreen(operatorId, identityViewModel, onBack = { onBack() })
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.VEHICLES) {
            val operatorId = vehicleOperatorId
            if (operatorId != null && !session.user?.phoneNumber.isNullOrBlank() &&
                session.status in setOf(
                    IdentityStatus.VERIFICATION_REQUIRED,
                    IdentityStatus.VERIFICATION_PENDING,
                    IdentityStatus.VERIFICATION_APPROVED,
                    IdentityStatus.VERIFICATION_REJECTED,
                )
            ) {
                VehicleManagementScreen(operatorId, identityViewModel, onBack = { onBack() })
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
}
