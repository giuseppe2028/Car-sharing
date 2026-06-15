import React from 'react';
import { Card, CardContent, Typography, Box } from '@mui/material';
import { Stars } from '@mui/icons-material';

interface EligibilityScoreCardProps {
    score: number;
}

const EligibilityScoreCard: React.FC<EligibilityScoreCardProps> = ({ score }) => {
    return (
        <Card sx={{ mb: 3 }}>
            <CardContent>
                <Typography variant="h6">Eligibility Score</Typography>
                <Box display="flex" flexDirection="column" alignItems="center">
                    <Box position="relative" display="inline-flex" mb={2}>
                        <Box
                            sx={{
                                top: 0,
                                left: 0,
                                bottom: 0,
                                right: 0,
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                            }}
                        >
                            <Typography variant="h4" color="text.secondary">
                                {score}
                            </Typography>
                        </Box>
                    </Box>
                    <Box display="flex" alignItems="center">
                        <Stars color="primary" sx={{ mr: 1 }} />
                        <Typography>
                            {score > 3.9 ? 'Excellent' : score > 2.9 ? 'Good' : 'Needs Improvement'}
                        </Typography>
                    </Box>
                </Box>
            </CardContent>
        </Card>
    );
};

export default React.memo(EligibilityScoreCard);
