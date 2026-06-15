import { Dayjs } from 'dayjs';

export class VehicleNote {
    id: number;
    vehicle_id: number;
    noteDate: Dayjs;
    note: string;
    author: string;
    constructor(id: number, vehicle_id: number, noteDate: Dayjs, note: string, author:string ) {
        this.id = id;
        this.vehicle_id = vehicle_id;
        this.noteDate = noteDate;
        this.note = note;
        this.author= author;
    }
}

