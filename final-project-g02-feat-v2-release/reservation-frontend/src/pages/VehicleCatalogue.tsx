import { useEffect, useState } from "react";
import { Vehicle } from "../models/Vehicle";
import { getVehicles } from "../services/carAPI.ts";
import "../styles/VehicleCatalogue.css";
import {
    Autocomplete,
    Box,
    TextField,
    Pagination,
    Modal,
    Typography,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Paper,
    Chip
} from "@mui/material";
import { Availability } from "../models/Enums";
import { useNavigate } from "react-router-dom";
import Button from "@mui/material/Button";
import Header from "../components/Header.tsx";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";
import Footer from "../components/Footer.tsx";

const availabilities = Object.values(Availability);
const ITEMS_PER_PAGE =8;

function VehicleCatalogue() {
    const [vehicles, setVehicles] = useState<Vehicle[]>([]);
    const [availableModels, setAvailableModels] = useState<string[]>([]);
    const [kilometersTraveled, setKilometersTraveled] = useState<number | null>();
    const [selectedAvailability, setSelectedAvailability] = useState<Availability | null>(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [showFilterModal, setShowFilterModal] = useState(false);
    const navigate = useNavigate();
    const [sortBy, setSortBy] = useState<string | null>();
    const [sortOrder, setSortOrder] = useState<string | null>();
    const [minimumScore, setMinimumScore] = useState<number | null>(null);
    const [selectedModel, setSelectedModel] = useState<string | null>(null);
    const [availableFrom, setAvailableFrom] = useState<string>("");
    const [availableUntil, setAvailableUntil] = useState<string>("");

    const { user } = useUserRoleContext();

    const fetchVehicles = async (page: number) => {
        try {
            const data = await getVehicles(
                page,
                ITEMS_PER_PAGE,
                user?.csrf || "",
                selectedAvailability,
                kilometersTraveled,
                sortBy,
                sortOrder,
                minimumScore,
                selectedModel,
                availableFrom,
                availableUntil
            );

            if (availableModels.length === 0) {
                const models = Array.from(new Set(data.content.map((v) => v.carModel))).sort();
                setAvailableModels(models);
            }
            console.log(data.content)

            setVehicles(data.content);
            setTotalPages(data.totalPages);
        } catch (error) {
            console.error("Failed to fetch vehicles:", error);
        }
    };

    useEffect(() => {
        fetchVehicles(currentPage);
    }, [currentPage]);

    const getAvailabilityColor = (availability: string) => {
        switch (availability) {
            case "AVAILABLE":
                return "success";
            case "RENTED":
                return "error";
            case "UNDER_MAINTENANCE":
                return "warning";
            default:
                return "default";
        }
    };

    return (
        <div className="vehicle-catalogue">
            <Header />
            {(user?.role === "MANAGER" || user?.role === "FLEET_MANAGER") && (
                <Box
                    display="flex"
                    justifyContent="center"
                    alignItems="center"
                    gap={2}
                    sx={{ my: 5 }}
                >
                    <Button
                        variant="contained"
                        onClick={() => setShowFilterModal(true)}
                        sx={{
                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                            color: "white",
                            px: 3,
                            py: 1,
                            fontWeight: "bold",
                            "&:hover": {
                                background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)",
                            },
                        }}
                    >
                        Add Filters
                    </Button>

                    <Button
                        variant="contained"
                        onClick={() => navigate("/add-vehicle")}
                        sx={{
                            backgroundColor: "#1a1a1a",
                            color: "white",
                            px: 3,
                            py: 1,
                            fontWeight: "bold",
                            border: "1px solid rgba(255,255,255,0.2)",
                            "&:hover": {
                                backgroundColor: "#2a2a2a",
                                border: "1px solid rgba(255,255,255,0.3)",
                            },
                        }}
                    >
                        Add Vehicle
                    </Button>
                </Box>
            )}

            {showFilterModal && (
                <Modal open={showFilterModal} onClose={() => setShowFilterModal(false)}>
                    <Box
                        sx={{
                            position: "absolute",
                            top: "50%",
                            left: "50%",
                            transform: "translate(-50%, -50%)",
                            width: 600,
                            bgcolor: "#262729",
                            borderRadius: 4,
                            boxShadow: "0 20px 60px rgba(0, 0, 0, 0.5)",
                            border: "1px solid rgba(255, 255, 255, 0.1)",
                            p: 4,
                            display: "flex",
                            flexDirection: "column",
                            gap: 2,
                        }}
                    >
                        <Typography variant="h4" sx={{ color: "white", mb: 2 }}>
                            Filters
                        </Typography>

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={2}>
                            <Autocomplete
                                options={availabilities}
                                value={selectedAvailability}
                                onChange={(_, newValue) => setSelectedAvailability(newValue)}
                                renderInput={(params) => <TextField {...params} label="Availability" />}
                                sx={{
                                    "& .MuiOutlinedInput-root": {
                                        bgcolor: "#1a1a1a",
                                        color: "white",
                                        "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                        "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                        "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                    },
                                    "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                    "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                    "& .MuiSvgIcon-root": { color: "white" },
                                }}
                            />
                            <TextField
                                label="Max Kilometers traveled"
                                type="number"
                                name="seatingCapacity"
                                value={kilometersTraveled ?? ""}
                                inputProps={{ min: 0 }}
                                onChange={(e) =>
                                    setKilometersTraveled(e.target.value ? parseInt(e.target.value) : null)
                                }
                                sx={{
                                    "& .MuiOutlinedInput-root": {
                                        bgcolor: "#1a1a1a",
                                        color: "white",
                                        "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                        "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                        "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                    },
                                    "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                    "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                }}
                            />
                        </Box>

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={2} alignItems="center">
                            <Typography variant="h6" sx={{ color: "white" }}>
                                Minimum Score
                            </Typography>
                            <TextField
                                label="Minimum Score"
                                type="number"
                                value={minimumScore ?? ""}
                                onChange={(e) => setMinimumScore(e.target.value ? parseInt(e.target.value) : null)}
                                sx={{
                                    "& .MuiOutlinedInput-root": {
                                        bgcolor: "#1a1a1a",
                                        color: "white",
                                        "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                        "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                        "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                    },
                                    "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                    "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                }}
                            />
                        </Box>

                        <Box mt={3}>
                            <Typography variant="h6" sx={{ color: "white", mb: 2 }}>
                                Sorting
                            </Typography>
                            <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={2}>
                                <Autocomplete
                                    options={["KILOMETERS_TRAVELED"]}
                                    value={sortBy}
                                    onChange={(_, newValue) => setSortBy(newValue)}
                                    renderInput={(params) => <TextField {...params} label="Sort By" />}
                                    sx={{
                                        "& .MuiOutlinedInput-root": {
                                            bgcolor: "#1a1a1a",
                                            color: "white",
                                            "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                            "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                        },
                                        "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                        "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                        "& .MuiSvgIcon-root": { color: "white" },
                                    }}
                                />
                                <Autocomplete
                                    options={["asc", "desc"]}
                                    value={sortOrder}
                                    onChange={(_, newValue) => setSortOrder(newValue)}
                                    renderInput={(params) => <TextField {...params} label="Sort Order" />}
                                    sx={{
                                        "& .MuiOutlinedInput-root": {
                                            bgcolor: "#1a1a1a",
                                            color: "white",
                                            "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                            "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                        },
                                        "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                        "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                        "& .MuiSvgIcon-root": { color: "white" },
                                    }}
                                />
                            </Box>
                        </Box>

                        <Box mt={3}>
                            <Typography variant="h6" sx={{ color: "white", mb: 2 }}>
                                Model & Availability
                            </Typography>

                            <Box mb={2}>
                                <Autocomplete
                                    options={availableModels}
                                    value={selectedModel}
                                    onChange={(_, newValue) => setSelectedModel(newValue)}
                                    renderInput={(params) => <TextField {...params} label="Car Model" />}
                                    sx={{
                                        "& .MuiOutlinedInput-root": {
                                            bgcolor: "#1a1a1a",
                                            color: "white",
                                            "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                            "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                        },
                                        "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                        "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                        "& .MuiSvgIcon-root": { color: "white" },
                                    }}
                                />
                            </Box>

                            <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={2}>
                                <TextField
                                    label="Available From"
                                    type="date"
                                    value={availableFrom}
                                    onChange={(e) => setAvailableFrom(e.target.value)}
                                    sx={{
                                        "& .MuiOutlinedInput-root": {
                                            bgcolor: "#1a1a1a",
                                            color: "white",
                                            "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                            "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                        },
                                        "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                        "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                        "& input[type='date']::-webkit-calendar-picker-indicator": {
                                            filter: "invert(1)",
                                            cursor: "pointer",
                                        },
                                    }}
                                    InputLabelProps={{ shrink: true }}
                                    inputProps={{
                                        min: new Date().toISOString().split("T")[0],
                                    }}
                                />
                                <TextField
                                    label="Available Until"
                                    type="date"
                                    value={availableUntil}
                                    onChange={(e) => setAvailableUntil(e.target.value)}
                                    sx={{
                                        "& .MuiOutlinedInput-root": {
                                            bgcolor: "#1a1a1a",
                                            color: "white",
                                            "& fieldset": { borderColor: "rgba(255,255,255,0.2)" },
                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.3)" },
                                            "&.Mui-focused fieldset": { borderColor: "#667eea" },
                                        },
                                        "& .MuiInputLabel-root": { color: "#cbd5e0" },
                                        "& .MuiInputLabel-root.Mui-focused": { color: "#667eea" },
                                        "& input[type='date']::-webkit-calendar-picker-indicator": {
                                            filter: "invert(1)",
                                            cursor: "pointer",
                                        },
                                    }}
                                    InputLabelProps={{ shrink: true }}
                                    inputProps={{
                                        min: availableFrom || new Date().toISOString().split("T")[0],
                                    }}
                                />
                            </Box>
                        </Box>

                        <Box display="flex" justifyContent="flex-end" gap={2} mt={3}>
                            <Button
                                onClick={() => setShowFilterModal(false)}
                                sx={{
                                    color: "white",
                                    borderColor: "rgba(255,255,255,0.3)",
                                    "&:hover": {
                                        borderColor: "white",
                                        bgcolor: "rgba(255,255,255,0.1)",
                                    },
                                }}
                                variant="outlined"
                            >
                                Cancel
                            </Button>
                            <Button
                                variant="contained"
                                onClick={() => {
                                    fetchVehicles(0);
                                    setShowFilterModal(false);
                                    setCurrentPage(0);
                                }}
                                sx={{
                                    background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                    "&:hover": {
                                        background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)",
                                    },
                                }}
                            >
                                Apply
                            </Button>
                        </Box>
                    </Box>
                </Modal>
            )}

            {/* Vehicle Table */}
            <Box sx={{ px: 10, pb: 3, mt: 3}}>
                {vehicles.length > 0 ? (
                    <TableContainer
                        component={Paper}
                        sx={{
                            bgcolor: "#1a1a1a",
                            borderRadius: 2,
                            boxShadow: "0 4px 20px rgba(0, 0, 0, 0.3)",
                            // niente bordi verticali del container
                            border: "none",
                        }}
                    >
                        <Table
                            sx={{
                                // niente bordi tra le righe
                                "& tbody .MuiTableCell-root": { borderBottom: "none" },

                                // righe del body: base semitrasparente
                                "& tbody tr": {
                                    backgroundColor: "rgba(255,255,255,0.04)",   // 4% di bianco su sfondo scuro
                                    transition: "background-color 0.2s ease",
                                    // hover un po’ più visibile
                                    "&:hover": {
                                        backgroundColor: "rgba(255,255,255,0.08)",
                                    },
                                },

                                // alterna le righe (zebra)
                                "& tbody tr:nth-of-type(odd)": {
                                    backgroundColor: "rgba(255,255,255,0.06)",
                                },

                                // opzionale: angoli arrotondati alla prima/ultima riga
                                "& tbody tr:first-of-type td:first-of-type": { borderTopLeftRadius: 12 },
                                "& tbody tr:first-of-type td:last-of-type": { borderTopRightRadius: 12 },
                                "& tbody tr:last-of-type td:first-of-type": { borderBottomLeftRadius: 12 },
                                "& tbody tr:last-of-type td:last-of-type": { borderBottomRightRadius: 12 },
                            }}
                        >
                            <TableHead>
                                <TableRow sx={{ bgcolor: "#262729" }}>
                                    <TableCell sx={{ color: "white", fontWeight: "bold" }}>Model</TableCell>
                                    <TableCell sx={{ color: "white", fontWeight: "bold" }}>License Plate</TableCell>
                                    <TableCell sx={{ color: "white", fontWeight: "bold" }}>Daily Price</TableCell>
                                    <TableCell sx={{ color: "white", fontWeight: "bold" }}>Kilometers</TableCell>
                                    <TableCell sx={{ color: "white", fontWeight: "bold" }}>Availability</TableCell>
                                    <TableCell sx={{ color: "white", fontWeight: "bold" }}>Score</TableCell>
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {vehicles.map((vehicle) => (
                                    <TableRow
                                        key={vehicle.id}
                                        onClick={() => navigate(`/vehicle/${vehicle.id}`)}
                                        sx={{
                                            cursor: "pointer",
                                            "&:hover": {
                                                bgcolor: "#2a2a2a",
                                            },
                                            transition: "background-color 0.2s",
                                        }}
                                    >
                                        <TableCell sx={{ color: "white" }}>{vehicle.carModel}</TableCell>
                                        <TableCell sx={{ color: "white" }}>{vehicle.licensePlate}</TableCell>
                                        <TableCell sx={{ color: "white" }}>{vehicle.dailyPrice} €</TableCell>
                                        <TableCell sx={{ color: "white" }}>
                                            {vehicle.kilometersTravelled?.toLocaleString() || "N/A"}
                                        </TableCell>
                                        <TableCell>
                                            <Chip
                                                label={vehicle.availability}
                                                color={getAvailabilityColor(vehicle.availability)}
                                                size="small"
                                            />
                                        </TableCell>
                                        <TableCell sx={{ color: "white" }}>
                                            {vehicle.minimumScore ? vehicle.minimumScore.toFixed(1) : "N/A"}
                                        </TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </TableContainer>
                ) : (
                    <Typography variant="h6" sx={{ color: "white", textAlign: "center", mt: 4 }}>
                        No vehicles found
                    </Typography>
                )}
            </Box>

            {/* Pagination */}
            {totalPages > 1 && (
                <Box display="flex" justifyContent="center" sx={{ py: 3 }}>
                    <Pagination
                        count={totalPages}
                        page={currentPage + 1}
                        onChange={(_, page) => setCurrentPage(page - 1)}
                        color="primary"
                        sx={{
                            "& .MuiPaginationItem-root": { color: "white" },
                            "& .MuiPaginationItem-icon": { color: "white" },
                            "& .Mui-selected": {
                                bgcolor: "#667eea !important",
                            },
                        }}
                    />
                </Box>
            )}

            <Footer/>

        </div>
    );
}

export default VehicleCatalogue;