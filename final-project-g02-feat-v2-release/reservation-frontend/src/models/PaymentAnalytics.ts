export interface PaymentAnalyticsDTO {
    totalCreated: number;
    totalPaid: number;
    totalCompleted: number;
    totalCancelled: number;
    gmvCompleted: number;
    avgTicketCompleted: number;
}
