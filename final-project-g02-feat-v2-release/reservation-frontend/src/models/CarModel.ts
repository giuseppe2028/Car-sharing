import {EngineType, Transmission, Drivetrain } from './Enums';
import {Dayjs} from "dayjs";

export class CarModel {
    id:number;
    brand: string;
    model: string;
    modelYear: number;
    segment: string;
    infotainmentOptions: string[];
    safetyFeatures: string[];
    doors: number;
    seats: number;
    luggageCapacity: number;
    category: string;
    engineType: EngineType;
    transmission: Transmission;
    drivetrain: Drivetrain;
    displacement: number;
    airConditioning: boolean;
    dailyPrice: number;
    createdAt: Dayjs;

    constructor(
        id:number,
        brand: string,
        model: string,
        modelYear: number,
        segment: string,
        infotainmentOptions: string[],
        safetyFeatures: string[],
        doors: number,
        seats: number,
        luggageCapacity: number,
        category: string,
        engineType: EngineType,
        transmission: Transmission,
        drivetrain: Drivetrain,
        displacement: number,
        airConditioning: boolean,
        dailyPrice: number,
        createdAt: Dayjs
    ) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.modelYear = modelYear;
        this.segment = segment;
        this.doors = doors;
        this.seats = seats;
        this.infotainmentOptions = infotainmentOptions;
        this.safetyFeatures = safetyFeatures;
        this.luggageCapacity = luggageCapacity;
        this.engineType = engineType;
        this.transmission = transmission;
        this.drivetrain = drivetrain;
        this.displacement = displacement;
        this.airConditioning = airConditioning;
        this.dailyPrice = dailyPrice;
        this.category = category;
        this.createdAt = createdAt;
    }
}
