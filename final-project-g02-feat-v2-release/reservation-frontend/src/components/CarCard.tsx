import React from "react";
import { CarModel } from "../models/CarModel";
import { Button, Card, CardContent, Typography, Box, Chip, Divider } from "@mui/material";
import { useNavigate } from "react-router-dom";
import { useUserRoleContext } from "../context/UserRoleContext";
import LocalGasStationIcon from '@mui/icons-material/LocalGasStation';
import DirectionsCarFilledIcon from '@mui/icons-material/DirectionsCarFilled';
import AirlineSeatReclineNormalIcon from '@mui/icons-material/AirlineSeatReclineNormal';
import SpeedIcon from '@mui/icons-material/Speed';
import AcUnitIcon from '@mui/icons-material/AcUnit';
import CalendarTodayIcon from '@mui/icons-material/CalendarToday';
import "../styles/CarCard.css";

interface CarCardProps {
    car?: CarModel;
    onClick: () => void;
}

function CarCard({ car, onClick }: CarCardProps) {
    const navigate = useNavigate();
    const { user } = useUserRoleContext();
    const isCustomer = user?.role === "CUSTOMER";
    const carImagePath =  import.meta.env.VITE_ENV === 'docker' ? '../../car-1.png' : "http://localhost:8083/static/car-1.png";
    if (!car) {
        return <div>No car data available</div>;
    }

    const handleRentClick = (e: React.MouseEvent) => {
        e.stopPropagation();
        navigate(`/rent-car-model/${car.id}`);
    };

    return (
        <Card
            className="enhanced-car-card"
            onClick={onClick}
            sx={{
                background: 'linear-gradient(145deg, #1a1a2e, #16213e)',
                border: '1px solid rgba(255, 255, 255, 0.1)',
                borderRadius: '16px',
                overflow: 'hidden',
                cursor: 'pointer',
                transition: 'all 0.3s ease',
                position: 'relative',
                '&:hover': {
                    transform: 'translateY(-8px)',
                    boxShadow: '0 20px 40px rgba(0, 0, 0, 0.4)',
                    border: '1px solid rgba(255, 255, 255, 0.2)',
                }
            }}
        >
            {/* Header con gradient */}
            <Box
                sx={{
                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                    padding: '20px',
                    position: 'relative',
                    overflow: 'hidden'
                }}
            >
                <Box
                    sx={{
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: 'url("data:image/svg+xml,<svg xmlns=\'http://www.w3.org/2000/svg\' viewBox=\'0 0 100 100\'><circle cx=\'50\' cy=\'50\' r=\'50\' fill=\'none\' stroke=\'rgba(255,255,255,0.1)\' stroke-width=\'0.5\'/></svg>") repeat',
                        opacity: 0.3
                    }}
                />
                <Typography
                    variant="h5"
                    sx={{
                        fontWeight: 'bold',
                        color: 'white',
                        position: 'relative',
                        zIndex: 1
                    }}
                >
                    {car.brand}
                </Typography>
                <Typography
                    variant="h6"
                    sx={{
                        color: 'rgba(255, 255, 255, 0.9)',
                        position: 'relative',
                        zIndex: 1,
                        marginBottom: 1
                    }}
                >
                    {car.model}
                </Typography>

                <Box sx={{ display: 'flex', gap: 1, position: 'relative', zIndex: 1 }}>
                    <Chip
                        icon={<CalendarTodayIcon sx={{ color: 'white !important' }} />}
                        label={car.modelYear}
                        size="small"
                        sx={{
                            background: 'rgba(255, 255, 255, 0.2)',
                            color: 'white',
                            backdropFilter: 'blur(10px)',
                            border: '1px solid rgba(255, 255, 255, 0.3)'
                        }}
                    />
                    <Chip
                        label={car.category}
                        size="small"
                        sx={{
                            background: 'rgba(255, 255, 255, 0.2)',
                            color: 'white',
                            backdropFilter: 'blur(10px)',
                            border: '1px solid rgba(255, 255, 255, 0.3)'
                        }}
                    />
                </Box>
            </Box>

            <CardContent sx={{ padding: '24px', background: 'transparent' }}>
                {/* Immagine con overlay */}
                <Box
                    sx={{
                        position: 'relative',
                        borderRadius: '12px',
                        overflow: 'hidden',
                        marginBottom: 3,
                        background: 'linear-gradient(45deg, rgba(255,255,255,0.05), rgba(255,255,255,0.1))',
                        border: '1px solid rgba(255, 255, 255, 0.1)'
                    }}
                >
                    <img
                        src={carImagePath}
                        alt="car"
                        style={{
                            width: '100%',
                            height: '200px',
                            objectFit: 'cover',
                            filter: 'brightness(1.1) contrast(1.1)'
                        }}
                    />
                    <Box
                        sx={{
                            position: 'absolute',
                            bottom: 16,
                            right: 16,
                            background: 'rgba(0, 0, 0, 0.7)',
                            backdropFilter: 'blur(10px)',
                            borderRadius: '12px',
                            padding: '8px 16px',
                            border: '1px solid rgba(255, 255, 255, 0.2)'
                        }}
                    >
                        <Typography variant="h6" sx={{ color: '#4CAF50', fontWeight: 'bold' }}>
                            €{car.dailyPrice}
                        </Typography>
                        <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.8)' }}>
                            per day
                        </Typography>
                    </Box>
                </Box>

                {/* Specifiche tecniche */}
                <Box sx={{ marginBottom: 3 }}>
                    <Typography variant="subtitle2" sx={{ color: 'rgba(255, 255, 255, 0.7)', marginBottom: 2 }}>
                        Specifications
                    </Typography>

                    <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 2 }}>
                        <Box sx={{
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                            padding: '8px 12px',
                            background: 'rgba(255, 255, 255, 0.05)',
                            borderRadius: '8px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <LocalGasStationIcon sx={{ color: '#FF6B6B', fontSize: '20px' }} />
                            <Typography variant="body2" sx={{ color: 'white' }}>
                                {car.engineType}
                            </Typography>
                        </Box>

                        <Box sx={{
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                            padding: '8px 12px',
                            background: 'rgba(255, 255, 255, 0.05)',
                            borderRadius: '8px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <DirectionsCarFilledIcon sx={{ color: '#4ECDC4', fontSize: '20px' }} />
                            <Typography variant="body2" sx={{ color: 'white' }}>
                                {car.transmission}
                            </Typography>
                        </Box>

                        <Box sx={{
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                            padding: '8px 12px',
                            background: 'rgba(255, 255, 255, 0.05)',
                            borderRadius: '8px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <AirlineSeatReclineNormalIcon sx={{ color: '#45B7D1', fontSize: '20px' }} />
                            <Typography variant="body2" sx={{ color: 'white' }}>
                                {car.seats} seats
                            </Typography>
                        </Box>

                        <Box sx={{
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                            padding: '8px 12px',
                            background: 'rgba(255, 255, 255, 0.05)',
                            borderRadius: '8px',
                            border: '1px solid rgba(255, 255, 255, 0.1)'
                        }}>
                            <SpeedIcon sx={{ color: '#FFA726', fontSize: '20px' }} />
                            <Typography variant="body2" sx={{ color: 'white' }}>
                                {car.displacement}cc
                            </Typography>
                        </Box>
                    </Box>
                </Box>

                {/* Features */}
                {car.airConditioning && (
                    <Box sx={{ marginBottom: 3 }}>
                        <Chip
                            icon={<AcUnitIcon sx={{ color: 'white !important' }} />}
                            label="Air Conditioning"
                            size="small"
                            sx={{
                                background: 'linear-gradient(45deg, #2196F3, #21CBF3)',
                                color: 'white',
                                border: 'none'
                            }}
                        />
                    </Box>
                )}

                {/* Divider */}
                <Divider sx={{
                    marginY: 3,
                    borderColor: 'rgba(255, 255, 255, 0.1)',
                    background: 'linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent)'
                }} />

                {/* Action Button per CUSTOMER */}
                {isCustomer && (
                    <Button
                        variant="contained"
                        fullWidth
                        onClick={handleRentClick}
                        sx={{
                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                            color: 'white',
                            fontWeight: 'bold',
                            padding: '12px 0',
                            borderRadius: '12px',
                            textTransform: 'none',
                            fontSize: '16px',
                            boxShadow: '0 4px 15px rgba(102, 126, 234, 0.4)',
                            transition: 'all 0.3s ease',
                            '&:hover': {
                                background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                boxShadow: '0 6px 20px rgba(102, 126, 234, 0.6)',
                                transform: 'translateY(-2px)'
                            }
                        }}
                    >
                        Rent This Model
                    </Button>
                )}

                {/* Segment info */}
                <Typography
                    variant="caption"
                    sx={{
                        color: 'rgba(255, 255, 255, 0.6)',
                        textAlign: 'center',
                        display: 'block',
                        marginTop: isCustomer ? 2 : 0
                    }}
                >
                    {car.segment} Segment
                </Typography>
            </CardContent>
        </Card>
    );
}

export default CarCard;