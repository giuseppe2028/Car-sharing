import { useEffect, useState } from "react";
import CarCard from "../components/CarCard";
import { CarModel } from "../models/CarModel";
import { getCars } from "../services/carAPI.ts";
import "../styles/CarCatalogue.css";
import {
    Autocomplete,
    Box,
    TextField,
    Pagination,
    Modal,
    Typography,
    Button,
    IconButton,
    Fade,
    Backdrop
} from "@mui/material";
import { useNavigate } from "react-router-dom";
import CarDetailsModal from "../components/CarDetailsModal";
import Footer from "../components/Footer";
import Header from "../components/Header.tsx";
import { engineTypes, transmissions } from "../models/availableOptions.ts";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";
import FilterListIcon from '@mui/icons-material/FilterList';
import AddIcon from '@mui/icons-material/Add';
import BuildIcon from '@mui/icons-material/Build';
import CloseIcon from '@mui/icons-material/Close';

const ITEMS_PER_PAGE = 6;

function CarCatalogue() {
    const [cars, setCars] = useState<CarModel[]>([]);
    const [allCars, setAllCars] = useState<CarModel[]>([]);
    const [showFilterModal, setShowFilterModal] = useState(false);
    const [selectedBrand, setSelectedBrand] = useState<string | null>(null);
    const [selectedModel, setSelectedModel] = useState<string | null>(null);
    const [selectedYear, setSelectedYear] = useState<number | null | string>(null);
    const [selectedCar, setSelectedCar] = useState<CarModel | null>(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [brands, setBrands] = useState<string[]>([]);
    const [models, setModels] = useState<string[]>([]);
    const [modelYears, setModelYears] = useState<number[]>([]);
    const [engineTypeSel, setEngineTypeSel] = useState<string | null>(null);
    const navigate = useNavigate();
    const [segment, setSegment] = useState<string | null>();
    const [seatingCapacity, setSeatingCapacity] = useState<number | null>();
    const [startingPrice, setStartingPrice] = useState<number | null>();
    const [endingPrice, setEndingPrice] = useState<number | null>();
    const [transmission, setTransmission] = useState<string | null>();
    const [sortBy, setSortBy] = useState<string | null>();
    const [sortOrder, setSortOrder] = useState<string | null>();
    const [startAvailabilityDate, setStartAvailabilityDate] = useState<string | null>("");
    const [endAvailabilityDate, setEndAvailabilityDate] = useState<string | null>("");
    const [dateError, setDateError] = useState<string>("");
    const { user } = useUserRoleContext();
    const isCustomer = user?.role === "CUSTOMER";

    const fetchCars = async (page: number, startDate: string | null, endDate: string | null) => {
        try {
            const data = await getCars(
                page,
                ITEMS_PER_PAGE,
                selectedBrand,
                selectedModel,
                selectedYear,
                engineTypeSel,
                segment,
                seatingCapacity,
                startingPrice,
                endingPrice,
                transmission,
                sortBy,
                sortOrder as "asc" | "desc" | null,
                user?.csrf,
                startAvailabilityDate || startDate,
                endAvailabilityDate || endDate
            );

            setCars(data.content);
            setTotalPages(data.totalPages);

            if (allCars.length === 0 && page === 0 && !selectedBrand && !selectedModel && !selectedYear) {
                setAllCars(data.content);
            }
        } catch (error) {
            console.error(error);
        }
    };

    const handleDeleteSuccess = () => {
        fetchCars(currentPage, startAvailabilityDate, endAvailabilityDate);
    };

    const handleUpdateSuccess = () => {
        fetchCars(currentPage, startAvailabilityDate, endAvailabilityDate);
    };

    const clearAllFilters = () => {
        setSelectedBrand(null);
        setSelectedModel(null);
        setSelectedYear(null);
        setEngineTypeSel(null);
        setSegment(null);
        setSeatingCapacity(null);
        setStartingPrice(null);
        setEndingPrice(null);
        setTransmission(null);
        setSortBy(null);
        setSortOrder(null);
        setStartAvailabilityDate("");
        setEndAvailabilityDate("");
        setCurrentPage(0);
        fetchCars(0, null, null)
    };

    useEffect(() => {
        let filtered = allCars;

        if (selectedBrand) {
            filtered = filtered.filter((car) => car.brand === selectedBrand);
        }

        if (selectedModel) {
            filtered = filtered.filter((car) => car.model === selectedModel);
        }

        const availableBrands = Array.from(new Set(allCars.map((car) => car.brand)));
        const availableModels = Array.from(new Set(filtered.map((car) => car.model)));
        const availableYears = Array.from(new Set(filtered.map((car) => car.modelYear))).sort((a, b) => b - a);

        setBrands(availableBrands);
        setModels(availableModels);
        setModelYears(availableYears);
    }, [selectedBrand, selectedModel, allCars]);

    useEffect(() => {
        fetchCars(currentPage, startAvailabilityDate, endAvailabilityDate);
    }, [currentPage]);

    const activeFiltersCount = [
        selectedBrand, selectedModel, selectedYear, engineTypeSel, segment,
        seatingCapacity, startingPrice, endingPrice, transmission, sortBy,
        startAvailabilityDate, endAvailabilityDate
    ].filter(Boolean).length;

    return (
        <Box sx={{
            background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
            padding: 0,
            margin:0
        }}>
            <Header />

            {/* Hero Section */}
            <Box sx={{
                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                padding: '40px 20px 10px',
                textAlign: 'center',
                position: 'relative',
                overflow: 'hidden'
            }}>
                {/* Animated Background Elements */}
                <Box sx={{
                    position: 'absolute',
                    top: 0,
                    left: 0,
                    right: 0,
                    bottom: 0,
                    background: `
                        radial-gradient(circle at 20% 50%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
                        radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
                        radial-gradient(circle at 40% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%)
                    `,
                    animation: 'float 6s ease-in-out infinite'
                }} />

                <Typography
                    variant="h2"
                    sx={{
                        color: 'white',
                        fontWeight: 800,
                        marginBottom: '10px',
                        position: 'relative',
                        zIndex: 1,
                        textShadow: '0 4px 20px rgba(0,0,0,0.3)',
                        fontSize: { xs: '1.5rem', md: '2.5rem' }
                    }}
                >
                    {isCustomer ? 'Find Your Perfect Ride' : 'Car Model Management'}
                </Typography>

                <Typography
                    variant="h5"
                    sx={{
                        color: 'rgba(255, 255, 255, 0.9)',
                        marginBottom: '40px',
                        position: 'relative',
                        zIndex: 1,
                        fontWeight: 300,
                        fontSize: { xs: '1.1rem', md: '1.3rem' }
                    }}
                >
                    {isCustomer
                        ? 'Browse our premium fleet and discover the perfect vehicle for your journey'
                        : 'Manage car models, configurations, and fleet specifications'
                    }
                </Typography>


            </Box>

            <Box sx={{marginTop:'60px'}}>

                { isCustomer ? (
                    <>
                        {/* Messaggio di errore */}
                        {dateError && (
                            <Box sx={{
                                marginBottom: 2,
                                padding: '12px 24px',
                                background: 'rgba(255, 59, 48, 0.15)',
                                backdropFilter: 'blur(10px)',
                                border: '1px solid rgba(255, 59, 48, 0.3)',
                                borderRadius: '12px',
                                color: '#ff3b30',
                                fontWeight: 600,
                                textAlign: 'center',
                                animation: 'fadeIn 0.3s ease-in-out'
                            }}>
                                {dateError}
                            </Box>
                        )}
                        <Box sx={{
                            display: 'flex',
                            justifyContent: 'center',
                            gap: 2,
                            marginBottom: 3,
                            flexWrap: 'wrap',
                            position: 'relative',
                            zIndex: 1
                        }}>
                            <TextField
                                label="Start Date"
                                type="date"
                                value={startAvailabilityDate}
                                onChange={(e) => {
                                    const today = new Date().toLocaleDateString('en-CA');
                                    const newStartDate = e.target.value;
                                    if (newStartDate < today) {
                                        setDateError("Start date cannot be in the past");
                                        setTimeout(() => setDateError(""), 2000);
                                        return;
                                    }

                                    if (endAvailabilityDate && newStartDate > endAvailabilityDate) {
                                        setDateError("Start date cannot be after end date");
                                        setTimeout(() => setDateError(""), 2000);
                                        return;
                                    }
                                    setDateError("");
                                    setStartAvailabilityDate(newStartDate);
                                    fetchCars(0,newStartDate, endAvailabilityDate);
                                    setCurrentPage(0);
                                }}
                                InputLabelProps={{ shrink: true }}
                                inputProps={{
                                    min: new Date().toLocaleDateString('en-CA')
                                }}
                                onKeyDown={(e) => e.preventDefault()}
                                sx={{
                                    minWidth: 200,
                                    '& .MuiInputBase-root': {
                                        backgroundColor: 'rgba(255, 255, 255, 0.15)',
                                        backdropFilter: 'blur(20px)',
                                        color: 'white',
                                        borderRadius: '12px',
                                        border: '1px solid rgba(255, 255, 255, 0.2)',
                                    },
                                    '& .MuiInputLabel-root': {
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        fontWeight: 600
                                    },
                                    '& .MuiInputLabel-root.Mui-focused': {
                                        color: 'white'
                                    },
                                    '& .MuiOutlinedInput-notchedOutline': {
                                        borderColor: 'transparent'
                                    },
                                    '& input[type="date"]::-webkit-calendar-picker-indicator': {
                                        filter: 'invert(1)',
                                        cursor: 'pointer'
                                    }
                                }}
                            />
                            <TextField
                                label="End Date"
                                type="date"
                                value={endAvailabilityDate}
                                onChange={(e) => {
                                    const today = new Date().toLocaleDateString('en-CA');
                                    const newEndDate  = e.target.value;
                                    setEndAvailabilityDate(e.target.value);
                                    if (newEndDate < today) {
                                        setDateError("End date cannot be in the past");
                                        setTimeout(() => setDateError(""), 2000);
                                        return;
                                    }

                                    // Validazione: non prima di start date se presente
                                    if (startAvailabilityDate && newEndDate < startAvailabilityDate) {
                                        setDateError("End date must be after start date");
                                        setTimeout(() => setDateError(""), 2000);
                                        return;
                                    }
                                    setDateError("");
                                    fetchCars(0, startAvailabilityDate, newEndDate);
                                    setCurrentPage(0);
                                }}
                                InputLabelProps={{ shrink: true }}
                                inputProps={{
                                    min: startAvailabilityDate ||  new Date().toLocaleDateString('en-CA')
                                }}
                                onKeyDown={(e) => e.preventDefault()}
                                sx={{
                                    minWidth: 200,
                                    '& .MuiInputBase-root': {
                                        backgroundColor: 'rgba(255, 255, 255, 0.15)',
                                        backdropFilter: 'blur(20px)',
                                        color: 'white',
                                        borderRadius: '12px',
                                        border: '1px solid rgba(255, 255, 255, 0.2)',
                                    },
                                    '& .MuiInputLabel-root': {
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        fontWeight: 600
                                    },
                                    '& .MuiInputLabel-root.Mui-focused': {
                                        color: 'white'
                                    },
                                    '& .MuiOutlinedInput-notchedOutline': {
                                        borderColor: 'transparent'
                                    },
                                    '& input[type="date"]::-webkit-calendar-picker-indicator': {
                                        filter: 'invert(1)',
                                        cursor: 'pointer'
                                    }
                                }}
                            />

                            {/* Action Buttons */}
                            <Box sx={{
                                display: "flex",
                                justifyContent: "center",
                                alignItems: "center",
                                gap: "20px",
                                position: 'relative',
                                zIndex: 1,
                                flexWrap: 'wrap'
                            }}>
                                <Button
                                    variant="contained"
                                    startIcon={<FilterListIcon />}
                                    onClick={() => setShowFilterModal(true)}
                                    sx={{
                                        background: 'rgba(255, 255, 255, 0.15)',
                                        backdropFilter: 'blur(20px)',
                                        color: 'white',
                                        border: '1px solid rgba(255, 255, 255, 0.2)',
                                        borderRadius: '16px',
                                        padding: '12px 32px',
                                        fontWeight: 600,
                                        fontSize: '16px',
                                        textTransform: 'none',
                                        boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)',
                                        transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                                        '&:hover': {
                                            background: 'rgba(255, 255, 255, 0.25)',
                                            transform: 'translateY(-4px)',
                                            boxShadow: '0 12px 40px rgba(0, 0, 0, 0.3)'
                                        }
                                    }}
                                >
                                    Filters {activeFiltersCount > 0 && `(${activeFiltersCount})`}
                                </Button>
                            </Box>

                        </Box>

                    </>
                ) : (
                    <>
                    <Box sx={{
                        display: 'flex',
                        justifyContent: 'center',
                        gap: 2,
                        marginBottom: 3,
                        flexWrap: 'wrap',
                        position: 'relative',
                        zIndex: 1
                    }}>
                        <Button
                            variant="contained"
                            startIcon={<AddIcon />}
                            onClick={() => navigate("/add-car-model")}
                            sx={{
                                background: 'rgba(0, 0, 0, 0.3)',
                                backdropFilter: 'blur(20px)',
                                color: 'white',
                                border: '1px solid rgba(255, 255, 255, 0.2)',
                                borderRadius: '16px',
                                padding: '12px 32px',
                                fontWeight: 600,
                                fontSize: '16px',
                                textTransform: 'none',
                                boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)',
                                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                                '&:hover': {
                                    background: 'rgba(0, 0, 0, 0.5)',
                                    transform: 'translateY(-4px)',
                                    boxShadow: '0 12px 40px rgba(0, 0, 0, 0.4)'
                                }
                            }}
                        >
                            Add Car Model
                        </Button>

                        <Button
                            variant="outlined"
                            startIcon={<BuildIcon />}
                            onClick={() => navigate("/vehicle-catalogue")}
                            sx={{
                                color: 'white',
                                borderColor: 'rgba(255, 255, 255, 0.3)',
                                borderWidth: '2px',
                                borderRadius: '16px',
                                padding: '10px 30px',
                                fontWeight: 600,
                                fontSize: '16px',
                                textTransform: 'none',
                                backdropFilter: 'blur(10px)',
                                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                                '&:hover': {
                                    borderColor: 'white',
                                    background: 'rgba(255, 255, 255, 0.1)',
                                    transform: 'translateY(-4px)',
                                    boxShadow: '0 8px 32px rgba(255, 255, 255, 0.1)'
                                }
                            }}
                        >
                            Manage Vehicles
                        </Button>
                    </Box>
                    </>
                )}
            </Box>

            {/* Filter Modal */}
            <Modal
                open={showFilterModal}
                onClose={() => setShowFilterModal(false)}
                closeAfterTransition
                BackdropComponent={Backdrop}
                BackdropProps={{
                    timeout: 500,
                    sx: { backgroundColor: 'rgba(0, 0, 0, 0.8)' }
                }}
            >
                <Fade in={showFilterModal}>
                    <Box sx={{
                        position: "absolute",
                        top: "50%",
                        left: "50%",
                        transform: "translate(-50%, -50%)",
                        width: { xs: '90vw', sm: '600px' },
                        maxHeight: '90vh',
                        overflow: 'auto',
                        background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                        border: '1px solid rgba(255, 255, 255, 0.1)',
                        borderRadius: '24px',
                        boxShadow: '0 25px 50px rgba(0, 0, 0, 0.7)',
                        p: 4
                    }}>
                        {/* Modal Header */}
                        <Box sx={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            marginBottom: 4
                        }}>
                            <Typography variant="h4" sx={{
                                color: 'white',
                                fontWeight: 'bold',
                                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                WebkitBackgroundClip: 'text',
                                WebkitTextFillColor: 'transparent'
                            }}>
                                Filter Car Models
                            </Typography>
                            <IconButton
                                onClick={() => setShowFilterModal(false)}
                                sx={{
                                    color: 'rgba(255, 255, 255, 0.7)',
                                    '&:hover': {
                                        color: 'white',
                                        background: 'rgba(255, 255, 255, 0.1)'
                                    }
                                }}
                            >
                                <CloseIcon />
                            </IconButton>
                        </Box>

                        {/* Filter Fields */}
                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3} mb={3}>
                            <Autocomplete
                                options={brands}
                                value={selectedBrand}
                                onChange={(_, newValue) => {
                                    setSelectedBrand(newValue);
                                    setSelectedModel(null);
                                    setSelectedYear(null);
                                }}
                                renderInput={(params) => <TextField {...params} label="Brand" />}
                                sx={getTextFieldStyles()}
                                freeSolo
                            />
                            <Autocomplete
                                options={models}
                                value={selectedModel}
                                onChange={(_, newValue) => {
                                    setSelectedModel(newValue);
                                    setSelectedYear(null);
                                }}
                                renderInput={(params) => <TextField {...params} label="Model" />}
                                sx={getTextFieldStyles()}
                                freeSolo
                            />
                        </Box>

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3} mb={3}>
                            <Autocomplete
                                options={modelYears}
                                value={selectedYear}
                                onChange={(_, newValue) => setSelectedYear(newValue)}
                                renderInput={(params) => <TextField {...params} label="Year" />}
                                sx={getTextFieldStyles()}
                                freeSolo
                            />
                            <Autocomplete
                                options={engineTypes}
                                value={engineTypeSel}
                                onChange={(_, newValue) => setEngineTypeSel(newValue)}
                                renderInput={(params) => <TextField {...params} label="Engine Type" />}
                                sx={getTextFieldStyles()}
                                freeSolo
                            />
                        </Box>

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3} mb={3}>
                            <TextField
                                label="Segment"
                                value={segment || ''}
                                onChange={(e) => setSegment(e.target.value || null)}
                                sx={getTextFieldStyles()}
                            />
                            <TextField
                                label="Seating Capacity"
                                type="number"
                                value={seatingCapacity ?? ""}
                                inputProps={{ min: 0 }}
                                onChange={(e) => setSeatingCapacity(e.target.value ? parseInt(e.target.value) : null)}
                                sx={getTextFieldStyles()}
                            />
                        </Box>

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3} mb={3}>
                            <TextField
                                label="Starting Price (€)"
                                type="number"
                                value={startingPrice ?? ""}
                                inputProps={{ min: 0 }}
                                onChange={(e) => setStartingPrice(e.target.value ? parseFloat(e.target.value) : null)}
                                sx={getTextFieldStyles()}
                            />
                            <TextField
                                label="Ending Price (€)"
                                type="number"
                                value={endingPrice ?? ""}
                                inputProps={{ min: 0 }}
                                onChange={(e) => setEndingPrice(e.target.value ? parseFloat(e.target.value) : null)}
                                sx={getTextFieldStyles()}
                            />
                        </Box>

                        <Autocomplete
                            options={transmissions}
                            value={transmission}
                            onChange={(_, newValue) => setTransmission(newValue)}
                            renderInput={(params) => <TextField {...params} label="Transmission" />}
                            sx={{ ...getTextFieldStyles(), mb: 4 }}
                        />

                        {/* Sorting Section */}
                        <Box sx={{
                            background: 'rgba(255, 255, 255, 0.02)',
                            borderRadius: '16px',
                            padding: 3,
                            border: '1px solid rgba(255, 255, 255, 0.1)',
                            mb: 4
                        }}>
                            <Typography variant="h6" sx={{ color: 'white', marginBottom: 2, fontWeight: 'bold' }}>
                                Sorting Options
                            </Typography>
                            <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3}>
                                <Autocomplete
                                    options={["MODEL", "DISPLACEMENT", "DOORS", "YEAR", "BRAND", "SEATING_CAPACITY", "STARTING_PRICE", "TRANSMISSION"]}
                                    value={sortBy}
                                    onChange={(_, newValue) => setSortBy(newValue)}
                                    renderInput={(params) => <TextField {...params} label="Sort By" />}
                                    sx={getTextFieldStyles()}
                                />
                                <Autocomplete
                                    options={["asc", "desc"]}
                                    value={sortOrder}
                                    onChange={(_, newValue) => setSortOrder(newValue)}
                                    renderInput={(params) => <TextField {...params} label="Sort Order" />}
                                    sx={getTextFieldStyles()}
                                />
                            </Box>
                        </Box>

                        {/* Action Buttons */}
                        <Box display="flex" justifyContent="space-between" alignItems="center">
                            <Button
                                onClick={clearAllFilters}
                                sx={{
                                    color: 'rgba(255, 255, 255, 0.6)',
                                    textTransform: 'none',
                                    '&:hover': {
                                        color: 'rgba(255, 255, 255, 0.8)',
                                        background: 'rgba(255, 255, 255, 0.05)'
                                    }
                                }}
                            >
                                Clear All
                            </Button>

                            <Box display="flex" gap={2}>
                                <Button
                                    onClick={() => setShowFilterModal(false)}
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.7)',
                                        borderColor: 'rgba(255, 255, 255, 0.3)',
                                        borderRadius: '12px',
                                        padding: '10px 20px',
                                        textTransform: 'none',
                                        '&:hover': {
                                            borderColor: 'rgba(255, 255, 255, 0.5)',
                                            background: 'rgba(255, 255, 255, 0.05)'
                                        }
                                    }}
                                >
                                    Cancel
                                </Button>
                                <Button
                                    variant="contained"
                                    onClick={() => {
                                        if (startAvailabilityDate && endAvailabilityDate) {
                                            if (endAvailabilityDate < startAvailabilityDate) {
                                                setDateError('End date must be after start date');
                                                setTimeout(() => setDateError(""), 2000);
                                                return;
                                            }
                                        }
                                        fetchCars(0, startAvailabilityDate,endAvailabilityDate );
                                        setCurrentPage(0);
                                        setShowFilterModal(false);
                                    }}
                                    sx={{
                                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                        borderRadius: '12px',
                                        padding: '10px 30px',
                                        fontWeight: 'bold',
                                        textTransform: 'none',
                                        boxShadow: '0 4px 15px rgba(102, 126, 234, 0.4)',
                                        '&:hover': {
                                            background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                            boxShadow: '0 6px 20px rgba(102, 126, 234, 0.6)',
                                            transform: 'translateY(-2px)'
                                        }
                                    }}
                                >
                                    Apply Filters
                                </Button>
                            </Box>
                        </Box>
                    </Box>
                </Fade>
            </Modal>

            {/* Car Grid */}
            <Box sx={{
                padding: '40px 20px',
                maxWidth: '1400px',
                margin: '0 auto'
            }}>
                <Box sx={{
                    display: 'grid',
                    gridTemplateColumns: {
                        xs: '1fr',
                        sm: 'repeat(auto-fit, minmax(350px, 1fr))'
                    },
                    gap: '32px',
                    marginBottom: '60px'
                }}>
                    {cars.length > 0 ? (
                        cars.map((car) => (
                            <Box
                                key={car.id}
                                sx={{
                                    transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                                    '&:hover': {
                                        transform: 'scale(1.02)'
                                    }
                                }}
                            >
                                <CarCard car={car} onClick={() => setSelectedCar(car)} />
                            </Box>
                        ))
                    ) : (
                        <Box sx={{
                            gridColumn: '1 / -1',
                            textAlign: 'center',
                            padding: '80px 20px',
                            background: 'rgba(255, 255, 255, 0.02)',
                            borderRadius: '24px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <Typography variant="h4" sx={{
                                color: 'rgba(255, 255, 255, 0.7)',
                                marginBottom: '16px',
                                fontWeight: 300
                            }}>
                                No car models found
                            </Typography>
                            <Typography variant="body1" sx={{
                                color: 'rgba(255, 255, 255, 0.5)',
                                marginBottom: '24px'
                            }}>
                                Try adjusting your filters to discover more options
                            </Typography>
                            {activeFiltersCount > 0 && (
                                <Button
                                    variant="outlined"
                                    onClick={clearAllFilters}
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.8)',
                                        borderColor: 'rgba(255, 255, 255, 0.3)',
                                        borderRadius: '12px',
                                        textTransform: 'none',
                                        '&:hover': {
                                            borderColor: 'rgba(255, 255, 255, 0.6)',
                                            background: 'rgba(255, 255, 255, 0.05)'
                                        }
                                    }}
                                >
                                    Clear all filters
                                </Button>
                            )}
                        </Box>
                    )}
                </Box>
            </Box>

            {/* Pagination */}
            {totalPages > 1 && (
                <Box display="flex" justifyContent="center" pb={6}>
                    <Box sx={{
                        background: 'rgba(255, 255, 255, 0.05)',
                        backdropFilter: 'blur(20px)',
                        borderRadius: '20px',
                        padding: '16px 24px',
                        border: '1px solid rgba(255, 255, 255, 0.1)',
                        boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)'
                    }}>
                        <Pagination
                            count={totalPages}
                            page={currentPage + 1}
                            onChange={(_, page) => setCurrentPage(page - 1)}
                            color="primary"
                            size="large"
                            sx={{
                                "& .MuiPaginationItem-root": {
                                    color: "rgba(255, 255, 255, 0.8)",
                                    borderColor: 'rgba(255, 255, 255, 0.2)',
                                    fontSize: '16px',
                                    minWidth: '44px',
                                    height: '44px',
                                    margin: '0 4px',
                                    borderRadius: '12px',
                                    transition: 'all 0.3s ease',
                                    '&:hover': {
                                        background: 'rgba(255, 255, 255, 0.1)',
                                        borderColor: 'rgba(255, 255, 255, 0.4)',
                                        color: 'white'
                                    }
                                },
                                "& .MuiPaginationItem-icon": {
                                    color: "rgba(255, 255, 255, 0.8)",
                                    fontSize: '20px'
                                },
                                "& .Mui-selected": {
                                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important',
                                    color: 'white !important',
                                    fontWeight: 'bold',
                                    borderColor: 'transparent !important',
                                    boxShadow: '0 4px 15px rgba(102, 126, 234, 0.4)'
                                }
                            }}
                        />
                    </Box>
                </Box>
            )}

            {/* Car Details Modal - Solo per STAFF */}
            {!isCustomer && (
                <CarDetailsModal
                    open={!!selectedCar}
                    handleClose={() => setSelectedCar(null)}
                    carId={selectedCar ? selectedCar.id : null}
                    onDeleteSuccess={handleDeleteSuccess}
                    onUpdateSuccess={handleUpdateSuccess}
                />
            )}

            <Footer/>
        </Box>
    );
}

// Helper function for consistent text field styling
const getTextFieldStyles = () => ({
    '& .MuiInputBase-root': {
        backgroundColor: "rgba(255, 255, 255, 0.08)",
        color: 'white',
        borderRadius: '12px',
        transition: 'all 0.3s ease',
        '&:hover': {
            backgroundColor: "rgba(255, 255, 255, 0.12)"
        },
        '&.Mui-focused': {
            backgroundColor: "rgba(255, 255, 255, 0.12)"
        }
    },
    '& .MuiInputLabel-root': {
        color: 'rgba(255, 255, 255, 0.7)',
        '&.Mui-focused': {
            color: '#667eea'
        }
    },
    '& .MuiOutlinedInput-notchedOutline': {
        borderColor: 'rgba(255, 255, 255, 0.2)',
        borderWidth: '1px'
    },
    '& .MuiInputBase-root:hover .MuiOutlinedInput-notchedOutline': {
        borderColor: 'rgba(255, 255, 255, 0.4)'
    },
    '& .MuiInputBase-root.Mui-focused .MuiOutlinedInput-notchedOutline': {
        borderColor: '#667eea',
        borderWidth: '2px'
    }
});

export default CarCatalogue;