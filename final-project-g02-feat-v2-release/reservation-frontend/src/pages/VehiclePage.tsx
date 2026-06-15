import React, { useEffect, useState } from "react";
import {useNavigate, useParams} from "react-router-dom"; // Per ottenere l'ID del veicolo dalla URL
import {addVehicleNote, deleteVehicleById, getVehicleById, updateVehicleById} from "../services/carAPI.ts"; // Funzione get e update API
import { Vehicle } from "../models/Vehicle";
import {
    Box,
    CircularProgress,
    Typography,
    Button,
    TextField,
    Switch,
    FormControlLabel,
    Dialog,
    MenuItem
} from "@mui/material";
import "../styles/vehiclePage.css"
import Header from "../components/Header.tsx";
import dayjs from "dayjs";
import { addMaintenanceRecord } from "../services/carAPI.ts";
import { Status } from "../models/Enums";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import NotesInfo from "../components/NotesInfo.tsx";
import MaintenanceInfo from "../components/MaintenanceInfo.tsx";
//import DirectionsCarFilledIcon from '@mui/icons-material/DirectionsCarFilled';

const availabilityOptions = [
    { value: "AVAILABLE", label: "Available" },
    { value: "RENTED", label: "Rented" },
    { value: "UNDER_MAINTENANCE", label: "Under Maintenance" }
];


const inputSX = {
    "& .MuiOutlinedInput-root": {
        bgcolor: "#0f1115",
        color: "white",
        "& fieldset": { borderColor: "rgba(255,255,255,0.25)" },
        "&:hover fieldset": { borderColor: "rgba(255,255,255,0.4)" },
    },
    "& .MuiInputBase-input": {
        color: "white",
        "&::placeholder": { color: "rgba(255,255,255,0.7)", opacity: 1 },
    },
    "& .MuiInputLabel-root": { color: "white" },
    "& .MuiInputLabel-root.Mui-focused": { color: "white" },
    "& .MuiSvgIcon-root": { color: "white" },
};

const dateIconWhiteSX = {
    '& input[type="date"]::-webkit-calendar-picker-indicator': {
        filter: 'invert(1) brightness(1.8)',       // icona chiara su sfondi scuri
    },
    // fallback (Firefox usa un picker diverso; qui non c’è l’icona webkit)
};

const dateIconSX = {
    '& input[type="date"]::-webkit-calendar-picker-indicator': {
        filter: "invert(1)",
    },
};

const sectionSX = {
    p: 2,
    borderRadius: 3,
    bgcolor: "rgba(17,25,40,0.9)",
    border: "1px solid rgba(255,255,255,0.12)",
    boxShadow: "0 16px 40px rgba(0,0,0,0.45)",
};

const carImagePath =  import.meta.env.VITE_ENV === 'docker' ? "../../car-1.png" : 'http://localhost:8083/static/car-1.png';

const VehiclePage: React.FC = () => {
    const { vehicleId } = useParams();
    const navigate = useNavigate();
    const { user } = useUserRoleContext();
    const [vehicle, setVehicle] = useState<Vehicle | null>(null); // Stato per il veicolo
    const [loading, setLoading] = useState<boolean>(true); // Stato per il caricamento
    const [isEditing, setIsEditing] = useState<boolean>(false); // Stato per modalità modifica
    const [formData, setFormData] = useState<Vehicle | null>(null); // Stato per il form di modifica
    const [addMaintenanceOpen, setAddMaintenanceOpen] = useState(false);
    const [error,setError] = useState<string>("")
    const [addError,setAddError] = useState<string>("")
    const [sortBy,setSortBy] = useState<string | null>()
    const [sortOrder,setSortOrder] = useState<string| null>()
    const [author,setAuthor] = useState<string | null>()
    const [filterDate,setFilterDate] = useState({
        startDate: '',
        endDate: '',
    });
    const [maintenanceOpen, setMaintenanceOpen] = useState(false);
    const [notesOpen, setNotesOpen] = useState(false);
    const [newMaintenance, setNewMaintenance] = useState({
        description: "",
        requestDate: dayjs().format("YYYY-MM-DD"),
        scheduledDate: "",
        endDate: "",
        status: "PENDING"
    });

    const [addNoteOpen, setAddNoteOpen] = useState(false);
    const [newNote, setNewNote] = useState({
        author: "",
        note: "",
        noteDate: dayjs().format("YYYY-MM-DD")
    });

    const handleNoteChange = (field: string, value: string) => {
        setNewNote(prev => ({ ...prev, [field]: value }));
    };

    const handleAddNote = async () => {
        if (!vehicle || !vehicleId) return;

        try {
            await addVehicleNote(parseInt(vehicleId), {
                ...newNote,
                vehicleId: parseInt(vehicleId),
                noteDate: dayjs(newNote.noteDate),

            }, user?.csrf || "");
            setAddNoteOpen(false); // Chiudi il dialog
            setNewNote({ author: "", note: "", noteDate: dayjs().format("YYYY-MM-DD") }); // Reset
            setAddError("")
        } catch (error:any) {
            setAddError(error.message)
            console.error("Errore nell'aggiunta della nota", error);
        }
    };

    const handleNewChange = (field: string, value: string) => {
        setNewMaintenance(prev => ({ ...prev, [field]: value }));
    };

    const handleDeleteVehicle = async () => {
        if (!vehicleId) return;

        try {
            const response = await deleteVehicleById(parseInt(vehicleId), user?.csrf || "");
            if (response.status === 403) {
                throw new Error("Vehicle has active reservations and cannot be deleted.");
            }

            // Se la richiesta ha successo, continua con l'eliminazione
            setIsEditing(false);
            setFormData(null);
            navigate("/vehicle-catalogue"); // Reindirizza alla pagina del catalogo veicoli
            alert("Vehicle deleted successfully.");
        } catch (err: any) {
            if (err.message === "Vehicle has active reservations and cannot be deleted.") {
                alert("This vehicle cannot be deleted because it has active reservations.");
            } else {
                setError("Failed to delete vehicle. Please try again.");
            }
            console.error("Errore nell'eliminazione del veicolo", err);
        }
    }


    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value, type, checked } = e.target;
        setFormData((prev) => {
            if (!prev) return null;
            return {
                ...prev,
                [name]: type === "checkbox" ? checked : value,
            };
        });
    };

    const handleAddMaintenance = async () => {
        if (!vehicle || !vehicleId) return;

        // Validazione delle date
        const today = dayjs();

        // 1. RequestDate non deve essere nel futuro
        if (dayjs(newMaintenance.requestDate).isAfter(today)) {
            setAddError("Request Date cannot be in the future.");
            return;
        }

        // 2. ScheduledDate deve essere una data futura rispetto a RequestDate e prima di EndDate
        if (newMaintenance.scheduledDate && dayjs(newMaintenance.scheduledDate).isBefore(dayjs(newMaintenance.requestDate))) {
            setAddError("Scheduled Date must be after the Request Date.");
            return;
        }

        // 3. EndDate deve essere una data futura rispetto a ScheduledDate
        if (newMaintenance.endDate && dayjs(newMaintenance.endDate).isBefore(dayjs(newMaintenance.scheduledDate))) {
            setAddError("End Date must be after the Scheduled Date.");
            return;
        }

        try {
            await addMaintenanceRecord(parseInt(vehicleId), {
                id: null,
                vehicleId: parseInt(vehicleId),
                description: newMaintenance.description,
                requestMaintenanceDate: dayjs(newMaintenance.requestDate),
                scheduledMaintenanceDate: newMaintenance.scheduledDate ? dayjs(newMaintenance.scheduledDate) : null,
                endMaintenanceDate: newMaintenance.endDate ? dayjs(newMaintenance.endDate) : null,
                status: newMaintenance.status as Status,
            }, user?.csrf || "");
            setAddMaintenanceOpen(false);
            // Reset del form
            setNewMaintenance({
                description: "",
                requestDate: dayjs().format("YYYY-MM-DD"),
                scheduledDate: "",
                endDate: "",
                status: "PENDING"
            });
            setAddError(""); // Resetta l'errore
        } catch (error: any) {
            setAddError(error.message);
            console.log(error);
        }
    };

    const handleUpdateVehicle = async () => {
        if (!formData) return;

        try {
            if (typeof vehicleId === "string") {
                await updateVehicleById(parseInt(vehicleId), formData, user?.csrf || "");
            }
            setIsEditing(false); // Esci dalla modalità di modifica dopo aver aggiornato
            setVehicle(formData); // Aggiorna il veicolo con i nuovi dati
            setAddError("")
        } catch (err:any) {
            setAddError(err.message)
            console.log(error)
        }
    };

    useEffect(() => {
        const fetchVehicle = async () => {
            if (!vehicleId) {
                setError("Vehicle ID is missing");
                setLoading(false);
                return;
            }

            try {
                const vehicleData = await getVehicleById(parseInt(vehicleId), user?.csrf || "");
                console.log(vehicleData)
                setVehicle(vehicleData);
                setFormData(vehicleData); // Pre-carica il form con i dati attuali
            } catch (err) {
                console.log(err)
                setError("Failed to fetch vehicle details. Please try again.");
            } finally {
                setLoading(false);
            }
        };

        fetchVehicle();
    }, [vehicleId]);


    if (loading) {
        return (
            <Box display="flex" justifyContent="center" alignItems="center" height="100vh">
                <CircularProgress color="primary" />
            </Box>
        );
    }

    if (error) {
        return (
            <Box display="flex" justifyContent="center" alignItems="center" height="100vh">
                <Typography color="error">{error}</Typography>
            </Box>
        );
    }

    if (!vehicle) {
        return (
            <Box display="flex" justifyContent="center" alignItems="center" height="100vh">
                <Typography>No vehicle found.</Typography>
            </Box>
        );
    }


    return (
        <div className="vehicle-page">
            <Header />

            <div className="vehicle-container">
                {isEditing ? (
                    /* EDIT MODE */
                    <div className="vehicle-edit-form">
                        <h1 className="edit-form-title">Edit Vehicle #{vehicleId}</h1>

                        {addError && (
                            <Box sx={{ mb: 3, p: 2, bgcolor: "rgba(244, 67, 54, 0.1)", borderRadius: 2 }}>
                                <Typography color="error">{addError}</Typography>
                            </Box>
                        )}

                        <div className="edit-form-grid">
                            <TextField
                                select
                                label="Availability"
                                name="availability"
                                value={formData?.availability || ""}
                                onChange={handleInputChange}
                                fullWidth
                                sx={{
                                    '& .MuiOutlinedInput-root': {
                                        bgcolor: 'white',
                                        '& fieldset': { borderColor: 'rgba(255,255,255,0.3)' }
                                    }
                                }}
                            >
                                {availabilityOptions.map((option) => (
                                    <MenuItem key={option.value} value={option.value}>
                                        {option.label}
                                    </MenuItem>
                                ))}
                            </TextField>

                            <TextField
                                label="Kilometers Travelled"
                                name="kilometersTravelled"
                                value={formData?.kilometersTravelled || ""}
                                onChange={handleInputChange}
                                type="number"
                                fullWidth
                                sx={{
                                    '& .MuiOutlinedInput-root': {
                                        bgcolor: 'white',
                                        '& fieldset': { borderColor: 'rgba(255,255,255,0.3)' }
                                    }
                                }}
                            />

                            <TextField
                                label="Minimum Score"
                                name="minimumScore"
                                value={formData?.minimumScore || ""}
                                onChange={handleInputChange}
                                type="number"
                                fullWidth
                                inputProps={{ min: 0, max: 10 }}
                                sx={{
                                    '& .MuiOutlinedInput-root': {
                                        bgcolor: 'white',
                                        '& fieldset': { borderColor: 'rgba(255,255,255,0.3)' }
                                    }
                                }}
                            />
                        </div>

                        <div className="edit-form-switches">
                            <FormControlLabel
                                control={
                                    <Switch
                                        checked={formData?.pendingCleaning || false}
                                        onChange={handleInputChange}
                                        name="pendingCleaning"
                                        sx={{
                                            '& .MuiSwitch-switchBase.Mui-checked': { color: '#667eea' },
                                            '& .MuiSwitch-switchBase.Mui-checked + .MuiSwitch-track': { bgcolor: '#667eea' }
                                        }}
                                    />
                                }
                                label="Pending Cleaning"
                                sx={{ color: 'white' }}
                            />
                            <FormControlLabel
                                control={
                                    <Switch
                                        checked={formData?.pendingRepairs || false}
                                        onChange={handleInputChange}
                                        name="pendingRepairs"
                                        sx={{
                                            '& .MuiSwitch-switchBase.Mui-checked': { color: '#667eea' },
                                            '& .MuiSwitch-switchBase.Mui-checked + .MuiSwitch-track': { bgcolor: '#667eea' }
                                        }}
                                    />
                                }
                                label="Pending Repairs"
                                sx={{ color: 'white' }}
                            />
                        </div>

                        <div className="edit-form-actions">
                            <Button
                                variant="outlined"
                                color="error"
                                onClick={() => {setIsEditing(false); setAddError("")}}
                                sx={{ px: 4 }}
                            >
                                Cancel
                            </Button>
                            <Button
                                variant="contained"
                                onClick={handleUpdateVehicle}
                                sx={{
                                    px: 4,
                                    background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                    '&:hover': { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" }
                                }}
                            >
                                Update Vehicle
                            </Button>
                        </div>
                    </div>
                ) : (
                    /* VIEW MODE */
                    <>
                        {/* Hero Section */}
                        <div className="vehicle-hero">
                            <div className="vehicle-hero-content">
                                <div className="vehicle-info-left">
                                    <h1>{vehicle.carModel}</h1>

                                    <span className={`vehicle-status-badge ${
                                        vehicle.availability === "AVAILABLE" ? "vehicle-status-available" :
                                            vehicle.availability === "RENTED" ? "vehicle-status-rented" :
                                                "vehicle-status-maintenance"
                                    }`}>
                  {vehicle.availability}
                </span>

                                    <div className="vehicle-specs">
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">Daily Price:</span>
                                            {vehicle.dailyPrice} €
                                        </div>
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">Kilometers:</span>
                                            {vehicle.kilometersTravelled} km
                                        </div>
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">License Plate:</span>
                                            {vehicle.licensePlate}
                                        </div>
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">VIN:</span>
                                            {vehicle.vin}
                                        </div>
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">Min Score:</span>
                                            {vehicle.minimumScore}
                                        </div>
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">Cleaning:</span>
                                            {vehicle.pendingCleaning ? "Pending" : "Done"}
                                        </div>
                                        <div className="vehicle-spec-item">
                                            <span className="vehicle-spec-label">Repairs:</span>
                                            {vehicle.pendingRepairs ? "Pending" : "Done"}
                                        </div>
                                    </div>
                                </div>

                                <div className="vehicle-image-container">
                                    <img src={carImagePath} alt="Car" />
                                </div>
                            </div>
                        </div>

                        {/* Rent Button */}
                        {user?.role === "CUSTOMER" && (
                            <div className="vehicle-actions">
                                <Button
                                    variant="contained"
                                    size="large"
                                    onClick={() => navigate(`/vehicle/${vehicle.id}/rent/`)}
                                    sx={{
                                        px: 6,
                                        py: 1.5,
                                        fontSize: '16px',
                                        background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                        '&:hover': { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" }
                                    }}
                                >
                                    Rent Vehicle
                                </Button>
                            </div>
                        )}

                        {/* Cards Grid */}
                        <div className="vehicle-cards">
                            {/* Maintenance Card */}
                            <div className="vehicle-card">
                                <h3 className="vehicle-card-title">Maintenance</h3>
                                <div className="vehicle-card-content">
                                    <Button
                                        variant="outlined"
                                        fullWidth
                                        onClick={() => setMaintenanceOpen(true)}
                                        sx={{ color: 'white', borderColor: 'rgba(255,255,255,0.3)' }}
                                    >
                                        View Maintenance Records
                                    </Button>
                                    {user?.role !== "CUSTOMER" && user?.role !== undefined && (
                                        <Button
                                            variant="contained"
                                            fullWidth
                                            onClick={() => setAddMaintenanceOpen(true)}
                                            sx={{
                                                background: "#667eea",
                                                '&:hover': { background: "#5568d3" }
                                            }}
                                        >
                                            Add Maintenance Record
                                        </Button>
                                    )}
                                </div>
                            </div>

                            {/* Notes Card */}
                            <div className="vehicle-card">
                                <h3 className="vehicle-card-title">Notes</h3>
                                <div className="vehicle-card-content">
                                    <Button
                                        variant="outlined"
                                        fullWidth
                                        onClick={() => setNotesOpen(true)}
                                        sx={{ color: 'white', borderColor: 'rgba(255,255,255,0.3)' }}
                                    >
                                        View Notes
                                    </Button>
                                    {user?.role !== "CUSTOMER" && user?.role !== undefined && (
                                        <Button
                                            variant="contained"
                                            fullWidth
                                            onClick={() => setAddNoteOpen(true)}
                                            sx={{
                                                background: "#667eea",
                                                '&:hover': { background: "#5568d3" }
                                            }}
                                        >
                                            Add Note
                                        </Button>
                                    )}
                                </div>
                            </div>

                            {/* Past Defects Card - Full Width */}
                            {vehicle.pastDefects.length > 0 && (
                                <div className="vehicle-card" style={{ }}>
                                    <h3 className="vehicle-card-title">Past Defects</h3>
                                    <div className="defects-list">
                                        {vehicle.pastDefects.map((defect, index) => (
                                            <div key={index} className="defect-item">
                                                <div className="defect-description">
                                                    {index + 1}. {defect.description}
                                                </div>
                                                <div className="defect-date">
                                                    {defect.defectDate.toString()}
                                                </div>
                                            </div>
                                        ))}
                                    </div>
                                </div>
                            )}
                        </div>

                        {/* Bottom Actions */}
                        {user?.role !== "CUSTOMER" && user?.role !== undefined && (
                            <div className="vehicle-bottom-actions">
                                <Button
                                    variant="contained"
                                    size="large"
                                    onClick={() => setIsEditing(true)}
                                    sx={{
                                        px: 4,
                                        background: "#667eea",
                                        '&:hover': { background: "#5568d3" }
                                    }}
                                >
                                    Edit Vehicle
                                </Button>
                                <Button
                                    variant="contained"
                                    color="error"
                                    size="large"
                                    onClick={handleDeleteVehicle}
                                    sx={{ px: 4 }}
                                >
                                    Delete Vehicle
                                </Button>
                            </div>
                        )}

                        <Box display="flex" justifyContent="center" mt={4}>
                            <Button
                                variant="outlined"
                                onClick={() => navigate(`/vehicle-catalogue`)}
                                sx={{
                                    px: 4,
                                    color: 'white',
                                    borderColor: 'rgba(255,255,255,0.3)',
                                    '&:hover': { borderColor: 'white' }
                                }}
                            >
                                ← Back to Catalogue
                            </Button>
                        </Box>
                        <Dialog open={maintenanceOpen} onClose={() => setMaintenanceOpen(false)} maxWidth="md" fullWidth   PaperProps={{
                            sx: {
                                backgroundColor: "transparent",   // niente bianco
                                boxShadow: "none",                // togli ombra del Paper
                                borderRadius: 0,                  // evita doppi raggi
                                overflow: "visible",
                            },
                        }}
                                BackdropProps={{
                                    sx: { backgroundColor: "rgba(10, 12, 18, 0.55)" } // opzionale
                                }}>
                            <Box     sx={{
                                p: 3,
                                background: "linear-gradient(135deg, #3a2f5e 0%, #4c3cb3 100%)",
                                borderRadius: 3,                   // i tuoi angoli
                                boxShadow: "0 24px 60px rgba(0,0,0,0.6)",
                            }}>
                                <Typography variant="h5" gutterBottom sx={{ color: 'white', mb: 3 }}>
                                    Maintenance Records for Vehicle #{vehicle.id}
                                </Typography>
                                <MaintenanceInfo vehicleId={vehicle.id}/>
                                <Box display="flex" justifyContent="flex-end" mt={3}>
                                    <Button
                                        onClick={() => setMaintenanceOpen(false)}
                                        variant="contained"
                                        sx={{
                                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                            '&:hover': { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" }
                                        }}
                                    >
                                        Close
                                    </Button>
                                </Box>
                            </Box>
                        </Dialog>

                        <Dialog open={notesOpen} onClose={() => setNotesOpen(false)} maxWidth="md" fullWidth
                                PaperProps={{
                                    sx: {
                                        backgroundColor: "transparent",
                                        boxShadow: "none",
                                        borderRadius: 0,
                                        overflow: "visible",
                                    },
                                }}
                                BackdropProps={{ sx: { backgroundColor: "rgba(10,12,18,0.55)" } }}
                        >
                            <Box
                                sx={{
                                    p: 3,
                                    background: "linear-gradient(135deg, #3a2f5e 0%, #4c3cb3 100%)",
                                    borderRadius: 3,
                                    boxShadow: "0 24px 60px rgba(0,0,0,0.6)",
                                }}
                            >
                                {/* Filter header */}
                                <Box sx={{ p: 2, mb: 2, borderRadius: 3, bgcolor: "rgba(17,25,40,0.9)", border: "1px solid rgba(255,255,255,0.12)" }}>
                                    <Typography variant="h5" sx={{ color: "white", mb: 2, fontWeight: 800 }}>
                                        Filter & Sort Notes
                                    </Typography>

                                    {/* Filtri in colonna, compatti */}
                                    <Box sx={{ display: "flex", flexDirection: "column", gap: 1.5 }}>
                                        <TextField
                                            label="Author"
                                            type="text"
                                            value={author}
                                            onChange={(e) => setAuthor(e.target.value)}
                                            fullWidth
                                            size="small"
                                            sx={inputSX}
                                        />

                                        <TextField
                                            label="Start Date"
                                            type="date"
                                            value={filterDate.startDate}
                                            onChange={(e) => setFilterDate({ ...filterDate, startDate: e.target.value })}
                                            InputLabelProps={{ shrink: true }}
                                            fullWidth
                                            size="small"
                                            sx={{ ...inputSX }}
                                        />
                                        <TextField
                                            label="End Date"
                                            type="date"
                                            value={filterDate.endDate}
                                            onChange={(e) => setFilterDate({ ...filterDate, endDate: e.target.value })}
                                            InputLabelProps={{ shrink: true }}
                                            fullWidth
                                            size="small"
                                            sx={{ ...inputSX }}
                                        />

                                        {/* Ordina: mantieni i tuoi Autocomplete se li vuoi; qui uso textfield per coerenza semplice */}
                                        <TextField
                                            label="Sort By"
                                            size="small"
                                            value={sortBy ?? ""}
                                            onChange={(e) => setSortBy(e.target.value || null)}
                                            placeholder="AUTHOR | DATE"
                                            sx={inputSX}
                                        />
                                        <TextField
                                            label="Sort Order"
                                            size="small"
                                            value={sortOrder ?? ""}
                                            onChange={(e) => setSortOrder(e.target.value || null)}
                                            placeholder="asc | desc"
                                            sx={inputSX}
                                        />
                                    </Box>
                                </Box>

                                {/* Lista Note */}
                                <Box sx={{ p: 1 }}>
                                    <NotesInfo
                                        vehicleId={vehicle.id}
                                        author={author}
                                        startDate={filterDate.startDate}
                                        endDate={filterDate.endDate}
                                        sort={sortBy}
                                        order={sortOrder}
                                    />
                                    <Box display="flex" justifyContent="flex-end" mt={3}>
                                        <Button
                                            onClick={() => setNotesOpen(false)}
                                            variant="contained"
                                            sx={{
                                                background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                                "&:hover": { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" },
                                            }}
                                        >
                                            Close
                                        </Button>
                                    </Box>
                                </Box>
                            </Box>
                        </Dialog>

                        <Dialog
                            open={addMaintenanceOpen}
                            onClose={() => setAddMaintenanceOpen(false)}
                            maxWidth="sm"
                            fullWidth
                            PaperProps={{
                                sx: {
                                    p: 3,
                                    background: "linear-gradient(135deg, #3b3f99 0%, #6a40a1 100%)",
                                    borderRadius: 3,
                                    color: "white",
                                    boxShadow: "0 24px 60px rgba(0,0,0,0.6)",
                                },
                            }}
                            BackdropProps={{ sx: { backgroundColor: "rgba(10,12,18,0.55)" } }}
                        >
                            <Typography variant="h6" sx={{ fontWeight: 800, mb: 2 }}>
                                Add Maintenance Record
                            </Typography>

                            {addError && (
                                <Box sx={{ mb: 2, p: 2, borderRadius: 2, bgcolor: "rgba(244,67,54,0.12)", border: "1px solid rgba(244,67,54,0.3)" }}>
                                    <Typography color="error">{addError}</Typography>
                                </Box>
                            )}

                            <Box component="form" onSubmit={(e) => { e.preventDefault(); handleAddMaintenance(); }}>
                                {/* Sezione campi */}
                                <Box sx={sectionSX}>
                                    <Box display="flex" flexDirection="column" gap={1.5}>
                                        <TextField
                                            size="small"
                                            fullWidth
                                            required
                                            label="Description"
                                            value={newMaintenance.description}
                                            onChange={(e) => handleNewChange("description", e.target.value)}
                                            sx={inputSX}
                                            multiline
                                            minRows={3}
                                        />

                                        <TextField
                                            size="small"
                                            fullWidth
                                            required
                                            label="Request Date"
                                            type="date"
                                            InputLabelProps={{ shrink: true }}
                                            value={newMaintenance.requestDate}            // già impostata a oggi nello state
                                            InputProps={{ readOnly: true }}               // blocca l’editing tramite tastiera/picker
                                            sx={{ ...inputSX, ...dateIconWhiteSX }}       // vedi punto 2 per l'icona
                                        />


                                        <TextField
                                            size="small"
                                            fullWidth
                                            required
                                            label="Scheduled Date"
                                            type="date"
                                            InputLabelProps={{ shrink: true }}
                                            value={newMaintenance.scheduledDate}
                                            onChange={(e) => handleNewChange("scheduledDate", e.target.value)}
                                            sx={{ ...inputSX, ...dateIconSX }}
                                        />

                                        <TextField
                                            size="small"
                                            fullWidth
                                            label="End Date"
                                            type="date"
                                            required
                                            InputLabelProps={{ shrink: true }}
                                            value={newMaintenance.endDate}
                                            onChange={(e) => handleNewChange("endDate", e.target.value)}
                                            sx={{ ...inputSX, ...dateIconSX }}
                                        />

                                        <TextField
                                            size="small"
                                            fullWidth
                                            select
                                            label="Status"
                                            value={newMaintenance.status}
                                            onChange={(e) => handleNewChange("status", e.target.value)}
                                            sx={inputSX}
                                            SelectProps={{ native: true }}
                                        >
                                            <option value="PENDING">PENDING</option>
                                        </TextField>
                                    </Box>
                                </Box>

                                {/* Azioni */}
                                <Box mt={2} display="flex" justifyContent="flex-end" gap={1.5}>
                                    <Button
                                        onClick={() => { setAddMaintenanceOpen(false); setAddError(""); }}
                                        variant="outlined"
                                        sx={{
                                            color: "white",
                                            borderColor: "rgba(255,255,255,0.35)",
                                            "&:hover": { borderColor: "white", bgcolor: "rgba(255,255,255,0.08)" },
                                        }}
                                    >
                                        Cancel
                                    </Button>
                                    <Button
                                        type="submit"
                                        variant="contained"
                                        sx={{
                                            px: 3,
                                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                            "&:hover": { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" },
                                        }}
                                    >
                                        Save
                                    </Button>
                                </Box>
                            </Box>
                        </Dialog>

                        <Dialog
                            open={addNoteOpen}
                            onClose={() => setAddNoteOpen(false)}
                            maxWidth="sm"
                            fullWidth
                            PaperProps={{
                                sx: {
                                    p: 3,
                                    background: "linear-gradient(135deg, #3b3f99 0%, #6a40a1 100%)",
                                    borderRadius: 3,
                                    color: "white",
                                    boxShadow: "0 24px 60px rgba(0,0,0,0.6)",
                                },
                            }}
                            BackdropProps={{ sx: { backgroundColor: "rgba(10,12,18,0.55)" } }}
                        >
                            <Typography variant="h6" sx={{ fontWeight: 800, mb: 2 }}>
                                Add Note
                            </Typography>

                            {addError && (
                                <Box
                                    sx={{
                                        mb: 2,
                                        p: 2,
                                        borderRadius: 2,
                                        bgcolor: "rgba(244,67,54,0.12)",
                                        border: "1px solid rgba(244,67,54,0.3)",
                                    }}
                                >
                                    <Typography color="error">{addError}</Typography>
                                </Box>
                            )}

                            <Box
                                component="form"
                                onSubmit={(e) => {
                                    e.preventDefault();
                                    handleAddNote();
                                }}
                            >
                                {/* Contenitore scuro come le maintenance */}
                                <Box
                                    sx={{
                                        p: 2,
                                        borderRadius: 3,
                                        bgcolor: "rgba(17,25,40,0.9)",
                                        border: "1px solid rgba(255,255,255,0.12)",
                                        boxShadow: "0 16px 40px rgba(0,0,0,0.45)",
                                    }}
                                >
                                    <Box display="flex" flexDirection="column" gap={1.5}>
                                        <TextField
                                            fullWidth
                                            margin="normal"
                                            size="small"
                                            label="Author"
                                            value={newNote.author}
                                            onChange={(e) => handleNoteChange("author", e.target.value)}
                                                sx={inputSX}
                                        />

                                        <TextField
                                            fullWidth
                                            margin="normal"
                                            size="small"
                                            label="Note"
                                            multiline
                                            minRows={3}
                                            value={newNote.note}
                                            onChange={(e) => handleNoteChange("note", e.target.value)}
                                            sx={inputSX}
                                        />

                                        <TextField
                                            fullWidth
                                            margin="normal"
                                            size="small"
                                            label="Note Date"
                                            type="date"
                                            InputLabelProps={{ shrink: true }}
                                            value={newNote.noteDate}
                                            onChange={(e) => handleNoteChange("noteDate", e.target.value)}
                                            sx={{ ...inputSX, ...dateIconWhiteSX }}
                                        />
                                    </Box>
                                </Box>

                                {/* Azioni */}
                                <Box mt={2} display="flex" justifyContent="flex-end" gap={1.5}>
                                    <Button
                                        onClick={() => {
                                            setAddNoteOpen(false);
                                            setAddError("");
                                        }}
                                        variant="outlined"
                                        sx={{
                                            color: "white",
                                            borderColor: "rgba(255,255,255,0.35)",
                                            "&:hover": { borderColor: "white", bgcolor: "rgba(255,255,255,0.08)" },
                                        }}
                                    >
                                        Cancel
                                    </Button>
                                    <Button
                                        type="submit"
                                        variant="contained"
                                        sx={{
                                            px: 3,
                                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                            "&:hover": { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" },
                                        }}
                                    >
                                        Save
                                    </Button>
                                </Box>
                            </Box>
                        </Dialog>
                    </>
                )}
            </div>

        </div>
    );
};

export default VehiclePage;
