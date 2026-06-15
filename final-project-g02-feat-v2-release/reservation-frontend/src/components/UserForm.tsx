import React from 'react';
import { TextField, Grid } from '@mui/material';
import dayjs, { Dayjs } from 'dayjs';
import DatePicker from "react-datepicker";

interface FormData {
    username: string;
    mail: string;
    drivingLicense: string;
    birthDate: Dayjs | null;
}

interface UserFormProps {
    formData: FormData;
    editMode: boolean;
    onInputChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
    onDateChange: (date: Dayjs | null) => void;
}

const UserForm: React.FC<UserFormProps> = ({ formData, editMode, onInputChange, onDateChange }) => {
    return (
        <Grid container spacing={3}>
            <div>
                <TextField
                    label="Username"
                    name="username"
                    value={formData.username}
                    onChange={onInputChange}
                    fullWidth
                    disabled
                />
            </div>

            <div>
                <TextField
                    label="Email"
                    name="mail"
                    value={formData.mail}
                    onChange={onInputChange}
                    fullWidth
                    //disabled={!editMode}
                    disabled
                />
            </div>

            <div>
                <TextField
                    label="Driving License"
                    name="drivingLicense"
                    value={formData.drivingLicense}
                    onChange={onInputChange}
                    fullWidth
                    disabled={!editMode}
                />
            </div>

            <div>
                <label style={{ display: "block", marginBottom: "4px" }}>Birthdate</label>
                import dayjs from "dayjs";

                // dentro il render
                <DatePicker
                    selected={formData?.birthDate ? formData.birthDate.toDate() : null} // gestisco il null
                    onChange={(date: Date | null) => onDateChange(date ? dayjs(date) : null)} // converto Date -> Dayjs
                    disabled={!editMode}
                    className="custom-datepicker"
                    placeholderText="Select birthdate"
                    dateFormat="dd/MM/yyyy"
                />

            </div>
        </Grid>
    );
};

export default React.memo(UserForm);
