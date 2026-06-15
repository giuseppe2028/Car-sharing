package it.polito.wa2.trackingservice.dtos

import com.uber.h3core.util.LatLng
import it.polito.wa2.trackingservice.entities.TrackingData
import it.polito.wa2.trackingservice.entities.TrackingMapData
import it.polito.wa2.trackingservice.utils.calculateBoundaryOfCell
import it.polito.wa2.trackingservice.utils.calculateCell
import jakarta.validation.constraints.NotNull
import org.springframework.validation.annotation.Validated
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date

@Validated
data class TrackingMapDataDTO(

    @field:NotNull(message = "month cannot be null")
    val month: Int,

    @field:NotNull(message = "year cannot be null")
    val year: Int,


    @field:NotNull(message = "id Area cannot be null")
    val coordinate:List<LatLng>,

    @field:NotNull(message = "count cannot be null")
    val count:Long
)


fun TrackingMapData.toDTO() : TrackingMapDataDTO {
    return TrackingMapDataDTO(
        month = this.month,
        year = this.year,
        coordinate = calculateBoundaryOfCell(this.idArea),
        count = this.count
    )
}