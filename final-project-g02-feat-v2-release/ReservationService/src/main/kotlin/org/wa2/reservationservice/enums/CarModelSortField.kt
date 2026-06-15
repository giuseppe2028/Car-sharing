package org.wa2.reservationservice.enums

enum class CarModelSortField(val field: String) {
    MODEL("model"),
    DISPLACEMENT("displacement"),
    DOORS("doors"),
    YEAR("modelYear"),
    BRAND("brand"),
    SEATING_CAPACITY("seats"),
    STARTING_PRICE("dailyPrice"),
    TRASMISSION("transmission");
}