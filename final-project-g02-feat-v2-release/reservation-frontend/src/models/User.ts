import {UserRole} from "./Enums.ts";
import {Dayjs} from "dayjs";

export class User {
    id: number;
    username: string;
    name: string;
    surname: string;
    mail: string;
    drivingLicense: string;
    birthDate: Dayjs;
    role: UserRole;
    reliabilityScore: number;
    numRentals: number;
    billingAddress?: string;
    zipCode?: string;
    country?: string;
    csrf?:string;

    constructor(id: number,
                username: string,
                name: string,
                surname: string,
                mail: string,
                drivingLicense: string,
                birthDate: Dayjs,
                role: UserRole,
                reliabilityScore: number,
                numRentals: number,
                billingAddress?: string,
                zipCode?: string,
                country?: string,
                csrf?:string,

) {

        this.id = id;
        this.username = username;
        this.name = name;
        this.surname = surname;
        this.mail = mail;
        this.drivingLicense = drivingLicense;
        this.birthDate = birthDate;
        this.role = role;
        this.reliabilityScore = reliabilityScore;
        this.numRentals = numRentals;
        this.billingAddress = billingAddress;
        this.zipCode = zipCode;
        this.country = country;
        this.csrf = csrf
    }
}