import React, { useState, useEffect } from 'react';
import {
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    Button,
    TextField,
    Slider,
    Typography,
    Checkbox,
    FormControlLabel,
    Alert,
    CircularProgress,
    Box,
    Paper,
    Stack,
    IconButton,
} from '@mui/material';
import { DateTimePicker } from '@mui/x-date-pickers/DateTimePicker';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns';
import { Plus, Trash2 } from 'lucide-react';

interface MaintenanceRecord {
    description: string;
    scheduledMaintenanceDate: Date;
    endMaintenanceDate:Date;
}

interface CheckoutFormData {
    vehicleEvaluation: number;
    vehicleEvaluationDescription: string;
    kilometersDriven: number;
    finalKilometers: number;
    cleanlinessScore: number;
    cleanlinessNotes: string;
    damageAssessment: string;
    hasDamage: boolean;
    actualReturnDate: Date;
    staffNotes: string;
    maintenanceRecords: MaintenanceRecord[];
}

interface CheckoutDialogProps {
    open: boolean;
    onClose: () => void;
    onSubmit: (data: CheckoutFormData) => void;
    isLoading: boolean;
    reservation?: {
        reservationId: number;
        userId: number;
        scheduledEndDate: string;
        vehicleId: number;
        startingKilometers?: number;
    } | null;
}

const CheckoutDialog: React.FC<CheckoutDialogProps> = ({
                                                           open,
                                                           onClose,
                                                           onSubmit,
                                                           isLoading,
                                                           reservation
                                                       }) => {
    const [formData, setFormData] = useState<CheckoutFormData>({
        vehicleEvaluation: 5,
        vehicleEvaluationDescription: '',
        kilometersDriven: 0,
        finalKilometers: reservation?.startingKilometers || 0,
        cleanlinessScore: 8,
        cleanlinessNotes: '',
        damageAssessment: '',
        hasDamage: false,
        actualReturnDate: new Date(),
        staffNotes: '',
        maintenanceRecords: []
    });

    const [warnings, setWarnings] = useState<string[]>([]);

    // Reset form when dialog opens with new reservation
    useEffect(() => {
        if (open && reservation) {
            setFormData({
                vehicleEvaluation: 5,
                vehicleEvaluationDescription: '',
                kilometersDriven: 0,
                finalKilometers: reservation.startingKilometers || 0,
                cleanlinessScore: 8,
                cleanlinessNotes: '',
                damageAssessment: '',
                hasDamage: false,
                actualReturnDate: new Date(),
                staffNotes: '',
                maintenanceRecords: []
            });
            setWarnings([]);
        }
    }, [open, reservation]);

    const handleInputChange = (field: keyof CheckoutFormData) => (
        event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement> | any
    ) => {
        const value = event.target ? event.target.value : event;

        setFormData(prev => {
            const newData = { ...prev, [field]: value };

            // Auto-calculate final kilometers
            if (field === 'kilometersDriven') {
                const kmDriven = parseInt(value || '0');
                newData.finalKilometers = (reservation?.startingKilometers || 0) + kmDriven;
            }

            return newData;
        });

        // Validate and show warnings
        validateForm({ ...formData, [field]: value });
    };

    const validateForm = (data: CheckoutFormData) => {
        const newWarnings: string[] = [];

        // Check if return is late
        if (reservation && data.actualReturnDate > new Date(reservation.scheduledEndDate)) {
            newWarnings.push('Vehicle returned late - this may affect customer reliability score');
        }

        // Check for damage without assessment
        if (data.hasDamage && !data.damageAssessment?.trim()) {
            newWarnings.push('Damage reported but no assessment provided');
        }

        // Check cleanliness score
        if (data.cleanlinessScore <= 5) {
            newWarnings.push('Low cleanliness score - consider scheduling cleaning maintenance');
        }

        // Check for unrealistic kilometers
        if (data.kilometersDriven > 2000) {
            newWarnings.push('Very high kilometers driven - please verify');
        }

        // Check maintenance records
        data.maintenanceRecords.forEach((record, index) => {
            if (!record.description.trim()) {
                newWarnings.push(`Maintenance record ${index + 1}: Description is required`);
            }
            if (record.scheduledMaintenanceDate < data.actualReturnDate) {
                newWarnings.push(`Maintenance record ${index + 1}: Scheduled date cannot be before return date`);
            }
        });

        setWarnings(newWarnings);
    };

    const handleSliderChange = (field: keyof CheckoutFormData) => (_: Event, value: number | number[]) => {
        handleInputChange(field)({ target: { value: value as number } });
    };

    const handleCheckboxChange = (field: keyof CheckoutFormData) => (event: React.ChangeEvent<HTMLInputElement>) => {
        handleInputChange(field)(event.target.checked);
    };

    const addMaintenanceRecord = () => {
        setFormData(prev => ({
            ...prev,
            maintenanceRecords: [
                ...prev.maintenanceRecords,
                {
                    description: '',
                    scheduledMaintenanceDate: new Date(prev.actualReturnDate.getTime() + 24 * 60 * 60 * 1000),
                    endMaintenanceDate:new Date(prev.actualReturnDate.getTime() + 48 * 60 * 60 * 1000),
                }
            ]
        }));
    };

    const removeMaintenanceRecord = (index: number) => {
        setFormData(prev => ({
            ...prev,
            maintenanceRecords: prev.maintenanceRecords.filter((_, i) => i !== index)
        }));
    };

    const updateMaintenanceRecord = (index: number, field: keyof MaintenanceRecord, value: any) => {
        setFormData(prev => ({
            ...prev,
            maintenanceRecords: prev.maintenanceRecords.map((record, i) =>
                i === index ? { ...record, [field]: value } : record
            )
        }));
        validateForm(formData);
    };

    const handleSubmit = () => {
        console.log(formData)
        onSubmit(formData);
    };

    useEffect(() => {
        console.log("formdata")
        console.log(formData)
    }, [formData]);

    const canSubmit = formData.vehicleEvaluationDescription.trim() &&
        formData.kilometersDriven >= 0 &&
        (!formData.hasDamage || (formData.damageAssessment?.trim() || '').length > 0) &&
        formData.maintenanceRecords.every(r => r.description.trim() && r.scheduledMaintenanceDate >= formData.actualReturnDate);

    if (!reservation) {
        return null;
    }

    return (
        <LocalizationProvider dateAdapter={AdapterDateFns}>
            <Dialog
                open={open}
                onClose={onClose}
                maxWidth="lg"
                fullWidth
                PaperProps={{
                    sx: {
                        background: 'linear-gradient(145deg, #1a1a2e 0%, #16213e 100%)',
                        borderRadius: '24px',
                        border: '1px solid rgba(255, 255, 255, 0.1)',
                    }
                }}
            >
                <DialogTitle sx={{
                    borderBottom: '1px solid rgba(255, 255, 255, 0.1)',
                    pb: 3
                }}>
                    <Typography sx={{
                        fontWeight: 'bold',
                        fontSize: '28px',
                        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                        WebkitBackgroundClip: 'text',
                        WebkitTextFillColor: 'transparent',
                        backgroundClip: 'text'
                    }}>
                        Car Checkout - Reservation #{reservation.reservationId}
                    </Typography>
                </DialogTitle>

                <DialogContent sx={{ mt: 3 }}>
                    {warnings.length > 0 && (
                        <Alert
                            severity="warning"
                            sx={{
                                mb: 3,
                                background: 'rgba(255, 152, 0, 0.1)',
                                border: '1px solid rgba(255, 152, 0, 0.3)',
                                borderRadius: '12px',
                                color: '#FF9800',
                                '& .MuiAlert-icon': {
                                    color: '#FF9800'
                                }
                            }}
                        >
                            {warnings.map((warning, index) => (
                                <div key={index}>{warning}</div>
                            ))}
                        </Alert>
                    )}

                    <Stack spacing={3}>
                        {/* Customer Reliability Assessment Section */}
                        <Paper sx={{
                            p: 3,
                            background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                            border: '1px solid rgba(255, 255, 255, 0.1)',
                            borderRadius: '16px',
                            boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)'
                        }}>
                            <Typography variant="h6" gutterBottom sx={{
                                color: '#667eea',
                                mb: 3,
                                fontWeight: 'bold'
                            }}>
                                Customer Reliability Assessment
                            </Typography>

                            <Stack spacing={3}>
                                <Box>
                                    <Typography gutterBottom sx={{
                                        fontWeight: 500,
                                        color: 'rgba(255, 255, 255, 0.9)'
                                    }}>
                                        Customer Reliability Score (1-10)
                                    </Typography>
                                    <Box sx={{ px: 2, mt: 2 }}>
                                        <Slider
                                            value={formData.vehicleEvaluation}
                                            onChange={handleSliderChange('vehicleEvaluation')}
                                            min={1}
                                            max={10}
                                            marks
                                            step={1}
                                            valueLabelDisplay="auto"
                                            sx={{
                                                mb: 1,
                                                color: '#667eea',
                                                '& .MuiSlider-thumb': {
                                                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                                                    boxShadow: '0 4px 12px rgba(102, 126, 234, 0.4)'
                                                },
                                                '& .MuiSlider-track': {
                                                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
                                                },
                                                '& .MuiSlider-mark': {
                                                    backgroundColor: 'rgba(255, 255, 255, 0.3)'
                                                }
                                            }}
                                        />
                                    </Box>
                                </Box>

                                <TextField
                                    fullWidth
                                    multiline
                                    rows={4}
                                    label="Overall Assessment Description"
                                    value={formData.vehicleEvaluationDescription}
                                    onChange={handleInputChange('vehicleEvaluationDescription')}
                                    required
                                    helperText="General description of the rental experience and customer behavior"
                                    variant="outlined"
                                    sx={{
                                        '& .MuiOutlinedInput-root': {
                                            color: 'white',
                                            background: 'rgba(255, 255, 255, 0.05)',
                                            borderRadius: '12px',
                                            '& fieldset': {
                                                borderColor: 'rgba(255, 255, 255, 0.2)'
                                            },
                                            '&:hover fieldset': {
                                                borderColor: 'rgba(102, 126, 234, 0.5)'
                                            },
                                            '&.Mui-focused fieldset': {
                                                borderColor: '#667eea'
                                            }
                                        },
                                        '& .MuiInputLabel-root': {
                                            color: 'rgba(255, 255, 255, 0.7)'
                                        },
                                        '& .MuiFormHelperText-root': {
                                            color: 'rgba(255, 255, 255, 0.5)'
                                        }
                                    }}
                                />
                            </Stack>
                        </Paper>

                        {/* Vehicle Condition Assessment Section */}
                        <Paper sx={{
                            p: 3,
                            background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                            border: '1px solid rgba(255, 255, 255, 0.1)',
                            borderRadius: '16px',
                            boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)'
                        }}>
                            <Typography variant="h6" gutterBottom sx={{
                                color: '#667eea',
                                mb: 3,
                                fontWeight: 'bold'
                            }}>
                                Vehicle Condition Assessment
                            </Typography>

                            <Stack spacing={4}>
                                {/* Kilometers Section */}
                                <Box>
                                    <Typography variant="subtitle1" gutterBottom sx={{
                                        fontWeight: 500,
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        mb: 2
                                    }}>
                                        Mileage Information
                                    </Typography>
                                    <TextField
                                        fullWidth
                                        type="number"
                                        label="Kilometers Driven"
                                        value={formData.kilometersDriven}
                                        onChange={handleInputChange('kilometersDriven')}
                                        inputProps={{ min: 0 }}
                                        helperText="Kilometers driven during this rental"
                                        required
                                        sx={{
                                            maxWidth: '400px',
                                            '& .MuiOutlinedInput-root': {
                                                color: 'white',
                                                background: 'rgba(255, 255, 255, 0.05)',
                                                borderRadius: '12px',
                                                '& fieldset': {
                                                    borderColor: 'rgba(255, 255, 255, 0.2)'
                                                },
                                                '&:hover fieldset': {
                                                    borderColor: 'rgba(102, 126, 234, 0.5)'
                                                },
                                                '&.Mui-focused fieldset': {
                                                    borderColor: '#667eea'
                                                }
                                            },
                                            '& .MuiInputLabel-root': {
                                                color: 'rgba(255, 255, 255, 0.7)'
                                            },
                                            '& .MuiFormHelperText-root': {
                                                color: 'rgba(255, 255, 255, 0.5)'
                                            }
                                        }}
                                    />
                                </Box>

                                {/* Cleanliness Section */}
                                <Box>
                                    <Typography variant="subtitle1" gutterBottom sx={{
                                        fontWeight: 500,
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        mb: 2
                                    }}>
                                        Cleanliness Assessment
                                    </Typography>
                                    <Stack spacing={3}>
                                        <Box>
                                            <Typography gutterBottom sx={{ color: 'rgba(255, 255, 255, 0.9)' }}>
                                                Cleanliness Score (1-10)
                                            </Typography>
                                            <Box sx={{ px: 2, mt: 1 }}>
                                                <Slider
                                                    value={formData.cleanlinessScore}
                                                    onChange={handleSliderChange('cleanlinessScore')}
                                                    min={1}
                                                    max={10}
                                                    marks
                                                    step={1}
                                                    valueLabelDisplay="auto"
                                                    sx={{
                                                        color: '#4CAF50',
                                                        '& .MuiSlider-thumb': {
                                                            background: 'linear-gradient(135deg, #4CAF50 0%, #45a049 100%)',
                                                            boxShadow: '0 4px 12px rgba(76, 175, 80, 0.4)'
                                                        },
                                                        '& .MuiSlider-track': {
                                                            background: 'linear-gradient(135deg, #4CAF50 0%, #45a049 100%)'
                                                        },
                                                        '& .MuiSlider-mark': {
                                                            backgroundColor: 'rgba(255, 255, 255, 0.3)'
                                                        }
                                                    }}
                                                />
                                                <Typography variant="caption" sx={{
                                                    mt: 1,
                                                    display: 'block',
                                                    color: 'rgba(255, 255, 255, 0.5)'
                                                }}>
                                                    10 = Pristine, 5 = Acceptable, 1 = Requires deep cleaning
                                                </Typography>
                                            </Box>
                                        </Box>

                                        <TextField
                                            fullWidth
                                            multiline
                                            rows={3}
                                            label="Cleanliness Notes"
                                            value={formData.cleanlinessNotes}
                                            onChange={handleInputChange('cleanlinessNotes')}
                                            helperText="Details about cleanliness issues (if any)"
                                            sx={{
                                                '& .MuiOutlinedInput-root': {
                                                    color: 'white',
                                                    background: 'rgba(255, 255, 255, 0.05)',
                                                    borderRadius: '12px',
                                                    '& fieldset': {
                                                        borderColor: 'rgba(255, 255, 255, 0.2)'
                                                    },
                                                    '&:hover fieldset': {
                                                        borderColor: 'rgba(102, 126, 234, 0.5)'
                                                    },
                                                    '&.Mui-focused fieldset': {
                                                        borderColor: '#667eea'
                                                    }
                                                },
                                                '& .MuiInputLabel-root': {
                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                },
                                                '& .MuiFormHelperText-root': {
                                                    color: 'rgba(255, 255, 255, 0.5)'
                                                }
                                            }}
                                        />
                                    </Stack>
                                </Box>

                                {/* Damage Assessment */}
                                <Box>
                                    <Typography variant="subtitle1" gutterBottom sx={{
                                        fontWeight: 500,
                                        color: 'rgba(255, 255, 255, 0.9)',
                                        mb: 2
                                    }}>
                                        Damage Assessment
                                    </Typography>
                                    <FormControlLabel
                                        control={
                                            <Checkbox
                                                checked={formData.hasDamage}
                                                onChange={handleCheckboxChange('hasDamage')}
                                                sx={{
                                                    color: 'rgba(244, 67, 54, 0.7)',
                                                    '&.Mui-checked': {
                                                        color: '#F44336'
                                                    }
                                                }}
                                            />
                                        }
                                        label={<span style={{ color: 'rgba(255, 255, 255, 0.9)' }}>Vehicle has damage</span>}
                                        sx={{ mb: 2 }}
                                    />

                                    {formData.hasDamage && (
                                        <TextField
                                            fullWidth
                                            multiline
                                            rows={4}
                                            label="Damage Assessment *"
                                            value={formData.damageAssessment}
                                            onChange={handleInputChange('damageAssessment')}
                                            required
                                            helperText="Detailed description of damage"
                                            error={formData.hasDamage && !formData.damageAssessment?.trim()}
                                            sx={{
                                                '& .MuiOutlinedInput-root': {
                                                    color: 'white',
                                                    background: 'rgba(255, 255, 255, 0.05)',
                                                    borderRadius: '12px',
                                                    '& fieldset': {
                                                        borderColor: 'rgba(255, 255, 255, 0.2)'
                                                    },
                                                    '&:hover fieldset': {
                                                        borderColor: 'rgba(244, 67, 54, 0.5)'
                                                    },
                                                    '&.Mui-focused fieldset': {
                                                        borderColor: '#F44336'
                                                    }
                                                },
                                                '& .MuiInputLabel-root': {
                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                },
                                                '& .MuiFormHelperText-root': {
                                                    color: 'rgba(255, 255, 255, 0.5)'
                                                }
                                            }}
                                        />
                                    )}
                                </Box>
                            </Stack>
                        </Paper>

                        {/* Maintenance Records Section */}
                        <Paper sx={{
                            p: 3,
                            background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                            border: '1px solid rgba(255, 255, 255, 0.1)',
                            borderRadius: '16px',
                            boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)'
                        }}>
                            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                                <Typography variant="h6" sx={{
                                    color: '#667eea',
                                    fontWeight: 'bold'
                                }}>
                                    Schedule Maintenance
                                </Typography>
                                <Button
                                    variant="outlined"
                                    startIcon={<Plus size={20} />}
                                    onClick={addMaintenanceRecord}
                                    size="small"
                                    sx={{
                                        color: '#667eea',
                                        borderColor: 'rgba(102, 126, 234, 0.5)',
                                        borderRadius: '12px',
                                        textTransform: 'none',
                                        fontWeight: 'bold',
                                        '&:hover': {
                                            borderColor: '#667eea',
                                            background: 'rgba(102, 126, 234, 0.1)',
                                        }
                                    }}
                                >
                                    Add Maintenance
                                </Button>
                            </Box>

                            {formData.maintenanceRecords.length === 0 ? (
                                <Alert
                                    severity="info"
                                    sx={{
                                        background: 'rgba(33, 150, 243, 0.1)',
                                        border: '1px solid rgba(33, 150, 243, 0.3)',
                                        borderRadius: '12px',
                                        color: '#2196F3',
                                        '& .MuiAlert-icon': {
                                            color: '#2196F3'
                                        }
                                    }}
                                >
                                    No maintenance scheduled. Click "Add Maintenance" to schedule cleaning, repairs, or other services.
                                </Alert>
                            ) : (
                                <Stack spacing={2}>
                                    {formData.maintenanceRecords.map((record, index) => (
                                        <Paper key={index} sx={{
                                            p: 2.5,
                                            background: 'rgba(255, 255, 255, 0.03)',
                                            border: '1px solid rgba(255, 255, 255, 0.1)',
                                            borderRadius: '12px'
                                        }}>
                                            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                                                <Typography variant="subtitle2" sx={{
                                                    fontWeight: 600,
                                                    color: 'rgba(255, 255, 255, 0.9)'
                                                }}>
                                                    Maintenance #{index + 1}
                                                </Typography>
                                                <IconButton
                                                    size="small"
                                                    onClick={() => removeMaintenanceRecord(index)}
                                                    sx={{
                                                        color: '#F44336',
                                                        '&:hover': {
                                                            background: 'rgba(244, 67, 54, 0.1)'
                                                        }
                                                    }}
                                                >
                                                    <Trash2 size={18} />
                                                </IconButton>
                                            </Box>

                                            <Stack spacing={2}>
                                                <TextField
                                                    fullWidth
                                                    multiline
                                                    rows={3}
                                                    label="Description"
                                                    value={record.description}
                                                    onChange={(e) => updateMaintenanceRecord(index, 'description', e.target.value)}
                                                    required
                                                    helperText="Describe the maintenance work required (e.g., cleaning, tire replacement, oil change)"
                                                    error={!record.description.trim() && warnings.length > 0}
                                                    sx={{
                                                        '& .MuiOutlinedInput-root': {
                                                            color: 'white',
                                                            background: 'rgba(255, 255, 255, 0.05)',
                                                            borderRadius: '12px',
                                                            '& fieldset': {
                                                                borderColor: 'rgba(255, 255, 255, 0.2)'
                                                            },
                                                            '&:hover fieldset': {
                                                                borderColor: 'rgba(102, 126, 234, 0.5)'
                                                            },
                                                            '&.Mui-focused fieldset': {
                                                                borderColor: '#667eea'
                                                            }
                                                        },
                                                        '& .MuiInputLabel-root': {
                                                            color: 'rgba(255, 255, 255, 0.7)'
                                                        },
                                                        '& .MuiFormHelperText-root': {
                                                            color: 'rgba(255, 255, 255, 0.5)'
                                                        }
                                                    }}
                                                />

                                                <DateTimePicker
                                                    label="Scheduled Date & Time *"
                                                    value={record.scheduledMaintenanceDate}
                                                    onChange={(date) => updateMaintenanceRecord(index, 'scheduledMaintenanceDate', date)}
                                                    minDateTime={formData.actualReturnDate}
                                                    slotProps={{
                                                        textField: {
                                                            fullWidth: true,
                                                            required: true,
                                                            helperText: "When the maintenance should be performed",
                                                            error: record.scheduledMaintenanceDate < formData.actualReturnDate && warnings.length > 0,
                                                            sx: {
                                                                '& .MuiOutlinedInput-root': {
                                                                    color: 'white',
                                                                    background: 'rgba(255, 255, 255, 0.05)',
                                                                    borderRadius: '12px',
                                                                    '& fieldset': {
                                                                        borderColor: 'rgba(255, 255, 255, 0.2)'
                                                                    },
                                                                    '&:hover fieldset': {
                                                                        borderColor: 'rgba(102, 126, 234, 0.5)'
                                                                    },
                                                                    '&.Mui-focused fieldset': {
                                                                        borderColor: '#667eea'
                                                                    }
                                                                },
                                                                '& .MuiInputLabel-root': {
                                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                                },
                                                                '& .MuiFormHelperText-root': {
                                                                    color: 'rgba(255, 255, 255, 0.5)'
                                                                },
                                                                '& .MuiIconButton-root': {
                                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                                }
                                                            }
                                                        }
                                                    }}
                                                />
                                                <DateTimePicker
                                                    label="end Date & Time *"
                                                    value={record.endMaintenanceDate}
                                                    onChange={(date) => updateMaintenanceRecord(index, 'endMaintenanceDate', date)}
                                                    minDateTime={formData.actualReturnDate}
                                                    slotProps={{
                                                        textField: {
                                                            fullWidth: true,
                                                            required: true,
                                                            helperText: "When the maintenance should be performed",
                                                            error: record.endMaintenanceDate < record.scheduledMaintenanceDate && warnings.length > 0,
                                                            sx: {
                                                                '& .MuiOutlinedInput-root': {
                                                                    color: 'white',
                                                                    background: 'rgba(255, 255, 255, 0.05)',
                                                                    borderRadius: '12px',
                                                                    '& fieldset': {
                                                                        borderColor: 'rgba(255, 255, 255, 0.2)'
                                                                    },
                                                                    '&:hover fieldset': {
                                                                        borderColor: 'rgba(102, 126, 234, 0.5)'
                                                                    },
                                                                    '&.Mui-focused fieldset': {
                                                                        borderColor: '#667eea'
                                                                    }
                                                                },
                                                                '& .MuiInputLabel-root': {
                                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                                },
                                                                '& .MuiFormHelperText-root': {
                                                                    color: 'rgba(255, 255, 255, 0.5)'
                                                                },
                                                                '& .MuiIconButton-root': {
                                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                                }
                                                            }
                                                        }
                                                    }}
                                                />

                                            </Stack>
                                        </Paper>
                                    ))}
                                </Stack>
                            )}
                        </Paper>

                        {/* Return Information Section */}
                        <Paper sx={{
                            p: 3,
                            background: 'linear-gradient(145deg, rgba(255, 255, 255, 0.05), rgba(255, 255, 255, 0.08))',
                            border: '1px solid rgba(255, 255, 255, 0.1)',
                            borderRadius: '16px',
                            boxShadow: '0 8px 32px rgba(0, 0, 0, 0.2)'
                        }}>
                            <Typography variant="h6" gutterBottom sx={{
                                color: '#667eea',
                                mb: 3,
                                fontWeight: 'bold'
                            }}>
                                Return Information
                            </Typography>

                            <Stack spacing={3}>
                                <DateTimePicker
                                    label="Actual Return Date & Time"
                                    value={formData.actualReturnDate}
                                    onChange={(date) => handleInputChange('actualReturnDate')(date)}
                                    maxDateTime={new Date()}
                                    slotProps={{
                                        textField: {
                                            fullWidth: true,
                                            required: true,
                                            sx: {
                                                maxWidth: '400px',
                                                '& .MuiOutlinedInput-root': {
                                                    color: 'white',
                                                    background: 'rgba(255, 255, 255, 0.05)',
                                                    borderRadius: '12px',
                                                    '& fieldset': {
                                                        borderColor: 'rgba(255, 255, 255, 0.2)'
                                                    },
                                                    '&:hover fieldset': {
                                                        borderColor: 'rgba(102, 126, 234, 0.5)'
                                                    },
                                                    '&.Mui-focused fieldset': {
                                                        borderColor: '#667eea'
                                                    }
                                                },
                                                '& .MuiInputLabel-root': {
                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                },
                                                '& .MuiIconButton-root': {
                                                    color: 'rgba(255, 255, 255, 0.7)'
                                                }
                                            }
                                        }
                                    }}
                                />

                                <TextField
                                    fullWidth
                                    multiline
                                    rows={4}
                                    label="Staff Notes"
                                    value={formData.staffNotes}
                                    onChange={handleInputChange('staffNotes')}
                                    helperText="Additional notes or observations"
                                    inputProps={{ maxLength: 1000 }}
                                    placeholder="Any additional observations, special circumstances, or notes for future reference..."
                                    sx={{
                                        '& .MuiOutlinedInput-root': {
                                            color: 'white',
                                            background: 'rgba(255, 255, 255, 0.05)',
                                            borderRadius: '12px',
                                            '& fieldset': {
                                                borderColor: 'rgba(255, 255, 255, 0.2)'
                                            },
                                            '&:hover fieldset': {
                                                borderColor: 'rgba(102, 126, 234, 0.5)'
                                            },
                                            '&.Mui-focused fieldset': {
                                                borderColor: '#667eea'
                                            }
                                        },
                                        '& .MuiInputLabel-root': {
                                            color: 'rgba(255, 255, 255, 0.7)'
                                        },
                                        '& .MuiFormHelperText-root': {
                                            color: 'rgba(255, 255, 255, 0.5)'
                                        }
                                    }}
                                />
                            </Stack>
                        </Paper>
                    </Stack>
                </DialogContent>

                <DialogActions sx={{
                    p: 3,
                    gap: 2,
                    borderTop: '1px solid rgba(255, 255, 255, 0.1)'
                }}>
                    <Button
                        onClick={onClose}
                        disabled={isLoading}
                        size="large"
                        sx={{
                            minWidth: 120,
                            color: 'rgba(255, 255, 255, 0.7)',
                            borderRadius: '12px',
                            textTransform: 'none',
                            fontWeight: 'bold',
                            '&:hover': {
                                background: 'rgba(255, 255, 255, 0.05)'
                            }
                        }}
                    >
                        Cancel
                    </Button>
                    <Button
                        variant="contained"
                        onClick={handleSubmit}
                        disabled={!canSubmit || isLoading}
                        startIcon={isLoading ? <CircularProgress size={16} /> : null}
                        size="large"
                        sx={{
                            minWidth: 200,
                            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                            borderRadius: '12px',
                            textTransform: 'none',
                            fontWeight: 'bold',
                            boxShadow: '0 4px 20px rgba(102, 126, 234, 0.4)',
                            '&:hover': {
                                background: 'linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)',
                                boxShadow: '0 6px 24px rgba(102, 126, 234, 0.6)',
                            },
                            '&.Mui-disabled': {
                                background: 'rgba(255, 255, 255, 0.1)',
                                color: 'rgba(255, 255, 255, 0.3)'
                            }
                        }}
                    >
                        {isLoading ? 'Processing...' : 'Complete Checkout'}
                    </Button>
                </DialogActions>
            </Dialog>
        </LocalizationProvider>
    );
};

export default CheckoutDialog;