import React, { useEffect, useState } from "react";
import dayjs from "dayjs";
import {
    Box,
    Stack,
    Button,
    TextField,
    Select,
    MenuItem,
    InputLabel,
    FormControl,
    Autocomplete,
    Chip,
    Card,
    CardContent,
    CardActions,
    Divider,
    Typography,
    Pagination,
    Alert,
    CircularProgress,
} from "@mui/material";
import DeleteForeverIcon from "@mui/icons-material/DeleteForever";
import EditIcon from "@mui/icons-material/Edit";
import SaveIcon from "@mui/icons-material/Save";
import CloseIcon from "@mui/icons-material/Close";

import { deleteMaintenanceRecordById, getAllMaintenanceRecords, updateMaintenanceRecordById } from "../services/carAPI.ts";
import { MaintenanceRecord } from "../models/MaintenanceRecord";
import { Status } from "../models/Enums";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";

interface VehicleIdProp { vehicleId: number; }

const PAGE_SIZE = 2;

// stile base per tutti gli input scuri
const inputSX = {
    "& .MuiOutlinedInput-root": {
        bgcolor: "#0f1115",
        color: "white",
        "& fieldset": { borderColor: "rgba(255,255,255,0.25)" },
        "&:hover fieldset": { borderColor: "rgba(255,255,255,0.4)" },
    },
    "& .MuiInputBase-input": {
        color: "white",
        "&::placeholder": { color: "rgba(255,255,255,0.7)", opacity: 1 },
    },

    // <-- Autocomplete specific
    "& .MuiAutocomplete-input": { color: "white" },
    "& .MuiAutocomplete-endAdornment svg": { color: "white" },

    "& .MuiInputLabel-root": { color: "#ffffff" },
    "& .MuiInputLabel-root.Mui-focused": { color: "#ffffff" },
    "& .MuiSvgIcon-root": { color: "white" },
};


// per i date input (icona calendario bianca)
const dateIconSX = {
    '& input[type="date"]::-webkit-calendar-picker-indicator': {
        filter: "invert(1)",
    },
};

// menu a tendina bianco su sfondo scuro
const menuProps = {
    PaperProps: {
        sx: {
            bgcolor: "#0f1115",
            color: "white",
            border: "1px solid rgba(255,255,255,0.25)",
            "& .MuiMenuItem-root": { color: "white" },
            "& .MuiMenuItem-root.Mui-selected": {
                bgcolor: "rgba(255,255,255,0.12) !important",
            },
            "& .MuiMenuItem-root.Mui-selected:hover": {
                bgcolor: "rgba(255,255,255,0.18) !important",
            },
        },
    },
};


const MaintenanceInfo: React.FC<VehicleIdProp> = ({ vehicleId }) => {
    const [records, setRecords] = useState<MaintenanceRecord[]>([]);
    const [statusFilter, setStatusFilter] = useState<Status | "ALL">("ALL");
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(false);
    const [sortBy, setSortBy] = useState<string | null>(null);
    const [sortOrder, setSortOrder] = useState<string | null>(null);
    const [error, setError] = useState<string | null>(null);

    const [editingRecordId, setEditingRecordId] = useState<number | null>(null);
    const [editedRecord, setEditedRecord] = useState<{
        requestMaintenanceDate?: string;
        scheduledMaintenanceDate?: string;
        endMaintenanceDate?: string;
        description?: string;
        status?: Status;
    }>({});
    const [filterDate, setFilterDate] = useState({ startDate: "", endDate: "" });
    const [formError, setFormError] = useState<string | null>(null);

    const { user } = useUserRoleContext();

    const fetchData = async () => {
        setLoading(true);
        setError(null);
        try {
            const result = await getAllMaintenanceRecords(
                vehicleId,
                page - 1,
                PAGE_SIZE,
                user?.csrf || "",
                filterDate.startDate,
                filterDate.endDate,
                statusFilter === "ALL" ? null : statusFilter,
                sortBy,
                sortOrder
            );

            const mapped = result.content.map((r: any) => ({
                ...r,
                requestMaintenanceDate: r.requestMaintenanceDate ? dayjs(r.requestMaintenanceDate) : null,
                scheduledMaintenanceDate: r.scheduledMaintenanceDate ? dayjs(r.scheduledMaintenanceDate) : null,
                endMaintenanceDate: r.endMaintenanceDate ? dayjs(r.endMaintenanceDate) : null,
            }));

            setRecords(mapped);
            setTotalPages(result.totalPages);
        } catch (e: any) {
            setError(e?.message || "Errore sconosciuto");
            setRecords([]);
            setTotalPages(1);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => { fetchData(); }, [vehicleId, page, statusFilter, filterDate, sortOrder, sortBy]);

    const handleStatusChange = (e: any) => { setStatusFilter(e.target.value as Status | "ALL"); setPage(1); };

    const handleDeleteVehicleMaintenanceRecord = async (recordId: number) => {
        if (!window.confirm("Sei sicuro di voler eliminare questo record di manutenzione?")) return;
        try { await deleteMaintenanceRecordById(vehicleId, recordId, user?.csrf || ""); fetchData(); }
        catch (e) { console.error(e); alert("Errore durante la cancellazione. Riprova."); }
    };

    const handleEditRecord = (record: MaintenanceRecord) => {
        setEditingRecordId(record.id);
        setEditedRecord({
            requestMaintenanceDate: record.requestMaintenanceDate ? record.requestMaintenanceDate.format("YYYY-MM-DD") : "",
            scheduledMaintenanceDate: record.scheduledMaintenanceDate ? record.scheduledMaintenanceDate.format("YYYY-MM-DD") : "",
            endMaintenanceDate: record.endMaintenanceDate ? record.endMaintenanceDate.format("YYYY-MM-DD") : "",
            description: record.description,
            status: record.status,
        });
        setFormError(null);
    };

    const validateDates = (): boolean => {
        const { requestMaintenanceDate, scheduledMaintenanceDate, endMaintenanceDate } = editedRecord;
        const today = dayjs();
        if (requestMaintenanceDate && dayjs(requestMaintenanceDate).isAfter(today)) { setFormError("Request date can not be in the future."); return false; }
        if (scheduledMaintenanceDate && requestMaintenanceDate && dayjs(scheduledMaintenanceDate).isBefore(requestMaintenanceDate)) { setFormError("Scheduled Maintenance Date should be after Request Maintenance Date."); return false; }
        if (scheduledMaintenanceDate && dayjs(scheduledMaintenanceDate).isBefore(today)) { setFormError("Scheduled Maintenance Date can not be in the past."); return false; }
        if (endMaintenanceDate && scheduledMaintenanceDate && dayjs(endMaintenanceDate).isBefore(scheduledMaintenanceDate)) { setFormError("End Maintenance Date should be after scheduled maintenance date."); return false; }
        if (endMaintenanceDate && dayjs(endMaintenanceDate).isBefore(today)) { setFormError("End Maintenance Date should be in the future."); return false; }
        return true;
    };

    const handleSaveRecord = async () => {
        if (!editingRecordId || !editedRecord.description) return;
        if (!validateDates()) return;

        const base = records.find((r) => r.id === editingRecordId)!;
        const updatedRecord: MaintenanceRecord = {
            ...base,
            ...editedRecord,
            status: editedRecord.status as Status,
            requestMaintenanceDate: dayjs(editedRecord.requestMaintenanceDate),
            scheduledMaintenanceDate: editedRecord.scheduledMaintenanceDate ? dayjs(editedRecord.scheduledMaintenanceDate) : null,
            endMaintenanceDate: editedRecord.endMaintenanceDate ? dayjs(editedRecord.endMaintenanceDate) : null,
        };

        try {
            await updateMaintenanceRecordById(vehicleId, editingRecordId, updatedRecord, user?.csrf || "");
            setEditingRecordId(null);
            setEditedRecord({});
            fetchData();
        } catch (e: any) { setError(e.message || "Errore durante l'aggiornamento del record"); }
    };

    const StatusChip = ({ s }: { s: Status }) => (
        <Chip
            label={s}
            color={s === "COMPLETED" ? "success" : (s === "PENDING" ? "warning" : "error")}
            size="small"
            sx={{ fontWeight: 700 }}
        />
    );

    return (
        <Box sx={{ width: "100%", maxWidth: 960, mx: "auto", p: 1 }}>
            {/* TITLE */}
            <Typography variant="h6" sx={{ color: "white", fontWeight: 800, mb: 1 }}>
                Maintenance Records
            </Typography>

            {/* FILTER BAR */}
            {/* FILTER BAR (verticale, compatta) */}
            <Box
                sx={{
                    p: 2,
                    mb: 2,
                    borderRadius: 3,
                    bgcolor: "rgba(17,25,40,0.9)",
                    border: "1px solid rgba(255,255,255,0.12)",
                    boxShadow: "0 20px 40px rgba(0,0,0,0.45)",
                }}
            >
                <Stack direction="column" spacing={1.5}>
                    {/* Status */}
                    <FormControl fullWidth size="small">
                        <InputLabel sx={{ color: "#cbd5e0" }}>Status</InputLabel>
                        <Select
                            label="Status"
                            value={statusFilter}
                            onChange={handleStatusChange}
                            sx={{
                                bgcolor: "#0f1115",
                                color: "white",
                                ".MuiOutlinedInput-notchedOutline": { borderColor: "rgba(255,255,255,0.25)" },
                                "&:hover .MuiOutlinedInput-notchedOutline": { borderColor: "rgba(255,255,255,0.4)" },
                            }}
                            MenuProps={menuProps}

                        >
                            <MenuItem value="ALL">ALL</MenuItem>
                            <MenuItem value={Status.PENDING}>PENDING</MenuItem>
                            <MenuItem value={Status.COMPLETED}>COMPLETED</MenuItem>
                            <MenuItem value={Status.ONGOING}>ONGOING</MenuItem>
                        </Select>
                    </FormControl>

                    {/* Date range */}
                    <TextField
                        size="small"
                        label="Start scheduled date"
                        type="date"
                        value={filterDate.startDate}
                        onChange={(e) => setFilterDate((f) => ({ ...f, startDate: e.target.value }))}
                        InputLabelProps={{ shrink: true }}
                        sx={{ ...inputSX, ...dateIconSX }}

                    />
                    <TextField
                        size="small"
                        label="End scheduled date"
                        type="date"
                        value={filterDate.endDate}
                        onChange={(e) => setFilterDate((f) => ({ ...f, endDate: e.target.value }))}
                        InputLabelProps={{ shrink: true }}
                        sx={{ ...inputSX, ...dateIconSX }}

                    />

                    {/* Sorting */}
                    <Autocomplete
                        options={["REQUESTDATE", "ENDDATE", "SCHEDULEDMAINTENANCEDATE"]}
                        value={sortBy}
                        onChange={(_, v) => setSortBy(v)}
                        renderInput={(params) => (
                            <TextField
                                {...params}
                                label="Sort by"
                                size="small"
                                sx={inputSX}
                                InputLabelProps={{
                                    ...params.InputLabelProps,
                                    sx: { color: "white", "&.Mui-focused": { color: "white" } },
                                }}
                                inputProps={{
                                    ...params.inputProps,
                                    style: { color: "white" }, // valore digitato/mostrato
                                }}
                            />
                        )}
                        slotProps={{
                            paper: {
                                sx: {
                                    bgcolor: "#0f1115",
                                    color: "white",
                                    border: "1px solid rgba(255,255,255,0.25)",
                                    "& .MuiAutocomplete-option": { color: "white" },
                                    "& .MuiAutocomplete-option[aria-selected='true']": {
                                        bgcolor: "rgba(255,255,255,0.12)",
                                    },
                                    "& .MuiAutocomplete-option.Mui-focused": {
                                        bgcolor: "rgba(255,255,255,0.18)",
                                    },
                                },
                            },
                        }}
                    />

                    <Autocomplete
                        options={["asc", "desc"]}
                        value={sortOrder}
                        onChange={(_, v) => setSortOrder(v)}
                        renderInput={(params) => (
                            <TextField
                                {...params}
                                label="Order"
                                size="small"
                                sx={inputSX}
                                InputLabelProps={{
                                    ...params.InputLabelProps,
                                    sx: { color: "white", "&.Mui-focused": { color: "white" } },
                                }}
                                inputProps={{
                                    ...params.inputProps,
                                    style: { color: "white" },
                                }}
                            />
                        )}
                        slotProps={{
                            paper: {
                                sx: {
                                    bgcolor: "#0f1115",
                                    color: "white",
                                    border: "1px solid rgba(255,255,255,0.25)",
                                    "& .MuiAutocomplete-option": { color: "white" },
                                    "& .MuiAutocomplete-option[aria-selected='true']": {
                                        bgcolor: "rgba(255,255,255,0.12)",
                                    },
                                    "& .MuiAutocomplete-option.Mui-focused": {
                                        bgcolor: "rgba(255,255,255,0.18)",
                                    },
                                },
                            },
                        }}
                    />

                </Stack>
            </Box>


            {/* CONTENT */}
            {loading ? (
                <Box display="flex" justifyContent="center" my={4}><CircularProgress /></Box>
            ) : error ? (
                <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>
            ) : (
                <Stack spacing={2}>
                    {records.map((record) => {
                        const isEditing = editingRecordId === record.id;
                        return (
                            <Card
                                key={record.id}
                                sx={{
                                    borderRadius: 3,
                                    bgcolor: "rgba(13,17,23,0.95)",
                                    border: "1px solid rgba(255,255,255,0.1)",
                                    boxShadow: "0 16px 40px rgba(0,0,0,0.5)",
                                }}
                            >
                                <CardContent sx={{ pb: 1 }}>
                                    <Stack direction="row" alignItems="center" justifyContent="space-between" mb={1}>
                                        <Typography sx={{ color: "white", fontWeight: 800 }}>
                                            {isEditing ? "Edit Record" : `Record #${record.id}`}
                                        </Typography>
                                        {!isEditing && <StatusChip s={record.status} />}
                                    </Stack>

                                    {isEditing ? (
                                        <Stack spacing={2}>
                                            {formError && <Alert severity="warning">{formError}</Alert>}

                                            <Stack direction={{ xs: "column", sm: "row" }} spacing={2} flexWrap="wrap">
                                                <TextField
                                                    label="Request date"
                                                    type="date"
                                                    value={editedRecord.requestMaintenanceDate || ""}
                                                    onChange={(e) => setEditedRecord((r) => ({ ...r, requestMaintenanceDate: e.target.value }))}
                                                    InputLabelProps={{ shrink: true }}
                                                    sx={{
                                                        minWidth: 220,
                                                        "& .MuiOutlinedInput-root": {
                                                            bgcolor: "#0f1115",
                                                            color: "white",
                                                            "& fieldset": { borderColor: "rgba(255,255,255,0.25)" },
                                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.4)" },
                                                        },
                                                    }}
                                                />
                                                <TextField
                                                    label="Scheduled date"
                                                    type="date"
                                                    value={editedRecord.scheduledMaintenanceDate || ""}
                                                    onChange={(e) => setEditedRecord((r) => ({ ...r, scheduledMaintenanceDate: e.target.value }))}
                                                    InputLabelProps={{ shrink: true }}
                                                    sx={{
                                                        minWidth: 220,
                                                        "& .MuiOutlinedInput-root": {
                                                            bgcolor: "#0f1115",
                                                            color: "white",
                                                            "& fieldset": { borderColor: "rgba(255,255,255,0.25)" },
                                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.4)" },
                                                        },
                                                    }}
                                                />
                                                <TextField
                                                    label="End date"
                                                    type="date"
                                                    value={editedRecord.endMaintenanceDate || ""}
                                                    onChange={(e) => setEditedRecord((r) => ({ ...r, endMaintenanceDate: e.target.value }))}
                                                    InputLabelProps={{ shrink: true }}
                                                    sx={{
                                                        minWidth: 220,
                                                        "& .MuiOutlinedInput-root": {
                                                            bgcolor: "#0f1115",
                                                            color: "white",
                                                            "& fieldset": { borderColor: "rgba(255,255,255,0.25)" },
                                                            "&:hover fieldset": { borderColor: "rgba(255,255,255,0.4)" },
                                                        },
                                                    }}
                                                />
                                            </Stack>

                                            <TextField
                                                label="Description"
                                                value={editedRecord.description || ""}
                                                onChange={(e) => setEditedRecord((r) => ({ ...r, description: e.target.value }))}
                                                fullWidth
                                                multiline
                                                rows={4}
                                                sx={{
                                                    "& .MuiOutlinedInput-root": {
                                                        bgcolor: "#0f1115",
                                                        color: "white",
                                                        "& fieldset": { borderColor: "rgba(255,255,255,0.25)" },
                                                        "&:hover fieldset": { borderColor: "rgba(255,255,255,0.4)" },
                                                    },
                                                }}
                                            />
                                        </Stack>
                                    ) : (
                                        <Stack spacing={1} sx={{ color: "white" }}>
                                            <Box sx={{ display: "flex", gap: 3, flexWrap: "wrap" }}>
                                                <Typography sx={{ opacity: 0.9 }}>
                                                    <b>Status:</b> {record.status}
                                                </Typography>
                                                <Typography sx={{ opacity: 0.9 }}>
                                                    <b>Request:</b> {record.requestMaintenanceDate?.format("DD/MM/YYYY")}
                                                </Typography>
                                                <Typography sx={{ opacity: 0.9 }}>
                                                    <b>Scheduled:</b> {record.scheduledMaintenanceDate ? record.scheduledMaintenanceDate.format("DD/MM/YYYY") : "N/A"}
                                                </Typography>
                                                <Typography sx={{ opacity: 0.9 }}>
                                                    <b>End:</b> {record.endMaintenanceDate ? record.endMaintenanceDate.format("DD/MM/YYYY") : "N/A"}
                                                </Typography>
                                            </Box>
                                            <Typography sx={{ opacity: 0.9 }}>
                                                <b>Description:</b> {record.description}
                                            </Typography>
                                        </Stack>
                                    )}
                                </CardContent>

                                <Divider sx={{ opacity: 0.12 }} />

                                <CardActions sx={{ p: 2, justifyContent: "flex-end" }}>
                                    {editingRecordId === record.id ? (
                                        <Stack direction="row" spacing={1.5}>
                                            <Button
                                                variant="outlined"
                                                startIcon={<CloseIcon />}
                                                onClick={() => { setEditingRecordId(null); setEditedRecord({}); setFormError(null); }}
                                                sx={{
                                                    color: "white",
                                                    borderColor: "rgba(255,255,255,0.3)",
                                                    "&:hover": { borderColor: "white", bgcolor: "rgba(255,255,255,0.06)" },
                                                }}
                                            >
                                                Cancel
                                            </Button>
                                            <Button
                                                variant="contained"
                                                startIcon={<SaveIcon />}
                                                onClick={handleSaveRecord}
                                                sx={{
                                                    background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                                    "&:hover": { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" },
                                                }}
                                            >
                                                Save
                                            </Button>
                                        </Stack>
                                    ) : (
                                        user && user.role !== "CUSTOMER" && (
                                            <Stack direction="row" spacing={1.2}>
                                                {record.status !== "COMPLETED" && (
                                                    <>
                                                        <Button
                                                            variant="outlined"
                                                            startIcon={<DeleteForeverIcon />}
                                                            onClick={() => handleDeleteVehicleMaintenanceRecord(record.id!)}
                                                            sx={{
                                                                color: "#fda4af",
                                                                borderColor: "rgba(253,164,175,0.5)",
                                                                "&:hover": { borderColor: "#fda4af", bgcolor: "rgba(253,164,175,0.08)" },
                                                            }}
                                                        >
                                                            Delete
                                                        </Button>
                                                        <Button
                                                            variant="contained"
                                                            startIcon={<EditIcon />}
                                                            onClick={() => handleEditRecord(record)}
                                                            sx={{
                                                                background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                                                "&:hover": { background: "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)" },
                                                            }}
                                                        >
                                                            Edit
                                                        </Button>
                                                    </>
                                                )}
                                            </Stack>
                                        )
                                    )}
                                </CardActions>
                            </Card>
                        );
                    })}
                    {records.length === 0 && (
                        <Typography sx={{ color: "white", opacity: 0.85, textAlign: "center", py: 2 }}>
                            No records found.
                        </Typography>
                    )}
                </Stack>
            )}

            {/* PAGINATION */}
            {!loading && totalPages > 1 && (
                <Box display="flex" justifyContent="center" sx={{ mt: 3 }}>
                    <Pagination
                        count={totalPages}
                        page={page}
                        onChange={(_, p) => setPage(p)}
                        color="primary"
                        sx={{
                            "& .MuiPaginationItem-root": { color: "white" },
                            "& .Mui-selected": { bgcolor: "#667eea !important" },
                        }}
                    />
                </Box>
            )}
        </Box>
    );
};

export default MaintenanceInfo;
