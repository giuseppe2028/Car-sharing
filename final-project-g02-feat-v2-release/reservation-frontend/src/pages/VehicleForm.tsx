import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { addVehicle, getCars } from "../services/carAPI.ts";
import "../styles/VehicleForm.css";
import { Vehicle } from "../models/Vehicle.ts";
import { Availability } from "../models/Enums.ts";
import { CarModel } from "../models/CarModel.ts"; // Assicurati che esista
import dayjs from "dayjs";
import {PastDefect} from "../models/PastDefect.ts";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";

const VehicleForm = () => {
    const {user} = useUserRoleContext()
    const navigate = useNavigate();

    const [carModels, setCarModels] = useState<CarModel[]>([]);

    useEffect(() => {
        const fetchCarModels = async () => {
            try {
                const response = await getCars(0, 100,null,null,null,null,null,null,null,null,null,null,null,user?.csrf); // puoi cambiare pagina/size se necessario
                console.log("entrooo")
                console.log(response.content);
                setCarModels(response.content); // content contiene l’array di car models
            } catch (error) {
                console.error("Failed to fetch car models:", error);
            }
        };

        fetchCarModels();
    }, []);

    const [vehicle, setVehicle] = useState<Vehicle>({
        id: 0,
        dailyPrice:0,
        carModel: "",
        licensePlate: "",
        vin: "",
        availability: Availability.AVAILABLE,
        kilometersTravelled: 0,
        pendingCleaning: false,
        pendingRepairs: false,
        pastDefects: [],
        minimumScore:0,
    });

    const handleChange = (
        e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
    ) => {
        const { name, type, value } = e.target;
        let val: any = value;

        if (type === "checkbox" && e.target instanceof HTMLInputElement) {
            val = e.target.checked;
        } else if (type === "number") {
            val = Number(value);
        }

        setVehicle(prev => ({ ...prev, [name]: val }));
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            const vehicleToSend = {
                ...vehicle,
                pastDefects: vehicle.pastDefects.map(defect => {
                    return new PastDefect(
                        null,
                        null,
                        defect.defectDate,
                        defect.description
                    );
                })
            };


            await addVehicle(vehicleToSend, user?.csrf || "");
            alert(`Vehicle added successfully!`);
            navigate("/vehicle-catalogue");
        } catch (error) {
            console.error("Error adding vehicle:", error);
            alert("Failed to add vehicle" + error);
        }
    };




    const handleBack = () => {
        navigate("/vehicle-catalogue");
    };

    return (
        <div className="vehicle-form-page">
            <div className="vehicle-form-wrapper">
                <button onClick={handleBack} className="form-back-button">
                    ← Back
                </button>

                <div className="vehicle-form-container">
                    <h2 className="vehicle-form-title">Add New Vehicle</h2>
                    <p className="vehicle-form-subtitle">
                        Fill in the details to add a new vehicle to your fleet
                    </p>
                    <form onSubmit={handleSubmit}>
                        {/* Basic Information */}
                        <div className="form-section">
                            <h3 className="form-section-title">Basic Information</h3>
                            <div className="form-grid">
                                <div className="form-group">
                                    <label htmlFor="carModel" className="form-label">Car Model *</label>
                                    <select
                                        id="carModel"
                                        name="carModel"
                                        className="form-select"
                                        value={vehicle.carModel}
                                        onChange={handleChange}
                                        required
                                    >
                                        <option value="">Select Model</option>
                                        {carModels.map((model) => (
                                            <option key={model.id} value={model.model}>
                                                {model.model}
                                            </option>
                                        ))}
                                    </select>
                                </div>

                                <div className="form-group">
                                    <label htmlFor="licensePlate" className="form-label">License Plate *</label>
                                    <input
                                        type="text"
                                        id="licensePlate"
                                        name="licensePlate"
                                        className="form-input"
                                        value={vehicle.licensePlate}
                                        onChange={handleChange}
                                        placeholder="e.g. AB123CD"
                                        required
                                    />
                                </div>

                                <div className="form-group">
                                    <label htmlFor="vin" className="form-label">VIN *</label>
                                    <input
                                        type="text"
                                        id="vin"
                                        name="vin"
                                        className="form-input"
                                        value={vehicle.vin}
                                        onChange={handleChange}
                                        placeholder="e.g. 1HGCM82633A123456"
                                        required
                                    />
                                </div>
                            </div>
                        </div>

                        {/* Technical Details */}
                        <div className="form-section">
                            <h3 className="form-section-title">Technical Details</h3>
                            <div className="form-grid">
                                <div className="form-group">
                                    <label htmlFor="kilometersTravelled" className="form-label">Kilometers Travelled *</label>
                                    <input
                                        type="number"
                                        id="kilometersTravelled"
                                        name="kilometersTravelled"
                                        className="form-input"
                                        value={vehicle.kilometersTravelled}
                                        onChange={handleChange}
                                        placeholder="0"
                                        required
                                    />
                                </div>

                                <div className="form-group">
                                    <label htmlFor="minimumScore" className="form-label">Minimum Score (0-5) *</label>
                                    <input
                                        type="number"
                                        id="minimumScore"
                                        name="minimumScore"
                                        className="form-input"
                                        min="0"
                                        max="5"
                                        value={vehicle.minimumScore}
                                        onChange={handleChange}
                                        placeholder="0"
                                        required
                                    />
                                </div>
                            </div>

                            <div className="form-checkbox-group">
                                <label className="checkbox-label">
                                    <input
                                        type="checkbox"
                                        name="pendingCleaning"
                                        checked={vehicle.pendingCleaning}
                                        onChange={handleChange}
                                    />
                                    Pending Cleaning
                                </label>

                                <label className="checkbox-label">
                                    <input
                                        type="checkbox"
                                        name="pendingRepairs"
                                        checked={vehicle.pendingRepairs}
                                        onChange={handleChange}
                                    />
                                    Pending Repairs
                                </label>
                            </div>
                        </div>

                        {/* Past Defects */}
                        <div className="form-section">
                            <h3 className="form-section-title">Past Defects</h3>
                            <div className="defects-section">
                                <div className="defects-header">
                                    <h4 className="defects-title">Defect History</h4>
                                    <button
                                        type="button"
                                        className="add-defect-btn"
                                        onClick={() => {
                                            setVehicle(prev => ({
                                                ...prev,
                                                pastDefects: [
                                                    ...prev.pastDefects,
                                                    { defectDate: dayjs(), description: "" } as any,
                                                ],
                                            }));
                                        }}
                                    >
                                        + Add Defect
                                    </button>
                                </div>

                                {vehicle.pastDefects.length === 0 ? (
                                    <p style={{ color: '#a0aec0', textAlign: 'center', margin: '20px 0' }}>
                                        No defects recorded
                                    </p>
                                ) : (
                                    vehicle.pastDefects.map((defect, index) => (
                                        <div key={index} className="defect-entry">
                                            <input
                                                type="date"
                                                className="defect-date"
                                                required
                                                value={defect.defectDate.format("YYYY-MM-DD")}
                                                onChange={(e) => {
                                                    const updated = [...vehicle.pastDefects];
                                                    updated[index].defectDate = dayjs(e.target.value);
                                                    setVehicle(prev => ({ ...prev, pastDefects: updated }));
                                                }}
                                            />
                                            <input
                                                type="text"
                                                className="defect-input"
                                                required
                                                placeholder="Defect description"
                                                value={defect.description}
                                                onChange={(e) => {
                                                    const updated = [...vehicle.pastDefects];
                                                    updated[index].description = e.target.value;
                                                    setVehicle(prev => ({ ...prev, pastDefects: updated }));
                                                }}
                                            />
                                            <button
                                                type="button"
                                                className="defect-remove-btn"
                                                onClick={() => {
                                                    const updated = vehicle.pastDefects.filter((_, i) => i !== index);
                                                    setVehicle(prev => ({ ...prev, pastDefects: updated }));
                                                }}
                                            >
                                                ×
                                            </button>
                                        </div>
                                    ))
                                )}
                            </div>
                        </div>

                        {/* Submit */}
                        <div className="form-actions">
                            <button type="submit" className="submit-button">
                                Add Vehicle
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default VehicleForm;
