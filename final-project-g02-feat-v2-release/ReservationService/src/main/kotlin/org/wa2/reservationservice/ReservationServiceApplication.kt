package org.wa2.reservationservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ReservationServiceApplication
 
fun main(args: Array<String>) {
    runApplication<ReservationServiceApplication>(*args)
}
