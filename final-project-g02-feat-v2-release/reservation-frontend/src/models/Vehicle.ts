//import { CarModel } from './CarModel';
import { Availability } from './Enums';
/*import {MaintenanceRecord} from "./MaintenanceRecord.ts";
import {VehicleNote} from "./VehicleNote.ts";
*/
import {PastDefect} from "./PastDefect.ts";


export class Vehicle {
    id: number;
    carModel: string;
    pastDefects: PastDefect[];
    licensePlate: string;
    vin: string;
    availability: Availability;
    kilometersTravelled: number;
    pendingCleaning: boolean;
    pendingRepairs: boolean;
    minimumScore: number;
    dailyPrice: number;

    constructor(id: number,
                carModel: string,
                pastDefects: PastDefect[],
                licensePlate: string,
                vin: string,
                availability: Availability,
                kilometersTravelled: number,
                pendingCleaning: boolean,
                pendingRepairs: boolean,
                minimumScore: number = 0,
                dailyPrice: number) {

        this.id = id;
        this.carModel = carModel;
        this.pastDefects = pastDefects;
        this.licensePlate = licensePlate;
        this.vin = vin;
        this.availability = availability;
        this.kilometersTravelled = kilometersTravelled;
        this.pendingCleaning = pendingCleaning;
        this.pendingRepairs = pendingRepairs;
        this.minimumScore = minimumScore;
        this.dailyPrice = dailyPrice;
    }
}