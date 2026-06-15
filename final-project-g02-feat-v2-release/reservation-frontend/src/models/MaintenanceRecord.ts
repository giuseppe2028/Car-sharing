import { Dayjs } from 'dayjs';
import { Status } from './Enums';

export class MaintenanceRecord {
    id: number | null;
    requestMaintenanceDate: Dayjs;
    description: string;
    status: Status;
    scheduledMaintenanceDate: Dayjs | null;
    endMaintenanceDate: Dayjs | null;
    vehicleId: number;

    constructor(
        id: number,
        requestMaintenanceDate: Dayjs,
        description: string,
        status: Status,
        scheduledMaintenanceDate: Dayjs | null,
        endMaintenanceDate: Dayjs | null,
        vehicleId: number
    ) {
        this.id = id;
        this.requestMaintenanceDate = requestMaintenanceDate;
        this.description = description;
        this.status = status;
        this.scheduledMaintenanceDate = scheduledMaintenanceDate;
        this.endMaintenanceDate = endMaintenanceDate;
        this.vehicleId = vehicleId;
    }
}
