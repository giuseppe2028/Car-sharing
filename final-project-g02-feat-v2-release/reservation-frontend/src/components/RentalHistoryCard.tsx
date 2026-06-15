import React from 'react';
import { Card, CardContent, Typography, Button, Box, Chip } from '@mui/material';
import { DirectionsCar } from '@mui/icons-material';
import { History } from '@mui/icons-material';

interface RentalHistoryCardProps {
    numRentals: number;
    onViewHistory: () => void;
}

const RentalHistoryCard: React.FC<RentalHistoryCardProps> = ({ numRentals, onViewHistory }) => {
    return (
        <Card>
            <CardContent>
                <Box display="flex" alignItems="center" mb={1}>
                    <DirectionsCar color="primary" sx={{ mr: 1 }} />
                    <Typography variant="h6">Rental History</Typography>
                </Box>
                <Box display="flex" justifyContent="center" mt={2}>
                    <Chip label={`${numRentals} Total Rentals`} color="primary" variant="outlined" />
                </Box>
                <Typography variant="body2" color="textSecondary" align="center" sx={{ mt: 2 }}>
                    Your rental activity affects your eligibility score
                </Typography>

                {/* Aggiungi il pulsante per navigare alla cronologia noleggi */}
                <Box display="flex" justifyContent="center" mt={2}>
                    <Button
                        variant="contained"
                        color="primary"
                        startIcon={<History />}
                        onClick={onViewHistory}
                        fullWidth
                    >
                        View Rental History
                    </Button>
                </Box>
            </CardContent>
        </Card>
    );
};

export default React.memo(RentalHistoryCard);
