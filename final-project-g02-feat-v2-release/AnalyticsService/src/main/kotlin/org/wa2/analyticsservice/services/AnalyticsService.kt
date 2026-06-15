package org.wa2.analyticsservice.services


interface AnalyticsService {

    fun getAnalytics()

    fun getVehicleAnalytics(vehicleId: Long)

}