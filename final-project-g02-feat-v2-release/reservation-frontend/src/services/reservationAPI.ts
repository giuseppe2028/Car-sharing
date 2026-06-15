import {ActiveReservation} from "../models/ActiveReservation.ts";
import {HistoryReservation} from "../models/HistoryReservation.ts";
import {Paginated} from "../models/Pagination.ts";


const API_BASE_URL_RESERVATION =
    import.meta.env.VITE_ENV === 'docker'
        ? 'http://localhost:8083/api/v1/reservation'
        : '/api/v1/reservation';


export const rentCarModel = async (
    userId: number,
    carModelId: number,
    startDate: string,
    endDate: string,
    pickupTime: string,
    pickupAddress: string,
    pickoffAddress: string,
    totalAmount: number,
    billingAddress: string,
    zipCode: string,
    country: string,
    csrf: string
) => {
    const response = await fetch(`${API_BASE_URL_RESERVATION}/vehicles/${carModelId}/reservations`, {
        method: 'POST',
        headers: {
            'X-CSRF-TOKEN': csrf,
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            userId,
            carModelId,
            startDate,
            scheduledEndDate: endDate,
            pickupTime,
            pickupAddress,
            pickoffAddress,
            totalAmount,
            billingAddress,
            country,
            zipCode,
        }),
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw { status: response.status, message: errorData.message || response.statusText };
    }

    return response.json();
};

/**
 * Get active reservations for a user with pagination
 * @param userId User ID
 * @param limit Number of items per page
 * @param page Page number (0-based index)
 * @param csrf
 * @returns Paginated response containing active reservations
 */
export const getActiveReservations = async (
    userId: number,
    limit: number = 5,
    page: number = 0,
    csrf: string,
): Promise<Paginated<ActiveReservation>> => {
    console.log("usercsrf: ", csrf);

    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/users/${userId}/reservations/current?limit=${limit}&page=${page}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            },
        }
    );

    if (!response.ok) {
        throw new Error("Failed to fetch active reservations");
    }
    const result = await response.json();
    console.log(result)
    return result;
};

export const getAdminActiveReservations = async (
    limit: number = 5,
    page: number = 0,
    csrf: string,
    startDate?: string,
    endDate?: string,
    pickupAddress?: string,
    pickoffAddress?: string,
    username?: string,
    carModel?: string,
): Promise<Paginated<ActiveReservation>> => {

    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: limit.toString(),
    });

    if (startDate) queryParams.append("startDate", startDate.toString());
    if (endDate != null) queryParams.append("endDate", endDate.toString());
    if (pickupAddress != null) queryParams.append("pickupAddress", pickupAddress);
    if (pickoffAddress != null) queryParams.append("pickoffAddress", pickoffAddress);
    if (username != null) queryParams.append("username", username);
    if (carModel != null) queryParams.append("carModel", carModel);

    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/reservations/current?${queryParams.toString()}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            },
        }
    );

    if (!response.ok) {
        throw new Error("Failed to fetch active reservations");
    }
    const result = await response.json();
    console.log(result)
    return result;
};

/**
 * Get past reservations for a user with pagination
 * @param userId User ID
 * @param limit Number of items per page
 * @param page Page number (0-based index)
 * @param startDate
 * @param endDate
 * @param pickupAddress
 * @param pickoffAddress
 * @returns Paginated response containing past reservations
 */
export const getPastReservations = async (
    userId: number,
    limit: number = 5,
    page: number = 0,
    csrf: string,
startDate?: string,
    endDate?: string,
    pickupAddress?: string,
    pickoffAddress?: string,
): Promise<Paginated<HistoryReservation>> => {


    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: limit.toString(),
    });

    if (startDate) queryParams.append("startDate", startDate.toString());
    if (endDate != null) queryParams.append("endDate", endDate.toString());
    if (pickupAddress != null) queryParams.append("pickupAddress", pickupAddress);
    if (pickoffAddress != null) queryParams.append("pickoffAddress", pickoffAddress);


    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/users/${userId}/reservations/past?${queryParams.toString()}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            },
        }
    );

    if (!response.ok) {
        throw new Error("Failed to fetch past reservations");
    }
    const result = await response.json();
    console.log(result)
    return result;
};


export const getAdminPastReservations = async (
    limit: number = 6,
    page: number = 0,
    csrf: string,
    startDate?: string,
    endDate?: string,
    pickupAddress?: string,
    pickoffAddress?: string,
    username?: string,
    carModel?: string,
): Promise<Paginated<HistoryReservation>> => {


    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: limit.toString(),
    });

    if (startDate) queryParams.append("startDate", startDate.toString());
    if (endDate != null) queryParams.append("endDate", endDate.toString());
    if (pickupAddress != null) queryParams.append("pickupAddress", pickupAddress);
    if (pickoffAddress != null) queryParams.append("pickoffAddress", pickoffAddress);
    if (username != null) queryParams.append("username", username);
    if (carModel != null) queryParams.append("carModel", carModel);

    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/reservations/past?${queryParams.toString()}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            },
        }
    );

    if (!response.ok) {
        throw new Error("Failed to fetch past reservations");
    }
    const result = await response.json();
    console.log(result)
    return result;
};

/**
 * Cancel an active reservation
 * @param userId User ID
 * @param reservationId Reservation ID
 * @returns Boolean indicating success
 */
export const cancelReservation = async (
    userId: number,
    reservationId: number,
    csrf: string
): Promise<boolean> => {
    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/users/${userId}/reservations/current/${reservationId}`,
        {
            method: "DELETE",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            }
        }
    );

    if (!response.ok) {
        throw new Error("Failed to cancel reservation");
    }
    return true;
};

/**
 * Cancel an active reservation by the staff
 * @param userId User ID
 * @param reservationId Reservation ID
 * @param cancellationReason
 * @param csrf
 * @returns Boolean indicating success
 */
export const cancelReservationByStaff = async (
    userId: number,
    reservationId: number,
    cancellationReason: string,
    csrf: string
): Promise<boolean> => {
    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/users/${userId}/reservations/current/${reservationId}/staff`,
        {
            method: "DELETE",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            },
            body: JSON.stringify({ reason: cancellationReason }),
        }
    );

    if (!response.ok) {
        throw new Error("Failed to cancel reservation");
    }
    return true;
};

export const checkoutCar = async (
    userId: number,
    reservationId: number,
    checkoutData: {
        vehicleEvaluation: number;
        vehicleEvaluationDescription: string;
        kilometersDriven: number;
        cleanlinessScore: number;
        cleanlinessNotes?: string;
        damageAssessment?: string;
        hasDamage: boolean;
        actualReturnDate: string;
        staffNotes?: string;
        maintenanceRecords: {
            description: string;
            scheduledMaintenanceDate: string;
        }[];
    },
    csrf: string
) => {
    const response = await fetch(`${API_BASE_URL_RESERVATION}/users/${userId}/reservations/current/${reservationId}/checkout`, {
        method: "PATCH",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf,
        },
        body: JSON.stringify(checkoutData),
    });

    if (!response.ok) {
        const errorData = await response.json().catch(() => ({}));
        throw new Error(errorData.message || "Failed to checkout car");
    }

    return await response.json(); // Returns CheckoutResponseDTO
};

export const getActiveReservationSummaryById = async (
    reservationId: string,
    userId: string,
    csrf: string
): Promise<{
    pickoff_address: string,
    pickup_address: string,
    release_date: string,
    scheduled_end_date: string,
    start_date: string,
    user_id: number,
    vehicle_id: number,
    amount: number,
    currency: string,
    status: string,
    billing_address: string,
    country: string,
    zip_code: string,
    payment_system: string,
    reservation_status: string,
}> => {
    const response = await fetch(`${API_BASE_URL_RESERVATION}/users/${userId}/reservations/active/${reservationId}/summary`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf,
        },
    });

    if (!response.ok) {
        throw new Error("Failed to fetch reservation summary");
    }

    return await response.json();
};

export const getPastReservationSummaryById = async (
    reservationId: string,
    userId: string,
    csrf: string
): Promise<{
    pickoff_address: string,
    pickup_address: string,
    release_date: string,
    scheduled_end_date: string,
    start_date: string,
    user_id: number,
    vehicle_id: number,
    amount: number,
    currency: string,
    status: string,
    billing_address: string,
    country: string,
    zip_code: string,
    payment_system: string,
    reservation_status: string,
}> => {
    const response = await fetch(`${API_BASE_URL_RESERVATION}/users/${userId}/reservations/past/${reservationId}/summary`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf,
        },
    });

    if (!response.ok) {
        throw new Error("Failed to fetch reservation summary");
    }

    return await response.json();
};

/**
 * Confirm car pickup by staff
 * @param userId User ID
 * @param reservationId Reservation ID
 * @param csrf CSRF token
 * @returns Boolean indicating success
 */
export const confirmCarPickup = async (
    userId: number,
    reservationId: number,
    csrf: string
): Promise<boolean> => {
    console.log("usercsrf: ", csrf);
    const response = await fetch(
        `${API_BASE_URL_RESERVATION}/users/${userId}/reservations/current/${reservationId}/confirm`,
        {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf,
            }
        }
    );

    if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || "Failed to confirm car pickup");
    }

    return true;
};
