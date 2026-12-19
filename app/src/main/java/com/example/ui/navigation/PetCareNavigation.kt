package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.data.model.PortalRole
import com.example.data.model.UiState
import com.example.ui.screens.admin.AdminBookingsScreen
import com.example.ui.screens.admin.AdminCheckInOutScreen
import com.example.ui.screens.admin.AdminCustomersScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminPaymentsScreen
import com.example.ui.screens.admin.AdminPetsScreen
import com.example.ui.screens.admin.AdminReportsScreen
import com.example.ui.screens.admin.AdminRoomsScreen
import com.example.ui.screens.admin.AdminServicesScreen
import com.example.ui.screens.admin.AdminStaffScreen
import com.example.ui.screens.customer.AvailabilityCalendarScreen
import com.example.ui.screens.customer.BookingDetailScreen
import com.example.ui.screens.customer.BookingFormScreen
import com.example.ui.screens.customer.BookingSummaryScreen
import com.example.ui.screens.customer.CustomerHistoryScreen
import com.example.ui.screens.customer.CustomerHomeScreen
import com.example.ui.screens.customer.CustomerPetsScreen
import com.example.ui.screens.customer.CustomerProfileScreen
import com.example.ui.screens.customer.EmergencyContactsScreen
import com.example.ui.screens.customer.NotificationsScreen
import com.example.ui.screens.customer.PaymentScreen
import com.example.ui.screens.customer.PetDetailScreen
import com.example.ui.screens.customer.PetFormScreen
import com.example.ui.screens.customer.PetUpdateScreen
import com.example.ui.screens.customer.RoomSelectionScreen
import com.example.ui.screens.customer.ServiceDetailScreen
import com.example.ui.screens.customer.ServicesCatalogScreen
import com.example.ui.screens.staff.StaffActivityLogScreen
import com.example.ui.screens.staff.StaffCareHistoryScreen
import com.example.ui.screens.staff.StaffCheckInOutScreen
import com.example.ui.screens.staff.StaffConditionLogScreen
import com.example.ui.screens.staff.StaffDashboardScreen
import com.example.ui.screens.staff.StaffMealLogScreen
import com.example.ui.screens.staff.StaffPetDetailScreen
import com.example.ui.screens.staff.StaffPetsListScreen
import com.example.ui.screens.staff.StaffUploadPhotoScreen
import com.example.ui.viewmodel.PetCareViewModel

@Composable
fun PetCareNavHost(
    navController: NavHostController,
    viewModel: PetCareViewModel,
    startDestination: String,
    selectedPortal: PortalRole,
    isBusy: Boolean,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val draft by viewModel.bookingDraft.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val myPetsState by viewModel.myPets.collectAsStateWithLifecycle()
    val servicesState by viewModel.services.collectAsStateWithLifecycle()
    val roomsState by viewModel.rooms.collectAsStateWithLifecycle()
    val slotsState by viewModel.activeRoomSlots.collectAsStateWithLifecycle()
    val myBookingsState by viewModel.myBookings.collectAsStateWithLifecycle()
    val myCareLogsState by viewModel.myCareLogs.collectAsStateWithLifecycle()
    val emergencyContactsState by viewModel.emergencyContacts.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()

    val allBookingsState by viewModel.allBookings.collectAsStateWithLifecycle()
    val allPetsState by viewModel.allPets.collectAsStateWithLifecycle()
    val allPaymentsState by viewModel.allPayments.collectAsStateWithLifecycle()
    val allCareLogsState by viewModel.allCareLogs.collectAsStateWithLifecycle()
    val allUsersState by viewModel.allUsers.collectAsStateWithLifecycle()
    val staffListState by viewModel.staffList.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // --- Customer Tabs ---
        composable("customer_home") {
            CustomerHomeScreen(
                userProfileState = userProfileState,
                petsState = myPetsState,
                servicesState = servicesState,
                bookingsState = myBookingsState,
                notificationsState = notificationsState,
                onOpenNotifications = { navController.navigate("customer_notifications") },
                onOpenAllServices = { navController.navigate("customer_services") },
                onOpenServiceDetail = { navController.navigate("service_detail/${it.id}") },
                onOpenPetForm = { navController.navigate("pet_form") },
                onOpenPetDetail = { navController.navigate("pet_detail/${it.id}") },
                onOpenBookingDetail = { navController.navigate("booking_detail/${it.id}") },
                onOpenPayment = { navController.navigate("payment/${it.id}") },
                onOpenPetUpdate = { navController.navigate("pet_updates?bookingId=${it.id}") }
            )
        }

        composable("customer_pets") {
            CustomerPetsScreen(
                petsState = myPetsState,
                onAddPet = { navController.navigate("pet_form") },
                onOpenPetDetail = { navController.navigate("pet_detail/${it.id}") }
            )
        }

        composable(
            route = "pet_form?petId={petId}",
            arguments = listOf(navArgument("petId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStack ->
            val petId = backStack.arguments?.getString("petId")
            val existing = (myPetsState as? UiState.Success)?.data?.firstOrNull { it.id == petId }
            PetFormScreen(
                existingPet = existing,
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onSave = { pet -> viewModel.savePet(pet) { navController.popBackStack() } }
            )
        }

        composable("pet_detail/{petId}") { backStack ->
            val petId = backStack.arguments?.getString("petId")
            val pet = (myPetsState as? UiState.Success)?.data?.firstOrNull { it.id == petId }
            if (pet != null) {
                val firstService = (servicesState as? UiState.Success)?.data?.firstOrNull()
                PetDetailScreen(
                    pet = pet,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate("pet_form?petId=${pet.id}") },
                    onDelete = { viewModel.deletePet(pet.id) { navController.popBackStack() } },
                    onBookNow = {
                        if (firstService != null) {
                            viewModel.startBookingWithPet(pet.id, firstService)
                            navController.navigate("booking_form")
                        } else {
                            navController.navigate("customer_services")
                        }
                    }
                )
            }
        }

        composable("customer_services") {
            ServicesCatalogScreen(
                servicesState = servicesState,
                onOpenServiceDetail = { navController.navigate("service_detail/${it.id}") }
            )
        }

        composable("service_detail/{serviceId}") { backStack ->
            val serviceId = backStack.arguments?.getString("serviceId")
            val service = (servicesState as? UiState.Success)?.data?.firstOrNull { it.id == serviceId }
            if (service != null) {
                ServiceDetailScreen(
                    service = service,
                    onBack = { navController.popBackStack() },
                    onBookNow = {
                        viewModel.startBookingWithService(service)
                        navController.navigate("booking_form")
                    }
                )
            }
        }

        composable("booking_form") {
            BookingFormScreen(
                draft = draft,
                petsState = myPetsState,
                onTogglePet = viewModel::toggleDraftPet,
                onUpdateDates = viewModel::updateDraftDates,
                onUpdateNotes = viewModel::updateDraftNotes,
                onAddNewPet = { navController.navigate("pet_form") },
                onBack = { navController.popBackStack() },
                onCheckAvailability = { navController.navigate("availability_calendar") }
            )
        }

        composable("availability_calendar") {
            AvailabilityCalendarScreen(
                draft = draft,
                roomsState = roomsState,
                slotsState = slotsState,
                onBack = { navController.popBackStack() },
                onContinue = {
                    if (draft.service?.type == "daycare") {
                        navController.navigate("booking_summary")
                    } else {
                        navController.navigate("room_selection")
                    }
                }
            )
        }

        composable("room_selection") {
            val selectedPets = (myPetsState as? UiState.Success)?.data
                ?.filter { it.id in draft.selectedPetIds }.orEmpty()
            RoomSelectionScreen(
                draft = draft,
                selectedPets = selectedPets,
                roomsState = roomsState,
                slotsState = slotsState,
                onSelectRoom = viewModel::selectDraftRoom,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate("booking_summary") }
            )
        }

        composable("booking_summary") {
            val selectedPets = (myPetsState as? UiState.Success)?.data
                ?.filter { it.id in draft.selectedPetIds }.orEmpty()
            BookingSummaryScreen(
                draft = draft,
                selectedPets = selectedPets,
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onSubmitBooking = {
                    viewModel.submitBooking { bookingId ->
                        navController.navigate("payment/$bookingId") {
                            popUpTo("customer_home")
                        }
                    }
                }
            )
        }

        composable("payment/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (myBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                PaymentScreen(
                    booking = booking,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSubmitProof = { uri, note ->
                        viewModel.submitPaymentProof(booking, uri, note) {
                            navController.navigate("booking_detail/${booking.id}") {
                                popUpTo("customer_home")
                            }
                        }
                    }
                )
            }
        }

        composable("booking_detail/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (myBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                BookingDetailScreen(
                    booking = booking,
                    onBack = { navController.popBackStack() },
                    onPayNow = { navController.navigate("payment/${booking.id}") },
                    onViewLiveUpdate = { navController.navigate("pet_updates?bookingId=${booking.id}") },
                    onCancelBooking = { viewModel.cancelBooking(booking.id) }
                )
            }
        }

        composable(
            route = "pet_updates?bookingId={bookingId}",
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (myBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            PetUpdateScreen(
                booking = booking,
                careLogsState = myCareLogsState,
                onBack = { navController.popBackStack() }
            )
        }

        composable("customer_history") {
            CustomerHistoryScreen(
                bookingsState = myBookingsState,
                onOpenBookingDetail = { navController.navigate("booking_detail/${it.id}") }
            )
        }

        composable("shared_profile") {
            CustomerProfileScreen(
                userProfileState = userProfileState,
                petsState = myPetsState,
                bookingsState = myBookingsState,
                selectedPortal = selectedPortal,
                onUpdateProfile = { n, p, k, u -> viewModel.updateProfile(n, p, k, u) },
                onOpenEmergencyContacts = { navController.navigate("emergency_contacts") },
                onOpenNotifications = { navController.navigate("customer_notifications") },
                onOpenLiveUpdates = { navController.navigate("pet_updates") },
                onSignOut = onSignOut
            )
        }

        composable("emergency_contacts") {
            EmergencyContactsScreen(
                contactsState = emergencyContactsState,
                onBack = { navController.popBackStack() },
                onSaveContact = { viewModel.saveEmergencyContact(it) },
                onDeleteContact = viewModel::deleteEmergencyContact
            )
        }

        composable("customer_notifications") {
            NotificationsScreen(
                notificationsState = notificationsState,
                onBack = { navController.popBackStack() },
                onNotificationClick = { notif ->
                    viewModel.markNotificationRead(notif.id)
                    val targetId = notif.bookingId
                    if (!targetId.isNullOrBlank()) {
                        navController.navigate("booking_detail/$targetId")
                    }
                }
            )
        }

        // --- Admin Portal ---
        composable("admin_dashboard") {
            AdminDashboardScreen(
                bookingsState = allBookingsState,
                paymentsState = allPaymentsState,
                roomsState = roomsState,
                slotsState = slotsState,
                onOpenPayments = { navController.navigate("admin_payments") },
                onOpenCheckInOut = { navController.navigate("admin_checkin_out") },
                onOpenRooms = { navController.navigate("admin_rooms") },
                onOpenStaff = { navController.navigate("admin_staff") },
                onOpenServices = { navController.navigate("admin_services") },
                onOpenCustomers = { navController.navigate("admin_customers") },
                onOpenPets = { navController.navigate("admin_pets") }
            )
        }
        composable("admin_bookings") {
            AdminBookingsScreen(
                bookingsState = allBookingsState,
                onOpenCheckInOut = { navController.navigate("admin_checkin_out") }
            )
        }
        composable("admin_payments") {
            AdminPaymentsScreen(
                paymentsState = allPaymentsState,
                onVerifyOrReject = viewModel::verifyOrRejectPayment
            )
        }
        composable("admin_reports") {
            AdminReportsScreen(
                bookingsState = allBookingsState,
                paymentsState = allPaymentsState,
                roomsState = roomsState
            )
        }
        composable("admin_checkin_out") {
            AdminCheckInOutScreen(
                bookingsState = allBookingsState,
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onCheckIn = viewModel::checkInBooking,
                onCheckOut = { viewModel.checkOutBooking(it) }
            )
        }
        composable("admin_rooms") {
            AdminRoomsScreen(
                roomsState = roomsState,
                slotsState = slotsState,
                onBack = { navController.popBackStack() },
                onSaveRoom = { room -> viewModel.saveRoom(room) {} }
            )
        }
        composable("admin_services") {
            AdminServicesScreen(
                servicesState = servicesState,
                onBack = { navController.popBackStack() },
                onSaveService = { srv -> viewModel.saveService(srv) {} }
            )
        }
        composable("admin_staff") {
            AdminStaffScreen(
                staffState = staffListState,
                onBack = { navController.popBackStack() },
                onSaveStaff = { st -> viewModel.saveStaffMember(st) {} }
            )
        }
        composable("admin_customers") {
            AdminCustomersScreen(
                usersState = allUsersState,
                onBack = { navController.popBackStack() }
            )
        }
        composable("admin_pets") {
            AdminPetsScreen(
                petsState = allPetsState,
                onBack = { navController.popBackStack() },
                onToggleVaccineVerify = viewModel::verifyPetVaccine
            )
        }

        // --- Staff Portal ---
        composable("staff_dashboard") {
            StaffDashboardScreen(
                bookingsState = allBookingsState,
                careLogsState = allCareLogsState,
                onOpenPetDetail = { navController.navigate("staff_pet_detail/${it.id}") },
                onOpenMealLog = { navController.navigate("staff_meal/${it.id}") },
                onOpenPhotoUpload = { navController.navigate("staff_photo/${it.id}") }
            )
        }
        composable("staff_pets") {
            StaffPetsListScreen(
                bookingsState = allBookingsState,
                onOpenPetDetail = { navController.navigate("staff_pet_detail/${it.id}") }
            )
        }
        composable("staff_history") {
            StaffCareHistoryScreen(careLogsState = allCareLogsState)
        }
        composable("staff_pet_detail/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                StaffPetDetailScreen(
                    booking = booking,
                    petsState = allPetsState,
                    onBack = { navController.popBackStack() },
                    onToggleVaccineVerify = viewModel::verifyPetVaccine,
                    onOpenCheckInOut = { navController.navigate("staff_checkin/${booking.id}") },
                    onOpenMealLog = { navController.navigate("staff_meal/${booking.id}") },
                    onOpenActivityLog = { navController.navigate("staff_activity/${booking.id}") },
                    onOpenConditionLog = { navController.navigate("staff_condition/${booking.id}") },
                    onOpenUploadPhoto = { navController.navigate("staff_photo/${booking.id}") }
                )
            }
        }
        composable("staff_checkin/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                StaffCheckInOutScreen(
                    booking = booking,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onConfirmCheckIn = { p, v, b, n ->
                        viewModel.checkInBooking(booking, p, v, b, n) { navController.popBackStack() }
                    },
                    onConfirmCheckOut = {
                        viewModel.checkOutBooking(booking) { navController.popBackStack() }
                    }
                )
            }
        }
        composable("staff_meal/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                StaffMealLogScreen(
                    booking = booking,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSaveMealLog = { mealTime, food, portion, eaten, note ->
                        val petId = booking.petIds.firstOrNull() ?: booking.id
                        val petName = booking.petNames.joinToString(", ")
                        viewModel.addCareLog(
                            booking = booking,
                            petId = petId,
                            petName = petName,
                            logType = "makan",
                            title = "Makan $mealTime ($eaten)",
                            description = "$food • Porsi $portion. ${note.trim()}".trim(),
                            conditionStatus = "sehat",
                            mealTime = mealTime,
                            foodType = food,
                            portion = portion,
                            eatenStatus = eaten,
                            onDone = { navController.popBackStack() }
                        )
                    }
                )
            }
        }
        composable("staff_activity/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                StaffActivityLogScreen(
                    booking = booking,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSaveActivityLog = { actType, mins, note ->
                        val petId = booking.petIds.firstOrNull() ?: booking.id
                        val petName = booking.petNames.joinToString(", ")
                        viewModel.addCareLog(
                            booking = booking,
                            petId = petId,
                            petName = petName,
                            logType = "aktivitas",
                            title = "$actType ($mins menit)",
                            description = note,
                            conditionStatus = "sehat",
                            activityType = actType,
                            durationMinutes = mins,
                            onDone = { navController.popBackStack() }
                        )
                    }
                )
            }
        }
        composable("staff_condition/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                StaffConditionLogScreen(
                    booking = booking,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onSaveConditionLog = { status, desc, emergency ->
                        val petId = booking.petIds.firstOrNull() ?: booking.id
                        val petName = booking.petNames.joinToString(", ")
                        viewModel.addCareLog(
                            booking = booking,
                            petId = petId,
                            petName = petName,
                            logType = if (status == "darurat") "darurat" else "kondisi",
                            title = if (status == "darurat") "Laporan Darurat" else "Pemeriksaan Kondisi",
                            description = desc,
                            conditionStatus = status,
                            contactedEmergency = emergency,
                            onDone = { navController.popBackStack() }
                        )
                    }
                )
            }
        }
        composable("staff_photo/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            if (booking != null) {
                StaffUploadPhotoScreen(
                    booking = booking,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onUploadPhoto = { uri, caption, show ->
                        val petId = booking.petIds.firstOrNull() ?: booking.id
                        val petName = booking.petNames.joinToString(", ")
                        viewModel.addCareLog(
                            booking = booking,
                            petId = petId,
                            petName = petName,
                            logType = "foto",
                            title = "Foto Terbaru",
                            description = caption,
                            conditionStatus = "sehat",
                            photoKey = "onboarding",
                            photoUri = uri,
                            photoCaption = caption,
                            showToOwner = show,
                            onDone = { navController.popBackStack() }
                        )
                    }
                )
            }
        }
    }
}
