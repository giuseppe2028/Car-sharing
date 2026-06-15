export interface MaintenanceRecordRequest {
    description: string;
    scheduledMaintenanceDate: Date;
    endMaintenanceDate:Date;
}

export interface CheckoutFormData {
    vehicleEvaluation: number;
    vehicleEvaluationDescription: string;
    kilometersDriven: number;
    finalKilometers: number;
    cleanlinessScore: number;
    cleanlinessNotes: string;
    damageAssessment: string;
    hasDamage: boolean;
    actualReturnDate: Date;
    staffNotes: string;
    maintenanceRecords: MaintenanceRecordRequest[];
}

export interface CheckoutResponse {
    message: string;
    reservationId: number;
    vehicleId: number;
    customerReliabilityImpact: string;
    maintenanceRequired: boolean;
    affectedReservationsCount?: number;
    reassignmentWarning?: string;
    maintenanceRecordsCreated?: number;
}