export class ActiveReservation {
    id: number;
    startDate: string;
    scheduledEndDate: string;
    releaseDate?: string;
    pickupAddress: string;
    reservationStatus: string;
    pickupTime: string;
    pickoffAddress: string;
    userId: number;
    username: string;
    reservationId: number;
    licensePlate: string;
    createdAt: string;
    vehicleId: number;
    reassignmentRequired?: boolean;


    constructor(id: number, start_date: string, vehicleId: number, username: string, reassignmentRequired: boolean, reservationId: number, reservationStatus: string, pickupTime: string, scheduled_end_date: string, user_id: number, licensePlate: string, created_at: string, pickupAddress: string, pickoffAddress: string, checkInDate?: string,  ) {
        this.id = id;
        this.startDate = start_date;
        this.scheduledEndDate = scheduled_end_date;
        this.userId = user_id;
        this.reservationStatus = reservationStatus;
        this.pickupTime = pickupTime;
        this.reservationId = reservationId;
        this.releaseDate = checkInDate;
        this.pickupAddress = pickupAddress;
        this.pickoffAddress = pickoffAddress;
        this.licensePlate = licensePlate;
        this.createdAt = created_at;
        this.vehicleId = vehicleId;
        this.username = username;
        this.reassignmentRequired = reassignmentRequired;
    }
}