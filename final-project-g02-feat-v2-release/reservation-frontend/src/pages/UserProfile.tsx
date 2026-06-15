import React, { useState, useEffect } from 'react';
import {useNavigate} from 'react-router-dom';
import {
    Container, Button, Snackbar, Alert, CircularProgress,
    // Dialog,DialogActions, DialogContent, DialogContentText, DialogTitle,
    Typography
} from '@mui/material';
import { User } from '../models/User.ts';
import {getUserById, updateBillingAddress, updateUserById} from '../services/userAPI.ts';
import dayjs, { Dayjs } from 'dayjs';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import "../styles/userProfile.css"
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import Header from "../components/Header.tsx";
import Footer from "../components/Footer.tsx";

interface FormData {
    username: string;
    mail: string;
    drivingLicense: string;
    birthDate: Dayjs | null;
}

interface SnackbarState {
    open: boolean;
    message: string;
    severity: 'success' | 'info' | 'warning' | 'error';
}

const UserProfile: React.FC = () => {
    const navigate = useNavigate(); // Hook per la navigazione
    const [fetchedUser, setFetchedUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [editMode, setEditMode] = useState(false);
    // const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
    const [snackbar, setSnackbar] = useState<SnackbarState>({
        open: false,
        message: '',
        severity: 'info',
    });

    const { user } = useUserRoleContext();

    const [billingData, setBillingData] = useState({
        address: '',
        zipCode: '',
        country: ''
    });

    const [formData, setFormData] = useState<FormData>({
        username: '', mail: '', drivingLicense: '', birthDate: null,
    });

    useEffect(() => {
        if (!user) return; // aspetta che il contesto sia pronto

        const fetchUserData = async () => {
            setLoading(true);
            try {
                    const fetchedUser = await getUserById(user.id, user.csrf || '');
                    console.log(fetchedUser);
                setFetchedUser(fetchedUser);
                setFormData({
                    username: fetchedUser.username,
                    mail: fetchedUser.mail,
                    drivingLicense: fetchedUser.drivingLicense,
                    birthDate: fetchedUser.birthDate,
                });
                setBillingData({
                    address: fetchedUser.billingAddress || '',
                    zipCode: fetchedUser.zipCode || '',
                    country: fetchedUser.country || '',
                });
                console.log(fetchedUser.billingAddress,fetchedUser.zipCode,fetchedUser.country)
            } catch (err) {
                const errorMessage = err instanceof Error ? err.message : 'An unknown error occurred';
                setError(errorMessage);
                setSnackbar({ open: true, message: 'Error loading profile: ' + errorMessage, severity: 'error' });
            } finally {
                setLoading(false);
            }
        };

        fetchUserData();
    }, [user]); // esegui solo quando `user` cambia

    if (!user) {
        return (
            <Container sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '80vh' }}>
                <CircularProgress />
            </Container>
        );
    }

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData((prev) => ({ ...prev, [name]: value }));
    };

    const handleDateChange = (date: Dayjs | null) => {
        setFormData((prev) => ({ ...prev, birthDate: date }));
    };

    const handleEditToggle = () => {
        if (editMode && fetchedUser) {
            setFormData({
                username: fetchedUser.username,
                mail: fetchedUser.mail,
                drivingLicense: fetchedUser.drivingLicense,
                birthDate: fetchedUser.birthDate,
            });
        }
        setEditMode(!editMode);
    };

    const handleSaveChanges = async () => {
        if (!fetchedUser || !formData.birthDate) return;
        try {
            const updatedUser = await updateUserById(fetchedUser.id,
                // formData.username,
                // formData.mail,
                formData.drivingLicense,
                //formData.birthDate,
                user.csrf? user.csrf : '');
            setFetchedUser(updatedUser);
            setEditMode(false);
            setSnackbar({ open: true, message: 'Profile updated successfully!', severity: 'success' });
        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'An unknown error occurred';
            setSnackbar({ open: true, message: 'Error updating profile: ' + errorMessage, severity: 'error' });
        }
    };

//     const handleDeleteAccount = async () => {
//         if (!fetchedUser) return;
//         try {
//             console.log(`want to delete user ${fetchedUser.username}`)
//             await deleteUserById(fetchedUser.id, user.csrf || '');
// /*            await fetch('/logout', {
//                 method: 'POST',
//                 headers: {
//                     'Content-Type': 'application/json',
//                 },
//             })
// */
//             console.log(`Deleted user ${fetchedUser.username}`)
// /*
//             window.location.href = 'http://api-gateway:8083/logout'; // redirect hard
// */
//
//             window.location.href = "/logout";
//
//             setDeleteDialogOpen(false);
//             setSnackbar({ open: true, message: 'Account deleted. Redirecting...', severity: 'info' });
//
//
//         } catch (err) {
//             const errorMessage = err instanceof Error ? err.message : 'An unknown error occurred';
//             setDeleteDialogOpen(false);
//             setSnackbar({ open: true, message: 'Error deleting account: ' + errorMessage, severity: 'error' });
//         }
//     };

    const navigateToRentalHistory = () => {
        navigate('/rental-history');
    };

    const handleCloseSnackbar = (_event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') return;
        setSnackbar((prev) => ({ ...prev, open: false }));
    };

    const handleBillingChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        console.log("Billing Change", name, value);
        setBillingData(prev => ({ ...prev, [name]: value }));
    };

    const isBillingInvalid = !billingData.address.trim() || !billingData.zipCode.trim() || !billingData.country.trim();


    const handleSaveBillingAddress = async () => {
        if (!fetchedUser) return;

        const { address, zipCode, country } = billingData;

        if (!address.trim() || !zipCode.trim() || !country.trim()) {
            setSnackbar({ open: true, message: 'All billing address fields are required.', severity: 'warning' });
            return;
        }

        try {
            await updateBillingAddress(fetchedUser.id, address, zipCode, country,user.csrf);
            setSnackbar({ open: true, message: 'Billing address updated successfully!', severity: 'success' });
        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'An unknown error occurred';
            setSnackbar({ open: true, message: 'Error updating billing address: ' + errorMessage, severity: 'error' });
        }
    };



    if (loading) {
        return (
            <Container sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '80vh' }}>
                <CircularProgress />
            </Container>
        );
    }

    if (error) {
        return (
            <Container>
                <Alert severity="error" sx={{ mt: 4 }}>{error}</Alert>
            </Container>
        );
    }

    if (!fetchedUser) {
        return (
            <Container>
                <Alert severity="warning" sx={{ mt: 4 }}>User not found</Alert>
            </Container>
        );
    }

    return (
        <div className="user-profile-page">
            <Header />

            <div className="profile-container">
                {/* Header Card */}
                <div className="profile-header-card">
                    <div className="profile-header-top">
                        <div className="profile-title">
                            <div className="profile-avatar">
                                {fetchedUser.username.charAt(0).toUpperCase()}
                            </div>
                            <div className="profile-info">
                                <h1>{fetchedUser.username}</h1>
                                <span className="profile-role-badge">{fetchedUser.role}</span>
                            </div>
                        </div>

                        <div className="profile-actions">
                            {editMode ? (
                                <>
                                    <Button
                                        variant="outlined"
                                        onClick={handleEditToggle}
                                        sx={{
                                            color: 'white',
                                            borderColor: 'rgba(255,255,255,0.3)',
                                            px: 3
                                        }}
                                    >
                                        Cancel
                                    </Button>
                                    <Button
                                        variant="contained"
                                        onClick={handleSaveChanges}
                                        sx={{
                                            px: 3,
                                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                            '&:hover': { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" }
                                        }}
                                    >
                                        Save Changes
                                    </Button>
                                </>
                            ) : (
                                <Button
                                    variant="contained"
                                    onClick={handleEditToggle}
                                    sx={{
                                        px: 3,
                                        background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                        '&:hover': { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" }
                                    }}
                                >
                                    Edit Profile
                                </Button>
                            )}
                        </div>
                    </div>

                    {/* Form Grid */}
                    <div className="profile-form-grid">
                        <div className="profile-form-field">
                            <label className="profile-form-label">Username</label>
                            {editMode ? (
                                <input
                                    className="profile-form-input"
                                    name="username"
                                    value={formData.username}
                                    onChange={handleInputChange}
                                />
                            ) : (
                                <div className="profile-form-value">{fetchedUser.username}</div>
                            )}
                        </div>

                        <div className="profile-form-field">
                            <label className="profile-form-label">Email</label>
                            {editMode ? (
                                <input
                                    className="profile-form-input"
                                    name="mail"
                                    value={formData.mail}
                                    onChange={handleInputChange}
                                />
                            ) : (
                                <div className="profile-form-value">{fetchedUser.mail}</div>
                            )}
                        </div>

                        <div className="profile-form-field">
                            <label className="profile-form-label">Driving License</label>
                            {editMode ? (
                                <input
                                    className="profile-form-input"
                                    name="drivingLicense"
                                    value={formData.drivingLicense}
                                    onChange={handleInputChange}
                                />
                            ) : (
                                <div className="profile-form-value">{fetchedUser.drivingLicense}</div>
                            )}
                        </div>

                        <div className="profile-form-field">
                            <label className="profile-form-label">Birth Date</label>
                            {editMode ? (
                                <LocalizationProvider dateAdapter={AdapterDayjs}>
                                    <input
                                        className="profile-form-input"
                                        type="date"
                                        value={formData.birthDate ? formData.birthDate.format('YYYY-MM-DD') : ''}
                                        onChange={(e) => handleDateChange(dayjs(e.target.value))}
                                    />
                                </LocalizationProvider>
                            ) : (
                                <div className="profile-form-value">
                                    {fetchedUser.birthDate ? fetchedUser.birthDate.format('DD/MM/YYYY') : 'N/A'}
                                </div>
                            )}
                        </div>
                    </div>
                </div>

                {/* Cards Section - Only for CUSTOMER */}
                {fetchedUser.role === 'CUSTOMER' && (
                    <div className="profile-cards-section">
                        {/* Eligibility Score Card */}
                        <div className="profile-card">
                            <div className="profile-card-header">
                                <div className="profile-card-icon">⭐</div>
                                <h3 className="profile-card-title">Eligibility Score</h3>
                            </div>
                            <div className="profile-card-content">
                                <div className="score-display">
                                    <div className="score-value">{fetchedUser.reliabilityScore}</div>
                                    <div className="score-label">out of 5</div>
                                </div>
                                <Typography sx={{ color: '#a0aec0', fontSize: '14px', textAlign: 'center' }}>
                                    Your reliability score based on rental history
                                </Typography>
                            </div>
                        </div>

                        {/* Rental History Card */}
                        <div className="profile-card">
                            <div className="profile-card-header">
                                <div className="profile-card-icon">🚗</div>
                                <h3 className="profile-card-title">Rental History</h3>
                            </div>
                            <div className="profile-card-content">
                                <div className="stat-item">
                                    <span className="stat-label">Total Rentals</span>
                                    <span className="stat-value">{fetchedUser.numRentals}</span>
                                </div>
                                <Button
                                    variant="contained"
                                    fullWidth
                                    onClick={navigateToRentalHistory}
                                    sx={{
                                        mt: 1,
                                        background: "#667eea",
                                        '&:hover': { background: "#5568d3" }
                                    }}
                                >
                                    View Full History
                                </Button>
                            </div>
                        </div>

                        {/* Billing Address Card */}
                        <div className="profile-card">
                            <div className="profile-card-header">
                                <div className="profile-card-icon">📍</div>
                                <h3 className="profile-card-title">Billing Address</h3>
                            </div>
                            <div className="profile-card-content">
                                <div className="billing-form">
                                    <input
                                        className="billing-input"
                                        name="address"
                                        placeholder="Street Address"
                                        value={billingData.address}
                                        onChange={handleBillingChange}
                                        required
                                    />
                                    <input
                                        className="billing-input"
                                        name="zipCode"
                                        placeholder="ZIP Code"
                                        value={billingData.zipCode}
                                        onChange={handleBillingChange}
                                        required
                                    />
                                    <input
                                        className="billing-input"
                                        name="country"
                                        placeholder="Country"
                                        value={billingData.country}
                                        onChange={handleBillingChange}
                                        required
                                    />
                                    <Button
                                        variant="contained"
                                        onClick={handleSaveBillingAddress}
                                        disabled={isBillingInvalid}
                                        sx={{
                                            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                            '&:hover': { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" },
                                            '&:disabled': { background: "rgba(102, 126, 234, 0.3)" }
                                        }}
                                    >
                                        Save Billing Address
                                    </Button>
                                </div>
                            </div>
                        </div>
                    </div>
                )}
            </div>
            <Footer/>

            {/* Snackbar - mantieni uguale */}
            <Snackbar
                open={snackbar.open}
                autoHideDuration={6000}
                onClose={handleCloseSnackbar}
                anchorOrigin={{vertical: 'bottom', horizontal: 'center'}}
            >
                <Alert onClose={handleCloseSnackbar} severity={snackbar.severity} sx={{width: '100%'}}>
                    {snackbar.message}
                </Alert>
            </Snackbar>

        </div>

    );
};

export default UserProfile;
