import React, { useEffect, useState } from 'react';
import {getOptimizedVehiclesForReassignment} from "../services/carAPI.ts";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import { SvgIconProps } from '@mui/material/SvgIcon';
import {
    Alert,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    Divider,
    Grid,
    IconButton,
    LinearProgress,
    Paper,
    Stack,
    Tab,
    Tabs,
    Typography,
    Fade,
    Grow
} from '@mui/material';
import {
    Build,
    CheckCircle,
    DirectionsCar,
    Error,
    Speed,
    Star,
    TrendingUp,
    Warning,
    Close,
    Autorenew,
    Schedule,
    EventAvailable,
    LocalCarWash,
    Construction
} from '@mui/icons-material';

interface OptimizedVehicle {
    id: number;
    licensePlate: string;
    carModel: string;
    availability: string;
    kilometersTravelled: number;
    minimumScore: number;
    pendingCleaning: boolean;
    pendingRepairs: boolean;
    optimizationScore: number;
    mileageScore: number;
    utilizationScore: number;
    maintenanceScore: number;
    availabilityScore: number;
    daysSinceLastUse: number | null;
    averageDailyKm: number | null;
    upcomingMaintenanceInDays: number | null;
    totalReservationsLast30Days: number;
    recommendation: 'EXCELLENT' | 'GOOD' | 'ACCEPTABLE' | 'AVOID';
    reasonForRecommendation: string;
}

interface OptimizedVehicleDialogProps {
    open: boolean;
    onClose: () => void;
    onSelectVehicle: (vehicleId: number) => void;
    reservationId: number;
    isLoading: boolean;
}

type RecommendationConfig = {
    color: string;
    gradient: string;
    icon: React.ReactElement<SvgIconProps>;
    label: string;
};




const OptimizedVehicleDialog: React.FC<OptimizedVehicleDialogProps> = ({
    open,
    onClose,
    onSelectVehicle,
    reservationId,
    isLoading
}) => {
    const {user} = useUserRoleContext();
    const [vehicles, setVehicles] = useState<OptimizedVehicle[]>([]);
    const [loading, setLoading] = useState(false);
    const [selectedVehicle, setSelectedVehicle] = useState<number | null>(null);
    const [tabValue, setTabValue] = useState(0);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (open && reservationId) {
            fetchOptimizedVehicles();
        }
    }, [open, reservationId]);

    const fetchOptimizedVehicles = async () => {
        setLoading(true);
        setError(null);
        try {
              const data = await getOptimizedVehiclesForReassignment(reservationId, user?.csrf ? user.csrf : "")
              setVehicles(data);
        } catch (error) {
              setError('Unable to load optimized vehicle recommendations');
              console.error('Error fetching optimized vehicles:', error);
        } finally {
              setLoading(false);
        }
    };

    const getRecommendationConfig = (
        recommendation: OptimizedVehicle['recommendation']
    ): RecommendationConfig => {
        switch (recommendation) {
            case 'EXCELLENT':
                return {
                    color: '#4CAF50',
                    gradient: 'linear-gradient(135deg, #4CAF50 0%, #45a049 100%)',
                    icon: <CheckCircle />,   // <-- è già un SvgIcon MUI
                    label: 'Excellent Choice'
                };
            case 'GOOD':
                return {
                    color: '#2196F3',
                    gradient: 'linear-gradient(135deg, #2196F3 0%, #1976D2 100%)',
                    icon: <Star />,
                    label: 'Good Choice'
                };
            case 'ACCEPTABLE':
                return {
                    color: '#FF9800',
                    gradient: 'linear-gradient(135deg, #FF9800 0%, #F57C00 100%)',
                    icon: <Warning />,
                    label: 'Acceptable'
                };
            case 'AVOID':
                return {
                    color: '#F44336',
                    gradient: 'linear-gradient(135deg, #F44336 0%, #D32F2F 100%)',
                    icon: <Error />,
                    label: 'Not Recommended'
                };
        }
    };

    const MetricBar = ({
        label,
        value,
        color,
        icon
    }: {
        label: string;
        value: number;
        color: string;
        icon: React.ReactNode
    }) => (
        <Box sx={{ mb: 2 }}>
            <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
                <Box sx={{ color: color, display: 'flex', mr: 1 }}>{icon}</Box>
                <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.9)', fontWeight: 500 }}>
                    {label}
                </Typography>
                <Typography variant="body2" sx={{ ml: 'auto', fontWeight: 'bold', color: color }}>
                     {Math.round(value)}/100
                </Typography>
            </Box>
            <LinearProgress
                variant="determinate"
                value={value}
                sx={{
                    height: 8,
                    borderRadius: 4,
                    backgroundColor: 'rgba(255, 255, 255, 0.1)',
                    '& .MuiLinearProgress-bar': {
                        background: `linear-gradient(90deg, ${color}88 0%, ${color} 100%)`,
                        borderRadius: 4
                    }
                }}
            />
        </Box>
    );

    const VehicleCard = ({ vehicle }: { vehicle: OptimizedVehicle }) => {
        const config = getRecommendationConfig(vehicle.recommendation);
        const isSelected = selectedVehicle === vehicle.id;

        return (
            <Card
                sx={{
                    mb: 2,
                    cursor: 'pointer',
                    background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                    border: isSelected ? `2px solid ${config.color}` : '1px solid rgba(255, 255, 255, 0.1)',
                    borderRadius: '20px',
                    transition: 'all 0.3s ease',
                    position: 'relative',
                    overflow: 'hidden',
                    '&:hover': {
                        transform: 'translateY(-2px)',
                        boxShadow: `0 8px 32px ${config.color}40`,
                        borderColor: config.color
                    },
                    '&::before': isSelected ? {
                        content: '""',
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        height: '4px',
                        background: config.gradient
                    } : {}
                }}
                onClick={() => setSelectedVehicle(vehicle.id)}
            >
                <CardContent sx={{ p: 3 }}>
                    {/* Header */}
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                        <Box sx={{ flex: 1 }}>
                            <Typography variant="h5" sx={{
                                color: 'white',
                                fontWeight: 'bold',
                                mb: 1,
                                letterSpacing: '0.5px'
                            }}>
                                {vehicle.licensePlate}
                            </Typography>
                            <Typography variant="body1" sx={{ color: 'rgba(255, 255, 255, 0.7)', mb: 2 }}>
                                {vehicle.carModel}
                            </Typography>
                            <Stack direction="row" spacing={1} flexWrap="wrap">
                                <Chip
                                    size="small"
                                    label={`${Math.round(vehicle.kilometersTravelled).toLocaleString()} km`}
                                    icon={<Speed sx={{ color: '#667eea !important' }} />}
                                    sx={{
                                        background: 'rgba(102, 126, 234, 0.2)',
                                        color: '#667eea',
                                        fontWeight: 'bold',
                                        border: '1px solid rgba(102, 126, 234, 0.3)'
                                    }}
                                />
                                {vehicle.pendingCleaning && (
                                    <Chip
                                        size="small"
                                        label="Cleaning"
                                        icon={<LocalCarWash sx={{ fontSize: '16px !important' }} />}
                                        sx={{
                                            background: 'rgba(255, 152, 0, 0.2)',
                                            color: '#FF9800',
                                            fontWeight: 'bold',
                                            border: '1px solid rgba(255, 152, 0, 0.3)'
                                        }}
                                    />
                                )}
                                {vehicle.pendingRepairs && (
                                    <Chip
                                        size="small"
                                        label="Repairs"
                                        icon={<Construction sx={{ fontSize: '16px !important' }} />}
                                        sx={{
                                            background: 'rgba(244, 67, 54, 0.2)',
                                            color: '#F44336',
                                            fontWeight: 'bold',
                                            border: '1px solid rgba(244, 67, 54, 0.3)'
                                        }}
                                    />
                                )}
                            </Stack>
                        </Box>
                        <Box sx={{ textAlign: 'right', ml: 2 }}>
                            <Paper sx={{
                                background: config.gradient,
                                borderRadius: '16px',
                                padding: '12px 16px',
                                mb: 1
                            }}>
                                <Typography variant="h6"  sx={{
                                    color: 'white',
                                    fontWeight: 'bold',
                                    lineHeight: 1
                                }}>
                                    {Math.round(vehicle.optimizationScore)} Score
                                </Typography>
                            </Paper>
                            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                                {config.icon && React.cloneElement(config.icon, {
                                    sx: { color: config.color, mr: 0.5 }
                                })}
                                <Typography variant="caption" sx={{
                                    color: config.color,
                                    fontWeight: 'bold',
                                    fontSize: '11px'
                                }}>
                                    {config.label}
                                </Typography>
                            </Box>
                        </Box>
                    </Box>

                    {/* Recommendation Alert */}
                    <Alert
                        severity={
                            vehicle.recommendation === 'EXCELLENT' ? 'success' :
                            vehicle.recommendation === 'GOOD' ? 'info' :
                            vehicle.recommendation === 'ACCEPTABLE' ? 'warning' : 'error'
                        }
                        icon={config.icon}
                        sx={{
                            mb: 2,
                            borderRadius: '12px',
                            background: `${config.color}20`,
                            border: `1px solid ${config.color}40`,
                            '& .MuiAlert-message': { color: 'white' }
                        }}
                    >
                        {vehicle.reasonForRecommendation}
                    </Alert>

                    {/* Metrics */}
                    <Grid container spacing={2}>
                        <Grid>
                            <MetricBar
                                label="Mileage Balance"
                                value={vehicle.mileageScore}
                                color="#4CAF50"
                                icon={<Speed fontSize="small" />}
                            />
                            <MetricBar
                                label="Fleet Utilization"
                                value={vehicle.utilizationScore}
                                color="#2196F3"
                                icon={<TrendingUp fontSize="small" />}
                            />
                        </Grid>
                        <Grid>
                            <MetricBar
                                label="Maintenance"
                                value={vehicle.maintenanceScore}
                                color="#FF9800"
                                icon={<Build fontSize="small" />}
                            />
                            <MetricBar
                                label="Availability"
                                value={vehicle.availabilityScore}
                                color="#9C27B0"
                                icon={<DirectionsCar fontSize="small" />}
                            />
                        </Grid>
                    </Grid>

                    <Divider sx={{ my: 2, borderColor: 'rgba(255, 255, 255, 0.1)' }} />

                    {/* Stats */}
                    <Grid container spacing={2}>
                        <Grid>
                            <Paper sx={{
                                background: 'rgba(255, 255, 255, 0.05)',
                                borderRadius: '12px',
                                padding: '12px',
                                textAlign: 'center',
                                border: '1px solid rgba(255, 255, 255, 0.1)'
                            }}>
                                <Schedule sx={{ color: '#667eea', mb: 1 }} />
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', display: 'block' }}>
                                    Last Used
                                </Typography>
                                <Typography variant="body2" sx={{ color: 'white', fontWeight: 'bold' }}>
                                    {vehicle.daysSinceLastUse ? `${vehicle.daysSinceLastUse}d ago` : 'Never'}
                                </Typography>
                            </Paper>
                        </Grid>
                        <Grid>
                            <Paper sx={{
                                background: 'rgba(255, 255, 255, 0.05)',
                                borderRadius: '12px',
                                padding: '12px',
                                textAlign: 'center',
                                border: '1px solid rgba(255, 255, 255, 0.1)'
                            }}>
                                <Autorenew sx={{ color: '#4CAF50', mb: 1 }} />
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', display: 'block' }}>
                                    Rentals (30d)
                                </Typography>
                                <Typography variant="body2" sx={{ color: 'white', fontWeight: 'bold' }}>
                                    {vehicle.totalReservationsLast30Days}
                                </Typography>
                            </Paper>
                        </Grid>
                        <Grid>
                            <Paper sx={{
                                background: 'rgba(255, 255, 255, 0.05)',
                                borderRadius: '12px',
                                padding: '12px',
                                textAlign: 'center',
                                border: '1px solid rgba(255, 255, 255, 0.1)'
                            }}>
                                <EventAvailable sx={{ color: '#FF9800', mb: 1 }} />
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', display: 'block' }}>
                                    Maintenance
                                </Typography>
                                <Typography variant="body2" sx={{ color: 'white', fontWeight: 'bold' }}>
                                    {vehicle.upcomingMaintenanceInDays ? `${vehicle.upcomingMaintenanceInDays}d` : 'None'}
                                </Typography>
                            </Paper>
                        </Grid>
                    </Grid>
                </CardContent>
            </Card>
        );
    };

    const filteredVehicles = vehicles.filter(vehicle => {
        switch (tabValue) {
            case 1: return vehicle.recommendation === 'EXCELLENT';
            case 2: return vehicle.recommendation === 'GOOD';
            case 3: return ['ACCEPTABLE', 'AVOID'].includes(vehicle.recommendation);
            default: return true;
        }
    });

    return (
        <Dialog
            open={open}
            onClose={onClose}
            maxWidth="lg"
            fullWidth
            PaperProps={{
                sx: {
                    background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                    border: '1px solid rgba(255, 255, 255, 0.1)',
                    borderRadius: '24px',
                    maxHeight: '90vh'
                }
            }}
        >
            <DialogTitle sx={{
                background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                color: 'white',
                position: 'relative',
                padding: '24px 32px'
            }}>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <Box>
                        <Typography variant="h4" sx={{ fontWeight: 'bold', mb: 1 }}>
                            🚗 Fleet Optimization Assistant
                        </Typography>
                        <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.9)' }}>
                            AI-powered vehicle selection for optimal fleet management
                        </Typography>
                    </Box>
                    <IconButton
                        onClick={onClose}
                        sx={{
                            color: 'white',
                            '&:hover': { background: 'rgba(255, 255, 255, 0.1)' }
                        }}
                    >
                        <Close />
                    </IconButton>
                </Box>
            </DialogTitle>

            <DialogContent sx={{ padding: '24px 32px' }}>
                {loading ? (
                    <Box sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        justifyContent: 'center',
                        alignItems: 'center',
                        minHeight: 300
                    }}>
                        <CircularProgress
                            size={60}
                            sx={{ color: '#667eea', mb: 3 }}
                        />
                        <Typography variant="h6" sx={{ color: 'white', mb: 1 }}>
                            Analyzing Fleet Data...
                        </Typography>
                        <Typography variant="body2" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                            Optimizing vehicle selection based on mileage, utilization, and maintenance
                        </Typography>
                    </Box>
                ) : error ? (
                    <Alert
                        severity="error"
                        sx={{
                            borderRadius: '16px',
                            background: 'rgba(244, 67, 54, 0.1)',
                            border: '1px solid rgba(244, 67, 54, 0.3)',
                            '& .MuiAlert-message': { color: 'white' }
                        }}
                    >
                        {error}
                    </Alert>
                ) : (
                    <>
                        <Tabs
                            value={tabValue}
                            onChange={(_, newValue) => setTabValue(newValue)}
                            sx={{
                                mb: 3,
                                '& .MuiTab-root': {
                                    color: 'rgba(255, 255, 255, 0.6)',
                                    fontWeight: 'bold',
                                    textTransform: 'none',
                                    fontSize: '16px',
                                    '&.Mui-selected': {
                                        color: '#667eea'
                                    }
                                },
                                '& .MuiTabs-indicator': {
                                    background: 'linear-gradient(90deg, #667eea 0%, #764ba2 100%)',
                                    height: '3px',
                                    borderRadius: '3px'
                                }
                            }}
                        >
                            <Tab label={`All (${vehicles.length})`} />
                            <Tab label={`Excellent (${vehicles.filter(v => v.recommendation === 'EXCELLENT').length})`} />
                            <Tab label={`Good (${vehicles.filter(v => v.recommendation === 'GOOD').length})`} />
                            <Tab label={`Others (${vehicles.filter(v => ['ACCEPTABLE', 'AVOID'].includes(v.recommendation)).length})`} />
                        </Tabs>

                        {filteredVehicles.length === 0 ? (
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
                                    <DirectionsCar sx={{ fontSize: '32px', color: 'rgba(255, 255, 255, 0.5)' }} />
                                </Avatar>
                                <Typography variant="h6" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                                    No vehicles in this category
                                </Typography>
                            </Paper>
                        ) : (
                            <Box sx={{ maxHeight: '50vh', overflowY: 'auto', pr: 1 }}>
                                {filteredVehicles.map((vehicle, index) => (
                                    <Grow in timeout={500 + index * 100} key={vehicle.id}>
                                        <div>
                                            <VehicleCard vehicle={vehicle} />
                                        </div>
                                    </Grow>
                                ))}
                            </Box>
                        )}

                        {tabValue === 0 && vehicles.length > 0 && (
                            <Fade in timeout={1000}>
                                <Alert
                                    severity="info"
                                    icon={<Star />}
                                    sx={{
                                        mt: 2,
                                        borderRadius: '16px',
                                        background: 'rgba(33, 150, 243, 0.1)',
                                        border: '1px solid rgba(33, 150, 243, 0.3)',
                                        '& .MuiAlert-message': { color: 'white' }
                                    }}
                                >
                                    <Typography variant="body2">
                                        <strong>💡 Fleet Optimization Tip:</strong> Green vehicles maximize utilization and balance mileage distribution.
                                        Blue vehicles are excellent alternatives. The system considers maintenance schedules, cleaning requirements, and usage patterns.
                                    </Typography>
                                </Alert>
                            </Fade>
                        )}
                    </>
                )}
            </DialogContent>

            <DialogActions sx={{ padding: '16px 32px', background: 'rgba(0, 0, 0, 0.2)' }}>
                <Button
                    onClick={onClose}
                    sx={{
                        color: 'rgba(255, 255, 255, 0.7)',
                        textTransform: 'none',
                        fontWeight: 'bold',
                        borderRadius: '12px',
                        padding: '10px 24px',
                        '&:hover': {
                            background: 'rgba(255, 255, 255, 0.05)'
                        }
                    }}
                >
                    Cancel
                </Button>
                <Button
                    variant="contained"
                    onClick={() => selectedVehicle && onSelectVehicle(selectedVehicle)}
                    disabled={!selectedVehicle || isLoading}
                    startIcon={isLoading ? <CircularProgress size={16} /> : <CheckCircle />}
                    sx={{
                        background: selectedVehicle
                            ? getRecommendationConfig(vehicles.find(v => v.id === selectedVehicle)?.recommendation || 'GOOD').gradient
                            : 'rgba(255, 255, 255, 0.1)',
                        color: 'white',
                        fontWeight: 'bold',
                        textTransform: 'none',
                        borderRadius: '12px',
                        padding: '10px 24px',
                        '&:hover': {
                            boxShadow: '0 8px 24px rgba(102, 126, 234, 0.4)'
                        },
                        '&:disabled': {
                            background: 'rgba(255, 255, 255, 0.05)',
                            color: 'rgba(255, 255, 255, 0.3)'
                        }
                    }}
                >
                    {isLoading ? 'Assigning Vehicle...' : 'Assign Selected Vehicle'}
                </Button>
            </DialogActions>
        </Dialog>
    );
};

export default OptimizedVehicleDialog;