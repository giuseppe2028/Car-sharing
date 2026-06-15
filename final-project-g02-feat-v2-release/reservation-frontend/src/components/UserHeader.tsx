import React from 'react';
import { Typography, Box, Button, Stack } from '@mui/material';
import { User } from '../models/User';

interface UserHeaderProps {
    user: User;
    editMode: boolean;
    onEditToggle: () => void;
    onSaveChanges: () => void;
    // onDelete: () => void;
}

const UserHeader: React.FC<UserHeaderProps> = ({ user, editMode, onEditToggle, onSaveChanges
                                                   // , onDelete
                                               }) => {
    return (
        <Box mb={4}>
            <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={2}>
                <Box>
                    <Typography variant="h4" fontWeight="bold">
                        {user.name} {user.surname}
                    </Typography>
                    <Typography variant="subtitle1" color="text.secondary">
                        @{user.username}
                    </Typography>
                </Box>

                <Stack direction="row" spacing={2}>
                    {editMode ? (
                        <Button variant="contained" color="success" onClick={onSaveChanges}>
                            Save Changes
                        </Button>
                    ) : (
                        <Button variant="contained" onClick={onEditToggle}>
                            Edit Profile
                        </Button>
                    )}
                    {/*<Button variant="outlined" color="error" onClick={onDelete}>*/}
                    {/*    Delete Account*/}
                    {/*</Button>*/}
                </Stack>
            </Stack>
        </Box>
    );
};

export default React.memo(UserHeader);
