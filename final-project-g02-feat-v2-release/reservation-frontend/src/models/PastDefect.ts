import { Dayjs } from 'dayjs';
import {Vehicle} from "./Vehicle.ts";

export class PastDefect {
    id: number | null;
    vehicle: Vehicle | null;
    defectDate: Dayjs;
    description: string;

    constructor(id: number | null, vehicle: Vehicle | null, defectDate: Dayjs, description: string ) {
        this.id = id || null;
        this.vehicle = vehicle;
        this.defectDate = defectDate;
        this.description = description;
    }
}

