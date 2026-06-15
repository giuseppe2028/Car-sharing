import React from 'react';
import {
    Card,
    CardContent,
    Typography,
    Box,
    Accordion,
    AccordionSummary,
    AccordionDetails,
    Grid,
    Divider,
    Rating,
    Paper,
    Avatar,
    Stack
} from '@mui/material';
import {
    ExpandMore,
    Warning,
    Build,
    LocalCarWash,
    CheckCircle,
    Cancel,
    DirectionsCar,
    CalendarToday,
    LocationOn,
    Speed,
    Star
} from '@mui/icons-material';
import { HistoryReservation } from "../models/HistoryReservation.ts";

interface PastReservationCardProps {
    reservation: HistoryReservation;
}

function formatDate(dateString: string, timeString?: string | null) {
    if (!timeString) {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) {
            return dateString;
        }
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");
        return `${year}-${month}-${day}`;
    }

    const combinedDateTime = `${dateString}T${timeString}`;
    const date = new Date(combinedDateTime);

    if (isNaN(date.getTime())) {
        return `${dateString} ${timeString}`;
    }

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    const hours = String(date.getHours()).padStart(2, "0");
    const minutes = String(date.getMinutes()).padStart(2, "0");

    return `${year}-${month}-${day} ${hours}:${minutes}`;
}

const PastReservationCard: React.FC<PastReservationCardProps> = ({ reservation }) => {
    const getStatusColor = (status: string) => {
        switch (status) {
            case 'COMPLETED': return { bg: 'rgba(76, 175, 80, 0.1)', border: 'rgba(76, 175, 80, 0.3)', color: '#4CAF50' };
            case 'CANCELLED': return { bg: 'rgba(244, 67, 54, 0.1)', border: 'rgba(244, 67, 54, 0.3)', color: '#F44336' };
            case 'CONFIRMED': return { bg: 'rgba(33, 150, 243, 0.1)', border: 'rgba(33, 150, 243, 0.3)', color: '#2196F3' };
            default: return { bg: 'rgba(255, 255, 255, 0.05)', border: 'rgba(255, 255, 255, 0.2)', color: 'rgba(255, 255, 255, 0.7)' };
        }
    };

    const statusStyle = getStatusColor(reservation.status);
    const hasIssues = reservation.hasDamage || reservation.requiredCleaning || reservation.requiredRepairs;

    return (
        <Card
            sx={{
                width: "100%",
                background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                border: hasIssues
                    ? '2px solid rgba(255, 152, 0, 0.5)'
                    : '1px solid rgba(255, 255, 255, 0.1)',
                borderRadius: '20px',
                transition: 'all 0.3s ease',
                '&:hover': {
                    transform: 'translateY(-2px)',
                    boxShadow: '0 8px 32px rgba(102, 126, 234, 0.2)'
                }
            }}
        >
            <CardContent sx={{ padding: '24px' }}>
                {/* Header Section */}
                <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
                    <Box display="flex" alignItems="center" gap={2}>
                        <Avatar sx={{
                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                            width: 48,
                            height: 48
                        }}>
                            <DirectionsCar />
                        </Avatar>
                        <Box>
                            <Typography variant="h6" sx={{ color: 'white', fontWeight: 'bold' }}>
                                Reservation #{reservation.reservationId}
                            </Typography>
                            <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                User ID: {reservation.userId}
                            </Typography>
                        </Box>
                    </Box>
                    <Stack direction="row" spacing={1}>
                        <Paper sx={{
                            background: statusStyle.bg,
                            border: `1px solid ${statusStyle.border}`,
                            borderRadius: '12px',
                            padding: '6px 12px',
                            display: 'flex',
                            alignItems: 'center',
                            gap: 0.5
                        }}>
                            {reservation.status === 'COMPLETED' ? <CheckCircle sx={{ fontSize: '16px', color: statusStyle.color }} /> : <Cancel sx={{ fontSize: '16px', color: statusStyle.color }} />}
                            <Typography sx={{ color: statusStyle.color, fontWeight: 'bold', fontSize: '14px' }}>
                                {reservation.status}
                            </Typography>
                        </Paper>
                        {hasIssues && (
                            <Paper sx={{
                                background: 'rgba(255, 152, 0, 0.1)',
                                border: '1px solid rgba(255, 152, 0, 0.3)',
                                borderRadius: '12px',
                                padding: '6px 12px',
                                display: 'flex',
                                alignItems: 'center',
                                gap: 0.5
                            }}>
                                <Warning sx={{ fontSize: '16px', color: '#FF9800' }} />
                                <Typography sx={{ color: '#FF9800', fontWeight: 'bold', fontSize: '14px' }}>
                                    Issues
                                </Typography>
                            </Paper>
                        )}
                    </Stack>
                </Box>

                {/* Basic Information */}
                <Grid container spacing={2} mb={3}>
                    <Grid size = {{ xs:12, md:6}}>
                        <Paper sx={{
                            background: 'rgba(255, 255, 255, 0.03)',
                            borderRadius: '12px',
                            padding: '16px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <Stack spacing={1.5}>
                                <Box display="flex" alignItems="center" gap={1}>
                                    <DirectionsCar sx={{ color: '#667eea', fontSize: '20px' }} />
                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                        License Plate
                                    </Typography>
                                </Box>
                                <Typography sx={{ color: 'white', fontWeight: 'bold', fontSize: '16px', ml: 4 }}>
                                    {reservation.licensePlate}
                                </Typography>

                                <Box display="flex" alignItems="center" gap={1} mt={2}>
                                    <CalendarToday sx={{ color: '#764ba2', fontSize: '20px' }} />
                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                        Period
                                    </Typography>
                                </Box>
                                <Typography sx={{ color: 'white', fontSize: '14px', ml: 4 }}>
                                    {formatDate(reservation.startDate)} - {formatDate(reservation.scheduledEndDate)}
                                </Typography>
                            </Stack>
                        </Paper>
                    </Grid>

                    <Grid size = {{ xs:12, md:6}}>
                        <Paper sx={{
                            background: 'rgba(255, 255, 255, 0.03)',
                            borderRadius: '12px',
                            padding: '16px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <Stack spacing={1.5}>
                                <Box display="flex" alignItems="center" gap={1}>
                                    <LocationOn sx={{ color: '#4CAF50', fontSize: '20px' }} />
                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                        Pickup
                                    </Typography>
                                </Box>
                                <Typography sx={{ color: 'white', fontWeight: 'bold', fontSize: '14px', ml: 4 }}>
                                    {reservation.pickupAddress}
                                </Typography>

                                <Box display="flex" alignItems="center" gap={1} mt={2}>
                                    <LocationOn sx={{ color: '#F44336', fontSize: '20px' }} />
                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                        Return
                                    </Typography>
                                </Box>
                                <Typography sx={{ color: 'white', fontWeight: 'bold', fontSize: '14px', ml: 4 }}>
                                    {reservation.pickoffAddress}
                                </Typography>

                                {reservation.deliveredDate && (
                                    <>
                                        <Box display="flex" alignItems="center" gap={1} mt={2}>
                                            <CalendarToday sx={{ color: '#2196F3', fontSize: '20px' }} />
                                            <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                                Delivered
                                            </Typography>
                                        </Box>
                                        <Typography sx={{ color: 'white', fontSize: '14px', ml: 4 }}>
                                            {formatDate(reservation.deliveredDate, null)}
                                        </Typography>
                                    </>
                                )}
                            </Stack>
                        </Paper>
                    </Grid>
                </Grid>

                {/* Customer Rating */}
                <Paper sx={{
                    background: 'linear-gradient(135deg, rgba(255, 193, 7, 0.1), rgba(255, 152, 0, 0.1))',
                    borderRadius: '12px',
                    padding: '16px',
                    border: '1px solid rgba(255, 193, 7, 0.3)',
                    mb: 3
                }}>
                    <Box display="flex" alignItems="center" gap={2} flexWrap="wrap">
                        <Avatar sx={{ background: 'rgba(255, 193, 7, 0.2)' }}>
                            <Star sx={{ color: '#FFC107' }} />
                        </Avatar>
                        <Box flex={1}>
                            <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.7)', mb: 1 }}>
                                Customer Rating
                            </Typography>
                            <Box display="flex" alignItems="center" gap={2}>
                                <Rating
                                    value={reservation.vehicleEvaluation! / 2}
                                    precision={0.5}
                                    size="medium"
                                    readOnly
                                    sx={{
                                        '& .MuiRating-iconFilled': {
                                            color: '#FFC107'
                                        }
                                    }}
                                />
                                <Typography sx={{ color: 'white', fontWeight: 'bold', fontSize: '18px' }}>
                                    {reservation.vehicleEvaluation}/10
                                </Typography>
                            </Box>
                        </Box>
                    </Box>
                </Paper>

                {/* Checkout Details Accordion */}
                <Accordion sx={{
                    background: 'rgba(255, 255, 255, 0.03)',
                    borderRadius: '12px !important',
                    border: '1px solid rgba(255, 255, 255, 0.1)',
                    '&:before': {
                        display: 'none'
                    },
                    '& .MuiAccordionSummary-root': {
                        borderRadius: '12px'
                    }
                }}>
                    <AccordionSummary
                        expandIcon={<ExpandMore sx={{ color: 'white' }} />}
                        sx={{
                            '& .MuiAccordionSummary-content': {
                                margin: '12px 0'
                            }
                        }}
                    >
                        <Typography variant="h6" sx={{ color: 'white', fontWeight: 'bold' }}>
                            Checkout Details & Assessment
                        </Typography>
                    </AccordionSummary>
                    <AccordionDetails sx={{ pt: 2 }}>
                        <Grid container spacing={3}>
                            {/* Vehicle Condition */}
                            <Grid size = {{ xs:12, md:6}}>
                                <Paper sx={{
                                    background: 'rgba(255, 255, 255, 0.05)',
                                    borderRadius: '12px',
                                    padding: '16px',
                                    border: '1px solid rgba(255, 255, 255, 0.1)'
                                }}>
                                    <Typography variant="subtitle1" sx={{ color: 'white', fontWeight: 'bold', mb: 2 }}>
                                        Vehicle Condition
                                    </Typography>

                                    {/* Mileage Information */}
                                    {(reservation.kilometersDriven !== null || reservation.finalKilometers !== null) && (
                                        <Box mb={2}>
                                            <Box display="flex" alignItems="center" gap={1} mb={1}>
                                                <Speed sx={{ color: '#667eea', fontSize: '20px' }} />
                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.7)', fontWeight: 'bold' }}>
                                                    Mileage
                                                </Typography>
                                            </Box>
                                            <Box ml={4}>
                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.8)', mb: 0.5 }}>
                                                    Driven: {reservation.kilometersDriven || 'N/A'} km
                                                </Typography>
                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                                                    Final: {reservation.finalKilometers || 'N/A'} km
                                                </Typography>
                                            </Box>
                                        </Box>
                                    )}

                                    {/* Cleanliness */}
                                    {reservation.cleanlinessScore && (
                                        <Box mb={2}>
                                            <Box display="flex" alignItems="center" gap={1} mb={1}>
                                                <LocalCarWash sx={{ color: '#2196F3', fontSize: '20px' }} />
                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.7)', fontWeight: 'bold' }}>
                                                    Cleanliness: {reservation.cleanlinessScore}/10
                                                </Typography>
                                            </Box>
                                            {reservation.cleanlinessNotes && (
                                                <Paper sx={{
                                                    background: 'rgba(33, 150, 243, 0.1)',
                                                    border: '1px solid rgba(33, 150, 243, 0.2)',
                                                    borderRadius: '8px',
                                                    padding: '8px 12px',
                                                    ml: 4
                                                }}>
                                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.9)', fontSize: '13px' }}>
                                                        {reservation.cleanlinessNotes}
                                                    </Typography>
                                                </Paper>
                                            )}
                                        </Box>
                                    )}

                                    {/* Damage Assessment */}
                                    {reservation.hasDamage && (
                                        <Box>
                                            <Box display="flex" alignItems="center" gap={1} mb={1}>
                                                <Warning sx={{ color: '#F44336', fontSize: '20px' }} />
                                                <Typography variant="body2" sx={{ color: '#F44336', fontWeight: 'bold' }}>
                                                    Damage Reported
                                                </Typography>
                                            </Box>
                                            {reservation.damageAssessment && (
                                                <Paper sx={{
                                                    background: 'rgba(244, 67, 54, 0.1)',
                                                    border: '1px solid rgba(244, 67, 54, 0.3)',
                                                    borderRadius: '8px',
                                                    padding: '8px 12px',
                                                    ml: 4
                                                }}>
                                                    <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.9)', fontSize: '13px' }}>
                                                        {reservation.damageAssessment}
                                                    </Typography>
                                                </Paper>
                                            )}
                                        </Box>
                                    )}
                                </Paper>
                            </Grid>

                            {/* Service Requirements */}
                            <Grid size = {{ xs:12, md:6}}>
                                <Paper sx={{
                                    background: 'rgba(255, 255, 255, 0.05)',
                                    borderRadius: '12px',
                                    padding: '16px',
                                    border: '1px solid rgba(255, 255, 255, 0.1)'
                                }}>
                                    <Typography variant="subtitle1" sx={{ color: 'white', fontWeight: 'bold', mb: 2 }}>
                                        Service Requirements
                                    </Typography>

                                    {reservation.requiredCleaning && (
                                        <Box mb={2}>
                                            <Box display="flex" alignItems="center" gap={1} mb={1}>
                                                <LocalCarWash sx={{ color: '#FF9800', fontSize: '20px' }} />
                                                <Typography variant="body2" sx={{ color: '#FF9800', fontWeight: 'bold' }}>
                                                    Cleaning Required
                                                </Typography>
                                            </Box>
                                            {reservation.estimatedCleaningTime && (
                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.7)', ml: 4, fontSize: '13px' }}>
                                                    Est. time: {reservation.estimatedCleaningTime}h
                                                </Typography>
                                            )}
                                        </Box>
                                    )}

                                    {reservation.requiredRepairs && (
                                        <Box mb={2}>
                                            <Box display="flex" alignItems="center" gap={1} mb={1}>
                                                <Build sx={{ color: '#F44336', fontSize: '20px' }} />
                                                <Typography variant="body2" sx={{ color: '#F44336', fontWeight: 'bold' }}>
                                                    Repairs Required
                                                </Typography>
                                            </Box>
                                            {reservation.estimatedRepairTime && (
                                                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.7)', ml: 4, fontSize: '13px' }}>
                                                    Est. time: {reservation.estimatedRepairTime}h
                                                </Typography>
                                            )}
                                        </Box>
                                    )}

                                    {!reservation.requiredCleaning && !reservation.requiredRepairs && (
                                        <Box display="flex" alignItems="center" gap={1}>
                                            <CheckCircle sx={{ color: '#4CAF50', fontSize: '20px' }} />
                                            <Typography variant="body2" sx={{ color: '#4CAF50', fontWeight: 'bold' }}>
                                                No additional services required
                                            </Typography>
                                        </Box>
                                    )}
                                </Paper>
                            </Grid>

                            {/* Assessment Description */}
                            {reservation.evaluationDescription && (
                                <Grid size = {{ xs:12}}>
                                    <Divider sx={{ my: 1, borderColor: 'rgba(255, 255, 255, 0.1)' }} />
                                    <Typography variant="subtitle1" sx={{ color: 'white', fontWeight: 'bold', mb: 2 }}>
                                        Customer Assessment
                                    </Typography>
                                    <Paper sx={{
                                        background: 'rgba(103, 126, 234, 0.1)',
                                        border: '1px solid rgba(103, 126, 234, 0.2)',
                                        borderRadius: '12px',
                                        padding: '16px'
                                    }}>
                                        <Typography
                                            variant="body2"
                                            sx={{
                                                color: 'rgba(255, 255, 255, 0.9)',
                                                whiteSpace: "pre-wrap",
                                                lineHeight: 1.6
                                            }}
                                        >
                                            {reservation.evaluationDescription}
                                        </Typography>
                                    </Paper>
                                </Grid>
                            )}

                            {/* Staff Notes */}
                            {reservation.staffNotes && (
                                <Grid size = {{ xs:12}}>
                                    <Typography variant="subtitle1" sx={{ color: 'white', fontWeight: 'bold', mb: 2 }}>
                                        Staff Notes
                                    </Typography>
                                    <Paper sx={{
                                        background: 'rgba(33, 150, 243, 0.1)',
                                        border: '1px solid rgba(33, 150, 243, 0.2)',
                                        borderRadius: '12px',
                                        padding: '16px'
                                    }}>
                                        <Typography
                                            variant="body2"
                                            sx={{
                                                color: 'rgba(255, 255, 255, 0.9)',
                                                whiteSpace: "pre-wrap",
                                                lineHeight: 1.6
                                            }}
                                        >
                                            {reservation.staffNotes}
                                        </Typography>
                                    </Paper>
                                </Grid>
                            )}
                        </Grid>
                    </AccordionDetails>
                </Accordion>
            </CardContent>
        </Card>
    );
};

export default PastReservationCard;