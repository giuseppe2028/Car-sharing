import { useEffect, useState } from "react";
import {
    Box,
    Button,
    Card,
    CardContent,
    Typography,
    Grid,
    Pagination,
    Alert,
    CircularProgress,
    Backdrop,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    IconButton,
    Container,
    Paper,
    Avatar,
    Stack,
    Fade,
    Grow
} from "@mui/material";
import Header from "../components/Header";
import {
    cancelReservationByStaff,
    checkoutCar,
    confirmCarPickup,
    getAdminActiveReservations,
    getAdminPastReservations,
} from "../services/reservationAPI.ts";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";
import { ActiveReservation } from "../models/ActiveReservation.ts";
import { HistoryReservation } from "../models/HistoryReservation.ts";
import { Close } from "@mui/icons-material";
import {  reassignVehicle } from "../services/carAPI.ts";
import { CheckoutFormData, CheckoutResponse } from "../models/CheckoutInterfaces.ts";
import CheckoutDialog from "../components/CheckoutDialog.tsx";
import PastReservationCard from "../components/PastReservationCard.tsx";

// Icons
import LocationOnIcon from '@mui/icons-material/LocationOn';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';
import SwapHorizIcon from '@mui/icons-material/SwapHoriz';
import WarningIcon from '@mui/icons-material/Warning';
import HistoryIcon from '@mui/icons-material/History';
import DirectionsCarIcon from '@mui/icons-material/DirectionsCar';
import PlaylistAddCheckIcon from '@mui/icons-material/PlaylistAddCheck';
import AssignmentTurnedInIcon from '@mui/icons-material/AssignmentTurnedIn';
import PersonIcon from "@mui/icons-material/Person";
import Footer from "../components/Footer.tsx";
import OptimizedVehicleDialog from "../components/OptimizedVehicleDialog.tsx";



function RentalDashboard() {
    const [view, setView] = useState<"active" | "past">("active");
    const [activeReservations, setActiveReservations] = useState<ActiveReservation[]>([]);
    const [pastReservations, setPastReservations] = useState<HistoryReservation[]>([]);
    const [totalPages, setTotalPages] = useState(0);
    const [page, setPage] = useState(1);
    const [filters, setFilters] = useState({
        startDate: "",
        endDate: "",
        pickupAddress: "",
        pickoffAddress: "",
        username: "",
        carModel: ""
    });

    const clearFilters = () => {
        setFilters({
            startDate: "",
            endDate: "",
            pickupAddress: "",
            pickoffAddress: "",
            username: "",
            carModel: ""
        });
    };

    const [cancelDialogOpen, setCancelDialogOpen] = useState(false);
    const [reservationToCancel, setReservationToCancel] = useState<null | { userId: number, reservationId: number }>(null);
    const [cancellationReason, setCancellationReason] = useState<string>("");

    const [reassignDialogOpen, setReassignDialogOpen] = useState(false);
    const [reservationToReassign, setReservationToReassign] = useState<null | { userId: number, reservationId: number }>(null);

    const [isLoadingCancel, setIsLoadingCancel] = useState(false);
    const [isLoadingReassign, setIsLoadingReassign] = useState(false);
    const [isLoadingCheckout, setIsLoadingCheckout] = useState(false);
    const [isLoadingPickup, setIsLoadingPickup] = useState(false);

    const [alert, setAlert] = useState<{ type: 'success' | 'error' | 'warning', message: string } | null>(null);
    const { user } = useUserRoleContext();

    const [enhancedCheckoutOpen, setEnhancedCheckoutOpen] = useState(false);
    const [selectedReservationForCheckout, setSelectedReservationForCheckout] = useState<{
        userId: number;
        reservationId: number;
        scheduledEndDate: string;
        vehicleId: number;
        startingKilometers?: number;
    } | null>(null);

    useEffect(() => {
        fetchReservations();
    }, [view, page, filters]);

    const fetchReservations = async () => {
        try {
            if (view === "active") {
                const active = await getAdminActiveReservations(
                    6,
                    page - 1,
                    user?.csrf || '',
                    filters.startDate,
                    filters.endDate,
                    filters.pickupAddress,
                    filters.pickoffAddress,
                    filters.username,
                    filters.carModel
                );
                setActiveReservations(active.content);
                setTotalPages(active.totalPages);
            } else {
                const { totalPages, content } = await getAdminPastReservations(
                    6,
                    page - 1,
                    user?.csrf || '',
                    filters.startDate,
                    filters.endDate,
                    filters.pickupAddress,
                    filters.pickoffAddress,
                    filters.username,
                    filters.carModel
                );
                setPastReservations(content);
                setTotalPages(totalPages);
            }
        } catch (error) {
            console.error("Error fetching reservations:", error);
        }
    };

    const handlePageChange = (_: any, newPage: number) => {
        setPage(newPage);
    };

    const handleFilterChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFilters((prevFilters) => ({
            ...prevFilters,
            [name]: value,
        }));
    };

    const closeAlert = () => {
        setAlert(null);
    };

    const openCancelDialog = (userId: number, reservationId: number) => {
        setReservationToCancel({ userId, reservationId });
        setCancelDialogOpen(true);
    };

    const handleCancelReservation = async () => {
        if (!reservationToCancel) return;

        setIsLoadingCancel(true);
        try {
            await cancelReservationByStaff(
                reservationToCancel.userId,
                reservationToCancel.reservationId,
                cancellationReason,
                user?.csrf || ''
            );

            setAlert({ type: 'success', message: 'Reservation cancelled successfully' });
            fetchReservations();
            setCancelDialogOpen(false);
            setReservationToCancel(null);
            setCancellationReason("");
        } catch (error) {
            console.error("Error cancelling:", error);
            setAlert({ type: 'error', message: 'Error cancelling reservation' });
        } finally {
            setIsLoadingCancel(false);
        }
    };

    const openReassignDialog = (userId: number, reservationId: number) => {
          setReservationToReassign({userId, reservationId});
          setReassignDialogOpen(true);
      };

    const handleReassignVehicle = async (vehicleId: number) => {
        if (!reservationToReassign) return;

        setIsLoadingReassign(true);
        try {
            await reassignVehicle(
                reservationToReassign.userId,
                reservationToReassign.reservationId,
                vehicleId.toString(),
                user?.csrf || ''
            );

            setAlert({ type: 'success', message: 'Vehicle reassigned successfully' });
            fetchReservations();
            setReassignDialogOpen(false);
            setReservationToReassign(null);
        } catch (error) {
            console.error("Error reassigning:", error);
            setAlert({ type: 'error', message: 'Error reassigning vehicle' });
        } finally {
            setIsLoadingReassign(false);
        }
    };

    const handleConfirmPickup = async (userId: number, reservationId: number) => {
        setIsLoadingPickup(true);
        try {
            await confirmCarPickup(userId, reservationId, user?.csrf || '');
            setAlert({ type: 'success', message: 'Car pickup confirmed successfully' });
            fetchReservations();
        } catch (error) {
            console.error("Error confirming pickup:", error);
            setAlert({ type: 'error', message: 'Error confirming car pickup' });
        } finally {
            setIsLoadingPickup(false);
        }
    };

    const handleCheckout = async (checkoutData: CheckoutFormData) => {
        if (!selectedReservationForCheckout) return;

        setIsLoadingCheckout(true);
        try {
            const apiData = {
                ...checkoutData,
                actualReturnDate: checkoutData.actualReturnDate.toISOString(),
                maintenanceRecords: checkoutData.maintenanceRecords.map(record => ({
                    description: record.description,
                    scheduledMaintenanceDate: record.scheduledMaintenanceDate.toISOString(),
                    endMaintenanceDate:record.endMaintenanceDate
                }))
            };
            console.log("user_csrf", user?.csrf);
            const response: CheckoutResponse = await checkoutCar(
                selectedReservationForCheckout.userId,
                selectedReservationForCheckout.reservationId,
                apiData,
                user?.csrf || ''
            );

            let successMessage = `${response.message}. ${response.customerReliabilityImpact}`;

            if (response.maintenanceRecordsCreated && response.maintenanceRecordsCreated > 0) {
                successMessage += `\n${response.maintenanceRecordsCreated} maintenance record(s) created.`;
            }

            if (response.affectedReservationsCount && response.affectedReservationsCount > 0) {
                successMessage += `\n${response.reassignmentWarning}`;
            }

            setAlert({
                type: response.affectedReservationsCount && response.affectedReservationsCount > 0 ? 'warning' : 'success',
                message: successMessage
            });

            fetchReservations();
            setEnhancedCheckoutOpen(false);
            setSelectedReservationForCheckout(null);

        } catch (error) {
            console.error("Error during checkout:", error);

            let errorMessage = 'Error during enhanced checkout';

            if (error && typeof error === 'object') {
                if ('response' in error && error.response && typeof error.response === 'object') {
                    const response = error.response as any;
                    if (response.data && typeof response.data === 'object') {
                        errorMessage = response.data.message || response.data.error || errorMessage;
                    } else if (response.statusText) {
                        errorMessage = response.statusText;
                    }
                } else if ('message' in error && typeof error.message === 'string') {
                    errorMessage = error.message;
                }
            }

            setAlert({
                type: 'error',
                message: errorMessage
            });
        } finally {
            setIsLoadingCheckout(false);
        }
    };

    const openCheckout = (reservation: any) => {
        setSelectedReservationForCheckout({
            userId: reservation.userId,
            reservationId: reservation.reservationId,
            scheduledEndDate: reservation.scheduledEndDate,
            vehicleId: reservation.vehicleId || reservation.vehicle?.id,
            startingKilometers: reservation.vehicle?.kilometersTravelled
        });
        setEnhancedCheckoutOpen(true);
    };

    const getTextFieldStyles = () => ({
        '& .MuiInputBase-root': {
            backgroundColor: "rgba(255, 255, 255, 0.08)",
            color: 'white',
            borderRadius: '12px',
            transition: 'all 0.3s ease',
            '&:hover': {
                backgroundColor: "rgba(255, 255, 255, 0.12)"
            },
        },
        '& .MuiFormHelperText-root': {
            color: 'white',
        },
        '& .MuiInputBase-input': {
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
        },
        '& .MuiInputBase-root:hover .MuiOutlinedInput-notchedOutline': {
            borderColor: 'rgba(255, 255, 255, 0.4)'
        },
        '& .MuiInputBase-root.Mui-focused .MuiOutlinedInput-notchedOutline': {
            borderColor: '#667eea',
            borderWidth: '2px'
        },
    });

    return (
        <>
            <Header />
            {user?.role !== "CUSTOMER" ? (
                <Box sx={{
                    background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                    minHeight: '100vh',
                    paddingTop: '80px',
                    paddingBottom: '40px'
                }}>
                    {/* Hero Section */}
                    <Box sx={{
                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                        padding: '60px 0',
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
                        }} />

                        <Container maxWidth="xl">
                            <Fade in timeout={800}>
                                <Box sx={{ position: 'relative', zIndex: 1 }}>
                                    <Typography variant="h2" sx={{
                                        color: 'white',
                                        fontWeight: 'bold',
                                        marginBottom: '16px',
                                        fontSize: { xs: '2.5rem', md: '3.5rem' }
                                    }}>
                                        Rental Management Dashboard
                                    </Typography>

                                    <Typography variant="h6" sx={{
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        fontWeight: 300,
                                        marginBottom: '32px'
                                    }}>
                                        Manage all reservations efficiently in one place
                                    </Typography>

                                    {/* View Toggle Buttons */}
                                    <Box sx={{ display: 'flex', gap: 2, flexWrap: 'wrap' }}>
                                        <Button
                                            variant={view === "active" ? "contained" : "outlined"}
                                            startIcon={<DirectionsCarIcon />}
                                            onClick={() => {
                                                clearFilters()
                                                setView("active")
                                            }}
                                            sx={{
                                                background: view === "active"
                                                    ? 'rgba(255, 255, 255, 0.2)'
                                                    : 'transparent',
                                                color: 'white',
                                                borderColor: 'rgba(255, 255, 255, 0.3)',
                                                backdropFilter: 'blur(10px)',
                                                borderRadius: '12px',
                                                padding: '12px 24px',
                                                textTransform: 'none',
                                                fontWeight: 'bold',
                                                fontSize: '16px',
                                                '&:hover': {
                                                    background: 'rgba(255, 255, 255, 0.3)',
                                                    borderColor: 'white'
                                                }
                                            }}
                                        >
                                            Active Reservations
                                        </Button>
                                        <Button
                                            variant={view === "past" ? "contained" : "outlined"}
                                            startIcon={<HistoryIcon />}
                                            onClick={() => {
                                                clearFilters();
                                                setView("past")
                                            }}
                                            sx={{
                                                background: view === "past"
                                                    ? 'rgba(255, 255, 255, 0.2)'
                                                    : 'transparent',
                                                color: 'white',
                                                borderColor: 'rgba(255, 255, 255, 0.3)',
                                                backdropFilter: 'blur(10px)',
                                                borderRadius: '12px',
                                                padding: '12px 24px',
                                                textTransform: 'none',
                                                fontWeight: 'bold',
                                                fontSize: '16px',
                                                '&:hover': {
                                                    background: 'rgba(255, 255, 255, 0.3)',
                                                    borderColor: 'white'
                                                }
                                            }}
                                        >
                                            Past Reservations
                                        </Button>
                                    </Box>
                                </Box>
                            </Fade>
                        </Container>
                    </Box>

                    <Container maxWidth="xl">
                        {/* Alert */}
                        {alert && (
                            <Fade in>
                                <Alert
                                    severity={alert.type}
                                    sx={{
                                        mb: 3,
                                        borderRadius: '16px',
                                        background: alert.type === 'success'
                                            ? 'rgba(76, 175, 80, 0.1)'
                                            : alert.type === 'error'
                                                ? 'rgba(244, 67, 54, 0.1)'
                                                : 'rgba(255, 152, 0, 0.1)',
                                        border: `1px solid ${alert.type === 'success'
                                            ? 'rgba(76, 175, 80, 0.3)'
                                            : alert.type === 'error'
                                                ? 'rgba(244, 67, 54, 0.3)'
                                                : 'rgba(255, 152, 0, 0.3)'}`,
                                        '& .MuiAlert-message': { color: 'white' }
                                    }}
                                    action={
                                        <IconButton
                                            color="inherit"
                                            size="small"
                                            onClick={closeAlert}
                                        >
                                            <Close />
                                        </IconButton>
                                    }
                                >
                                    {alert.message}
                                </Alert>
                            </Fade>
                        )}

                        {/* Main Content */}
                        <Card sx={{
                            background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                            border: '1px solid rgba(255, 255, 255, 0.1)',
                            borderRadius: '24px'
                        }}>
                            <CardContent sx={{ padding: '32px' }}>
                                {view === "past" ? (
                                    <>
                                        {/* Filters */}
                                        <Paper sx={{
                                            background: 'rgba(255, 255, 255, 0.05)',
                                            borderRadius: '16px',
                                            padding: '24px',
                                            marginBottom: '32px',
                                            border: '1px solid rgba(255, 255, 255, 0.1)'
                                        }}>
                                            <Typography variant="h6" sx={{
                                                color: 'white',
                                                marginBottom: '20px',
                                                fontWeight: 'bold'
                                            }}>
                                                Filter Past Reservations
                                            </Typography>
                                            <Grid container spacing={2}>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        type="date"
                                                        name="startDate"
                                                        label="Start Date"
                                                        InputLabelProps={{ shrink: true }}
                                                        value={filters.startDate}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        type="date"
                                                        name="endDate"
                                                        label="End Date"
                                                        InputLabelProps={{ shrink: true }}
                                                        value={filters.endDate}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="pickupAddress"
                                                        label="Pickup Address"
                                                        value={filters.pickupAddress}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="pickoffAddress"
                                                        label="Dropoff Address"
                                                        value={filters.pickoffAddress}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="username"
                                                        label="Username"
                                                        value={filters.username}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="carModel"
                                                        label="Car Model"
                                                        value={filters.carModel}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                            </Grid>
                                        </Paper>

                                        {/* Past Reservations List */}
                                        {pastReservations.length > 0 ? (
                                            <Stack spacing={3}>
                                                {pastReservations.map((reservation, index) => (
                                                    <Grow in timeout={800 + index * 100} key={reservation.reservationId}>
                                                        <div>
                                                            <PastReservationCard reservation={reservation} />
                                                        </div>
                                                    </Grow>
                                                ))}
                                            </Stack>
                                        ) : (
                                            <Paper sx={{
                                                background: 'rgba(255, 255, 255, 0.05)',
                                                borderRadius: '16px',
                                                padding: '60px',
                                                textAlign: 'center',
                                                border: '1px solid rgba(255, 255, 255, 0.1)'
                                            }}>
                                                <Avatar sx={{
                                                    background: 'rgba(255, 255, 255, 0.1)',
                                                    width: 64,
                                                    height: 64,
                                                    margin: '0 auto 16px'
                                                }}>
                                                    <HistoryIcon sx={{ fontSize: '32px', color: 'rgba(255, 255, 255, 0.5)' }} />
                                                </Avatar>
                                                <Typography variant="h6" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                                                    No past reservations found
                                                </Typography>
                                            </Paper>
                                        )}
                                    </>
                                ) : (
                                        <>
                                        <Paper sx={{
                                            background: 'rgba(255, 255, 255, 0.05)',
                                            borderRadius: '16px',
                                            padding: '24px',
                                            marginBottom: '32px',
                                            border: '1px solid rgba(255, 255, 255, 0.1)'
                                        }}>
                                            <Typography variant="h6" sx={{
                                                color: 'white',
                                                marginBottom: '20px',
                                                fontWeight: 'bold'
                                            }}>
                                                Filter Past Reservations
                                            </Typography>
                                            <Grid container spacing={2}>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        type="date"
                                                        name="startDate"
                                                        label="Start Date"
                                                        InputLabelProps={{ shrink: true }}
                                                        value={filters.startDate}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        type="date"
                                                        name="endDate"
                                                        label="End Date"
                                                        InputLabelProps={{ shrink: true }}
                                                        value={filters.endDate}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="pickupAddress"
                                                        label="Pickup Address"
                                                        value={filters.pickupAddress}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="pickoffAddress"
                                                        label="Dropoff Address"
                                                        value={filters.pickoffAddress}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="username"
                                                        label="Username"
                                                        value={filters.username}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                                <Grid size = {{ xs:12, sm:6, md:4}}>
                                                    <TextField
                                                        name="carModel"
                                                        label="Car Model"
                                                        value={filters.carModel}
                                                        onChange={handleFilterChange}
                                                        fullWidth
                                                        sx={getTextFieldStyles()}
                                                    />
                                                </Grid>
                                            </Grid>
                                        </Paper>
                                        { activeReservations.length > 0 ? (
                                            <Grid container spacing={3}>
                                            {activeReservations.map((reservation, index) => {
                                                const isReservationPickedUp = reservation.reservationStatus === "CONFIRMED";

                                                return(
                                                    <Grid size = {{ xs:12, sm:6, md:4}} key={reservation.id}>
                                                    <Grow in timeout={800 + index * 100}>
                                                        <Card sx={{
                                                            background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                                                            border: '1px solid rgba(255, 255, 255, 0.1)',
                                                            borderRadius: '20px',
                                                            padding: '58.5px',
                                                            transition: 'all 0.3s ease',
                                                            '&:hover': {
                                                                transform: 'translateY(-4px)',
                                                                boxShadow: '0 12px 40px rgba(102, 126, 234, 0.3)'
                                                            }
                                                        }}>
                                                            {/* Header with Reservation ID and License Plate */}
                                                            <Box sx={{
                                                                display: 'flex',
                                                                justifyContent: 'space-between',
                                                                alignItems: 'center',
                                                                marginBottom: '20px',
                                                                paddingBottom: '16px',
                                                                borderBottom: '1px solid rgba(255, 255, 255, 0.1)'
                                                            }}>
                                                                <Box>
                                                                    <Typography variant="caption" sx={{
                                                                        color: 'rgba(255, 255, 255, 0.6)',
                                                                        display: 'block'
                                                                    }}>
                                                                        Reservation ID
                                                                    </Typography>
                                                                    <Typography sx={{
                                                                        color: 'white',
                                                                        fontWeight: 'bold',
                                                                        fontSize: '18px'
                                                                    }}>
                                                                        #{reservation.reservationId}
                                                                    </Typography>
                                                                </Box>
                                                                <Paper sx={{
                                                                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                                    borderRadius: '12px',
                                                                    padding: '8px 16px',
                                                                    border: 'none'
                                                                }}>
                                                                    <Typography sx={{
                                                                        color: 'white',
                                                                        fontWeight: 'bold',
                                                                        fontSize: '16px',
                                                                        letterSpacing: '1px'
                                                                    }}>
                                                                        {reservation.licensePlate}
                                                                    </Typography>
                                                                </Paper>
                                                            </Box>

                                                            {/* Reassignment Warning */}
                                                            {reservation.reassignmentRequired && (
                                                                <Paper sx={{
                                                                    background: 'rgba(255, 152, 0, 0.1)',
                                                                    borderRadius: '12px',
                                                                    padding: '12px',
                                                                    marginBottom: '16px',
                                                                    border: '1px solid rgba(255, 152, 0, 0.3)',
                                                                    display: 'flex',
                                                                    alignItems: 'center',
                                                                    gap: 1
                                                                }}>
                                                                    <WarningIcon sx={{ color: '#FF9800' }} />
                                                                    <Typography sx={{
                                                                        color: '#FF9800',
                                                                        fontWeight: 'bold',
                                                                        fontSize: '14px'
                                                                    }}>
                                                                        Reassignment Required
                                                                    </Typography>
                                                                </Paper>
                                                            )}

                                                            {/* Reservation Details */}
                                                            <Stack spacing={2} sx={{ marginBottom: '20px' }}>
                                                                {/* Customer Info */}
                                                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                                    <PersonIcon sx={{ color: '#667eea', fontSize: '20px' }} />
                                                                    <Box>
                                                                        <Typography variant="caption" sx={{
                                                                            color: 'rgba(255, 255, 255, 0.6)',
                                                                            display: 'block'
                                                                        }}>
                                                                            Customer
                                                                        </Typography>
                                                                        <Typography sx={{ color: 'white', fontWeight: 'bold' }}>
                                                                            {reservation.username}
                                                                        </Typography>
                                                                    </Box>
                                                                </Box>

                                                                {/* Pickup Location */}
                                                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                                    <LocationOnIcon sx={{ color: '#4CAF50', fontSize: '20px' }} />
                                                                    <Box>
                                                                        <Typography variant="caption" sx={{
                                                                            color: 'rgba(255, 255, 255, 0.6)',
                                                                            display: 'block'
                                                                        }}>
                                                                            Pickup
                                                                        </Typography>
                                                                        <Typography sx={{ color: 'white', fontWeight: 'bold' }}>
                                                                            {reservation.pickupAddress}
                                                                        </Typography>
                                                                    </Box>
                                                                </Box>

                                                                {/* Dropoff Location */}
                                                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                                    <LocationOnIcon sx={{ color: '#F44336', fontSize: '20px' }} />
                                                                    <Box>
                                                                        <Typography variant="caption" sx={{
                                                                            color: 'rgba(255, 255, 255, 0.6)',
                                                                            display: 'block'
                                                                        }}>
                                                                            Dropoff
                                                                        </Typography>
                                                                        <Typography sx={{ color: 'white', fontWeight: 'bold' }}>
                                                                            {reservation.pickoffAddress}
                                                                        </Typography>
                                                                    </Box>
                                                                </Box>

                                                                {/* Dates */}
                                                                <Box sx={{
                                                                    display: 'grid',
                                                                    gridTemplateColumns: '1fr 1fr',
                                                                    gap: 2,
                                                                    marginTop: '8px'
                                                                }}>
                                                                    <Box>
                                                                        <Typography variant="caption" sx={{
                                                                            color: 'rgba(255, 255, 255, 0.6)',
                                                                            display: 'block'
                                                                        }}>
                                                                            Start Date
                                                                        </Typography>
                                                                        <Typography sx={{
                                                                            color: 'white',
                                                                            fontWeight: 'bold',
                                                                            fontSize: '14px'
                                                                        }}>
                                                                                {new Date(reservation.startDate).toLocaleDateString('it-IT')}
                                                                        </Typography>
                                                                        <Typography variant="caption" sx={{
                                                                            color: '#4CAF50',
                                                                            fontSize: '12px'
                                                                        }}>
                                                                            {reservation.pickupTime}
                                                                        </Typography>
                                                                    </Box>
                                                                    <Box>
                                                                        <Typography variant="caption" sx={{
                                                                            color: 'rgba(255, 255, 255, 0.6)',
                                                                            display: 'block'
                                                                        }}>
                                                                            End Date
                                                                        </Typography>
                                                                        <Typography sx={{
                                                                            color: 'white',
                                                                            fontWeight: 'bold',
                                                                            fontSize: '14px'
                                                                        }}>
                                                                            {new Date(reservation.scheduledEndDate).toLocaleDateString('it-IT')}
                                                                        </Typography>
                                                                    </Box>
                                                                </Box>

                                                                {/* Vehicle ID */}
                                                                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                                    <DirectionsCarIcon sx={{ color: '#FF9800', fontSize: '20px' }} />
                                                                    <Box>
                                                                        <Typography variant="caption" sx={{
                                                                            color: 'rgba(255, 255, 255, 0.6)',
                                                                            display: 'block'
                                                                        }}>
                                                                            Vehicle ID
                                                                        </Typography>
                                                                        <Typography sx={{ color: 'white', fontWeight: 'bold' }}>
                                                                            Vehicle #{reservation.vehicleId}
                                                                        </Typography>
                                                                    </Box>
                                                                </Box>
                                                            </Stack>

                                                            {/* Status Indicator */}
                                                            {isReservationPickedUp && (
                                                                <Paper sx={{
                                                                    background: 'rgba(76, 175, 80, 0.1)',
                                                                    borderRadius: '12px',
                                                                    padding: '12px',
                                                                    marginBottom: '16px',
                                                                    border: '1px solid rgba(76, 175, 80, 0.3)',
                                                                    display: 'flex',
                                                                    alignItems: 'center',
                                                                    gap: 1
                                                                }}>
                                                                    <CheckCircleIcon sx={{ color: '#4CAF50' }} />
                                                                    <Typography sx={{
                                                                        color: '#4CAF50',
                                                                        fontWeight: 'bold',
                                                                        fontSize: '14px'
                                                                    }}>
                                                                        Car picked up by customer
                                                                    </Typography>
                                                                </Paper>
                                                            )}

                                                            {/* Action Buttons */}
                                                            <Stack spacing={1.5}>
                                                                {/* Confirm Pickup Button */}
                                                                {reservation.reservationStatus === "COMPLETED" && (
                                                                    <Button
                                                                        variant="contained"
                                                                        fullWidth
                                                                        startIcon={<PlaylistAddCheckIcon />}
                                                                        onClick={() => handleConfirmPickup(reservation.userId, reservation.reservationId)}
                                                                        disabled={isLoadingPickup}
                                                                        sx={{
                                                                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                                            borderRadius: '12px',
                                                                            padding: '12px',
                                                                            textTransform: 'none',
                                                                            fontWeight: 'bold',
                                                                            boxShadow: '0 4px 20px rgba(102, 126, 234, 0.4)',
                                                                            '&:hover': {
                                                                                background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                                                                boxShadow: '0 6px 24px rgba(102, 126, 234, 0.6)',
                                                                            }
                                                                        }}
                                                                    >
                                                                        {isLoadingPickup ? 'Confirming...' : 'Confirm Pickup'}
                                                                    </Button>
                                                                )}

                                                                {/* Checkout Button */}
                                                                {reservation.reservationStatus === "CONFIRMED" && (
                                                                    <Button
                                                                        variant="contained"
                                                                        fullWidth
                                                                        startIcon={<AssignmentTurnedInIcon />}
                                                                        onClick={() => openCheckout(reservation)}
                                                                        disabled={isLoadingCheckout}
                                                                        sx={{
                                                                            background: 'linear-gradient(135deg, #4CAF50 0%, #45a049 100%)',
                                                                            borderRadius: '12px',
                                                                            padding: '12px',
                                                                            textTransform: 'none',
                                                                            fontWeight: 'bold',
                                                                            boxShadow: '0 4px 20px rgba(76, 175, 80, 0.4)',
                                                                            '&:hover': {
                                                                                background: 'linear-gradient(135deg, #45a049 0%, #388e3c 100%)',
                                                                                boxShadow: '0 6px 24px rgba(76, 175, 80, 0.6)',
                                                                            }
                                                                        }}
                                                                    >
                                                                        {isLoadingCheckout ? 'Processing...' : 'Complete Checkout'}
                                                                    </Button>
                                                                )}

                                                                {/* Cancel and Reassign Buttons - Only for STAFF */}
                                                                {reservation.reservationStatus === "COMPLETED" && user?.role === "STAFF" && (
                                                                    <Box sx={{ display: 'flex', gap: 1.5 }}>
                                                                        <Button
                                                                            variant="outlined"
                                                                            fullWidth
                                                                            startIcon={<CancelIcon />}
                                                                            onClick={() => openCancelDialog(reservation.userId, reservation.reservationId)}
                                                                            sx={{
                                                                                color: '#F44336',
                                                                                borderColor: 'rgba(244, 67, 54, 0.5)',
                                                                                borderRadius: '12px',
                                                                                padding: '10px',
                                                                                textTransform: 'none',
                                                                                fontWeight: 'bold',
                                                                                '&:hover': {
                                                                                    borderColor: '#F44336',
                                                                                    background: 'rgba(244, 67, 54, 0.1)',
                                                                                }
                                                                            }}
                                                                        >
                                                                            Cancel
                                                                        </Button>

                                                                        <Button
                                                                            variant="outlined"
                                                                            fullWidth
                                                                            startIcon={<SwapHorizIcon />}
                                                                            onClick={() => openReassignDialog(reservation.userId, reservation.reservationId)}
                                                                            sx={{
                                                                                color: '#FF9800',
                                                                                borderColor: 'rgba(255, 152, 0, 0.5)',
                                                                                borderRadius: '12px',
                                                                                padding: '10px',
                                                                                textTransform: 'none',
                                                                                fontWeight: 'bold',
                                                                                '&:hover': {
                                                                                    borderColor: '#FF9800',
                                                                                    background: 'rgba(255, 152, 0, 0.1)',
                                                                                }
                                                                            }}
                                                                        >
                                                                            Reassign
                                                                        </Button>
                                                                    </Box>
                                                                )}
                                                            </Stack>
                                                        </Card>
                                                    </Grow>
                                                </Grid>
                                            );
                                            })}
                                        </Grid>

                                    ) : (
                                        <Paper sx={{
                                            background: 'rgba(255, 255, 255, 0.05)',
                                            borderRadius: '16px',
                                            padding: '60px',
                                            textAlign: 'center',
                                            border: '1px solid rgba(255, 255, 255, 0.1)'
                                        }}>
                                            <Avatar sx={{
                                                background: 'rgba(255, 255, 255, 0.1)',
                                                width: 64,
                                                height: 64,
                                                margin: '0 auto 16px'
                                            }}>
                                                <DirectionsCarIcon sx={{ fontSize: '32px', color: 'rgba(255, 255, 255, 0.5)' }} />
                                            </Avatar>
                                            <Typography variant="h6" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                                                No active reservations
                                            </Typography>
                                        </Paper>
                                    )}
                                        </>
                                )}
                            </CardContent>

                            {/* Pagination */}
                            <Box sx={{ display: 'flex', justifyContent: 'center', padding: '32px' }}>
                                <Pagination
                                    count={totalPages}
                                    page={page}
                                    onChange={handlePageChange}
                                    sx={{
                                        '& .MuiPaginationItem-root': {
                                            color: 'rgba(255, 255, 255, 0.7)',
                                            borderColor: 'rgba(255, 255, 255, 0.2)',
                                            '&:hover': {
                                                background: 'rgba(255, 255, 255, 0.1)',
                                            },
                                            '&.Mui-selected': {
                                                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                color: 'white',
                                                fontWeight: 'bold',
                                                '&:hover': {
                                                    background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                                }
                                            }
                                        }
                                    }}
                                />
                            </Box>
                        </Card>

                        {/* Checkout Dialog */}
                        <CheckoutDialog
                            open={enhancedCheckoutOpen}
                            onClose={() => setEnhancedCheckoutOpen(false)}
                            onSubmit={handleCheckout}
                            isLoading={isLoadingCheckout}
                            reservation={selectedReservationForCheckout}
                        />

                        {/* Cancellation Dialog */}
                        <Dialog
                            open={cancelDialogOpen}
                            onClose={() => setCancelDialogOpen(false)}
                            PaperProps={{
                                sx: {
                                    background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                                    border: '1px solid rgba(255, 255, 255, 0.1)',
                                    borderRadius: '20px',
                                    minWidth: '400px'
                                }
                            }}
                        >
                            <DialogTitle sx={{
                                color: 'white',
                                fontWeight: 'bold',
                                fontSize: '24px',
                                display: 'flex',
                                alignItems: 'center',
                                gap: 2
                            }}>
                                <Avatar sx={{ background: 'rgba(244, 67, 54, 0.2)' }}>
                                    <CancelIcon sx={{ color: '#F44336' }} />
                                </Avatar>
                                Cancel Reservation
                            </DialogTitle>
                            <DialogContent>
                                <Typography variant="body1" sx={{ color: 'rgba(255, 255, 255, 0.8)', mb: 3 }}>
                                    Are you sure you want to cancel this reservation? This action cannot be undone.
                                </Typography>
                                <TextField
                                    fullWidth
                                    multiline
                                    rows={4}
                                    label="Cancellation Reason"
                                    value={cancellationReason}
                                    onChange={(e) => setCancellationReason(e.target.value)}
                                    required
                                    helperText="Please provide a detailed reason for cancellation"
                                    sx={getTextFieldStyles()}
                                />
                            </DialogContent>
                            <DialogActions sx={{ padding: '16px 24px' }}>
                                <Button
                                    onClick={() => setCancelDialogOpen(false)}
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.7)',
                                        textTransform: 'none',
                                        '&:hover': {
                                            background: 'rgba(255, 255, 255, 0.05)'
                                        }
                                    }}
                                >
                                    Cancel
                                </Button>
                                <Button
                                    variant="contained"
                                    onClick={handleCancelReservation}
                                    disabled={!cancellationReason.trim() || isLoadingCancel}
                                    startIcon={isLoadingCancel ? <CircularProgress size={16} /> : <CancelIcon />}
                                    sx={{
                                        background: 'linear-gradient(135deg, #F44336 0%, #d32f2f 100%)',
                                        borderRadius: '12px',
                                        textTransform: 'none',
                                        fontWeight: 'bold',
                                        '&:hover': {
                                            background: 'linear-gradient(135deg, #d32f2f 0%, #c62828 100%)',
                                        }
                                    }}
                                >
                                    {isLoadingCancel ? 'Cancelling...' : 'Confirm Cancellation'}
                                </Button>
                            </DialogActions>
                        </Dialog>

                        {/* Reassignment Dialog */}
                         <OptimizedVehicleDialog
                                                open={reassignDialogOpen}
                                                onClose={() => setReassignDialogOpen(false)}
                                                onSelectVehicle={handleReassignVehicle}
                                                reservationId={reservationToReassign?.reservationId || 0}
                                                isLoading={isLoadingReassign}
                         />

                        {/* Loading Backdrop */}
                        <Backdrop
                            sx={{
                                color: '#fff',
                                zIndex: (theme) => theme.zIndex.drawer + 1,
                                backdropFilter: 'blur(10px)',
                                background: 'rgba(0, 0, 0, 0.8)'
                            }}
                            open={isLoadingCancel || isLoadingReassign || isLoadingPickup}
                        >
                            <Paper sx={{
                                background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                                border: '1px solid rgba(255, 255, 255, 0.1)',
                                borderRadius: '20px',
                                padding: '40px',
                                textAlign: 'center'
                            }}>
                                <CircularProgress
                                    size={60}
                                    sx={{
                                        color: '#667eea',
                                        marginBottom: '20px'
                                    }}
                                />
                                <Typography variant="h6" sx={{ color: 'white', fontWeight: 'bold' }}>
                                    {isLoadingCancel ? 'Cancelling reservation...' :
                                        isLoadingReassign ? 'Reassigning vehicle...' :
                                            isLoadingPickup ? 'Confirming pickup...' : ''}
                                </Typography>
                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)', mt: 1 }}>
                                    Please wait while we process your request
                                </Typography>
                            </Paper>
                        </Backdrop>
                    </Container>
                </Box>
            ) : (
                <Box sx={{
                    background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                    minHeight: '100vh',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    paddingTop: '80px'
                }}>
                    <Paper sx={{
                        background: 'rgba(244, 67, 54, 0.1)',
                        borderRadius: '24px',
                        padding: '60px',
                        border: '1px solid rgba(244, 67, 54, 0.3)',
                        textAlign: 'center',
                        maxWidth: '500px'
                    }}>
                        <Avatar sx={{
                            background: 'rgba(244, 67, 54, 0.2)',
                            width: 80,
                            height: 80,
                            margin: '0 auto 24px'
                        }}>
                            <WarningIcon sx={{ fontSize: '40px', color: '#F44336' }} />
                        </Avatar>
                        <Typography variant="h4" sx={{
                            color: 'white',
                            fontWeight: 'bold',
                            marginBottom: '16px'
                        }}>
                            Access Restricted
                        </Typography>
                        <Typography variant="body1" sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                            Only staff and managers can access the rental dashboard. Please contact your administrator if you believe this is an error.
                        </Typography>
                    </Paper>
                </Box>
            )}

            <Footer/>

        </>
    );
}

export default RentalDashboard;