
export class HistoryReservation {
    reservationId: number;
    startDate: string;
    scheduledEndDate: string;
    deliveredDate?: string;
    pickupAddress: string;
    pickoffAddress: string;
    userId: number;
    licensePlate: string;
    vehicleEvaluation?: number;
    status: 'COMPLETED' | 'DELETED' | 'CANCELLED';
    hasDamage: boolean = false;
    requiredCleaning: boolean = false;
    requiredRepairs: boolean = false;
    evaluationDescription?: string;
    kilometersDriven?: number;
    finalKilometers?: number;
    cleanlinessScore?: number;
    cleanlinessNotes?: string;
    damageAssessment?: string;
    estimatedCleaningTime?: number; // in hours
    estimatedRepairTime?: number; // in hours
    staffNotes?: string;


    constructor(id: number, start_date: string, staffNotes: string,  estimatedRepairTime: number, estimatedCleaningTime: number, cleanlinessNotes: string, damageAssessment: string, kilometersDriven: number, cleanlinessScore: number,  finalKilometers: number, hasDamage: boolean, requiredCleaning: boolean, requiredRepairs: boolean, scheduled_end_date: string, user_id: number, pickoffAddress: string, pickupAddress: string, vehicle_name: string, status: 'COMPLETED' | 'DELETED' | 'CANCELLED', delivered_date?: string, vehicleEvaluation?: number, evaluation_description?: string) {
        this.reservationId = id;
        this.startDate = start_date;
        this.scheduledEndDate = scheduled_end_date;
        this.deliveredDate = delivered_date;
        this.pickupAddress = pickupAddress;
        this.pickoffAddress = pickoffAddress;
        this.userId = user_id;
        this.status = status;
        this.licensePlate = vehicle_name;
        this.vehicleEvaluation = vehicleEvaluation;
        this.evaluationDescription = evaluation_description;
        this.hasDamage = hasDamage;
        this.requiredCleaning = requiredCleaning;
        this.requiredRepairs = requiredRepairs;
        this.kilometersDriven = kilometersDriven;
        this.finalKilometers = finalKilometers;
        this.cleanlinessScore = cleanlinessScore;
        this.cleanlinessNotes = cleanlinessNotes;
        this.damageAssessment = damageAssessment;
        this.estimatedCleaningTime = estimatedCleaningTime;
        this.estimatedRepairTime = estimatedRepairTime;
        this.staffNotes = staffNotes;
    }
}

