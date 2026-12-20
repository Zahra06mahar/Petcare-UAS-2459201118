package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.data.model.PortalRole
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PeachTopBar
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.WarmCream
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
            when {
                petId != null && myPetsState is UiState.Loading -> RouteLoadingScreen("Data Hewan") { navController.popBackStack() }
                petId != null && myPetsState is UiState.Success && (myPetsState as UiState.Success).data.none { it.id == petId } ->
                    MissingDataScreen("Data Hewan", "Hewan tidak ditemukan atau sudah dihapus.") { navController.popBackStack() }
                else -> {
                    val existing = (myPetsState as? UiState.Success)?.data?.firstOrNull { it.id == petId }
                    PetFormScreen(
                        existingPet = existing,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onSave = { pet -> viewModel.savePet(pet) { navController.popBackStack() } }
                    )
                }
            }
        }

        composable("pet_detail/{petId}") { backStack ->
            val petId = backStack.arguments?.getString("petId")
            val pet = (myPetsState as? UiState.Success)?.data?.firstOrNull { it.id == petId }
            when {
                pet != null -> {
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
                myPetsState is UiState.Loading -> RouteLoadingScreen("Detail Hewan") { navController.popBackStack() }
                else -> MissingDataScreen("Detail Hewan", "Data hewan tidak ditemukan.") { navController.popBackStack() }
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
            when {
                service != null -> {
                    ServiceDetailScreen(
                        service = service,
                        onBack = { navController.popBackStack() },
                        onBookNow = {
                            viewModel.startBookingWithService(service)
                            navController.navigate("booking_form")
                        }
                    )
                }
                servicesState is UiState.Loading -> RouteLoadingScreen("Detail Layanan") { navController.popBackStack() }
                else -> MissingDataScreen("Detail Layanan", "Layanan tidak ditemukan.") { navController.popBackStack() }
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
            when {
                booking != null -> {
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
                myBookingsState is UiState.Loading -> RouteLoadingScreen("Pembayaran") { navController.popBackStack() }
                else -> MissingDataScreen("Pembayaran", "Booking tidak ditemukan.") { navController.popBackStack() }
            }
        }

        composable("booking_detail/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (myBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            when {
                booking != null -> {
                    BookingDetailScreen(
                        booking = booking,
                        onBack = { navController.popBackStack() },
                        onPayNow = { navController.navigate("payment/${booking.id}") },
                        onViewLiveUpdate = { navController.navigate("pet_updates?bookingId=${booking.id}") },
                        onCancelBooking = { viewModel.cancelBooking(booking.id) }
                    )
                }
                myBookingsState is UiState.Loading -> RouteLoadingScreen("Detail Booking") { navController.popBackStack() }
                else -> MissingDataScreen("Detail Booking", "Data booking tidak ditemukan.") { navController.popBackStack() }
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
                        when (selectedPortal) {
                            PortalRole.CUSTOMER -> navController.navigate("booking_detail/$targetId")
                            PortalRole.ADMIN -> {
                                val target = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == targetId }
                                when (target?.status) {
                                    "menunggu_verifikasi" -> navController.navigate("admin_payments?bookingCode=${Uri.encode(target.bookingCode)}")
                                    "dikonfirmasi" -> navController.navigate("admin_checkin_out?mode=checkin&bookingId=${Uri.encode(target.id)}")
                                    "check_in" -> navController.navigate("admin_checkin_out?mode=checkout&bookingId=${Uri.encode(target.id)}")
                                    else -> navController.navigate("admin_bookings")
                                }
                            }
                            PortalRole.STAFF -> navController.navigate("staff_pet_detail/$targetId")
                        }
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
                onOpenPaymentForBooking = { code ->
                    navController.navigate("admin_payments?bookingCode=${Uri.encode(code)}")
                },
                onOpenCheckInOut = { navController.navigate("admin_checkin_out") },
                onOpenCheckInOutForBooking = { mode, id ->
                    navController.navigate("admin_checkin_out?mode=$mode&bookingId=${Uri.encode(id)}")
                },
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
                onOpenPaymentForBooking = { code ->
                    navController.navigate("admin_payments?bookingCode=${Uri.encode(code)}")
                },
                onOpenCheckInOut = { mode, id ->
                    navController.navigate("admin_checkin_out?mode=$mode&bookingId=${Uri.encode(id)}")
                }
            )
        }
        composable(
            route = "admin_payments?bookingCode={bookingCode}",
            arguments = listOf(navArgument("bookingCode") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { backStack ->
            val focusBookingCode = backStack.arguments?.getString("bookingCode")
            AdminPaymentsScreen(
                paymentsState = allPaymentsState,
                focusBookingCode = focusBookingCode,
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
        composable(
            route = "admin_checkin_out?mode={mode}&bookingId={bookingId}",
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType; defaultValue = "checkin" },
                navArgument("bookingId") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStack ->
            val initialMode = backStack.arguments?.getString("mode") ?: "checkin"
            val focusBookingId = backStack.arguments?.getString("bookingId")
            AdminCheckInOutScreen(
                bookingsState = allBookingsState,
                isBusy = isBusy,
                initialMode = initialMode,
                focusBookingId = focusBookingId,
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
            when {
                booking != null -> {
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
                allBookingsState is UiState.Loading -> RouteLoadingScreen("Detail Perawatan") { navController.popBackStack() }
                else -> MissingDataScreen("Detail Perawatan", "Data booking tidak ditemukan.") { navController.popBackStack() }
            }
        }
        composable("staff_checkin/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            when {
                booking != null -> {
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
                allBookingsState is UiState.Loading -> RouteLoadingScreen("Check-in / Check-out") { navController.popBackStack() }
                else -> MissingDataScreen("Check-in / Check-out", "Data booking tidak ditemukan.") { navController.popBackStack() }
            }
        }
        composable("staff_meal/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            when {
                booking != null -> {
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
                allBookingsState is UiState.Loading -> RouteLoadingScreen("Catat Makan") { navController.popBackStack() }
                else -> MissingDataScreen("Catat Makan", "Data booking tidak ditemukan.") { navController.popBackStack() }
            }
        }
        composable("staff_activity/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            when {
                booking != null -> {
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
                allBookingsState is UiState.Loading -> RouteLoadingScreen("Catat Aktivitas") { navController.popBackStack() }
                else -> MissingDataScreen("Catat Aktivitas", "Data booking tidak ditemukan.") { navController.popBackStack() }
            }
        }
        composable("staff_condition/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            when {
                booking != null -> {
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
                allBookingsState is UiState.Loading -> RouteLoadingScreen("Catat Kondisi") { navController.popBackStack() }
                else -> MissingDataScreen("Catat Kondisi", "Data booking tidak ditemukan.") { navController.popBackStack() }
            }
        }
        composable("staff_photo/{bookingId}") { backStack ->
            val bookingId = backStack.arguments?.getString("bookingId")
            val booking = (allBookingsState as? UiState.Success)?.data?.firstOrNull { it.id == bookingId }
            when {
                booking != null -> {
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
                allBookingsState is UiState.Loading -> RouteLoadingScreen("Upload Foto") { navController.popBackStack() }
                else -> MissingDataScreen("Upload Foto", "Data booking tidak ditemukan.") { navController.popBackStack() }
            }
        }
    }
}

@Composable
private fun RouteLoadingScreen(
    title: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = title, onBack = onBack)
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PeachPrimary)
        }
    }
}

@Composable
private fun MissingDataScreen(
    title: String,
    message: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = title, onBack = onBack)
        Box(modifier = Modifier.padding(16.dp)) {
            EmptyStateCard(
                icon = Icons.Default.ErrorOutline,
                title = "Data tidak ditemukan",
                subtitle = message,
                actionText = "Kembali",
                onAction = onBack
            )
        }
    }
}
