// Tieni i campi opzionali con "?" per tollerare differenze lato BE
export type RouteStat = {
    pickup: string;
    dropoff: string;
    count: number;
};

export type LastEvaluationDTO = {
    deliveredAt: string; // ISO string
    score: number;
    description?: string | null;
};

export type LastDefectDTO = {
    date: string; // ISO string
    description: string;
};

export type VehicleAnalyticsDTO = {
    vehicleId: number;
    licensePlate: string;
    availability: string;
    kilometersTravelled: number;
    pendingCleaning: boolean;
    pendingRepairsFlag: boolean;
    minimumScore: number;

    averageEvaluation?: number | null;
    ratingsCount: number;
    meetsMinimumScore: boolean;

    totalReservationsCount: number;
    completedReservationsCount: number;
    canceledReservationsCount: number;
    deletedReservationsCount: number;

    averagePlannedDurationDays?: number | null;
    mostFrequentRoute?: RouteStat | null;
    lastReservationDeliveredAt?: string | null;
    lastEvaluation?: LastEvaluationDTO | null;

    maintenancePendingCount: number;
    maintenanceCompletedCount: number;
    nextScheduledMaintenanceDate?: string | null;

    pastDefectsCount: number;
    lastDefect?: LastDefectDTO | null;

    activeReservationsOpenCount?: number;
    daysSinceLastDelivery?: number | Date | null;
};
