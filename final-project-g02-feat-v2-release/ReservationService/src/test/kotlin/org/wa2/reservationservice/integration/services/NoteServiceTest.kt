package org.wa2.reservationservice.integration.services

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.wa2.reservationservice.dtos.CarModelDTO
import org.wa2.reservationservice.dtos.CreateVehicleDTO
import org.wa2.reservationservice.dtos.InsertNoteDTO
import org.wa2.reservationservice.dtos.ModifyNoteDTO
import org.wa2.reservationservice.enums.VehicleNotesSortField
import org.wa2.reservationservice.exceptions.LimitPageNotValidException
import org.wa2.reservationservice.exceptions.NoteNotFoundException
import org.wa2.reservationservice.exceptions.SortNotValidException
import org.wa2.reservationservice.exceptions.VehicleNotFoundException
import org.wa2.reservationservice.integration.IntegrationTest
import org.wa2.reservationservice.repositories.CarModelRepository
import org.wa2.reservationservice.repositories.NoteRepository
import org.wa2.reservationservice.repositories.VehicleRepository
import org.wa2.reservationservice.services.CarModelService
import org.wa2.reservationservice.services.NoteService
import org.wa2.reservationservice.services.VehicleService
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals

@Transactional
class NoteServiceTest: IntegrationTest() {


    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var carmodelService: CarModelService

    @Autowired
    private lateinit var noteService: NoteService

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Autowired
    private lateinit var carModelRepository: CarModelRepository

    @Autowired
    private lateinit var noteRepository:NoteRepository

    @BeforeEach
    fun cleanBefore(){
        noteRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }

    @AfterEach
    fun cleanAfter(){
        noteRepository.deleteAll()
        vehicleRepository.deleteAll()
        carModelRepository.deleteAll()
    }

    val createVehicleDTO = CreateVehicleDTO(
        carModel = "Tesla",
        licensePlate = "asdfghjklasdfghjk",
        vin = "asdfghjklasdfghjk",
        availability = "AVAILABLE",
        minimumScore = 2,
        pastDefects = listOf(),
        kilometersTravelled = 300.2,
        pendingRepairs = false,
        pendingCleaning = false,
    )

    val createCarModelDTO = CarModelDTO(
        model = "Tesla",
        brand = "Tesla",
        modelYear = 2000,
        infotainmentOptions = listOf(),
        safetyFeatures = listOf(),
        id = 1,
        displacement = 100.0,
        transmission = "MANUAL",
        dailyPrice = 20.0,
        drivetrain = "FWD",
        engineType = "DIESEL",
        seats = 4,
        doors = 4,
        segment = "Segment",
        category = "SUV",
        airConditioning = false,
        luggageCapacity = 4
    )
    val noteDTO = InsertNoteDTO(
    note = "Test note description for reservation.",
    noteDate = Date(),  // Puoi usare la data corrente per esempio
    author = "John Doe",
    vehicleId = 1L
    )

    val noteDTO1 = InsertNoteDTO(
        note = "Test note description for reservation.",
        noteDate = Date(),  // Puoi usare la data corrente per esempio
        author = "John Doe",
        vehicleId = 2L
    )

    val modifyNoteDTO = ModifyNoteDTO(
        id = 1L,
        note = "Updated note after inspection.",
        noteDate = Date(), // data attuale, oppure specifica con SimpleDateFormat se vuoi una precisa
        author = "Jane Smith",
        vehicleId = 2L
    )


    @Test
    fun `getAllNotes returns note list`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createVehicleDTOReturn2 = vehicleService.insertVehicle(createVehicleDTO.apply {  licensePlate = "asdfghjklasdfghja";vin = "asdfghjalasdfghjk"})
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)
        val insertNoteDTO1 = noteService.insertNote(noteDTO1.apply { vehicleId = createVehicleDTOReturn2.id },createVehicleDTOReturn2.id)

        val res = noteService.getAllNotes(
            2, 0,
            startingDate = null,
            endingDate = null,
            author = null,
            vehicleId = createVehicleDTOReturn.id,
            sort = null,
            order = null
        )
        val content = res.content.first()
//TODO vedere se è possibile aggiustare il fatto di mettere l'id dell'utente per inserire una nota
        assertEquals(2, res.size)
        assertEquals(insertNoteDTO.note,content.note)
        assertEquals(insertNoteDTO.noteDate,content.noteDate)
        assertEquals(insertNoteDTO.author,content.author)

    }

    @Test
    fun `getAllNotes - VehicleNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<VehicleNotFoundException> {
            noteService.getAllNotes(
                2, 0,
                startingDate = null,
                endingDate = null,
                author = null,
                vehicleId = 99L,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `getAllNotes - LimitPageNotValidException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<LimitPageNotValidException> {
            noteService.getAllNotes(
                0, 0,
                startingDate = null,
                endingDate = null,
                author = null,
                vehicleId = createVehicleDTOReturn.id,
                sort = null,
                order = null
            )
        }
    }

    @Test
    fun `getAllNotes - SortNotValidException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<SortNotValidException> {
            noteService.getAllNotes(
                1, 0,
                startingDate = null,
                endingDate = null,
                author = null,
                vehicleId = createVehicleDTOReturn.id,
                sort = VehicleNotesSortField.DATE,
                order = "a"
            )
        }
    }

    @Test
    fun `getNote returns note`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createVehicleDTOReturn2 = vehicleService.insertVehicle(createVehicleDTO.apply {  licensePlate = "asdfghjklasdfghja";vin = "asdfghjalasdfghjk"})
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId =  createVehicleDTOReturn.id },createVehicleDTOReturn.id)

        val res = noteService.getNote(insertNoteDTO.id,createVehicleDTOReturn.id)

        assertEquals(insertNoteDTO.note,res.note)
        assertEquals(insertNoteDTO.noteDate,res.noteDate)
        assertEquals(insertNoteDTO.author,res.author)

    }

    @Test
    fun `getNote - VehicleNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)
        assertThrows<VehicleNotFoundException> {
            noteService.getNote(insertNoteDTO.id,99L)
        }
    }

    @Test
    fun `getNote - NoteNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)
        assertThrows<NoteNotFoundException> {
            noteService.getNote(99L,createVehicleDTOReturn.id)
        }
    }

    @Test
    fun `insertNote - success`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val createVehicleDTOReturn2 = vehicleService.insertVehicle(createVehicleDTO.apply {  licensePlate = "asdfghjklasdfghja";vin = "asdfghjalasdfghjk"})

        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)

        assertEquals(noteDTO.note,insertNoteDTO.note)
        assertEquals(noteDTO.noteDate,insertNoteDTO.noteDate)
        assertEquals(noteDTO.author,insertNoteDTO.author)

    }

    @Test
    fun `insertNote - ResponseStatusException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<ResponseStatusException> {
            noteService.insertNote(noteDTO,createVehicleDTOReturn.id+1)
        }
    }

    @Test
    fun `insertNote - VehicleNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)

        assertThrows<VehicleNotFoundException> {
            noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id+1 },createVehicleDTOReturn.id+1)
        }
    }

    @Test
    fun `modify - success`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply {  vehicleId = createVehicleDTOReturn.id},createVehicleDTOReturn.id)
        modifyNoteDTO.apply { id = insertNoteDTO.id }
        val modifyNote = noteService.modifyNote(modifyNoteDTO,createVehicleDTOReturn.id,insertNoteDTO.id)

        assertEquals(modifyNoteDTO.note,modifyNote.note)
        assertEquals(modifyNoteDTO.noteDate,modifyNote.noteDate)
        assertEquals(modifyNoteDTO.author,modifyNote.author)
    }

    @Test
    fun `modify - ResponseStatusException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)
        insertNoteDTO.apply {
            vehicleId = createVehicleDTOReturn.id
        }

        assertThrows<ResponseStatusException> {
            noteService.modifyNote(modifyNoteDTO.apply { id = 99L },createVehicleDTOReturn.id,insertNoteDTO.id)
        }
    }

    @Test
    fun `modify - NoteNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)
        val noteDTOtoModify = modifyNoteDTO.copy(id = insertNoteDTO.id + 1, vehicleId = createVehicleDTOReturn.id)

        assertThrows<NoteNotFoundException> {
            noteService.modifyNote(noteDTOtoModify,createVehicleDTOReturn.id,noteDTOtoModify.id)
        }
    }

    @Test
    fun `modify - VehicleNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)
        val noteDTOtoModify = modifyNoteDTO.copy(id = insertNoteDTO.id, vehicleId = createVehicleDTOReturn.id + 1)

        assertThrows<VehicleNotFoundException> {
            noteService.modifyNote(noteDTOtoModify,noteDTOtoModify.vehicleId,noteDTOtoModify.id)
        }
    }

    @Test
    fun `delete - success`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id},createVehicleDTOReturn.id)

        noteService.deleteNote(insertNoteDTO.id,createVehicleDTOReturn.id)

    }

    @Test
    fun `delete - VehicleNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)

        assertThrows<VehicleNotFoundException> {
            noteService.deleteNote(insertNoteDTO.id,createVehicleDTOReturn.id+1)
        }
    }

    @Test
    fun `delete - NoteNotFoundException`() {

        val createCarModel = carmodelService.insertCarModel(carModel = createCarModelDTO)
        val createVehicleDTOReturn = vehicleService.insertVehicle(createVehicleDTO)
        val insertNoteDTO = noteService.insertNote(noteDTO.apply { vehicleId = createVehicleDTOReturn.id },createVehicleDTOReturn.id)

        assertThrows<VehicleNotFoundException> {
            noteService.deleteNote(insertNoteDTO.id,createVehicleDTOReturn.id+1)
        }
    }

}