package it.polito.wa2.trackingservice.utils

import com.uber.h3core.H3Core
import com.uber.h3core.util.LatLng
import java.time.Duration


fun calculateCell(lat:Double,lon:Double,resolution:Int): Long {
    val H3Instance: H3Core =  H3Core.newInstance()

    require(lat in -90.0..90.0) { "Latitude must be between -90 and 90.0" }
    require(lon in -180.0..180.0) { "Longitude must be between -180 and 180." }
    require(resolution in 0..15){"Resolution must be between 0 and 15 "}
    try {
        return H3Instance.latLngToCell(lat, lon, resolution)
    }
    catch (e: Exception) {
        throw e
    }
}

fun computeAreaMap(list: List<WayPoint>, res: Int): MutableMap<Long, AreaInfo> {

    require(res > 0) { "Error in function computeAreaMap: The resolution must be greater than 0." }
    if (list.isEmpty()) {
        throw IllegalArgumentException("Error in function computeAreaMapThe list must contain at least one WayPoint.")
    }

    val mapOfAreas = mutableMapOf<Long, AreaInfo>() //AreaInfo useful to store information for each area
    var pointer1 = 0

    try {
        var currentCell = calculateCell(list[pointer1].latitude, list[pointer1].longitude, res)
        var temp = AreaInfo(Duration.ZERO, 1, list[pointer1].timestamp) // have 1 entry in current cell

        mapOfAreas[currentCell] = temp
        //println("here: ${mapOfAreas[currentCell]}")

        for (pointer2 in 1 until list.size) {
            val nextCell = calculateCell(list[pointer2].latitude, list[pointer2].longitude, res)
            if (currentCell != nextCell) {  // found point in cell != current cell

                if (nextCell in mapOfAreas) {   // entry in map for next cell, increm cntr for # pts
                    val areaInfo = mapOfAreas[currentCell]!!
                    areaInfo.incrementEntriesCount()
                } else {  // no entry in map for next cell, create object AreaInfo for next cell
                    temp = AreaInfo(Duration.ZERO, 1, list[pointer2].timestamp)
                    mapOfAreas[nextCell] = temp
                }

                // for current cell, update timeSpentInArea with new duration
                val duration = Duration.between(list[pointer1].timestamp, list[pointer2].timestamp)
                mapOfAreas[currentCell]!!.timeSpentInArea =
                    mapOfAreas.getOrDefault(currentCell, AreaInfo(Duration.ZERO, 1, list[pointer1].timestamp))
                        .timeSpentInArea.plus(duration)

                pointer1 = pointer2
                currentCell = nextCell

            } else {   // point in same cell, increm cntr for # pts
                val areaInfo = mapOfAreas[currentCell]!!
                areaInfo.incrementEntriesCount()
            }
        }

        val duration = Duration.between(list[pointer1].timestamp, list[list.size - 1].timestamp)
        mapOfAreas[currentCell]!!.timeSpentInArea =
            mapOfAreas.getOrDefault(currentCell, AreaInfo(Duration.ZERO, 1, list[pointer1].timestamp)).timeSpentInArea.plus(
                duration
            )   // add to duration the time spent in the same last hexago

    } catch (e: IndexOutOfBoundsException) {
        throw IllegalArgumentException("Error in function computeAreaMap: Index out of bounds while processing the WayPoint list.", e)
    } catch (e: IllegalArgumentException) {
        throw IllegalArgumentException("Error in function computeAreaMap: Invalid argument while processing the WayPoint list.", e)
    } catch (e: Exception) {
        throw RuntimeException("Error in function computeAreaMap: Unexpected error while processing the WayPoint list.", e)
    }
    return mapOfAreas
}


fun calculateBoundaryOfCell(idCell:Long): List<LatLng> {

    val H3Instance: H3Core =  H3Core.newInstance()
    try {
        return H3Instance.cellToBoundary(idCell)
    }
    catch (e: Exception) {
        throw e
    }
}