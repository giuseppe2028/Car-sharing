import React from "react";
import "../styles/VehicleCard.css";
import { Vehicle } from "../models/Vehicle";
import { Availability } from "../models/Enums";

interface VehicleCardProps {
    vehicle: Vehicle;
}

const VehicleCard: React.FC<VehicleCardProps> = ({ vehicle }) => {
    return (
        <div className="vehicle-card">
            <h2 className="vehicle-brand">{vehicle.carModel}</h2>
            <img
                className="vehicle-image"
                src={"http://localhost:8083/static/car-1.png"}
                alt={`${vehicle.carModel} ${vehicle.carModel}`}
                style={{ width: "50%", maxHeight: "130px", objectFit: "cover" }}
            />
            <div className="vehicle-info-grid">
                <div className="info-column">
                    <p className="info-text">License Plate: {vehicle.licensePlate}</p>
                    <p className="info-text">VIN: {vehicle.vin}</p>
                    <p className="info-text">Kilometers: {vehicle.kilometersTravelled} km</p>
                    <p className="info-text">Minumum Score: {vehicle.minimumScore}</p>
                </div>
                <div className="info-column">
                    <p className="info-text">Availability: {Availability[vehicle.availability]}</p>
                    <p className={`info-text ${vehicle.pendingCleaning ? "pending" : "completed"}`}>
                        Cleaning: {vehicle.pendingCleaning ? "Pending" : "Completed"}
                    </p>
                    <p className={`info-text ${vehicle.pendingRepairs ? "pending" : "completed"}`}>
                        Repairs: {vehicle.pendingRepairs ? "Pending" : "Completed"}
                    </p>
                </div>
            </div>

            <div className="vehicle-score">
                <p className="info-text">
                    Minimum Score: {vehicle.minimumScore}
                </p>
            </div>
        </div>
    );
};


export default VehicleCard;
