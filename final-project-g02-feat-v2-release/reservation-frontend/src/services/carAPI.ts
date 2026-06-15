import {CarModel} from "../models/CarModel";
import {Paginated} from "../models/Pagination.ts";
import {Vehicle} from "../models/Vehicle.ts";
import {Availability, Status} from "../models/Enums.ts";
import {MaintenanceRecord} from "../models/MaintenanceRecord.ts";
import {VehicleNote} from "../models/VehicleNote.ts";
//import { PastDefect } from "../models/PastDefect";

// URL base dell'API
const API_BASE_URL =
    import.meta.env.VITE_ENV === 'docker'
        ? 'http://localhost:8083/api/v1/reservation'
        : '/api/v1/reservation';

/***** @CAR-MODEL-APIs *****/

/**
*   i. GET /api/v1/models/
*   Retrieve a list of all car models available in the catalogue.
*   Support pagination with limit and allow filtering by multiple criteria.
*/
export const getCars = async (
    page: number,
    size: number,
    brand?: string | null,
    model?: string | null,
    year?: number | null | string,
    engineType?: string | null,
    segment?: string | null,
    seatingCapacity?: number | null,
    startingPrice?: number | null,
    endPrice?: number | null,
    transmission?: string | null,
    sort?: string | null,
    order?: "asc" | "desc" | null,
    csrf?:string | null,
    startAvailabilityDate?: string | null,
    endAvailabilityDate?: string | null
    ): Promise<Paginated<CarModel>> => {
    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: size.toString(),
    });

    if (brand) queryParams.append("brand", brand);
    if (model) queryParams.append("model", model);
    if (year !== null && year !== undefined) queryParams.append("year", year.toString());
    if (engineType) queryParams.append("engineType", engineType);
    if (segment) queryParams.append("segment", segment);
    if (seatingCapacity !== null && seatingCapacity !== undefined) {
        queryParams.append("seating_capacity", seatingCapacity.toString());
    }
    if (startingPrice !== null && startingPrice !== undefined) {
        queryParams.append("starting_price", startingPrice.toString());
    }
    if (endPrice !== null && endPrice !== undefined) {
        queryParams.append("end_price", endPrice.toString());
    }
    if (transmission) queryParams.append("transmission", transmission);
    if (sort) queryParams.append("sort", sort);
    if (order) queryParams.append("order", order);
    if (startAvailabilityDate) queryParams.append("startAvailabilityDate", startAvailabilityDate);
    if (endAvailabilityDate) queryParams.append("endAvailabilityDate", endAvailabilityDate);
    console.log(`${API_BASE_URL}/models?${queryParams.toString()}`)
    const response = await fetch(`${API_BASE_URL}/models?${queryParams.toString()}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        credentials: 'include'
    });

    if (!response.ok) {
        throw new Error("Error: Failed to get all car models");
    }

    return await response.json();
};

/**
*   ii. GET /api/v1/models/{carModelId}
*   Retrieve details of a specific car model identified by {carModelId} or return an error if it does not exist.
*
*/

export const getCarById = async (carModelId: number,csrf?:string | null): Promise<CarModel> => {
    const response = await fetch(API_BASE_URL + `/models/${carModelId}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Error: Failed to get car model by id");
    }

    return await response.json();
}

/**
*   iii. POST /api/v1/models/
*   Create a new car model entry.
*   The request should contain structured data about the car model.
*   Ensure that a car with the same model name and manufacturer does not already exist.
*   Log new entries at the info level.
*/
export const addCarModel = async (carModel: CarModel,csrf?:string | null,): Promise<CarModel> => {
    const response = await fetch(API_BASE_URL + `/models/`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(carModel)
    });


    if (!response.ok) {
        const errorData = await response.json();
        console.log(errorData)
        const errorMessage = errorData.detail || 'An error occurred while adding the car model.';
        throw new Error(errorMessage);
    }

    return response.json();
};

/**
 *   iv. PUT /api/v1/models/{carModelId}
 *   Update the details of an existing car model.
 *   If the car model does not exist, return an error.
 *   Changes should be logged at the info level.
 */
export const updateCarModelById = async (carModel: CarModel,csrf?:string | null,): Promise<CarModel> => {
    const response = await fetch(API_BASE_URL + `/models/${carModel.id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(carModel)

    });

    if (!response.ok) {
        const resp = await response.json()
        throw new Error("Failed to delete car" + resp.detail);
    }

    return await response.json();

}

/**
 *   v. DELETE /api/v1/models/{carModelId}
 *   Remove a car model from the catalogue.
 *   If the car model does not exist, return an error.
 *   Log deletion operations at the info level.
 */
export async function deleteCarModelById(carModelId: number,csrf?:string | null,): Promise<void> {
    const response = await fetch(API_BASE_URL + `/models/`+carModelId, {
        method: "DELETE",
        headers:{  'X-CSRF-TOKEN': csrf as string}
    });
    if (!response.ok) {
        throw new Error("Failed to delete car");
    }
}



/***** @VEHICLE-APIs *****/

/**
*   vi. GET /api/v1/vehicles/
*   Retrieve a list of all cars in the fleet.
*   Support pagination with limit and filtering options.
*/
export const getVehicles = async (
    page: number,
    size: number,
    csrf:string,
    availability?: Availability | null,
    maxKm?: number | null,
    sortBy?:string|null,
    sortOrder?:string|null,
    minimumScore?: number|null,
    carModel?: string | null,
    availableFrom?: string | null,
    availableUntil?: string | null
): Promise<Paginated<Vehicle>> => {
    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: size.toString(),
    });

    if (availability) queryParams.append("availability", availability.toString());
    if (maxKm != null) queryParams.append("kilometersTravelled", maxKm.toString());
    if (sortBy != null) queryParams.append("sort", sortBy);
    if (sortOrder != null) queryParams.append("order", sortOrder);
    if (minimumScore != null) queryParams.append("minimumScore", minimumScore.toString());
    if (carModel != null) queryParams.append("carModel", carModel);
    if (availableFrom != null) queryParams.append("availableFrom", availableFrom);
    if (availableUntil != null) queryParams.append("availableUntil", availableUntil);
    console.log(`${API_BASE_URL}/vehicles?${queryParams.toString()}`)
    const response = await fetch(`${API_BASE_URL}/vehicles?${queryParams.toString()}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("API - getVehicles() : Failed to get all car models");
    }

    return await response.json();
};


/**
 *   vii. GET /api/v1/vehicles/{vehicleId}/
 *   Retrieve detailed information about a specific car instance by {vehicleId} or return an error if it does not exist.
 */
export const getVehicleById = async (vehicleId: number, csrf:string): Promise<Vehicle> => {

    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("API - getVehicleById() : Failed to get vehicle by id");
    }

    return await response.json();
}

/**
 *   viii. POST /api/v1/vehicles/
 *   Add a new car instance to the fleet, linking it to a specific model from the Car catalogue.
 *   Prevent duplicates of the same licence plate.
 *   Log new entries at the info level.
 * */
export const addVehicle = async (vehicle: Vehicle, csrf:string): Promise<Vehicle> => {
    console.log(vehicle)
    const response = await fetch(API_BASE_URL + `/vehicles`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(vehicle)
    });

    if (!response.ok) {
        const errorData = await response.json();
        console.log(errorData)
        const errorMessage:string = errorData.detail || 'An error occurred while adding the car model.';
        throw new Error(errorMessage);
    }

    return await response.json();
}

/**
 *   ix. PUT /api/v1/vehicles/{vehicleId}/
 *   Update fleet information, such as availability status or current mileage.
 *   If the car does not exist, return an error.
 *   Log changes at the info level.
 * */
export const updateVehicleById = async (vehicleId: number, vehicle: Vehicle, csrf:string): Promise<Vehicle> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(vehicle)
    });

    if (!response.ok) {
        const errorData = await response.json();
        console.log(errorData)
        const errorMessage = errorData.detail || 'An error occurred while adding the car model.';
        throw new Error(errorMessage);
    }

    return await response.json();
}

/**
 *   x. DELETE /api/v1/vehicles/{vehicleId}/
 *   Remove a car instance from the fleet.
 *   If the car does not exist, return an error.
 *   If the vehicle has active reservations, return an error.
 *   Log deletion operations at the info level.
 * */
export const deleteVehicleById = async (vehicleId: number, csrf:string): Promise<Response> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        const errorData = await response.json();

        // Controlla se l'errore riguarda le prenotazioni attive
        if (errorData.detail && errorData.detail.includes("active reservations")) {
            throw new Error("Vehicle has active reservations and cannot be deleted.");
        }

        throw new Error("API - deleteVehicleById() : Failed to delete vehicle");
    }

    return response;
}

/**
 *   vi. GET /api/v1/vehicles/${reservationId}/available-vehicles
 *   Retrieve all available vehicles for a certain period (inside the reservation)
 */
export const getAvailableVehicles = async (
    reservationId: number,
    csrf: string
) => {
    const response = await fetch(API_BASE_URL + `/vehicles/${reservationId}/available-vehicles`,
        {
            method: 'GET',
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf as string
            },
        }
    );

    if (!response.ok) {
        throw new Error('Failed to fetch available vehicles');
    }

    let result = await response.json();
    console.log(result);

    return result;

};

/**
 *   vi. PUT /api/v1/reservation/users/${userId}/reservations/${reservationId}/reassign
 *   Reassign new Vehicle to the specific reservation
 */export const reassignVehicle = async (
    userId: number,
    reservationId: number,
    newVehicleId: string,
    csrf: string
) => {
    const response = await fetch( API_BASE_URL + `/users/${userId}/reservations/${reservationId}/reassign`,
        {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': csrf
            },
            body: JSON.stringify({
                newVehicleId: newVehicleId
            })
        }
    );

    if (!response.ok) {
        throw new Error('Failed to reassign vehicle');
    }

    return response.json();
};


/**
 *   xi. (OPTIONAL) PUT /api/v1/vehicles/{vehicleId}/
 *   Apply partial update to an existing car instance.
 *   Log changes at the info level.
 * */

/***** @MAINTENANCE-APIs *****/

/**
 *   xii. GET /api/v1/vehicles/{vehicleId}/maintenances/
 *   Retrieve a list of all maintenance records for a specific vehicle.
 *   Support pagination with limit and allow filtering by type and date range.
 * */
export const getAllMaintenanceRecords = async (
    vehicleId: number,
    page: number,
    size: number,
    csrf:string,
    startDate?: string,
    endDate?: string,
    statusFilter?: Status | null | undefined,
    sortBy?: string | null,
    sortOrder?: string |null
): Promise<Paginated<MaintenanceRecord>> => {
    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: size.toString(),
    });
    if (statusFilter) {
        queryParams.append("status", statusFilter);
    }

    // Aggiungi status alla query string se non è 'ALL'
    if (statusFilter ) {
        queryParams.append("status", statusFilter);
    }

    // Aggiungi i filtri per le date se presenti
    if (startDate) {
        queryParams.append("startingDate", startDate);
    }
    if (endDate) {
        queryParams.append("endingDate", endDate);
    }
    if (sortBy) {
        queryParams.append("sort", sortBy);
    }
    if (sortOrder) {
        queryParams.append("order", sortOrder);
    }
    const response = await fetch(`${API_BASE_URL}/vehicles/${vehicleId}/maintenances?${queryParams.toString()}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Error: Failed to get all car models");
    }

    return await response.json();
}

/**
 *   xiii. POST /api/v1/vehicles/{vehicleId}/maintenances/
 *   Create a new maintenance record for a vehicle.
 *   The request should contain structured data about the maintenance event.
 *   Log new entries at the info level.
 * */
export const addMaintenanceRecord = async (vehicleId: number, maintenanceRecord: MaintenanceRecord, csrf:string): Promise<MaintenanceRecord> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/maintenances`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf as string
        },
        body: JSON.stringify(maintenanceRecord)
    });

    if (!response.ok) {
        const errorData = await response.json();
        console.log(errorData)
        const errorMessage = errorData.detail || 'An error occurred while adding the car model.';
        throw new Error(errorMessage);
    }

    return response.json();
}

/**
 *   xiv. GET /api/v1/vehicles/{vehicleId}/maintenances/{maintenanceId} *
 *   Retrieve details of a specific maintenance record identified by {maintenanceId} or return an error if it does not exist.
 * */
export const getMaintenanceRecordById = async (vehicleId: number, maintenanceId: number, csrf:string): Promise<MaintenanceRecord> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/maintenances/${maintenanceId}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Error: Failed to get maintenance record by id");
    }

    return await response.json();
}

/**
 *   xv. PUT /api/v1/vehicles/{vehicleId}/maintenances/{maintenanceId}
 *   Update the details of an existing maintenance record. If the maintenance record does not exist, return an error.
 *   Changes should be logged at the info level.
 * */
export const updateMaintenanceRecordById = async (vehicleId: number, maintenanceId: number, maintenanceRecord: MaintenanceRecord, csrf:string): Promise<MaintenanceRecord> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/maintenances/${maintenanceId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
            ,'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(maintenanceRecord)
    });

    if (!response.ok) {
        throw new Error("Failed to update maintenance record");
    }

    return response.json();
}

/**
 *   xv(2 - OPTIONAL). DELETE /api/v1/vehicles/{vehicleId}/maintenances/{maintenanceId}
 * */
export const deleteMaintenanceRecordById = async (vehicleId: number, maintenanceId: number, csrf:string): Promise<void> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/maintenances/${maintenanceId}`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Failed to delete maintenance record");
    }
}
/**
 *   xvi. GET /api/v1/vehicles/{vehicleId}/notes/
 *   Retrieve a list of all notes associated with a specific vehicle.
 *   Support pagination with limit and allow filtering by author and date range.
 * */

export const getAllVehicleNotes = async (
    vehicleId: number,
    page: number,
    size: number,
    csrf?:string,
    author?: string|null,
    startDate?: string,
    endDate?: string,
    sort?:string|null,
    order?:string|null
): Promise<Paginated<VehicleNote>> => {
    const queryParams = new URLSearchParams({
        page: page.toString(),
        limit: size.toString(),
    });


    if (author && author.trim() !== "") {
        queryParams.append("author", author);
    }

    if (startDate) {
        queryParams.append("startingDate", startDate);
    }

    if (endDate) {
        queryParams.append("endingDate", endDate);
    }

    if (sort) {
        queryParams.append("sort", sort);
    }

    if (order) {
        queryParams.append("order", order);
    }


    const response = await fetch(`${API_BASE_URL}/vehicles/${vehicleId}/notes?${queryParams.toString()}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Errore nel recupero delle note");
    }

    return await response.json();
};

/**
 *   xvii. POST /api/v1/vehicles/{vehicleId}/notes/
 *   Create a new note for a vehicle.
 *   The request should contain structured data about the note content.
 *   Log new entries at the info level.
 * */
export const addVehicleNote = async (vehicleId: number, note: any, csrf:string): Promise<any> => {
    console.log(note)
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/notes`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
            ,'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(note)
    });

    if (!response.ok) {
        const errorData = await response.json();
        console.log(errorData)
        const errorMessage = errorData.detail || 'An error occurred while adding the car model.';
        throw new Error(errorMessage);
    }
    return response.json();
}

/**
 *   xvii.(2) DELETE /api/v1/vehicles/{vehicleId}/notes/
 *   Delete a note for a vehicle.
 *   The request should contain structured data about the note content.
 *   Log new entries at the info level.
 * */
export const deleteNote = async (vehicleId: number, noteId: number, csrf?:string): Promise<void> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/notes/${noteId}`, {
        method: "DELETE",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Failed to delete vehicle note");
    }
}

/**
 *   xvii.(3) PUT /api/v1/vehicles/{vehicleId}/notes/
 *   Delete a note for a vehicle.
 *   The request should contain structured data about the note content.
 *   Log new entries at the info level.
 * */

export const updateNote = async (vehicleId: number, noteId: number, note: VehicleNote, csrf?:string): Promise<VehicleNote> => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/notes/${noteId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify(note)
    });

    if (!response.ok) {
        throw new Error("Failed to update vehicle note");
    }

    return response.json();
}

export const getUnavailableDates = async (vehicleId: number, csrf: string) => {
    const response = await fetch(API_BASE_URL + `/vehicles/${vehicleId}/unavailable-dates`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf as string
        }
    });
    return response.json();
};

export const getAvailableVehiclesByCarModel = async (
    carModelId: number,
    startDate: string,
    endDate: string,
    csrf: string
): Promise<Vehicle[]> => {
    const response = await fetch(
        `${API_BASE_URL}/vehicles/${carModelId}/available-carmodels?availableFrom=${startDate}&availableUntil=${endDate}`,
        {
            method: 'GET',
            headers: {
                'X-CSRF-TOKEN': csrf,
                'Content-Type': 'application/json',
            },
        }
    );

    if (!response.ok) {
        throw new Error(`Error fetching available vehicles: ${response.statusText}`);
    }

    return response.json();
};


export const getOptimizedVehiclesForReassignment = async (
    reservationId: number,
    csrf: string
) => {
    const response = await fetch(API_BASE_URL + `/vehicles/optimized/reassignment/${reservationId}`,
        {
            method: 'GET',
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": csrf as string
            },
        }
    );

    if (!response.ok) {
        throw new Error('Failed to fetch optimized vehicles');
    }

    let result = await response.json();
    console.log(result);

    return result;

};