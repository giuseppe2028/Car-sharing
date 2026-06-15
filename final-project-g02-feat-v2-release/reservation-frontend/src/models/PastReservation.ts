
export interface PastReservation {
    id: number;
    start_date: string;
    scheduled_end_date: string;
    delivered_date: string;
    user_id: number;
    vehicle_id: number;
    vehicle_evaluation: number;
    status: string;
    evaluation_description: string;
    pickupAddress: string;
    pickoffAddress: string;
}
