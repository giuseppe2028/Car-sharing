// models/GeneralAnalytics.ts
export interface RouteStat {
    pickup: string;
    dropoff: string;
    count: number;
}

export interface VehicleRating {
    vehicleId: number;
    licensePlate: string | null;
    averageScore: number;
    ratingsCount: number;
    carModel: string|null;
}

export interface CityStat {
    city: string;
    count: number;
}

export interface Reservation {
    id: number;
    createdAt: string | null;
    startDate: number[];           // es. [2025, 9, 20]
    licensePlate: string;
    carModel: string;
    scheduledEndDate: number[];
    deliveredDate: number[];
    userId: number;
    pickupAddress: string;
    dropoffAddress: string;
    vehicleId: number;
    evaluationScore: number;
    status: string;
    evaluationDescription: string;
    event: string;
    aggKey: string;
}

export interface GeneralAnalytics {
    maxPickupCity: CityStat | null;
    maxDropoffCity: CityStat | null;
    maxRoute: CityStat | null;

    avgDuration: number;

    bestEval: Reservation | null;
    worstEval: Reservation | null;

    reservationCountsByStatus: Record<string, number> | null;
    maintenanceCountsByStatus: Record<string, number> | null;
}
