import { useEffect, useRef, useState } from "react";
import { useUserRoleContext } from "../context/UserRoleContext";
import { useParams, useNavigate } from "react-router-dom";
import { getUserById } from "../services/userAPI";
import { getCarById, getAvailableVehiclesByCarModel } from "../services/carAPI";
import { rentCarModel } from "../services/reservationAPI.ts";
import { UserRole } from "../models/Enums";
import {
    Box,
    Button,
    Card,
    CardContent,
    MenuItem,
    TextField,
    Typography,
    Alert,
    Chip,
    Grid,
    Paper,
    Avatar,
    IconButton,
    Fade,
    Grow,
    Container,
    Stack
} from "@mui/material";
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';
import "../styles/RentVehicle.css";
import { CarModel } from "../models/CarModel.ts";
import { Vehicle } from "../models/Vehicle.ts";
import { User } from "../models/User.ts";
import Header from "../components/Header.tsx";
import { forwardRef } from "react";
import { InputAdornment } from "@mui/material";


// Icons
import EditIcon from '@mui/icons-material/Edit';
import LocalGasStationIcon from '@mui/icons-material/LocalGasStation';
import DirectionsCarFilledIcon from '@mui/icons-material/DirectionsCarFilled';
import AirlineSeatReclineNormalIcon from '@mui/icons-material/AirlineSeatReclineNormal';
import SpeedIcon from '@mui/icons-material/Speed';
import AcUnitIcon from '@mui/icons-material/AcUnit';
import CalendarTodayIcon from '@mui/icons-material/CalendarToday';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import LocationOnIcon from '@mui/icons-material/LocationOn';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import PersonIcon from '@mui/icons-material/Person';
import PaymentIcon from '@mui/icons-material/Payment';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import CarRentalIcon from '@mui/icons-material/CarRental';
import WarningIcon from '@mui/icons-material/Warning';
import Footer from "../components/Footer.tsx";


const API_BASE_URL =
    import.meta.env.VITE_ENV === 'docker'
        ? 'http://localhost:8083/api/v1/payment'
        : '/api/v1/payment';

function RentCarModel() {
    const { user } = useUserRoleContext();
    const { carModelId } = useParams();
    const [fetchedUser, setFetchedUser] = useState<User | null>(null);
    const [carModel, setCarModel] = useState<CarModel | null>(null);
    const [availableVehicles, setAvailableVehicles] = useState<Vehicle[]>([]);
    const [startDate, setStartDate] = useState<Date | null>(null);
    const [scheduledEnd, setScheduledEnd] = useState<Date | null>(null);
    const [pickupAddress, setPickupAddress] = useState("");
    const [pickoffAddress, setPickoffAddress] = useState("");
    const [pickupTime, setPickupTime] = useState("10:00");
    const [canRent, setCanRent] = useState(false);
    const [errors, setErrors] = useState<string[]>([]);
    const navigate = useNavigate();
    const [showPaymentModal, setShowPaymentModal] = useState(false);
    const [popupRef, setPopupRef] = useState<Window | null>(null);
    const [reservationId, setReservationId] = useState(null);
    const [paymentError, setPaymentError] = useState<string | null>(null);
    const [paymentUrl, setPaymentUrl] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const carImagePath =  import.meta.env.VITE_ENV === 'docker' ? "../../car-1.png" : 'http://localhost:8083/static/car-1.png';
    const hasBilling = !!(fetchedUser?.billingAddress && fetchedUser?.country && fetchedUser?.zipCode);

    const startOfDay = (d: Date) => {
        const x = new Date(d);
        x.setHours(0, 0, 0, 0);
        return x;
    };
    const daysBetween = (a: Date, b: Date) => {
        const start = startOfDay(a);
        const end = startOfDay(b);
        return Math.round((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24));
    };


    const DateTextField = forwardRef<HTMLInputElement, {
        label: string;
        value?: string;
        onClick?: () => void;
        error?: boolean;
        helperText?: string;
    }>(({ label, value, onClick, error, helperText }, ref) => (
        <TextField
            label={label}
            value={value ?? ""}
            inputRef={ref}
            onClick={onClick}
            fullWidth
            placeholder={label}
            InputLabelProps={{ shrink: true }}
            InputProps={{
                readOnly: true, // evita tastiera su mobile e mantiene lo stile
                startAdornment: (
                    <InputAdornment position="start">
                        <CalendarTodayIcon sx={{ color: 'rgba(255, 255, 255, 0.5)' }} />
                    </InputAdornment>
                ),
            }}
            sx={getTextFieldStyles()}
            error={error}
            helperText={helperText}
        />
    ));
    DateTextField.displayName = "DateTextField";

    const formatDateToLocal = (date: Date | null): string => {
        if (!date) return '';

        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');

        return `${year}-${month}-${day}`;
    };


    useEffect(() => {
        const fetchData = async () => {
            if (!carModelId) return;

            try {
                setLoading(true);
                const carModelIdNum = parseInt(carModelId);

                const userRes = await getUserById(user?.id ? user.id : 0, user?.csrf ? user.csrf : "");
                const carModelRes = await getCarById(carModelIdNum, user?.csrf ? user.csrf : "");

                setCarModel(carModelRes);
                setFetchedUser(userRes);

                const isEligible = user?.role === UserRole.CUSTOMER && userRes.reliabilityScore >= 1;
                setCanRent(isEligible);

                if (userRes.billingAddress === null || userRes.country === null || userRes.zipCode === null ||
                    userRes.billingAddress === "" || userRes.country === "" || userRes.zipCode === "") {
                    setErrors(["Please complete your profile with billing address info before renting a vehicle."]);
                    return;
                }
            } catch (error) {
                console.error("Error during data fetch:", error);
                setErrors(["Failed to load car model data. Please try again."]);
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, [carModelId, user?.id, user?.csrf]);

    // Fetch available vehicles when dates change
    useEffect(() => {
        const fetchAvailableVehicles = async () => {
            if (!carModelId || !startDate || !scheduledEnd) {
                setAvailableVehicles([]);
                return;
            }

            try {
                const carModelIdNum = parseInt(carModelId);
                const availableVehiclesRes = await getAvailableVehiclesByCarModel(
                    carModelIdNum,
                    startDate.toLocaleDateString('en-CA'),
                    scheduledEnd.toLocaleDateString('en-CA'),
                    user?.csrf || ""
                );
                console.log(availableVehiclesRes);
                setAvailableVehicles(availableVehiclesRes);
            } catch (error) {
                console.error("Error fetching available vehicles:", error);
                setAvailableVehicles([]);
            }
        };

        fetchAvailableVehicles();
    }, [carModelId, startDate, scheduledEnd, user?.csrf]);

    const validateDates = () => {
        const newErrors: string[] = [];

        if (!startDate || !scheduledEnd) {
            newErrors.push("Both start and end dates are required.");
        }

        if (!pickupTime) {
            newErrors.push("Pickup time is required.");
        }

        const todayMidnight = new Date();
        todayMidnight.setHours(0, 0, 0, 0);

        if (startDate && startDate < todayMidnight) {
            newErrors.push("Start date cannot be in the past.");
        }

        if (startDate) {
            const today = new Date();

            if (startDate.toDateString() === today.toDateString()) {
                const [hours, minutes] = pickupTime.split(':');
                const pickupDateTime = new Date();
                pickupDateTime.setHours(parseInt(hours), parseInt(minutes), 0, 0);

                if (pickupDateTime <= today) {
                    newErrors.push("Pickup time cannot be in the past for today's reservations.");
                }
            }
        }

        if (startDate && scheduledEnd && startDate >= scheduledEnd) {
            newErrors.push("End date must be after the start date.");
        }

        if (!pickupAddress || !pickoffAddress) {
            newErrors.push("Pickup and dropoff addresses are required.");
        }

        if (startDate && scheduledEnd && availableVehicles.length === 0) {
            newErrors.push("No vehicles available for the selected dates. Please choose different dates.");
        }

        setErrors(newErrors);
        return newErrors.length === 0;
    };

    useEffect(() => {
        if (startDate || scheduledEnd) {
            validateDates();
        }
    }, [startDate, scheduledEnd, pickupTime, availableVehicles, pickupAddress, pickoffAddress]);

    const handleSubmit = async () => {
        if (!canRent || !fetchedUser || !carModel) return;

        if (!hasBilling) {
            setErrors(["Please complete your profile with billing address info before renting a vehicle."]);
            return;
        }

        const isValid = validateDates();
        if (!isValid) return;

        await initiatePayment();
    };

    const initiatePayment = async () => {
        if (!fetchedUser || !carModel || !startDate || !scheduledEnd) return;

        const totalAmount = (scheduledEnd.getTime() - startDate.getTime()) / (1000 * 3600 * 24) * carModel.dailyPrice;

        try {
            const response = await rentCarModel(
                fetchedUser.id,
                carModel.id,
                formatDateToLocal(startDate),
                formatDateToLocal(scheduledEnd),
                pickupTime,
                pickupAddress,
                pickoffAddress,
                totalAmount,
                fetchedUser.billingAddress!!,
                fetchedUser.zipCode!!,
                fetchedUser.country!!,
                user?.csrf || ""
            );

            const popup = window.open(response.message.toString(), "_blank", "width=600,height=700");
            setPopupRef(popup);
            setPaymentUrl(response.message.toString());
            setShowPaymentModal(true);
            setReservationId(response.reservation.id);
            setPaymentError(null);

        } catch (error: any) {
            console.error("Error during the reservation:", error);

            if (error.status === 409) {
                setErrors(["No vehicles available for the selected dates and car model."]);
            } else if (error.status === 403) {
                setErrors(["Your reliability score is too low to rent this car model."]);
            } else if (error.message) {
                setErrors([error.message]);
            } else {
                setErrors(["Rent car model - error."]);
            }
        }
    };

    const hasNavigatedRef = useRef(false);

    useEffect(() => {
        const handlePaymentMessage = (event: MessageEvent) => {
            console.log(event)
            if (event.data?.type === "PAYMENT_SUCCESS" && !hasNavigatedRef.current) {
                fetch(`${API_BASE_URL}`+`/orders/payments/paypal/capture?token=${event.data?.data.token}`, {
                    method: "PATCH",
                    headers: {
                        "X-CSRF-TOKEN": user?.csrf || ""
                    }
                }).then((res) => {
                    console.log("Response:", res);
                    if (!res.ok) {
                        throw new Error("Error in payment confirmation");
                    }
                    return res.text();
                })
                    .then((data) => {
                        console.log("Payment confirmed:", data);
                    })
                    .catch((err) => {
                        console.error("Error:", err);
                    });

                hasNavigatedRef.current = true;
                console.log("Payment message received:", event.data);
                popupRef?.close();
                setShowPaymentModal(false);
                navigate(`/active-reservation-summary/${reservationId}`);
            }

            if (event.data?.type === "PAYMENT_CANCELLED") {
                console.log("Payment cancelled by user");
                popupRef?.close();
                setShowPaymentModal(false);
                setPopupRef(null);
                setPaymentError("Payment has been cancelled by the user.");
            }
        };

        window.addEventListener("message", handlePaymentMessage);
        return () => window.removeEventListener("message", handlePaymentMessage);
    }, [popupRef, reservationId]);

    const handleCancelPayment = () => {
        popupRef?.close();
        setPopupRef(null);
        setShowPaymentModal(false);
        setPaymentError("Payment has been cancelled by the user.");
    };




    const isSubmitDisabled = !canRent || !hasBilling || !startDate || !scheduledEnd || !pickupAddress || !pickoffAddress ||
        errors.length > 0 || startDate === scheduledEnd || (scheduledEnd && startDate && scheduledEnd < startDate) ||
        availableVehicles.length === 0;

    const totalDays = startDate && scheduledEnd ? daysBetween(startDate, scheduledEnd) : 0;
    const rawAmount = totalDays * (carModel?.dailyPrice || 0);
    const totalAmount = totalDays > 0 ? rawAmount : null;


    if (loading) {
        return (
            <>
                <Header />
                <Box sx={{
                    background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                    minHeight: '100vh',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    paddingTop: '80px'
                }}>
                    <Paper sx={{
                        background: 'rgba(255, 255, 255, 0.05)',
                        backdropFilter: 'blur(20px)',
                        borderRadius: '24px',
                        padding: '40px',
                        border: '1px solid rgba(255, 255, 255, 0.1)',
                        textAlign: 'center'
                    }}>
                        <Typography variant="h6" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                            Loading car model details...
                        </Typography>
                    </Paper>
                </Box>
            </>
        );
    }

    return (
        <>
            <Header />
            <Box sx={{
                background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                minHeight: '100vh',
                paddingBottom: '40px',
            }}>
                {/* Hero Section */}
                <Box sx={{
                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                    padding: '30px 0',
                    marginBottom: '40px',
                    position: 'relative',
                    overflow: 'hidden'
                }}>

                    <Box sx={{
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: `
                            radial-gradient(circle at 20% 50%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
                            radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%)
                        `,
                        animation: 'float 6s ease-in-out infinite'
                    }} />

                    <Container maxWidth="xl">
                        <Fade in timeout={800}>
                            <Box sx={{ position: 'relative', zIndex: 1 }}>
                                <Button
                                    startIcon={<ArrowBackIcon />}
                                    onClick={() => navigate('/car-catalogue')}
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.8)',
                                        marginBottom: '20px',
                                        textTransform: 'none',
                                        '&:hover': {
                                            color: 'white',
                                            background: 'rgba(255, 255, 255, 0.1)',
                                            borderRadius: '12px'
                                        }
                                    }}
                                >
                                    Back to Car Models
                                </Button>

                                <Box sx={{textAlign:'center'}}>
                                    <Typography variant="h2" sx={{
                                        color: 'white',
                                        fontWeight: 'bold',
                                        marginBottom: '16px',
                                        fontSize: { xs: '1.5rem', md: '2.5rem' }
                                    }}>
                                        Book Your {carModel?.brand} {carModel?.model}
                                    </Typography>

                                    <Typography variant="h6" sx={{
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        fontWeight: 300,
                                        marginBottom: '24px'
                                    }}>
                                        Complete your reservation in just a few simple steps
                                    </Typography>

                                    <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap', textAlign:'center', justifyContent:'center' }}>
                                        <Chip
                                            icon={<CalendarTodayIcon sx={{ color: 'white !important' }} />}
                                            label={`${carModel?.modelYear} Model`}
                                            sx={{
                                                background: 'rgba(255, 255, 255, 0.2)',
                                                color: 'white',
                                                backdropFilter: 'blur(10px)',
                                                fontWeight: 'bold'
                                            }}
                                        />
                                        <Chip
                                            label={carModel?.category}
                                            sx={{
                                                background: 'rgba(255, 255, 255, 0.2)',
                                                color: 'white',
                                                backdropFilter: 'blur(10px)',
                                                fontWeight: 'bold'
                                            }}
                                        />
                                        <Chip
                                            icon={<PaymentIcon sx={{ color: 'white !important' }} />}
                                            label={`€${carModel?.dailyPrice}/day`}
                                            sx={{
                                                background: 'rgba(76, 175, 80, 0.3)',
                                                color: 'white',
                                                backdropFilter: 'blur(10px)',
                                                fontWeight: 'bold',

                                            }}
                                        />
                                    </Box>

                                </Box>


                            </Box>
                        </Fade>
                    </Container>
                </Box>

                <Container maxWidth="xl">
                    {carModel && fetchedUser ? (
                        <Grid container spacing={4}>
                            {/* Car Model Info */}
                            <Grid size={{ xs: 12, md: 4, lg: 5}}>
                                <Grow in timeout={1000}>
                                    <Card sx={{
                                        background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                                        border: '1px solid rgba(255, 255, 255, 0.1)',
                                        borderRadius: '24px',
                                        overflow: 'hidden',
                                        height: 'fit-content'
                                    }}>
                                        {/* Car Image */}
                                        <Box sx={{
                                            position: 'relative',
                                            height: '300px',
                                            background: 'linear-gradient(45deg, rgba(255,255,255,0.05), rgba(255,255,255,0.1))',
                                            display: 'flex',
                                            alignItems: 'center',
                                            justifyContent: 'center'
                                        }}>
                                            <img
                                                src={carImagePath}
                                                alt={`${carModel.brand} ${carModel.model}`}
                                                style={{
                                                    width: '100%',
                                                    height: '100%',
                                                    objectFit: 'cover',
                                                    filter: 'brightness(1.1) contrast(1.1)'
                                                }}
                                            />
                                            <Box sx={{
                                                position: 'absolute',
                                                top: '20px',
                                                right: '20px',
                                                background: 'rgba(0, 0, 0, 0.7)',
                                                backdropFilter: 'blur(10px)',
                                                borderRadius: '16px',
                                                padding: '12px 16px'
                                            }}>
                                                <Typography variant="h6" sx={{ color: '#4CAF50', fontWeight: 'bold' }}>
                                                    €{carModel.dailyPrice}
                                                </Typography>
                                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                                                    per day
                                                </Typography>
                                            </Box>
                                        </Box>

                                        <CardContent sx={{ padding: '32px' }}>
                                            {/* Car Title */}
                                            <Typography variant="h4" sx={{
                                                color: 'white',
                                                fontWeight: 'bold',
                                                marginBottom: '8px'
                                            }}>
                                                {carModel.brand} {carModel.model}
                                            </Typography>

                                            <Typography variant="body1" sx={{
                                                color: 'rgba(255, 255, 255, 0.7)',
                                                marginBottom: '24px'
                                            }}>
                                                {carModel.segment} Segment • {carModel.category}
                                            </Typography>

                                            {/* Specifications Grid */}
                                            <Typography variant="h6" sx={{ color: 'white', marginBottom: '16px', fontWeight: 'bold' }}>
                                                Specifications
                                            </Typography>

                                            <Grid container spacing={2} sx={{ marginBottom: '24px' }}>
                                                {[
                                                    { icon: LocalGasStationIcon, color: '#FF6B6B', label: 'Engine', value: carModel.engineType },
                                                    { icon: DirectionsCarFilledIcon, color: '#4ECDC4', label: 'Transmission', value: carModel.transmission },
                                                    { icon: AirlineSeatReclineNormalIcon, color: '#45B7D1', label: 'Seats', value: `${carModel.seats}` },
                                                    { icon: SpeedIcon, color: '#FFA726', label: 'Engine Size', value: `${carModel.displacement}cc` }
                                                ].map((spec, index) => (
                                                    <Grid size={{ xs: 6, md: 4 }} key={index}>
                                                        <Paper sx={{
                                                            background: 'rgba(255, 255, 255, 0.05)',
                                                            borderRadius: '16px',
                                                            padding: '16px',
                                                            border: '1px solid rgba(255, 255, 255, 0.1)',
                                                            display: 'flex',
                                                            alignItems: 'center',
                                                            gap: 2
                                                        }}>
                                                            <Avatar sx={{
                                                                background: `${spec.color}20`,
                                                                width: 40,
                                                                height: 40
                                                            }}>
                                                                <spec.icon sx={{ color: spec.color }} />
                                                            </Avatar>
                                                            <Box>
                                                                <Typography variant="caption" sx={{
                                                                    color: 'rgba(255, 255, 255, 0.6)',
                                                                    display: 'block'
                                                                }}>
                                                                    {spec.label}
                                                                </Typography>
                                                                <Typography variant="body2" sx={{ color: 'white', fontWeight: 'bold' }}>
                                                                    {spec.value}
                                                                </Typography>
                                                            </Box>
                                                        </Paper>
                                                    </Grid>
                                                ))}
                                            </Grid>

                                            {/* Features */}
                                            {carModel.airConditioning && (
                                                <Paper sx={{
                                                    background: 'linear-gradient(45deg, #2196F3, #21CBF3)',
                                                    borderRadius: '16px',
                                                    padding: '16px',
                                                    display: 'flex',
                                                    alignItems: 'center',
                                                    gap: 2
                                                }}>
                                                    <AcUnitIcon sx={{ color: 'white' }} />
                                                    <Typography sx={{ color: 'white', fontWeight: 'bold' }}>
                                                        Air Conditioning Included
                                                    </Typography>
                                                </Paper>
                                            )}
                                        </CardContent>
                                    </Card>
                                </Grow>
                            </Grid>

                            {/* Booking Form */}
                            <Grid size = {{ xs:12, lg:7}}>
                                <Grow in timeout={1200}>
                                    <Card sx={{
                                        background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                                        border: '1px solid rgba(255, 255, 255, 0.1)',
                                        borderRadius: '24px'
                                    }}>
                                        <CardContent sx={{ padding: '32px' }}>
                                            {/* Form Header */}
                                            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, marginBottom: '32px' }}>
                                                <Avatar sx={{
                                                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                    width: 56,
                                                    height: 56
                                                }}>
                                                    <CarRentalIcon sx={{ fontSize: '24px' }} />
                                                </Avatar>
                                                <Box>
                                                    <Typography variant="h4" sx={{
                                                        color: 'white',
                                                        fontWeight: 'bold',
                                                        marginBottom: '4px'
                                                    }}>
                                                        Complete Your Booking
                                                    </Typography>
                                                    <Typography variant="body1" sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                        Fill in the details below to reserve your vehicle
                                                    </Typography>
                                                </Box>
                                            </Box>

                                            {/* User Info */}
                                            <Paper sx={{
                                                background: 'rgba(76, 175, 80, 0.1)',
                                                borderRadius: '16px',
                                                padding: '20px',
                                                marginBottom: '32px',
                                                border: '1px solid rgba(76, 175, 80, 0.3)'
                                            }}>
                                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, marginBottom: '12px' }}>
                                                    <Avatar sx={{ background: 'rgba(76, 175, 80, 0.2)', width: 40, height: 40 }}>
                                                        <PersonIcon sx={{ color: '#4CAF50' }} />
                                                    </Avatar>
                                                    <Box>
                                                        <Typography variant="h6" sx={{ color: 'white', fontWeight: 'bold' }}>
                                                            {fetchedUser?.name}
                                                        </Typography>
                                                        <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                                                            Reliability Score: {fetchedUser?.reliabilityScore}
                                                        </Typography>
                                                    </Box>
                                                </Box>
                                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                        Billing: {fetchedUser?.billingAddress} - {fetchedUser?.country} - {fetchedUser?.zipCode}
                                                    </Typography>
                                                    <IconButton
                                                        onClick={() => navigate('/user-profile')}
                                                        sx={{
                                                            color: 'rgba(255, 255, 255, 0.7)',
                                                            '&:hover': { color: '#4CAF50' }
                                                        }}
                                                    >
                                                        <EditIcon sx={{ fontSize: '18px' }} />
                                                    </IconButton>
                                                </Box>

                                                {!hasBilling && (
                                                    <Alert
                                                        severity="warning"
                                                        sx={{
                                                            borderRadius: '16px',
                                                            background: 'rgba(255, 152, 0, 0.1)',
                                                            border: '1px solid rgba(255, 152, 0, 0.3)',
                                                            mt: 2
                                                        }}
                                                    >
                                                        <Stack direction="row" spacing={1} alignItems="center" justifyContent="space-between">
                                                            <Typography sx={{ color: 'white' }}>
                                                                Please complete your billing address (address, country, ZIP) before renting.
                                                            </Typography>
                                                            <Button variant="outlined" size="small" onClick={() => navigate('/user-profile')}>
                                                                Go to Profile
                                                            </Button>
                                                        </Stack>
                                                    </Alert>
                                                )}
                                            </Paper>

                                            {/* Date Selection */}
                                            <Stack spacing={3}>
                                                <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 3 }}>
                                                    <DatePicker
                                                        selected={startDate}
                                                        onChange={(date: Date | null) => setStartDate(date)}
                                                        minDate={new Date()}
                                                        dateFormat="yyyy-MM-dd"
                                                        customInput={
                                                            <DateTextField
                                                                label="Start date"
                                                                error={!!errors.find(e => e.toLowerCase().includes("start date"))}
                                                            />
                                                        }
                                                        withPortal

                                                        wrapperClassName="w-full"
                                                    />

                                                    <DatePicker
                                                        selected={scheduledEnd}
                                                        onChange={(date: Date | null) => setScheduledEnd(date)}
                                                        minDate={startDate || new Date()}
                                                        dateFormat="yyyy-MM-dd"
                                                        customInput={
                                                            <DateTextField
                                                                label="End date"
                                                                error={!!errors.find(e => e.toLowerCase().includes("end date"))}
                                                            />
                                                        }
                                                        withPortal

                                                        wrapperClassName="w-full"
                                                    />
                                                </Box>


                                                {/* Time and Location */}
                                                <TextField
                                                    label="Pickup Time"
                                                    required
                                                    type="time"
                                                    InputLabelProps={{ shrink: true }}
                                                    sx={getTextFieldStyles()}
                                                    value={pickupTime}
                                                    onChange={(e) => {
                                                        setPickupTime(e.target.value);
                                                    }}
                                                    InputProps={{
                                                        startAdornment: <AccessTimeIcon sx={{ color: 'rgba(255, 255, 255, 0.5)', mr: 1 }} />
                                                    }}
                                                    helperText="Select your preferred pickup time"
                                                    FormHelperTextProps={{ sx: { color: 'rgba(255, 255, 255, 0.6)' } }}
                                                />

                                                <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 3 }}>
                                                    <TextField
                                                        select
                                                        label="Pickup Address"
                                                        required
                                                        sx={getTextFieldStyles()}
                                                        value={pickupAddress}
                                                        onChange={(e) => {
                                                            setPickupAddress(e.target.value);
                                                        }}
                                                        InputProps={{
                                                            startAdornment: <LocationOnIcon sx={{ color: 'rgba(255, 255, 255, 0.5)', mr: 1 }} />
                                                        }}
                                                    >
                                                        <MenuItem value="Torino">Torino</MenuItem>
                                                        <MenuItem value="Milano">Milano</MenuItem>
                                                    </TextField>

                                                    <TextField
                                                        select
                                                        label="Dropoff Address"
                                                        required
                                                        sx={getTextFieldStyles()}
                                                        value={pickoffAddress}
                                                        onChange={(e) => {
                                                            setPickoffAddress(e.target.value);
                                                        }}
                                                        InputProps={{
                                                            startAdornment: <LocationOnIcon sx={{ color: 'rgba(255, 255, 255, 0.5)', mr: 1 }} />
                                                        }}
                                                    >
                                                        <MenuItem value="Torino">Torino</MenuItem>
                                                        <MenuItem value="Milano">Milano</MenuItem>
                                                    </TextField>
                                                </Box>

                                                {/* Vehicle Availability Status */}
                                                {startDate && scheduledEnd && (
                                                    <Paper sx={{
                                                        background: availableVehicles.length > 0
                                                            ? 'rgba(76, 175, 80, 0.1)'
                                                            : 'rgba(244, 67, 54, 0.1)',
                                                        borderRadius: '16px',
                                                        padding: '20px',
                                                        border: `1px solid ${availableVehicles.length > 0
                                                            ? 'rgba(76, 175, 80, 0.3)'
                                                            : 'rgba(244, 67, 54, 0.3)'}`,
                                                        transition: 'all 0.3s ease'
                                                    }}>
                                                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, marginBottom: '12px' }}>
                                                            {availableVehicles.length > 0 ? (
                                                                <Avatar sx={{ background: 'rgba(76, 175, 80, 0.2)', width: 40, height: 40 }}>
                                                                    <CheckCircleIcon sx={{ color: '#4CAF50' }} />
                                                                </Avatar>
                                                            ) : (
                                                                <Avatar sx={{ background: 'rgba(244, 67, 54, 0.2)', width: 40, height: 40 }}>
                                                                    <WarningIcon sx={{ color: '#F44336' }} />
                                                                </Avatar>
                                                            )}
                                                            <Typography variant="h6" sx={{
                                                                color: 'white',
                                                                fontWeight: 'bold'
                                                            }}>
                                                                Vehicle Availability
                                                            </Typography>
                                                        </Box>
                                                        <Typography variant="body1" sx={{
                                                            color: 'rgba(255, 255, 255, 0.9)',
                                                            lineHeight: 1.6
                                                        }}>
                                                            {availableVehicles.length > 0 ? (
                                                                <>
                                                                    Great news! We have {availableVehicles.length} {carModel?.brand} {carModel?.model} vehicle
                                                                    {availableVehicles.length !== 1 ? "s" : ""} available for your selected dates.
                                                                    <br />
                                                                    Our system will automatically assign the best maintained vehicle for your trip.
                                                                </>
                                                            ) : (
                                                                <>
                                                                    Unfortunately, no vehicles of this model are available for your selected dates.
                                                                    <br />
                                                                    Please try different dates or browse other car models.
                                                                </>
                                                            )}
                                                        </Typography>
                                                    </Paper>
                                                )}

                                                {/* Error Messages */}
                                                {errors.length > 0 && (
                                                    <Alert
                                                        severity="error"
                                                        sx={{
                                                            borderRadius: '16px',
                                                            background: 'rgba(244, 67, 54, 0.1)',
                                                            border: '1px solid rgba(244, 67, 54, 0.3)',
                                                            '& .MuiAlert-message': { color: 'white' },
                                                            '& .MuiAlert-icon': { color: '#F44336' }
                                                        }}
                                                    >
                                                        <Stack spacing={1}>
                                                            {errors.map((err, i) => (
                                                                <Typography key={i} variant="body2">
                                                                    {err}
                                                                </Typography>
                                                            ))}
                                                        </Stack>
                                                    </Alert>
                                                )}



                                                {/* Pricing Summary */}
                                                <Paper sx={{
                                                    background: 'linear-gradient(135deg, rgba(76, 175, 80, 0.1), rgba(76, 175, 80, 0.05))',
                                                    borderRadius: '20px',
                                                    padding: '24px',
                                                    border: '1px solid rgba(76, 175, 80, 0.3)',
                                                    textAlign: 'center'
                                                }}>
                                                    <Typography variant="h3" sx={{
                                                        color: '#4CAF50',
                                                        fontWeight: 'bold',
                                                        marginBottom: '8px'
                                                    }}>
                                                        {totalAmount === null ? "Select Dates" : `€${totalAmount.toFixed(2)}`}
                                                    </Typography>
                                                    {totalAmount !== null && (
                                                        <Typography variant="body1" sx={{
                                                            color: 'rgba(255, 255, 255, 0.8)',
                                                            marginBottom: '16px'
                                                        }}>
                                                            {totalDays} day{totalDays !== 1 ? 's' : ''} × €{carModel.dailyPrice} per day
                                                        </Typography>
                                                    )}
                                                    <Typography variant="caption" sx={{
                                                        color: 'rgba(255, 255, 255, 0.6)',
                                                        display: 'block'
                                                    }}>
                                                        Total rental cost including taxes
                                                    </Typography>
                                                </Paper>

                                                {/* Action Buttons */}
                                                {paymentError ? (
                                                    <Stack spacing={2}>
                                                        <Alert severity="error" sx={{
                                                            borderRadius: '16px',
                                                            background: 'rgba(244, 67, 54, 0.1)',
                                                            border: '1px solid rgba(244, 67, 54, 0.3)'
                                                        }}>
                                                            <Typography sx={{ color: 'white' }}>
                                                                {paymentError}
                                                            </Typography>
                                                        </Alert>
                                                        <Button
                                                            variant="contained"
                                                            size="large"
                                                            startIcon={<PaymentIcon />}
                                                            onClick={() => {
                                                                if (paymentUrl) {
                                                                    const newPopup = window.open(paymentUrl, "_blank", "width=600,height=700");
                                                                    setPopupRef(newPopup);
                                                                    setShowPaymentModal(true);
                                                                    setPaymentError(null);
                                                                }
                                                            }}
                                                            sx={{
                                                                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                                borderRadius: '16px',
                                                                padding: '16px 32px',
                                                                fontWeight: 'bold',
                                                                fontSize: '18px',
                                                                textTransform: 'none',
                                                                boxShadow: '0 8px 32px rgba(102, 126, 234, 0.4)',
                                                                '&:hover': {
                                                                    background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                                                    boxShadow: '0 12px 40px rgba(102, 126, 234, 0.6)',
                                                                    transform: 'translateY(-2px)'
                                                                }
                                                            }}
                                                        >
                                                            Retry Payment
                                                        </Button>
                                                    </Stack>
                                                ) : (
                                                    <Button
                                                        variant="contained"
                                                        size="large"
                                                        startIcon={<PaymentIcon />}
                                                        onClick={handleSubmit}
                                                        disabled={isSubmitDisabled}
                                                        sx={{
                                                            background: isSubmitDisabled
                                                                ? 'rgba(255, 255, 255, 0.1)'
                                                                : 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                            borderRadius: '16px',
                                                            padding: '16px 32px',
                                                            fontWeight: 'bold',
                                                            fontSize: '18px',
                                                            textTransform: 'none',
                                                            boxShadow: isSubmitDisabled
                                                                ? 'none'
                                                                : '0 8px 32px rgba(102, 126, 234, 0.4)',
                                                            transition: 'all 0.3s ease',
                                                            '&:hover': {
                                                                background: isSubmitDisabled
                                                                    ? 'rgba(255, 255, 255, 0.1)'
                                                                    : 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                                                boxShadow: isSubmitDisabled
                                                                    ? 'none'
                                                                    : '0 12px 40px rgba(102, 126, 234, 0.6)',
                                                                transform: isSubmitDisabled ? 'none' : 'translateY(-2px)'
                                                            },
                                                            '&.Mui-disabled': {
                                                                color: 'rgba(255, 255, 255, 0.4)'
                                                            }
                                                        }}
                                                    >
                                                        {isSubmitDisabled ? 'Complete Form to Continue' : 'Proceed to PayPal Checkout'}
                                                    </Button>
                                                )}



                                                {!canRent && (
                                                    <Alert severity="warning" sx={{
                                                        borderRadius: '16px',
                                                        background: 'rgba(255, 152, 0, 0.1)',
                                                        border: '1px solid rgba(255, 152, 0, 0.3)'
                                                    }}>
                                                        <Typography sx={{ color: 'white' }}>
                                                            Your current reliability score is too low to rent vehicles. Please improve your score through successful rentals or contact support.
                                                        </Typography>
                                                    </Alert>
                                                )}
                                            </Stack>
                                        </CardContent>
                                    </Card>
                                </Grow>
                            </Grid>
                        </Grid>
                    ) : (
                        <Container maxWidth="sm">
                            <Paper sx={{
                                background: 'rgba(244, 67, 54, 0.1)',
                                borderRadius: '24px',
                                padding: '40px',
                                border: '1px solid rgba(244, 67, 54, 0.3)',
                                textAlign: 'center'
                            }}>
                                <Avatar sx={{
                                    background: 'rgba(244, 67, 54, 0.2)',
                                    width: 64,
                                    height: 64,
                                    margin: '0 auto 16px'
                                }}>
                                    <WarningIcon sx={{ color: '#F44336', fontSize: '32px' }} />
                                </Avatar>
                                <Typography variant="h5" sx={{
                                    color: 'white',
                                    marginBottom: '16px',
                                    fontWeight: 'bold'
                                }}>
                                    Unable to Load Car Model
                                </Typography>
                                <Typography variant="body1" sx={{
                                    color: 'rgba(255, 255, 255, 0.7)',
                                    marginBottom: '24px'
                                }}>
                                    We encountered an error while loading the car model details. Please try again or browse other available models.
                                </Typography>
                                <Button
                                    variant="outlined"
                                    startIcon={<ArrowBackIcon />}
                                    onClick={() => navigate('/car-catalogue')}
                                    sx={{
                                        color: 'white',
                                        borderColor: 'rgba(255, 255, 255, 0.3)',
                                        borderRadius: '12px',
                                        textTransform: 'none',
                                        '&:hover': {
                                            borderColor: 'white',
                                            background: 'rgba(255, 255, 255, 0.05)'
                                        }
                                    }}
                                >
                                    Back to Car Models
                                </Button>
                            </Paper>
                        </Container>
                    )}

                    {/* Payment Modal */}
                    {showPaymentModal && (
                        <Box
                            position="fixed"
                            top={0}
                            left={0}
                            width="100vw"
                            height="100vh"
                            bgcolor="rgba(0,0,0,0.9)"
                            display="flex"
                            justifyContent="center"
                            alignItems="center"
                            zIndex={9999}
                        >
                            <Fade in={showPaymentModal}>
                                <Card sx={{
                                    background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                                    border: '1px solid rgba(255, 255, 255, 0.1)',
                                    borderRadius: '24px',
                                    padding: '32px',
                                    minWidth: '400px',
                                    maxWidth: '500px',
                                    textAlign: 'center'
                                }}>
                                    <Avatar sx={{
                                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                        width: 64,
                                        height: 64,
                                        margin: '0 auto 16px'
                                    }}>
                                        <PaymentIcon sx={{ fontSize: '32px' }} />
                                    </Avatar>

                                    <Typography variant="h5" sx={{
                                        color: 'white',
                                        marginBottom: '12px',
                                        fontWeight: 'bold'
                                    }}>
                                        Complete Your Payment
                                    </Typography>

                                    <Typography variant="body1" sx={{
                                        color: 'rgba(255, 255, 255, 0.7)',
                                        marginBottom: '24px',
                                        lineHeight: 1.6
                                    }}>
                                        A new window has opened for PayPal checkout. Please complete your payment there and don't close this window until the payment is processed.
                                    </Typography>

                                    <Button
                                        variant="outlined"
                                        color="error"
                                        onClick={handleCancelPayment}
                                        sx={{
                                            borderRadius: '12px',
                                            padding: '10px 24px',
                                            textTransform: 'none',
                                            fontWeight: 'bold'
                                        }}
                                    >
                                        Cancel Payment
                                    </Button>
                                </Card>
                            </Fade>
                        </Box>
                    )}
                </Container>
            </Box>
            <Footer/>

        </>
    );
}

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

    '& .MuiInputBase-input': {
        color: 'white',
    },

    '& .MuiSvgIcon-root': {
        color: 'white',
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
    },

    '& .MuiFormHelperText-root': {
        color: 'rgba(255, 255, 255, 0.6)'
    }
});

export default RentCarModel;