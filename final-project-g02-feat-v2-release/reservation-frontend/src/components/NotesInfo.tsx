import React, { useEffect, useState } from "react";
import {
    deleteNote,
    getAllVehicleNotes,
    updateNote,
} from "../services/carAPI.ts";
import { VehicleNote } from "../models/VehicleNote";
import dayjs from "dayjs";
import {
    Box,
    Card,
    CardContent,
    CardActions,
    Divider,
    Typography,
    TextField,
    Button,
    Alert,
    CircularProgress,
    Stack,
    Pagination,
} from "@mui/material";
import DeleteForeverIcon from "@mui/icons-material/DeleteForever";
import EditIcon from "@mui/icons-material/Edit";
import SaveIcon from "@mui/icons-material/Save";
import CloseIcon from "@mui/icons-material/Close";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";

interface VehicleIdProp {
    vehicleId: number;
    author?: string | null;
    startDate?: string;
    endDate?: string;
    sort?: string | null;
    order?: string | null;
}

const PAGE_SIZE = 3;

/** Stili riutilizzabili (coerenti con Maintenance) */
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
    "& .MuiInputLabel-root": { color: "white" },
    "& .MuiInputLabel-root.Mui-focused": { color: "white" },
    "& .MuiSvgIcon-root": { color: "white" },
};
const dateIconLightSX = {
    '& input[type="date"]': { colorScheme: "dark" },
    '& input[type="date"]::-webkit-calendar-picker-indicator': {
        filter: "invert(1)",
        opacity: 1,
        cursor: "pointer",
    },
};

const NotesInfo: React.FC<VehicleIdProp> = ({
                                                vehicleId,
                                                author,
                                                startDate,
                                                endDate,
                                                sort,
                                                order,
                                            }) => {
    const [notes, setNotes] = useState<VehicleNote[]>([]);
    const [editingNoteId, setEditingNoteId] = useState<number | null>(null);
    const [editedNote, setEditedNote] = useState<Partial<VehicleNote>>({});
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const { user } = useUserRoleContext();

    const fetchNotes = async () => {
        setLoading(true);
        setError(null);
        try {
            const result = await getAllVehicleNotes(
                vehicleId,
                page - 1,
                PAGE_SIZE,
                user?.csrf,
                author,
                startDate,
                endDate,
                sort,
                order
            );
            setNotes(result.content);
            setTotalPages(Math.ceil(result.totalElements / PAGE_SIZE));
        } catch (err: any) {
            setError(err.message || "Errore sconosciuto");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchNotes();
    }, [vehicleId, page, author, startDate, endDate, sort, order]);

    const handleDeleteNote = async (noteId: number, vehicleId: number) => {
        if (!window.confirm("Do you really want to delete this note?")) return;
        try {
            await deleteNote(vehicleId, noteId, user?.csrf);
            setNotes((prev) => prev.filter((n) => n.id !== noteId));
        } catch (err: any) {
            setError(err.message || "Errore durante l'eliminazione della nota");
        }
    };

    const handleEditNote = (note: VehicleNote) => {
        setEditingNoteId(note.id);
        setEditedNote({ ...note });
    };

    const handleSaveNote = async () => {
        if (!editingNoteId || !editedNote.note || !editedNote.author) return;
        const updated: VehicleNote = {
            ...(notes.find((n) => n.id === editingNoteId)!),
            ...editedNote,
        };
        try {
            await updateNote(vehicleId, editingNoteId, updated, user?.csrf ?? "");
            setEditingNoteId(null);
            setEditedNote({});
            fetchNotes();
        } catch (err: any) {
            setError(err.message || "Errore durante l'aggiornamento della nota");
        }
    };

    const handleCancelEdit = () => {
        setEditingNoteId(null);
        setEditedNote({});
    };

    return (
        <Box sx={{ width: "100%", maxWidth: 960, mx: "auto" }}>
            {loading ? (
                <Box display="flex" justifyContent="center" my={4}>
                    <CircularProgress />
                </Box>
            ) : error ? (
                <Alert severity="error" sx={{ mb: 2 }}>
                    {error}
                </Alert>
            ) : (
                <Stack spacing={2}>
                    {notes.map((note) => {
                        const isEditing = editingNoteId === note.id;
                        return (
                            <Card
                                key={note.id}
                                sx={{
                                    borderRadius: 3,
                                    bgcolor: "rgba(13,17,23,0.95)",
                                    border: "1px solid rgba(255,255,255,0.1)",
                                    boxShadow: "0 16px 40px rgba(0,0,0,0.5)",
                                }}
                            >
                                <CardContent sx={{ pb: 1 }}>
                                    <Stack
                                        direction="row"
                                        alignItems="center"
                                        justifyContent="space-between"
                                        mb={1}
                                    >
                                        <Typography sx={{ color: "white", fontWeight: 800 }}>
                                            {isEditing ? "Edit Note" : `Note #${note.id}`}
                                        </Typography>
                                        {!isEditing && (
                                            <Typography sx={{ color: "rgba(255,255,255,0.8)" }}>
                                                {dayjs(note.noteDate).format("DD/MM/YYYY")}
                                            </Typography>
                                        )}
                                    </Stack>

                                    {isEditing ? (
                                        <Stack spacing={2}>
                                            <TextField
                                                label="Note"
                                                value={editedNote.note || ""}
                                                onChange={(e) =>
                                                    setEditedNote((p) => ({ ...p, note: e.target.value }))
                                                }
                                                fullWidth
                                                multiline
                                                minRows={3}
                                                sx={inputSX}
                                            />

                                            <Stack direction={{ xs: "column", sm: "row" }} spacing={2}>
                                                <TextField
                                                    label="Author"
                                                    value={editedNote.author || ""}
                                                    onChange={(e) =>
                                                        setEditedNote((p) => ({
                                                            ...p,
                                                            author: e.target.value,
                                                        }))
                                                    }
                                                    sx={{ ...inputSX, minWidth: 220 }}
                                                />
                                                <TextField
                                                    label="Date"
                                                    type="date"
                                                    InputLabelProps={{ shrink: true }}
                                                    value={
                                                        editedNote.noteDate
                                                            ? dayjs(editedNote.noteDate).format("YYYY-MM-DD")
                                                            : ""
                                                    }
                                                    onChange={(e) =>
                                                        setEditedNote((p) => ({
                                                            ...p,
                                                            noteDate: dayjs(e.target.value),
                                                        }))
                                                    }
                                                    sx={{ ...inputSX, ...dateIconLightSX, minWidth: 220 }}
                                                />
                                            </Stack>
                                        </Stack>
                                    ) : (
                                        <Stack spacing={1} sx={{ color: "white" }}>
                                            <Typography sx={{ opacity: 0.9 }}>
                                                <b>Note:</b> {note.note}
                                            </Typography>
                                            <Typography sx={{ opacity: 0.9 }}>
                                                <b>Author:</b> {note.author}
                                            </Typography>
                                        </Stack>
                                    )}
                                </CardContent>

                                <Divider sx={{ opacity: 0.12 }} />

                                <CardActions sx={{ p: 2, justifyContent: "flex-end" }}>
                                    {isEditing ? (
                                        <Stack direction="row" spacing={1.5}>
                                            <Button
                                                variant="outlined"
                                                startIcon={<CloseIcon />}
                                                onClick={handleCancelEdit}
                                                sx={{
                                                    color: "white",
                                                    borderColor: "rgba(255,255,255,0.3)",
                                                    "&:hover": {
                                                        borderColor: "white",
                                                        bgcolor: "rgba(255,255,255,0.06)",
                                                    },
                                                }}
                                            >
                                                Cancel
                                            </Button>
                                            <Button
                                                variant="contained"
                                                startIcon={<SaveIcon />}
                                                onClick={handleSaveNote}
                                                sx={{
                                                    background:
                                                        "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                                    "&:hover": {
                                                        background:
                                                            "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)",
                                                    },
                                                }}
                                            >
                                                Save
                                            </Button>
                                        </Stack>
                                    ) : (
                                        user &&
                                        user.role !== "CUSTOMER" && (
                                            <Stack direction="row" spacing={1.2}>
                                                <Button
                                                    variant="outlined"
                                                    startIcon={<DeleteForeverIcon />}
                                                    onClick={() => handleDeleteNote(note.id, vehicleId)}
                                                    sx={{
                                                        color: "#fda4af",
                                                        borderColor: "rgba(253,164,175,0.5)",
                                                        "&:hover": {
                                                            borderColor: "#fda4af",
                                                            bgcolor: "rgba(253,164,175,0.08)",
                                                        },
                                                    }}
                                                >
                                                    Delete
                                                </Button>
                                                <Button
                                                    variant="contained"
                                                    startIcon={<EditIcon />}
                                                    onClick={() => handleEditNote(note)}
                                                    sx={{
                                                        background:
                                                            "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                                        "&:hover": {
                                                            background:
                                                                "linear-gradient(135deg, #5568d3 0%, #6a4091 100%)",
                                                        },
                                                    }}
                                                >
                                                    Edit
                                                </Button>
                                            </Stack>
                                        )
                                    )}
                                </CardActions>
                            </Card>
                        );
                    })}

                    {notes.length === 0 && (
                        <Typography
                            sx={{ color: "white", opacity: 0.85, textAlign: "center", py: 2 }}
                        >
                            Nessuna nota trovata.
                        </Typography>
                    )}
                </Stack>
            )}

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

export default NotesInfo;
