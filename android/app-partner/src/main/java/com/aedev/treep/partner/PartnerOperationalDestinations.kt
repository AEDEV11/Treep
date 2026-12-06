package com.aedev.treep.partner

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.aedev.treep.core.identity.model.IdentitySession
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
            if (id != null && tripId != null && canOpenPartnerOperationalDestination(session, id)) {
                TripManifestScreen(id, tripId, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable("${PartnerRoutes.MANUAL_BOOKINGS}/{tripId}") { entry ->
            val id = vehicleOperatorId
            val tripId = entry.arguments?.getString("tripId")
            if (id != null && tripId != null && canOpenPartnerOperationalDestination(session, id)) {
                ManualBookingScreen(id, tripId, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.TRIPS) {
            val id = vehicleOperatorId ?: membershipOperatorId
            if (id != null && canOpenPartnerOperationalDestination(session, id)) {
                val canManage = vehicleOperatorId == id
                TripManagementScreen(
                    id, identityViewModel, canManage = canManage,
                    onManifest = { tripId -> onNavigate("${PartnerRoutes.MANIFEST}/$tripId") },
                    onBookings = { tripId ->
                        onNavigate("${PartnerRoutes.MANUAL_BOOKINGS}/$tripId")
                    },
                    onManageRoutes = if (canManage) ({ onNavigate(PartnerRoutes.ROUTES) }) else null,
                    onManageAssignments = if (canManage) ({ onNavigate(PartnerRoutes.ASSIGNMENTS) }) else null,
                ) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.ROUTES) {
            val id = vehicleOperatorId
            if (id != null && canOpenPartnerOperationalDestination(session, id)) {
                RouteManagementScreen(id, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.ASSIGNMENTS) {
            val id = vehicleOperatorId ?: membershipOperatorId
            if (id != null && canOpenPartnerOperationalDestination(session, id)) {
                DriverAssignmentScreen(id, vehicleOperatorId == id, identityViewModel) { onBack() }
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.DRIVERS) {
            val operatorId = vehicleOperatorId
            if (operatorId != null && canOpenPartnerOperationalDestination(session, operatorId)) {
                DriverManagementScreen(operatorId, identityViewModel, onBack = { onBack() })
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
        composable(PartnerRoutes.VEHICLES) {
            val operatorId = vehicleOperatorId
            if (operatorId != null && canOpenPartnerOperationalDestination(session, operatorId)) {
                VehicleManagementScreen(operatorId, identityViewModel, onBack = { onBack() })
            } else {
                IdentityLoadingScreen(isPartner = true)
                LaunchedEffect(Unit) { onBack() }
            }
        }
}
