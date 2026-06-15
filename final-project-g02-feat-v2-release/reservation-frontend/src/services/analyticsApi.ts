import {GeneralAnalytics} from "../models/GeneralAnalytics.ts";
import {VehicleAnalyticsDTO} from "../models/VehicleAnalytics.ts";
import { PaymentAnalyticsDTO } from "../models/PaymentAnalytics";


const API_BASE_URL_RESERVATION =
    import.meta.env.VITE_ENV === 'docker'
        ? 'http://localhost:8083/api/v1/analytics'
        : '/api/v1/analytics';

export const getGeneralAnalytics = async (
    csrf: string
): Promise<GeneralAnalytics> => {
    const response = await fetch(`${API_BASE_URL_RESERVATION}/stats/general`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf,
        },
    });

    if (!response.ok) {
        throw new Error("Failed to fetch analytics data");
    }

    return await response.json();
}

export async function getVehicleAnalytics(vehicleId: number, csrf: string): Promise<VehicleAnalyticsDTO> {
    const resp = await fetch(`${API_BASE_URL_RESERVATION}/stats/vehicle/${vehicleId}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf,
        },
        credentials: "include",
    });

    if (!resp.ok) {
        const text = await resp.text().catch(() => "");
        throw new Error(`API - getVehicleAnalytics(${vehicleId}) failed: ${resp.status} ${text}`);
    }

    return resp.json();
}

export async function getPaymentAnalytics(csrf: string): Promise<PaymentAnalyticsDTO> {
    const resp = await fetch(`${API_BASE_URL_RESERVATION}/stats/payments`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf,
        },
        credentials: "include",
    });

    if (!resp.ok) {
        const t = await resp.text().catch(() => "");
        throw new Error(`API - getPaymentAnalytics failed: ${resp.status} ${t}`);
    }

    return resp.json();
}