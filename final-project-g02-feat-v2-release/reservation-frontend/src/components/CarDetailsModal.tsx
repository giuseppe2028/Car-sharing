import React, { useEffect, useState } from "react";
import {
    Modal, Box, Typography, Button, CircularProgress,
    TextField, Checkbox, FormControlLabel, FormControl, InputLabel, Select, MenuItem
} from "@mui/material";
import AddIcon from '@mui/icons-material/Add';
import RemoveCircleIcon from '@mui/icons-material/RemoveCircle';
import Grid from '@mui/material/Grid';

import { CarModel } from "../models/CarModel";
import { getCarById, deleteCarModelById, updateCarModelById } from "../services/carAPI.ts";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import {UserRole} from "../models/Enums.ts";

interface CarDetailsModalProps {
    open: boolean;
    handleClose: () => void;
    carId: number | null;
    onDeleteSuccess?: () => void;
    onUpdateSuccess?: () => void;
}

const whiteTextFieldProps = {
    InputProps: {
        style: { color: "white" },
    },
    InputLabelProps: {
        style: { color: "white" },
    },
    sx: {
        '& .MuiOutlinedInput-root': {
            color: "white",
            '& fieldset': { borderColor: 'white' },
            '&:hover fieldset': { borderColor: 'white' },
            '&.Mui-focused fieldset': { borderColor: 'white' },
            '&.Mui-disabled': {
                color: 'white',
                WebkitTextFillColor: 'white',
                '& fieldset': {
                    borderColor: 'white',
                },
            },
        },
        '& .MuiInputBase-input.Mui-disabled': {
            color: 'white',
            WebkitTextFillColor: 'white',
        },
        '& .MuiInputLabel-root': {
            color: 'white',
            '&.Mui-disabled': {
                color: 'white',
            },
        },
        width: "200px",
        height: "50px",
    }
};



const CarDetailsModal: React.FC<CarDetailsModalProps> = ({ open, handleClose, carId: carModelId, onDeleteSuccess, onUpdateSuccess }) => {
    const [car, setCar] = useState<CarModel | null>(null);
    const [formData, setFormData] = useState<Partial<CarModel>>({});
    const [loading, setLoading] = useState(false);
    const [deleting, setDeleting] = useState(false);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const { user } = useUserRoleContext();
    const isLoggedIn = !!user;
    const isReadOnly = !isLoggedIn || user.role === UserRole.CUSTOMER;

    useEffect(() => {
        const fetchCarDetails = async () => {
            console.log(carModelId)
            if (!carModelId) return;

            setLoading(true);
            setError(null);

            try {
                const carDetails = await getCarById(carModelId,user?.csrf);
                if (!carDetails) throw new Error("Car not found");
                setCar(carDetails);
                setFormData(carDetails);
            } catch (err) {
                console.error(err);
                setError("Failed to load car details.");
            } finally {
                setLoading(false);
            }
        };

        if (open) {
            fetchCarDetails();
        }
    }, [carModelId, open]);

    const handleInputChange = (field: keyof CarModel, value: any) => {
        setFormData(prev => ({ ...prev, [field]: value }));
    };

    const handleDelete = async () => {
        if (!carModelId) return;

        const confirm = window.confirm("Are you sure you want to delete this car?");
        if (!confirm) return;

        setDeleting(true);
        try {
            await deleteCarModelById(carModelId,user?.csrf);
            onDeleteSuccess?.();
            handleClose();
        } catch (err) {
            console.error(err);
            setError("Failed to delete car.");
        } finally {
            setDeleting(false);
        }
    };

    const handleSave = async () => {
        if (!carModelId) return;

        setSaving(true);
        setError(null);
        try {
            await updateCarModelById({
                ...formData,
                id: carModelId, // Assumendo che sia sempre definito in questo punto
            } as CarModel,user?.csrf);
            onUpdateSuccess?.();
            handleClose();
        } catch (err) {
            console.error(err);
            setError("Failed to save changes." + err);
        } finally {
            setSaving(false);
        }
    };

    const handleArrayChange = (field: keyof CarModel, index: number, value: string) => {
        if (value !== "") {  // Evita di impostare una stringa vuota
            const updated = [...(formData[field] as string[] || [])];
            updated[index] = value;
            setFormData(prev => ({ ...prev, [field]: updated }));
        } else {
            // Se la stringa è vuota, rimuovi l'elemento
            const updated = [...(formData[field] as string[] || [])];
            updated.splice(index, 1);  // Rimuovi l'elemento vuoto
            setFormData(prev => ({ ...prev, [field]: updated }));
        }
    };

    const handleAddItem = (field: keyof CarModel) => {
        const current = formData[field] as string[] || [];
        if (current.every(item => item !== "")) { // Verifica che non ci siano stringhe vuote
            setFormData(prev => ({ ...prev, [field]: [...current, ""] }));
        }
    };

    const handleRemoveItem = (field: keyof CarModel, index: number) => {
        const updated = [...(formData[field] as string[] || [])];
        updated.splice(index, 1);
        setFormData(prev => ({ ...prev, [field]: updated }));
    };



    return (
        <Modal open={open} onClose={handleClose}>
            <Box className="car-modal-container" sx={{
                position: "absolute",
                top: "50%",
                left: "50%",
                transform: "translate(-50%, -50%)",
                width: "90vw",
                maxWidth: "1000px",
                maxHeight: "85vh",
                overflowY: "auto",
                bgcolor: "#16213e",
                boxShadow: "0 20px 60px rgba(0, 0, 0, 0.6)",
                p: 5,
                borderRadius: 5,
                color: "white",
                border: "1px solid rgba(255, 255, 255, 0.1)"
            }}>
                {loading ? (
                    <Box display="flex" justifyContent="center" alignItems="center" height={200}>
                        <CircularProgress sx={{ color: "#667eea" }} />
                    </Box>
                ) : car ? (
                    <>
                        {error && (
                            <Typography color="error" sx={{ mb: 2, p: 2, bgcolor: "rgba(244, 67, 54, 0.1)", borderRadius: 2 }}>
                                {error}
                            </Typography>
                        )}

                        {/* Header */}
                        <Box sx={{ mb: 4, pb: 2, borderBottom: "2px solid rgba(255, 255, 255, 0.1)" }}>
                            <Typography variant="h4" sx={{ fontWeight: 700, color: "#ffffff" }}>
                                {car.brand} {car.model} ({car.modelYear})
                            </Typography>
                        </Box>

                        {/* Basic Information Section */}
                        <Box sx={{ mb: 4 }}>
                            <Typography variant="h6" sx={{
                                fontWeight: 600,
                                mb: 2,
                                pb: 1,
                                borderBottom: "1px solid rgba(255, 255, 255, 0.1)"
                            }}>
                                Basic Information
                            </Typography>
                            <Grid container spacing={2.5}>
                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        label="Category"
                                        value={formData.category || ""}
                                        onChange={(e) => handleInputChange("category", e.target.value)}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                    />
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        label="Segment"
                                        value={formData.segment || ""}
                                        onChange={(e) => handleInputChange("segment", e.target.value)}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                    />
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        type="number"
                                        label="Daily Price (€)"
                                        value={formData.dailyPrice || ""}
                                        onChange={(e) => handleInputChange("dailyPrice", Number(e.target.value))}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                        inputProps={{ min: 0 }}
                                    />
                                </Grid>
                            </Grid>
                        </Box>

                        {/* Technical Specifications */}
                        <Box sx={{ mb: 4 }}>
                            <Typography variant="h6" sx={{
                                fontWeight: 600,
                                mb: 2,
                                pb: 1,
                                borderBottom: "1px solid rgba(255, 255, 255, 0.1)"
                            }}>
                                Technical Specifications
                            </Typography>
                            <Grid container spacing={2.5}>
                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <FormControl fullWidth size="small" {...whiteTextFieldProps} sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}>
                                        <InputLabel>Engine Type</InputLabel>
                                        <Select
                                            disabled={isReadOnly}
                                            value={formData.engineType || ""}
                                            onChange={(e) => handleInputChange("engineType", e.target.value)}
                                            label="Engine Type"
                                        >
                                            {["PETROL", "DIESEL", "ELECTRIC", "HYBRID"].map(type => (
                                                <MenuItem key={type} value={type}>{type}</MenuItem>
                                            ))}
                                        </Select>
                                    </FormControl>
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <FormControl fullWidth size="small" {...whiteTextFieldProps} sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}>
                                        <InputLabel>Transmission</InputLabel>
                                        <Select
                                            disabled={isReadOnly}
                                            value={formData.transmission || ""}
                                            onChange={(e) => handleInputChange("transmission", e.target.value)}
                                            label="Transmission"
                                        >
                                            {["MANUAL", "AUTOMATIC"].map(type => (
                                                <MenuItem key={type} value={type}>{type}</MenuItem>
                                            ))}
                                        </Select>
                                    </FormControl>
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <FormControl fullWidth size="small" {...whiteTextFieldProps} sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}>
                                        <InputLabel>Drivetrain</InputLabel>
                                        <Select
                                            disabled={isReadOnly}
                                            value={formData.drivetrain || ""}
                                            onChange={(e) => handleInputChange("drivetrain", e.target.value)}
                                            label="Drivetrain"
                                        >
                                            {["FWD", "RWD", "AWD"].map(type => (
                                                <MenuItem key={type} value={type}>{type}</MenuItem>
                                            ))}
                                        </Select>
                                    </FormControl>
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        type="number"
                                        label="Displacement (cc)"
                                        value={formData.displacement || ""}
                                        onChange={(e) => handleInputChange("displacement", Number(e.target.value))}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                        inputProps={{ min: 0 }}
                                    />
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        type="number"
                                        label="Doors"
                                        value={formData.doors || ""}
                                        onChange={(e) => handleInputChange("doors", Number(e.target.value))}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                        inputProps={{ min: 0 }}
                                    />
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        type="number"
                                        label="Seats"
                                        value={formData.seats || ""}
                                        onChange={(e) => handleInputChange("seats", Number(e.target.value))}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                        inputProps={{ min: 0 }}
                                    />
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <TextField
                                        disabled={isReadOnly}
                                        fullWidth
                                        size="small"
                                        type="number"
                                        label="Luggage Capacity (L)"
                                        value={formData.luggageCapacity || ""}
                                        onChange={(e) => handleInputChange("luggageCapacity", Number(e.target.value))}
                                        {...whiteTextFieldProps}
                                        sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                        inputProps={{ min: 0 }}
                                    />
                                </Grid>

                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                    <FormControlLabel
                                        control={
                                            <Checkbox
                                                disabled={isReadOnly}
                                                checked={formData.airConditioning || false}
                                                onChange={(e) => handleInputChange("airConditioning", e.target.checked)}
                                                sx={{ color: "white", '&.Mui-checked': { color: "#667eea" } }}
                                            />
                                        }
                                        label="Air Conditioning"
                                        sx={{ color: "white", mt: 1 }}
                                    />
                                </Grid>
                            </Grid>
                        </Box>

                        {/* Features Section */}
                        <Box sx={{ mb: 4 }}>
                            <Typography variant="h6" sx={{
                                fontWeight: 600,
                                mb: 2,
                                pb: 1,
                                borderBottom: "1px solid rgba(255, 255, 255, 0.1)"
                            }}>
                                Features
                            </Typography>
                            <Grid container spacing={3}>
                                {/* Infotainment Options */}
                                <Grid size = {{ xs:12, md:4}}>
                                    <Box sx={{
                                        background: "#0f3460",
                                        p: 2.5,
                                        borderRadius: 3,
                                        border: "1px solid rgba(255, 255, 255, 0.1)"
                                    }}>
                                        <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                                            <Typography sx={{ fontWeight: 600, fontSize: "16px" }}>
                                                Infotainment Options
                                            </Typography>
                                            <Button
                                                disabled={isReadOnly}
                                                size="small"
                                                onClick={() => handleAddItem("infotainmentOptions")}
                                                sx={{ minWidth: "auto", color: "#667eea" }}
                                            >
                                                <AddIcon />
                                            </Button>
                                        </Box>
                                        {(formData.infotainmentOptions || []).map((item, index) => (
                                            <Box key={index} display="flex" gap={1} mb={1.5}>
                                                <TextField
                                                    disabled={isReadOnly}
                                                    fullWidth
                                                    size="small"
                                                    value={item}
                                                    onChange={(e) => handleArrayChange("infotainmentOptions", index, e.target.value)}
                                                    {...whiteTextFieldProps}
                                                    sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                                />
                                                <Button
                                                    disabled={isReadOnly}
                                                    onClick={() => handleRemoveItem("infotainmentOptions", index)}
                                                    color="error"
                                                    size="small"
                                                    sx={{ minWidth: "auto" }}
                                                >
                                                    <RemoveCircleIcon />
                                                </Button>
                                            </Box>
                                        ))}
                                    </Box>
                                </Grid>

                                {/* Safety Features */}
                                <Grid size = {{ xs:12, md:6}}>
                                    <Box sx={{
                                        background: "#0f3460",
                                        p: 2.5,
                                        borderRadius: 3,
                                        border: "1px solid rgba(255, 255, 255, 0.1)"
                                    }}>
                                        <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
                                            <Typography sx={{ fontWeight: 600, fontSize: "16px" }}>
                                                Safety Features
                                            </Typography>
                                            <Button
                                                disabled={isReadOnly}
                                                size="small"
                                                onClick={() => handleAddItem("safetyFeatures")}
                                                sx={{ minWidth: "auto", color: "#667eea" }}
                                            >
                                                <AddIcon />
                                            </Button>
                                        </Box>
                                        {(formData.safetyFeatures || []).map((item, index) => (
                                            <Box key={index} display="flex" gap={1} mb={1.5}>
                                                <TextField
                                                    disabled={isReadOnly}
                                                    fullWidth
                                                    size="small"
                                                    value={item}
                                                    onChange={(e) => handleArrayChange("safetyFeatures", index, e.target.value)}
                                                    {...whiteTextFieldProps}
                                                    sx={{ ...whiteTextFieldProps.sx, width: "100%", height: "auto" }}
                                                />
                                                <Button
                                                    disabled={isReadOnly}
                                                    onClick={() => handleRemoveItem("safetyFeatures", index)}
                                                    color="error"
                                                    size="small"
                                                    sx={{ minWidth: "auto" }}
                                                >
                                                    <RemoveCircleIcon />
                                                </Button>
                                            </Box>
                                        ))}
                                    </Box>
                                </Grid>
                            </Grid>
                        </Box>

                        {/* Actions */}
                        <Box display="flex" justifyContent="space-between" mt={4} pt={3} sx={{ borderTop: "1px solid rgba(255, 255, 255, 0.1)" }}>
                            {!isReadOnly && (
                                <Button
                                    variant="outlined"
                                    color="error"
                                    onClick={handleDelete}
                                    disabled={deleting}
                                    sx={{ px: 3 }}
                                >
                                    {deleting ? "Deleting..." : "Delete"}
                                </Button>
                            )}

                            <Box display="flex" gap={1.5}>
                                <Button
                                    variant="outlined"
                                    color="inherit"
                                    onClick={handleClose}
                                    sx={{ px: 3 }}
                                >
                                    Close
                                </Button>
                                {!isReadOnly && (
                                    <Button
                                        variant="contained"
                                        onClick={handleSave}
                                        disabled={saving}
                                        sx={{
                                            px: 3,
                                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                            '&:hover': {
                                                background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)"
                                            }
                                        }}
                                    >
                                        {saving ? "Saving..." : "Save"}
                                    </Button>
                                )}
                            </Box>
                        </Box>
                    </>
                ) : (
                    <Typography>Car details not available.</Typography>
                )}
            </Box>
        </Modal>
    );
};

export default CarDetailsModal;
