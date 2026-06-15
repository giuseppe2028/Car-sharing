import React, { useState, useEffect } from 'react';
import {
    Container,
    Paper,
    Typography,
    Box,
    Tabs,
    Tab,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Chip,
    Button,
    Rating,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    CircularProgress,
    Alert,
    Pagination,
    TextField,
    Modal,
    Backdrop,
    Fade,
    IconButton,
} from '@mui/material';
import {
    History,
    AccessTime,
    Visibility,
} from '@mui/icons-material';
import FilterListIcon from '@mui/icons-material/FilterList';
import CloseIcon from '@mui/icons-material/Close';
import dayjs from 'dayjs';
import localizedFormat from 'dayjs/plugin/localizedFormat';
import {cancelReservation, getActiveReservations, getPastReservations} from "../services/reservationAPI.ts";
import {ActiveReservation} from "../models/ActiveReservation.ts";
import {HistoryReservation} from "../models/HistoryReservation.ts";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import {useNavigate} from "react-router-dom";
import Header from "../components/Header.tsx";
import Footer from "../components/Footer.tsx";

dayjs.extend(localizedFormat);

const ITEMS_PER_PAGE = 5;

const formatDate = (date: string): string => {
    return dayjs(date).format('ll');
};

interface EvaluationDialogProps {
    open: boolean;
    reservation: HistoryReservation | null;
    onClose: () => void;
}

const EvaluationDialog: React.FC<EvaluationDialogProps> = ({ open, reservation, onClose }) => {
    return (
        <Dialog
            open={open}
            onClose={onClose}
            maxWidth="sm"
            fullWidth
            PaperProps={{
                sx: {
                    background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                    border: '1px solid rgba(255, 255, 255, 0.1)',
                    borderRadius: '24px',
                }
            }}
        >
            <DialogTitle sx={{ color: 'white', fontWeight: 'bold' }}>
                Vehicle Evaluation
            </DialogTitle>
            <DialogContent>
                <Box sx={{ mt: 2 }}>
                    <Typography variant="subtitle1" gutterBottom sx={{ color: 'white' }}>
                        {reservation?.licensePlate}
                    </Typography>
                    <Typography variant="body2" color="rgba(255, 255, 255, 0.7)" gutterBottom>
                        {reservation && `${formatDate(reservation.startDate)} - ${formatDate(reservation.scheduledEndDate)}`}
                    </Typography>

                    <Box sx={{ mt: 3, mb: 2 }}>
                        <Typography variant="subtitle2" gutterBottom sx={{ color: 'white' }}>
                            Vehicle Condition Rating
                        </Typography>
                        <Rating
                            value={reservation?.vehicleEvaluation || 0}
                            readOnly
                            size="large"
                        />
                    </Box>

                    <Typography variant="subtitle2" gutterBottom sx={{ color: 'white' }}>
                        Manager's Evaluation
                    </Typography>
                    <Typography variant="body1" paragraph sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                        {reservation?.evaluationDescription || 'No evaluation provided.'}
                    </Typography>
                </Box>
            </DialogContent>
            <DialogActions sx={{ p: 3 }}>
                <Button
                    onClick={onClose}
                    variant="contained"
                    sx={{
                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                        borderRadius: '12px',
                        textTransform: 'none',
                        fontWeight: 'bold'
                    }}
                >
                    Close
                </Button>
            </DialogActions>
        </Dialog>
    );
};

function RentalHistory() {
    const [tabValue, setTabValue] = useState<number>(0);
    const [activeReservations, setActiveReservations] = useState<ActiveReservation[]>([]);
    const [activeCurrentPage, setActiveCurrentPage] = useState<number>(0);
    const [activeTotalPages, setActiveTotalPages] = useState<number>(1);
    const [historyReservations, setHistoryReservations] = useState<HistoryReservation[]>([]);
    const [historyCurrentPage, setHistoryCurrentPage] = useState<number>(0);
    const [historyTotalPages, setHistoryTotalPages] = useState<number>(1);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);
    const [evaluationDialogOpen, setEvaluationDialogOpen] = useState<boolean>(false);
    const [selectedReservation, setSelectedReservation] = useState<HistoryReservation | null>(null);
    const [showFilterModal, setShowFilterModal] = useState(false);
    const [dateError, setDateError] = useState<string>("");

    const { user } = useUserRoleContext();
    const navigate = useNavigate();

    const [filters, setFilters] = useState({
        startDate: "",
        endDate: "",
        pickupAddress: "",
        pickoffAddress: "",
    });

    const fetchActiveReservations = async (page: number) => {
        setLoading(true);
        try {
            const userId = user?.id ? user.id : 1;
            const response = await getActiveReservations(
                userId,
                ITEMS_PER_PAGE,
                page,
                user?.csrf ? user.csrf : ""
            );
            if (Array.isArray(response)) {
                setActiveReservations(response);
                setActiveTotalPages(1);
            } else {
                setActiveReservations(response.content || []);
                setActiveTotalPages(response.totalPages || 1);
            }
        } catch (err) {
            console.error("Failed to fetch active reservations", err);
            setError('Failed to load active reservation data');
        } finally {
            setLoading(false);
        }
    };

    const fetchPastReservations = async (page: number) => {
        const userId = user?.id ? user.id : 1;
        setLoading(true);
        try {
            const response = await getPastReservations(
                userId,
                ITEMS_PER_PAGE,
                page,
                user?.csrf ? user.csrf : "",
                filters.startDate || undefined,
                filters.endDate || undefined,
                filters.pickupAddress || undefined,
                filters.pickoffAddress || undefined
            );
            if (Array.isArray(response)) {
                setHistoryReservations(response);
                setHistoryTotalPages(1);
            } else {
                setHistoryReservations(response.content || []);
                setHistoryTotalPages(response.totalPages || 1);
            }
        } catch (err) {
            console.error("Failed to fetch past reservations", err);
            setError('Failed to load past reservation data');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (tabValue === 0) {
            fetchActiveReservations(activeCurrentPage);
        } else {
            fetchPastReservations(historyCurrentPage);
        }
    }, [tabValue, activeCurrentPage, historyCurrentPage]);

    const handleTabChange = (_event: React.SyntheticEvent, newValue: number) => {
        setTabValue(newValue);
    };

    const handleViewEvaluation = (reservation: HistoryReservation) => {
        setSelectedReservation(reservation);
        setEvaluationDialogOpen(true);
    };

    const getStatusChip = (status: string) => {
        let color: 'success' | 'error' | 'warning' | 'default' = 'default';
        switch (status) {
            case 'COMPLETED':
                color = 'success';
                break;
            case 'DELETED':
            case 'CANCELLED':
                color = 'error';
                break;
            default:
                color = 'default';
        }
        return <Chip label={status} color={color} size="small" />;
    };

    const calculateDuration = (startDate: string, endDate: string): string => {
        const start = dayjs(startDate);
        const end = dayjs(endDate);
        const days = end.diff(start, 'day');
        return `${days} day${days !== 1 ? 's' : ''}`;
    };

    const handleDeleteActiveReservation = async (reservationId: number) => {
        await cancelReservation(user?.id ? user.id : 1, reservationId, user?.csrf ? user.csrf : "");
        await fetchActiveReservations(activeCurrentPage);
    };

    const clearAllFilters = () => {
        setFilters({
            startDate: "",
            endDate: "",
            pickupAddress: "",
            pickoffAddress: "",
        });
        setHistoryCurrentPage(0);
    };

    const applyFilters = () => {
        if (filters.startDate && filters.endDate) {
            if (filters.endDate < filters.startDate) {
                setDateError('End date must be after start date');
                setTimeout(() => setDateError(""), 2000);
                return;
            }
        }
        setHistoryCurrentPage(0);
        fetchPastReservations(0);
        setShowFilterModal(false);
    };

    const activeFiltersCount = [
        filters.startDate,
        filters.endDate,
        filters.pickupAddress,
        filters.pickoffAddress
    ].filter(Boolean).length;

    if (loading && activeReservations.length === 0 && historyReservations.length === 0) {
        return (
            <Box sx={{
                background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                minHeight: '100vh',
                display: 'flex',
                justifyContent: 'center',
                alignItems: 'center'
            }}>
                <CircularProgress sx={{ color: '#667eea' }} />
            </Box>
        );
    }

    if (error && activeReservations.length === 0 && historyReservations.length === 0) {
        return (
            <Box sx={{
                background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                minHeight: '100vh'
            }}>
                <Header/>
                <Container sx={{ pt: 4 }}>
                    <Alert severity="error">{error}</Alert>
                </Container>
            </Box>
        );
    }

    return (
        <Box sx={{
            background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
            minHeight: '100vh'
        }}>
            <Header/>

            {/* Hero Section */}
            <Box sx={{
                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                padding: '40px 20px 10px',
                textAlign: 'center',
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
                    `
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
                    Rental History
                </Typography>

                <Typography
                    variant="h5"
                    sx={{
                        color: 'rgba(255, 255, 255, 0.9)',
                        marginBottom: '40px',
                        position: 'relative',
                        zIndex: 1,
                        fontWeight: 300
                    }}
                >
                    Track your past and active car rentals
                </Typography>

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
                                Filter Reservations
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

                        {dateError && (
                            <Alert severity="error" sx={{ mb: 3 }}>
                                {dateError}
                            </Alert>
                        )}

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3} mb={3}>
                            <TextField
                                label="Start Date"
                                type="date"
                                value={filters.startDate}
                                onChange={(e) => setFilters({...filters, startDate: e.target.value})}
                                InputLabelProps={{ shrink: true }}
                                sx={getTextFieldStyles()}
                            />
                            <TextField
                                label="End Date"
                                type="date"
                                value={filters.endDate}
                                onChange={(e) => setFilters({...filters, endDate: e.target.value})}
                                InputLabelProps={{ shrink: true }}
                                inputProps={{ min: filters.startDate}}
                                sx={getTextFieldStyles()}
                            />
                        </Box>

                        <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={3} mb={4}>
                            <TextField
                                label="Pickup Address"
                                value={filters.pickupAddress}
                                onChange={(e) => setFilters({...filters, pickupAddress: e.target.value})}
                                sx={getTextFieldStyles()}
                            />
                            <TextField
                                label="Pickoff Address"
                                value={filters.pickoffAddress}
                                onChange={(e) => setFilters({...filters, pickoffAddress: e.target.value})}
                                sx={getTextFieldStyles()}
                            />
                        </Box>

                        <Box display="flex" justifyContent="space-between" alignItems="center">
                            <Button
                                onClick={() => {
                                    clearAllFilters();
                                }}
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
                                        textTransform: 'none'
                                    }}
                                >
                                    Cancel
                                </Button>
                                <Button
                                    variant="contained"
                                    onClick={applyFilters}
                                    sx={{
                                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                        borderRadius: '12px',
                                        padding: '10px 30px',
                                        fontWeight: 'bold',
                                        textTransform: 'none',
                                        '&:hover': {
                                            background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)'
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

            {/* Main Content */}
            <Container maxWidth="lg" sx={{ py: 6 }}>
                <Paper sx={{
                    background: 'rgba(255, 255, 255, 0.02)',
                    backdropFilter: 'blur(20px)',
                    border: '1px solid rgba(255, 255, 255, 0.1)',
                    borderRadius: '24px',
                    p: 4
                }}>
                    <Box
                        sx={{
                            borderBottom: 1,
                            borderColor: 'rgba(255, 255, 255, 0.1)',
                            mb: 4,
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'space-between',
                            gap: 2,                   // spazio tra tabs e bottone
                            flexWrap: { xs: 'wrap', sm: 'nowrap' }, // su mobile va a capo
                        }}
                    >
                        {/* Tabs a sinistra */}
                        <Tabs
                            value={tabValue}
                            onChange={handleTabChange}
                            sx={{
                                flex: '1 1 auto',                 // lascia espandere le tab
                                minWidth: 0,                      // evita overflow
                                '& .MuiTab-root': {
                                    color: 'rgba(255, 255, 255, 0.6)',
                                    textTransform: 'none',
                                    fontSize: '16px',
                                    fontWeight: 600,
                                    '&.Mui-selected': { color: '#667eea' },
                                },
                                '& .MuiTabs-indicator': { backgroundColor: '#667eea', height: '3px' },
                            }}
                            variant="scrollable"                // utile se lo spazio è poco
                            allowScrollButtonsMobile
                        >
                            <Tab icon={<AccessTime />} iconPosition="start" label="Active Reservations" />
                            <Tab icon={<History />} iconPosition="start" label="Past Reservations" />
                        </Tabs>

                        {/* Bottone a destra */}
                        {tabValue === 1 && (
                            <Button
                                variant="contained"
                                startIcon={<FilterListIcon />}
                                onClick={() => setShowFilterModal(true)}
                                sx={{
                                    whiteSpace: 'nowrap', // evita che vada a capo
                                    background: 'rgba(255, 255, 255, 0.15)',
                                    backdropFilter: 'blur(20px)',
                                    color: 'white',
                                    border: '1px solid rgba(255, 255, 255, 0.2)',
                                    borderRadius: '16px',
                                    px: 3,
                                    py: 1.25,
                                    fontWeight: 300,
                                    textTransform: 'none',
                                    '&:hover': { background: 'rgba(255, 255, 255, 0.25)' },
                                }}
                            >
                                Filters {activeFiltersCount > 0 && `(${activeFiltersCount})`}
                            </Button>
                        )}
                    </Box>

                    {/* Active Reservations Tab */}
                    {tabValue === 0 && (
                        <Box>
                            {activeReservations.length === 0 ? (
                                <Box sx={{
                                    textAlign: 'center',
                                    py: 8,
                                    background: 'rgba(255, 255, 255, 0.02)',
                                    borderRadius: '16px'
                                }}>
                                    <Typography variant="h5" sx={{ color: 'rgba(255, 255, 255, 0.7)', mb: 2 }}>
                                        No active reservations
                                    </Typography>
                                    <Typography variant="body1" sx={{ color: 'rgba(255, 255, 255, 0.5)' }}>
                                        You don't have any active reservations at the moment
                                    </Typography>
                                </Box>
                            ) : (
                                <>
                                    <TableContainer sx={{ borderRadius: '16px', overflow: 'hidden' }}>
                                        <Table>
                                            <TableHead>
                                                <TableRow sx={{ background: 'rgba(102, 126, 234, 0.1)' }}>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Vehicle</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Start Date</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>End Date</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Pickup</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Dropoff</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Actions</TableCell>
                                                </TableRow>
                                            </TableHead>
                                            <TableBody>
                                                {activeReservations.map((reservation) => (
                                                    <TableRow
                                                        key={reservation.reservationId}
                                                        sx={{
                                                            '&:hover': { background: 'rgba(255, 255, 255, 0.02)' },
                                                            borderBottom: '1px solid rgba(255, 255, 255, 0.05)'
                                                        }}
                                                    >
                                                        <TableCell sx={{ color: 'white' }}>{reservation.licensePlate}</TableCell>
                                                        <TableCell sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                            {formatDate(reservation.startDate)}
                                                        </TableCell>
                                                        <TableCell sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                            {formatDate(reservation.scheduledEndDate)}
                                                        </TableCell>
                                                        <TableCell sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                            {reservation.pickupAddress}
                                                        </TableCell>
                                                        <TableCell sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                            {reservation.pickoffAddress}
                                                        </TableCell>
                                                        <TableCell>
                                                            <Box sx={{ display: 'flex', gap: 1 }}>
                                                                <Button
                                                                    variant="outlined"
                                                                    size="small"
                                                                    onClick={() => navigate(`/active-reservation-summary/${reservation.reservationId}`)}
                                                                    sx={{
                                                                        borderColor: '#667eea',
                                                                        color: '#667eea',
                                                                        textTransform: 'none',
                                                                        '&:hover': {
                                                                            borderColor: '#667eea',
                                                                            background: 'rgba(102, 126, 234, 0.1)'
                                                                        }
                                                                    }}
                                                                >
                                                                    Info
                                                                </Button>
                                                                <Button
                                                                    variant="outlined"
                                                                    size="small"
                                                                    color="error"
                                                                    onClick={() => handleDeleteActiveReservation(reservation.reservationId)}
                                                                    sx={{ textTransform: 'none' }}
                                                                >
                                                                    Cancel
                                                                </Button>
                                                            </Box>
                                                        </TableCell>
                                                    </TableRow>
                                                ))}
                                            </TableBody>
                                        </Table>
                                    </TableContainer>

                                    {activeTotalPages > 1 && (
                                        <Box display="flex" justifyContent="center" mt={4}>
                                            <Pagination
                                                count={activeTotalPages}
                                                page={activeCurrentPage + 1}
                                                onChange={(_, page) => setActiveCurrentPage(page - 1)}
                                                sx={{
                                                    '& .MuiPaginationItem-root': {
                                                        color: 'rgba(255, 255, 255, 0.8)',
                                                        borderColor: 'rgba(255, 255, 255, 0.2)',
                                                        '&.Mui-selected': {
                                                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                            color: 'white',
                                                            borderColor: 'transparent'
                                                        }
                                                    }
                                                }}
                                            />
                                        </Box>
                                    )}
                                </>
                            )}
                        </Box>
                    )}

                    {/* Past Reservations Tab */}
                    {tabValue === 1 && (
                        <Box>
                            {historyReservations.length === 0 ? (
                                <Box sx={{
                                    textAlign: 'center',
                                    py: 8,
                                    background: 'rgba(255, 255, 255, 0.02)',
                                    borderRadius: '16px'
                                }}>
                                    <Typography variant="h5" sx={{ color: 'rgba(255, 255, 255, 0.7)', mb: 2 }}>
                                        No past reservations
                                    </Typography>
                                    <Typography variant="body1" sx={{ color: 'rgba(255, 255, 255, 0.5)' }}>
                                        {activeFiltersCount > 0
                                            ? 'No reservations match your filters'
                                            : 'You don\'t have any past reservations'}
                                    </Typography>
                                </Box>
                            ) : (
                                <>
                                    <TableContainer sx={{ borderRadius: '16px', overflow: 'hidden' }}>
                                        <Table>
                                            <TableHead>
                                                <TableRow sx={{ background: 'rgba(102, 126, 234, 0.1)' }}>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Vehicle</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Period</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Duration</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Status</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Rating</TableCell>
                                                    <TableCell sx={{ color: 'white', fontWeight: 'bold' }}>Actions</TableCell>
                                                </TableRow>
                                            </TableHead>
                                            <TableBody>
                                                {historyReservations.map((reservation) => (
                                                    <TableRow
                                                        key={reservation.reservationId}
                                                        sx={{
                                                            '&:hover': { background: 'rgba(255, 255, 255, 0.02)' },
                                                            borderBottom: '1px solid rgba(255, 255, 255, 0.05)'
                                                        }}
                                                    >
                                                        <TableCell sx={{ color: 'white' }}>{reservation.licensePlate}</TableCell>
                                                        <TableCell sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                            {formatDate(reservation.startDate)} - {formatDate(reservation.scheduledEndDate)}
                                                        </TableCell>
                                                        <TableCell sx={{ color: 'rgba(255, 255, 255, 0.7)' }}>
                                                            {calculateDuration(reservation.startDate, reservation.scheduledEndDate)}
                                                        </TableCell>
                                                        <TableCell>{getStatusChip(reservation.status)}</TableCell>
                                                        <TableCell>
                                                            {reservation.status === 'COMPLETED' && reservation.vehicleEvaluation ? (
                                                                <Rating
                                                                    value={reservation.vehicleEvaluation}
                                                                    readOnly
                                                                    size="small"
                                                                />
                                                            ) : (
                                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.5)' }}>
                                                                    {reservation.status === 'COMPLETED' ? 'Pending' : 'N/A'}
                                                                </Typography>
                                                            )}
                                                        </TableCell>
                                                        <TableCell>
                                                            <Box sx={{ display: 'flex', gap: 1 }}>
                                                                <Button
                                                                    variant="outlined"
                                                                    size="small"
                                                                    startIcon={<Visibility/>}
                                                                    onClick={() => navigate(`/past-reservation-summary/${reservation.reservationId}`)}
                                                                    sx={{
                                                                        borderColor: '#667eea',
                                                                        color: '#667eea',
                                                                        textTransform: 'none',
                                                                        '&:hover': {
                                                                            borderColor: '#667eea',
                                                                            background: 'rgba(102, 126, 234, 0.1)'
                                                                        }
                                                                    }}
                                                                >
                                                                    Info
                                                                </Button>
                                                                {reservation.status === 'COMPLETED' && reservation.vehicleEvaluation && (
                                                                    <Button
                                                                        variant="outlined"
                                                                        size="small"
                                                                        startIcon={<Visibility/>}
                                                                        onClick={() => handleViewEvaluation(reservation)}
                                                                        sx={{
                                                                            borderColor: 'rgba(255, 255, 255, 0.3)',
                                                                            color: 'rgba(255, 255, 255, 0.8)',
                                                                            textTransform: 'none',
                                                                            '&:hover': {
                                                                                borderColor: 'rgba(255, 255, 255, 0.5)',
                                                                                background: 'rgba(255, 255, 255, 0.05)'
                                                                            }
                                                                        }}
                                                                    >
                                                                        View
                                                                    </Button>
                                                                )}
                                                            </Box>
                                                        </TableCell>
                                                    </TableRow>
                                                ))}
                                            </TableBody>
                                        </Table>
                                    </TableContainer>

                                    {historyTotalPages > 1 && (
                                        <Box display="flex" justifyContent="center" mt={4}>
                                            <Pagination
                                                count={historyTotalPages}
                                                page={historyCurrentPage + 1}
                                                onChange={(_, page) => setHistoryCurrentPage(page - 1)}
                                                sx={{
                                                    '& .MuiPaginationItem-root': {
                                                        color: 'rgba(255, 255, 255, 0.8)',
                                                        borderColor: 'rgba(255, 255, 255, 0.2)',
                                                        '&.Mui-selected': {
                                                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                            color: 'white',
                                                            borderColor: 'transparent'
                                                        }
                                                    }
                                                }}
                                            />
                                        </Box>
                                    )}
                                </>
                            )}
                        </Box>
                    )}

                    {/* Back Button */}
                    <Box sx={{ mt: 4, display: 'flex', justifyContent: 'flex-start' }}>
                        <Button
                            onClick={() => navigate('/car-catalogue')}
                            sx={{
                                color: 'rgba(255, 255, 255, 0.7)',
                                borderColor: 'rgba(255, 255, 255, 0.3)',
                                borderWidth: '1px',
                                borderStyle: 'solid',
                                borderRadius: '12px',
                                padding: '10px 24px',
                                textTransform: 'none',
                                fontWeight: 600,
                                '&:hover': {
                                    borderColor: 'rgba(255, 255, 255, 0.5)',
                                    background: 'rgba(255, 255, 255, 0.05)'
                                }
                            }}
                        >
                            Go Back
                        </Button>
                    </Box>
                </Paper>

                {/* Evaluation Dialog */}
                <EvaluationDialog
                    open={evaluationDialogOpen}
                    reservation={selectedReservation}
                    onClose={() => setEvaluationDialogOpen(false)}
                />
            </Container>

            <Footer/>
        </Box>
    );
}

// Helper function for text field styling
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
    },
    '& input[type="date"]::-webkit-calendar-picker-indicator': {
        filter: 'invert(1)',
        cursor: 'pointer'
    }
});

export default RentalHistory;