package it.polito.wa2.trackingservice.service

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
//
@Component
class TrackingMapDataRunner(
    private val trackingMapDataService: TrackingMapDataService
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        println(">>> Avvio TrackingMapDataRunner, inserisco frequented areas...")
        trackingMapDataService.insertFrequentedArea()
    }
}


/*
* When deploy
*
* @Component
public class MonthlyTaskScheduler {

    @Scheduled(cron = "0 0 0 1 * ?")
    public void monthlyTask() {
        trackingMapDataService.insertFrequentedArea()
    }
}
*
* */