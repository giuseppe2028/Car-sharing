import React, { useState } from "react";
import { CarModel } from "../models/CarModel";
import { Drivetrain, EngineType, Transmission } from "../models/Enums.ts";
import { addCarModel } from "../services/carAPI.ts";
import dayjs from "dayjs";
import { useNavigate } from "react-router-dom";
import "../styles/CarModelForm.css";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import {NewButton} from "../components/NewButton.tsx";

const CarModelForm = () => {

    const navigate = useNavigate();

    const [car, setCar] = useState<CarModel>({
        id: 0,
        brand: "",
        model: "",
        modelYear: new Date().getFullYear(),
        segment: "",
        infotainmentOptions: [],
        safetyFeatures: [],
        doors: 0,
        seats: 0,
        luggageCapacity: 0,
        category: "",
        engineType: EngineType.PETROL,
        transmission: Transmission.AUTOMATIC,
        drivetrain: Drivetrain.FWD,
        displacement: 1600,
        airConditioning: true,
        dailyPrice: 50,
        createdAt: dayjs(),
    });
    const { user } = useUserRoleContext();
    const handleChange = (
        e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>
    ) => {
        const { name, value, type } = e.target;

        // Verifica se l'elemento è un checkbox (per usare checked)
        const val = type === "checkbox" ? (e.target as HTMLInputElement).checked : value;

        // Se l'elemento è di tipo number, converte il valore in un numero
        setCar({
            ...car,
            [name]: type === "number" ? +val : val, // Converte in numero solo se è un input di tipo number
        });
    };



    const handleInfotainmentChange = (
        e: React.ChangeEvent<HTMLInputElement>
    ) => {
        const { value } = e.target;
        setCar({
            ...car,
            infotainmentOptions: value.split(",").map((item) => item.trim()),
        });
    };

    const handleSafetyFeaturesChange = (
        e: React.ChangeEvent<HTMLInputElement>
    ) => {
        const { value } = e.target;
        setCar({
            ...car,
            safetyFeatures: value.split(",").map((item) => item.trim()),
        });
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            console.log(car);
            const newCar = await addCarModel(car,user?.csrf);
            alert(`Car model added successfully: ${newCar.brand} - ${newCar.model}`);
            navigate("/car-catalogue");
        } catch (error) {
            console.error("Error:", error);
            alert("Failed to add car model" + error);
        }
    };

    const handleBack = () => {
        navigate("/car-catalogue");
    };

    return (
        <div className="add-car-container">
            <NewButton customVariant = "textButton" onClick={handleBack} className="back-button">
                ← Back
            </NewButton>
            <h1 className="add-car-title">Add New Car Model</h1>
            <form onSubmit={handleSubmit} className="add-car-form">
                {/* Fields mapped here */}
                {[
                    {name: "brand", label: "Brand"},
                    {name: "model", label: "Model"},
                    {name: "modelYear", label: "Model Year", type: "number"},
                    {name: "segment", label: "Segment"},
                    {name: "doors", label: "Doors", type: "number"},
                    {name: "seats", label: "Seats", type: "number"},
                    {name: "luggageCapacity", label: "Luggage Capacity", type: "number"},
                    {name: "displacement", label: "Displacement (cc)", type: "number"},
                    {name: "dailyPrice", label: "Daily Price ($)", type: "number"},
                    {name: "category", label: "Category"},
                ].map(({name, label, type = "text"}) => (
                    <div key={name} className="add-car-input-group">
                        <label htmlFor={name} className="add-car-label">{label}</label>
                        <input
                            id={name}
                            name={name}
                            type={type}
                            value={car[name as keyof CarModel] as string | number}
                            onChange={handleChange}
                            className="add-car-input"
                            required
                        />
                    </div>
                ))}

                {/* Infotainment Options */}
                <div className="add-car-input-group">
                    <label htmlFor="infotainmentOptions" className="add-car-label">Infotainment Options</label>
                    <input
                        id="infotainmentOptions"
                        name="infotainmentOptions"
                        type="text"
                        value={car.infotainmentOptions.join(", ")}
                        onChange={handleInfotainmentChange}
                        className="add-car-input"
                        placeholder="Enter options, e.g., Bluetooth, Touchscreen"
                    />
                </div>

                {/* Safety Features */}
                <div className="add-car-input-group">
                    <label htmlFor="safetyFeatures" className="add-car-label">Safety Features</label>
                    <input
                        id="safetyFeatures"
                        name="safetyFeatures"
                        type="text"
                        value={car.safetyFeatures.join(", ")}
                        onChange={handleSafetyFeaturesChange}
                        className="add-car-input"
                        placeholder="Enter features, e.g., ABS, Airbags"
                    />
                </div>

                {/* Dropdowns for Engine Type, Transmission, Drivetrain */}
                <div className="add-car-select-group">
                    <label htmlFor="engineType" className="add-car-label">Engine Type</label>
                    <select
                        id="engineType"
                        name="engineType"
                        value={car.engineType}
                        onChange={handleChange}
                        className="add-car-select"
                    >
                        {Object.values(EngineType).map((e) => (
                            <option key={e} value={e}>
                                {e}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="add-car-select-group">
                    <label htmlFor="transmission" className="add-car-label">Transmission</label>
                    <select
                        id="transmission"
                        name="transmission"
                        value={car.transmission}
                        onChange={handleChange}
                        className="add-car-select"
                    >
                        {Object.values(Transmission).map((t) => (
                            <option key={t} value={t}>
                                {t}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="add-car-select-group">
                    <label htmlFor="drivetrain" className="add-car-label">Drivetrain</label>
                    <select
                        id="drivetrain"
                        name="drivetrain"
                        value={car.drivetrain}
                        onChange={handleChange}
                        className="add-car-select"
                    >
                        {Object.values(Drivetrain).map((d) => (
                            <option key={d} value={d}>
                                {d}
                            </option>
                        ))}
                    </select>
                </div>

                {/* Air Conditioning */}
                <div style={{ display: "flex", alignItems: "center" , color:"#403f3f", marginTop:20}}>
                    <label htmlFor="airConditioning" >Air Conditioning</label>
                    <input
                        type="checkbox"
                        id="airConditioning"
                        name="airConditioning"
                        checked={car.airConditioning}
                        onChange={handleChange}
                        className="add-car-checkbox"
                    />
                </div>

                {/* Submit Button */}
                { user!== null && user?.role !== 'CUSTOMER'  && (
                    <div className="add-car-submit-group">
                        <button type="submit" className="add-car-submit-btn">Add Car Model</button>
                    </div>
                )}

            </form>
        </div>
    );
};

export default CarModelForm;
