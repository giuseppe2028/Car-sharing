package org.wa2.reservationservice.unit

import io.mockk.*
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.*
import org.wa2.reservationservice.entities.CarModel
import org.wa2.reservationservice.entities.Vehicle
import org.wa2.reservationservice.entities.VehicleNote
import org.wa2.reservationservice.enums.VehicleNotesSortField
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.NoteNotFoundException
import org.wa2.reservationservice.exceptions.SortNotValidException
import org.wa2.reservationservice.exceptions.VehicleNotFoundException
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.NoteServiceImpl
import org.wa2.reservationservice.unit.util.createTestVehicleNote
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class NoteServiceImplTest {
    /**
     * getAllNotes
     */
    @Test
    fun `getAllNotes - provide valid limit, page and vehicleId, should retrieve all notes`() {
        // ARRANGE
        val limit = 10
        val page = 0
        val vehicleId = 1L
        val vehicleNote : VehicleNote = createTestVehicleNote()
        val pageResult = PageImpl(listOf(vehicleNote))

        val vehicleRepo: VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.existsVehicleById(vehicleId) } returns true
        val noteRepo: NoteRepository = mockk<NoteRepository>()
        every { noteRepo.findAll(any(), PageRequest.of(page, limit)) } returns pageResult

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT
        val result = service.getAllNotes(limit, page, null, null, null, vehicleId, null, null)

        // ASSERT
        assertEquals(1, result.totalElements)
        assertEquals(vehicleNote.id, result.content.first().id)
        verifySequence {
            vehicleRepo.existsVehicleById(vehicleId)
            noteRepo.findAll(any(), PageRequest.of(page, limit))
        }
    }

    @Test
    fun `getAllNotes - provide negative limit, should throw LimitPageNotValidException`() {
        // ARRANGE
        val limit = -1
        val page = 0
        val vehicleId = 1L

        val vehicleRepo: VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.existsVehicleById(vehicleId) } returns true
        val noteRepo: NoteRepository = mockk<NoteRepository>()

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> {
            service.getAllNotes(limit, page, null, null, null, vehicleId, null, null)
        }
        assertEquals("Limit or page must be greater than zero", exception.message)
        verify (exactly = 1) {
            vehicleRepo.existsVehicleById(vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }

    @Test
    fun `getAllNotes - provide negative page, should throw LimitPageNotValidException`() {
        // ARRANGE
        val limit = 10
        val page = -1
        val vehicleId = 1L

        val vehicleRepo: VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.existsVehicleById(vehicleId) } returns true
        val noteRepo: NoteRepository = mockk<NoteRepository>()

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> {
            service.getAllNotes(limit, page, null, null, null, vehicleId, null, null)
        }
        assertEquals("Limit or page must be greater than zero", exception.message)
        verify (exactly = 1) {
            vehicleRepo.existsVehicleById(vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }

    @Test
    fun `getAllNotes - provide negative page and negative limit, should throw LimitPageNotValidException`() {
        // ARRANGE
        val limit = -1
        val page = -1
        val vehicleId = 1L

        val vehicleRepo: VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.existsVehicleById(vehicleId) } returns true
        val noteRepo: NoteRepository = mockk<NoteRepository>()

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<LimitPageNotValidException> {
            service.getAllNotes(limit, page, null, null, null, vehicleId, null, null)
        }
        assertEquals("Limit or page must be greater than zero", exception.message)
        verify (exactly = 1) {
            vehicleRepo.existsVehicleById(vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }


    @Test
    fun `getAllNotes - provide valid sort and invalid order, should throw SortNotValidException`() {
        // ARRANGE
        val limit = 10
        val page = 0
        val vehicleId = 1L

        val vehicleRepo: VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.existsVehicleById(vehicleId) } returns true
        val noteRepo: NoteRepository = mockk<NoteRepository>()

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<SortNotValidException> {
            service.getAllNotes(limit, page, null, null, null, vehicleId, VehicleNotesSortField.AUTHOR, "some value")
        }
        assertEquals("order must be 'asc' or 'desc' when sort is provided", exception.message)
        verify (exactly = 1) {
            vehicleRepo.existsVehicleById(vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }

    /**
     * getNote
     */
    @Test
    fun `getNote - provide valid note id and valid vehicle id, should retrieve corresponding note`() {
        // ARRANGE
        val noteId : Long = 1L
        val vehicleId : Long = 1L
        val note : VehicleNote = VehicleNote(id = noteId, noteDate = Date(2025, 3, 30), note = "this is a dummy note", author = "auther name")

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every {vehicleRepo.existsVehicleById(vehicleId)} returns true
        every {noteRepo.findVehicleNoteByIdAndVehicleId(noteId, vehicleId)} returns note

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT
        val result = service.getNote(noteId, vehicleId)

        // ASSERT
        assertEquals(result, note.toDto())
        verifySequence {
            vehicleRepo.existsVehicleById(vehicleId)
            noteRepo.findVehicleNoteByIdAndVehicleId(noteId, vehicleId)
        }
    }

    @Test
    fun `getNote - provide valid note id and INVALID vehicle id, should throw VehicleNotFoundException`() {
        // ARRANGE
        val noteId : Long = 5L
        val vehicleId : Long = 1L

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every {vehicleRepo.existsVehicleById(vehicleId)} returns false

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<VehicleNotFoundException> {
            service.getNote(noteId, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Vehicle is not found")

        verify (exactly = 1) {
            vehicleRepo.existsVehicleById(vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }

    @Test
    fun `getNote - provide INVALID note id and valid vehicle id, should throw NoteNotFoundException`() {
        // ARRANGE
        val noteId : Long = 1L
        val vehicleId : Long = 1L

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every {vehicleRepo.existsVehicleById(vehicleId)} returns true
        every {noteRepo.findVehicleNoteByIdAndVehicleId(noteId, vehicleId)} returns null

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<NoteNotFoundException> {
            service.getNote(noteId, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error: Vehicle note not found")
        verifySequence {
            vehicleRepo.existsVehicleById(vehicleId)
            noteRepo.findVehicleNoteByIdAndVehicleId(noteId, vehicleId)
        }
    }

    /**
     * insertNote
     */
    @Test
    fun `insertNote - provide valid noteDTO and valid vehicleId, should insert new note`() {
        val vehicleId : Long = 1L
        val noteDTO : InsertNoteDTO = InsertNoteDTO(note="this is a note", noteDate = Date(2025, 3, 30), author="author name", vehicleId = vehicleId )

        val car : CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)

        val vehicle : Vehicle = Vehicle(id = vehicleId,carModel = car,licensePlate = "AB123CD",vin = "111122223333444445",
            availability = "AVAILABLE",kilometersTravelled = 1200.00,pendingCleaning = false,pendingRepairs = false,minimumScore = 1)
        val note : VehicleNote = VehicleNote(id = 1L, noteDate = Date(2025, 3, 30), note = "this is a dummy note", author = "author name")
        note.apply {
            this.vehicle = vehicle
        }

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { vehicleRepo.findVehicleById(noteDTO.vehicleId) } returns vehicle
        every { noteRepo.save(any()) } returns note

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT
        val result = service.insertNote(noteDTO, vehicleId)
        // ASSERT
        assertEquals(result, note.toDTO())
        verifySequence {
            vehicleRepo.findVehicleById(noteDTO.vehicleId)
            noteRepo.save(any())
        }
    }

    @Test
    fun `insertNote - provide noteDTO and vehicleId (not matching the id of noteDTO), should throw ResponseStatusException`() {
        val vehicleId : Long = 1L
        val dummyVehicleId : Long = 2L
        val noteDTO : InsertNoteDTO = InsertNoteDTO(note="this is a note", noteDate = Date(2025, 3, 30), author="author name", vehicleId = dummyVehicleId )

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<ResponseStatusException> {
            service.insertNote(noteDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("ID mismatch between path and body")
        verify {
            vehicleRepo wasNot Called
            noteRepo  wasNot Called
        }
    }

    @Test
    fun `insertNote - provide note DTO and INVALID vehicle id, should throw VehicleNotFoundException`() {
        val vehicleId : Long = 2L
        val noteDTO : InsertNoteDTO = InsertNoteDTO(note="this is a note", noteDate = Date(2025, 3, 30), author="author name", vehicleId = vehicleId )

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { vehicleRepo.findVehicleById(noteDTO.vehicleId) } returns null

        val service = NoteServiceImpl(noteRepo, vehicleRepo)
        // ACT & ASSERT
        val exception = assertFailsWith<VehicleNotFoundException> {
            service.insertNote(noteDTO, vehicleId)
        }
        Assertions.assertThat(exception.message).contains("Error: Vehicle not found")
        verify (exactly = 1) {
            vehicleRepo.findVehicleById(noteDTO.vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }


    /**
     * modifyNote
     */
    @Test
    fun `modifyNote - provide valid noteDTO, vehicle id and note id, should modify the corresponding note`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val noteId : Long = 1L
        val note : ModifyNoteDTO = ModifyNoteDTO(id = noteId, note = "this is a note", noteDate = Date(2025, 4, 30), author = "author name", vehicleId = vehicleId)

        val car : CarModel = CarModel(id = 1L, brand = "Fiat", model = "Panda", modelYear = 1980, segment = null, doors = 4,
            infotainmentOptions = listOf("radio", "handsfree"), safetyFeatures = listOf("seatbelt", "ABS"), seats = 5, luggageCapacity = 300,
            category = "everyday", engineType = "petrol", transmission = "manual", drivetrain = "FWD", displacement = 1200.00, airConditioning = true, dailyPrice = 99.90)
        val vehicle : Vehicle = Vehicle(id = vehicleId,carModel = car,licensePlate = "AB123CD",vin = "111122223333444445",
            availability = "AVAILABLE",kilometersTravelled = 1200.00,pendingCleaning = false,pendingRepairs = false,minimumScore = 1)

        val vehicleNote : VehicleNote = VehicleNote(id = noteId, noteDate = Date(2025, 4, 30), note = "this is a note", author = "author name")
        vehicleNote.apply { this.vehicle = vehicle }

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { noteRepo.existsVehicleNotesById(note.id) } returns true
        every { vehicleRepo.findVehicleById(vehicleId)  } returns vehicle
        every { noteRepo.save(any()) } returns vehicleNote

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT
        val result = service.modifyNote(note, vehicleId, noteId)

        // ASSERT
        assertEquals(result, vehicleNote.toDTO())
        verifySequence {
            noteRepo.existsVehicleNotesById(note.id)
            vehicleRepo.findVehicleById(vehicleId)
            noteRepo.save(any())
        }
    }

    @Test
    fun `modifyNote - provide noteDTO, vehicle id and note id (not matching the id of noteDTO), should throw ResponseStatusException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val noteId : Long = 1L
        val dummyNoteId : Long = 2L
        val note : ModifyNoteDTO = ModifyNoteDTO(id = noteId, note = "this is a note", noteDate = Date(2025, 4, 30), author = "author name", vehicleId = vehicleId)

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { noteRepo.existsVehicleNotesById(note.id) } returns true

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<ResponseStatusException> {
            service.modifyNote(note, vehicleId, dummyNoteId)
        }
        Assertions.assertThat(exception.message).contains("Note ID mismatch between path and body")

        // ASSERT
        verify {
            noteRepo wasNot Called
            vehicleRepo wasNot Called
        }
    }

    @Test
    fun `modifyNote - provide noteDTO, vehicle id and INVALID note id, should throw NoteNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val noteId : Long = 1L
        val note : ModifyNoteDTO = ModifyNoteDTO(id = noteId, note = "this is a note", noteDate = Date(2025, 4, 30), author = "author name", vehicleId = vehicleId)

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { noteRepo.existsVehicleNotesById(note.id) } returns false

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<NoteNotFoundException> {
            service.modifyNote(note, vehicleId, noteId)
        }
        Assertions.assertThat(exception.message).contains("Error: Vehicle note not found")
        verify (exactly = 1) {
            noteRepo.existsVehicleNotesById(note.id)
        }
        verify {
            vehicleRepo wasNot Called
        }
    }

    @Test
    fun `modifyNote - provide noteDTO, invalid vehicleId and valid note id, should throw VehicleNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 2L
        val noteId : Long = 1L
        val note : ModifyNoteDTO = ModifyNoteDTO(id = noteId, note = "this is a note", noteDate = Date(2025, 4, 30), author = "author name", vehicleId = vehicleId)

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { noteRepo.existsVehicleNotesById(note.id) } returns true
        every { vehicleRepo.findVehicleById(vehicleId)  } returns null

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<VehicleNotFoundException> { service.modifyNote(note, vehicleId, noteId) }
        Assertions.assertThat(exception.message).contains("Error: Vehicle not found")
        verifySequence {
            noteRepo.existsVehicleNotesById(note.id)
            vehicleRepo.findVehicleById(vehicleId)
        }
    }

    /**
     * deleteNote
     */
    @Test
    fun `deleteNote - provide valid noteId and vehicleId, should remove the corresponding note`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val noteId : Long = 1L

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { vehicleRepo.existsById(vehicleId) } returns true
        every { noteRepo.existsVehicleNotesById(noteId)  } returns true
        every { noteRepo.deleteVehicleNoteById(noteId) } returns Unit

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT
        service.deleteNote(noteId, vehicleId)

        // ASSERT
        verifySequence {
            vehicleRepo.existsById(vehicleId)
            noteRepo.existsVehicleNotesById(noteId)
            noteRepo.deleteVehicleNoteById(noteId)
        }
    }

    @Test
    fun `deleteNote - provide valid noteId and invalid vehicleId, should throw VehicleNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 2L
        val noteId : Long = 1L

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()
        every { vehicleRepo.existsById(vehicleId) } returns false

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT
        val exception = assertFailsWith<VehicleNotFoundException> { service.deleteNote(noteId, vehicleId) }
        Assertions.assertThat(exception.message).contains("Error: Vehicle not found")

        // ASSERT
        verify (exactly = 1) {
            vehicleRepo.existsById(vehicleId)
        }
        verify {
            noteRepo wasNot Called
        }
    }

    @Test
    fun `deleteNote - provide invalid noteId and valid vehicleId, should throw NoteNotFoundException`() {
        // ARRANGE
        val vehicleId : Long = 1L
        val noteId : Long = 1L

        val noteRepo : NoteRepository = mockk<NoteRepository>()
        val vehicleRepo : VehicleRepository = mockk<VehicleRepository>()

        every { vehicleRepo.existsById(vehicleId) } returns true
        every { noteRepo.existsVehicleNotesById(noteId)  } returns false

        val service = NoteServiceImpl(noteRepo, vehicleRepo)

        // ACT & ASSERT
        val exception = assertFailsWith<NoteNotFoundException> { service.deleteNote(noteId, vehicleId) }
        Assertions.assertThat(exception.message).contains("Error: Vehicle note not found")

        verifySequence {
            vehicleRepo.existsById(vehicleId)
            noteRepo.existsVehicleNotesById(noteId)
        }
    }
}