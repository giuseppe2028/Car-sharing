package org.wa2.reservationservice.unit.util

import org.wa2.reservationservice.dtos.CreateVehicleDTO
import org.wa2.reservationservice.dtos.ModifyVehicleDTO
import org.wa2.reservationservice.dtos.ReservationDTOs.CreateReservationDTO
import org.wa2.reservationservice.entities.*
import org.wa2.reservationservice.enums.*
import org.wa2.reservationservice.networkData.UserResponse
import java.text.SimpleDateFormat
import java.util.*


fun createTestVehicle(): Vehicle = Vehicle(
    id = 1,
    carModel = createTestCarModel(),
    licensePlate = "XYZ123",
    vin = "12345678901234567",
    availability = "AVAILABLE",
    kilometersTravelled = 12000.0,
    pendingCleaning = false,
    pendingRepairs = false,
    minimumScore = 1
)

fun createTestCreateVehicleDTO(): CreateVehicleDTO {
    return CreateVehicleDTO(
        carModel = "Toyota Yaris",
        licensePlate = "XYZ123",
        vin = "12345678901234567",
        availability = Availability.AVAILABLE.toString(),
        kilometersTravelled = 12000.0,
        pendingCleaning = false,
        pendingRepairs = false,
        minimumScore = 1
    )
}

fun createTestModifyVehicleDTO(): ModifyVehicleDTO {
    return ModifyVehicleDTO(
        id = 1L,
        licensePlate = "AB123CD",
        vin = "VIN1234567890",
        carModel = "ModelX",
        availability = Availability.AVAILABLE.toString(),
        kilometersTravelled = 100.0,
        pendingRepairs = false,
        pendingCleaning = false,
        minimumScore = 1
    )
}

fun createTestReservation(): CreateReservationDTO = CreateReservationDTO(
    startDate = Date(),
    scheduledEndDate = Date(System.currentTimeMillis() + 86400000),
    pickupAddress = "Turin",
    pickoffAddress = "Turin",
    vehicleId = 1,
    userId = 1,
    totalAmount = 10.0,
    billingAddress = "via roma 2",
    country = "IT",
    zipCode = "5456",
)

fun createTestCarModel(): CarModel = CarModel(
    brand = "Toyota",
    model = "Yaris",
    modelYear = 2022,
    segment = "B",
    infotainmentOptions = listOf("Android Auto"),
    safetyFeatures = listOf("Lane Assist"),
    doors = 5,
    seats = 5,
    luggageCapacity = 300,
    category = "Hatchback",
    engineType = EngineType.HYBRID.name,
    transmission = Transmission.AUTOMATIC.name,
    drivetrain = DriveTrain.FWD.name,
    displacement = 1.5,
    airConditioning = true,
    dailyPrice = 40.0
)

fun createTestActiveReservationModel() = ActiveReservationModel(
    userId = 1,
    startDate = Date(),
    scheduledEndDate = Date(System.currentTimeMillis() + 86400000),
    pickupAddress = "Turin",
    pickoffAddress = "Turin",
    vehicle = createTestVehicle(),
    releaseDate = Date(System.currentTimeMillis() + (86400000*10)) //after 10 days
)

fun createTestPastReservationModel() = PastReservationModel(
    id = 1,
    userId = 1,
    startDate = Date(),
    scheduledEndDate = Date(System.currentTimeMillis() + 86400000),
    pickupAddress = "Turin",
    pickoffAddress = "Turin",
    vehicle = createTestVehicle(),
    status = ReservationStatus.PENDING,
    evaluationDescription = "description",
    deliveredDate = Date(),
    vehicleEvaluation = 2,
)

fun createTestUserResponse(): UserResponse = UserResponse(
    id = 1,
    name = "Mario Rossi",
    mail = "MarioRossi@mail.com",
    reliabilityScore = 3,
    username = "Mario123",
    surname = "Rossi",
    drivingLicense = "AB123",
    birthdate = Date(1998,12,23),
    role = "Role",
    numRentals = 2,
)

fun createTestReservationDTO(
    vehicleId: Long,
    userId: Long = 1L,
    startDate: String = "2025-06-01",
    scheduledEndDate: String = "2025-06-10",
    pickupAddress: String = "Turin",
    pickoffAddress: String = "Turin"
): CreateReservationDTO {
    return CreateReservationDTO(
        vehicleId = vehicleId,
        userId = userId,
        startDate = SimpleDateFormat("yyyy-MM-dd").parse(startDate),
        scheduledEndDate = SimpleDateFormat("yyyy-MM-dd").parse(scheduledEndDate),
        pickupAddress = pickupAddress,
        pickoffAddress = pickoffAddress,
        totalAmount = 10.0,
        billingAddress = "via roma 2",
        country = "IT",
        zipCode = "5456",
    )
}

fun createMaintenanceRecord() = MaintenanceRecord(
    id = 5L,
    description = "some dummy description",
    scheduledMaintenanceDate = Date(2025, 4, 2),
    requestMaintenanceDate = Date(2025,3,25),
    status = Status.PENDING,
    endMaintenanceDate = Date(2025, 4, 4),
)

fun createTestVehicleNote() = VehicleNote(
    id = 1L,
    noteDate = Date(2025, 3, 30),
    note = "this is a dummy note",
    author = "auther name"
)