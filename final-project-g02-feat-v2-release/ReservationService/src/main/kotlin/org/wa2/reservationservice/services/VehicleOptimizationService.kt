package org.wa2.reservationservice.services

import org.wa2.reservationservice.dtos.OptimizedVehicleDTO

interface VehicleOptimizationService {
    fun getOptimizedVehiclesForReassignment(reservationId: Long): List<OptimizedVehicleDTO>
}