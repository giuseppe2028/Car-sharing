import {UserRole} from "../models/Enums.ts";
import {User} from "../models/User.ts";
import dayjs from "dayjs";



const API_BASE_URL =
    import.meta.env.VITE_ENV === 'docker'
        ? 'http://localhost:8083/api/v1/user'
        : '/api/v1/user';


/**
 *   ii. GET /api/v1/users/{userId}
 *  Retrieve user details identified by {userId} or return an error if it does not exist.
 *
 */

export const getUserById = async (userId: number, csrfToken:string): Promise<User> => {
    const response = await fetch(`${API_BASE_URL}` + `/users/${userId}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrfToken
        },
    });

    if (!response.ok) {
        throw new Error("Error: Failed to get user by id");
    }

    const data = await response.json();

    return new User(
        data.id,
        data.username,
        data.name,
        data.surname,
        data.mail,
        data.drivingLicense,
        dayjs(data.birthdate),
        // data.birthdate === null ? null : dayjs(data.birthdate),
        data.role as UserRole,
        data.reliabilityScore,
        data.numRentals,
        data.billingAddress,
        data.zipCode,
        data.country,
    );
}

/**
 *   xv. PUT /api/v1/users/{userId}
 *   Update user details. If the user does not exist, return an error.
 * */
export const updateUserById = async (userId:number,
                                     // username:string,
                                     //mail:string,
                                     drivingLicense:string,
                                    // birthdate: Dayjs,
                                     csrfToken:string
): Promise<User> => {

    const response = await fetch(`${API_BASE_URL}/users/${userId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrfToken

        },
        body: JSON.stringify({
            id:userId,
            // username:username,
            //mail:mail,
            drivingLicense:drivingLicense,
            // birthdate: birthdate.format("YYYY-MM-DD"),
        }),
    });

    if (!response.ok) {
        throw new Error("Failed to update profile");
    }

    const data = await response.json();

    return new User(
        data.id,
        data.username,
        data.name,
        data.surname,
        data.mail,
        data.drivingLicense,
        dayjs(data.birthDate),
        data.role as UserRole,
        data.reliabilityScore,
        data.numRentals,
    );
};

export const deleteUserById = async (userId: number, csrf:string): Promise<void> => {
    const response = await fetch(`${API_BASE_URL}/users/${userId}`, {
        method: "DELETE",
        headers: {
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Failed to delete account");
    }
};

export const updateBillingAddress = async (userId: number, address: string, zipCode:string, country:string,csrf?:string): Promise<void> => {
    const response = await fetch(`${API_BASE_URL}/users/${userId}/billing-address`, {
        method: "PATCH",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
        body: JSON.stringify({
            billingAddress: address,
            zipCode,
            country
        }),
    });

    if (!response.ok) {
        throw new Error("Failed to update billing address");
    }
}

export const getUserByUsername = async (username: string,csrf:string): Promise<User> => {
    const response = await fetch(`${API_BASE_URL}` + `/users/username/${username}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        },
    });

    if (!response.ok) {
        throw new Error("Error: Failed to get user by username");
    }

    const data = await response.json();

    return new User(
        data.id,
        data.username,
        data.name,
        data.surname,
        data.mail,
        data.drivingLicense,
        dayjs(data.birthDate),
        // data.birthdate === null ? null : dayjs(data.birthdate),
        data.role as UserRole,
        data.reliabilityScore,
        data.numRentals,
        data.billingAddress,
        data.zipCode,
        data.country,
    );
}


export const addUser = async (csrf: string): Promise<User> => {
    const response = await fetch(`${API_BASE_URL}` + `/users`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            'X-CSRF-TOKEN': csrf as string
        }
    });

    if (!response.ok)
        throw new Error(`Failed to create new user: ${response.statusText}`);

    const res = await response.json();
    console.log(res);
    return res;
}


export const checkUserExists = async (username: string, csrf: string): Promise<Boolean> => {
    console.log(`ustente autenticato?? ${csrf}`);
    const response = await fetch(`${API_BASE_URL}` + `/users/username/${username}/exists`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrf as string
        }
    });

    if (!response.ok)
        throw new Error(`Unexpected error with status ${response.status}`)
    return await response.json()
}
