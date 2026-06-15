import { useParams, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { getPastReservationSummaryById } from "../services/reservationAPI";
import dayjs from "dayjs";
import Header from "../components/Header";
import { useUserRoleContext } from "../context/UserRoleContext";

import {
    Box,
    Container,
    Card,
    CardContent,
    Typography,
    Chip,
    Stack,
    Divider,
    Button,
    Alert,
    Avatar,
    Skeleton,
} from "@mui/material";
import DirectionsCarFilledIcon from "@mui/icons-material/DirectionsCarFilled";
import PlaceIcon from "@mui/icons-material/Place";
import EventIcon from "@mui/icons-material/Event";
import EuroIcon from "@mui/icons-material/Euro";
import PaymentIcon from "@mui/icons-material/Payment";

export function SummaryPastOrder() {
    const { reservationId } = useParams<{ reservationId: string }>();
    const [summary, setSummary] = useState<any | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();
    const { user } = useUserRoleContext();

    useEffect(() => {
        const fetchSummary = async () => {
            try {
                if (!reservationId) return;
                setLoading(true);
                // 👇 stessa logica della tua versione (userId "1")
                const data = await getPastReservationSummaryById(
                    reservationId,
                    "1",
                    user?.csrf || ""
                );
                setSummary(data);
            } catch (err) {
                console.error(err);
                setError("Errore nel recupero del riepilogo della prenotazione.");
            } finally {
                setLoading(false);
            }
        };
        fetchSummary();
    }, [reservationId, user?.csrf]);

    // Mappa colori stato (per passato spesso COMPLETED/CANCELLED)
    const normStatus = summary?.reservationStatus || "-";
    const statusColor: "default" | "success" | "warning" | "error" | "info" =
        normStatus === "COMPLETED"
            ? "success"
            : normStatus === "CANCELLED"
                ? "error"
                : "info";

    const HEADER_H = 180; // altezza stimata header per togliere scrollbar

    return (
        <>
            <Header />

            <Box
                sx={{
                    minHeight: `calc(100dvh - ${HEADER_H}px)`,
                    py: 2,
                    px: 2,
                    mt: 8,
                    overflowX: "clip",
                }}
            >
                <Container maxWidth="lg">
                    {error && (
                        <Alert
                            severity="error"
                            sx={{
                                mb: 2,
                                borderRadius: 2,
                                background: "rgba(244,67,54,0.10)",
                                border: "1px solid rgba(244,67,54,0.30)",
                                color: "white",
                                "& .MuiAlert-icon": { color: "#F44336" },
                            }}
                        >
                            {error}
                        </Alert>
                    )}

                    <Card
                        sx={{
                            maxWidth: 980,
                            mx: "auto",
                            background: "linear-gradient(145deg, #1a1a2e, #16213e)",
                            border: "1px solid rgba(255,255,255,0.1)",
                            borderRadius: "20px",
                            color: "white",
                            boxShadow: "0 20px 40px rgba(0,0,0,0.45)",
                        }}
                    >
                        <CardContent sx={{ p: 3 }}>
                            {/* Header card */}
                            <Stack
                                direction="row"
                                alignItems="center"
                                justifyContent="space-between"
                                spacing={2}
                                mb={2}
                            >
                                <Stack direction="row" spacing={1.5} alignItems="center">
                                    <Avatar
                                        sx={{
                                            width: 44,
                                            height: 44,
                                            background:
                                                "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                        }}
                                    >
                                        <DirectionsCarFilledIcon />
                                    </Avatar>
                                    <Box>
                                        {loading ? (
                                            <Skeleton variant="text" width={260} height={28} />
                                        ) : (
                                            <Typography variant="h6" fontWeight={800} lineHeight={1.2}>
                                                Reservation Summary #{summary?.id}
                                            </Typography>
                                        )}
                                        <Typography
                                            variant="caption"
                                            sx={{ color: "rgba(255,255,255,0.7)" }}
                                        >
                                            Riepilogo prenotazione e pagamento
                                        </Typography>
                                    </Box>
                                </Stack>

                                {loading ? (
                                    <Skeleton variant="rounded" width={120} height={28} />
                                ) : (
                                    <Chip
                                        size="small"
                                        label={normStatus}
                                        color={statusColor}
                                        sx={{ fontWeight: 700 }}
                                    />
                                )}
                            </Stack>

                            <Divider sx={{ borderColor: "rgba(255,255,255,0.1)", mb: 2 }} />

                            {/* Layout 2 colonne senza Grid */}
                            {loading ? (
                                <Stack spacing={1.5}>
                                    <Skeleton variant="rounded" height={40} />
                                    <Skeleton variant="rounded" height={40} />
                                    <Skeleton variant="rounded" height={40} />
                                    <Skeleton variant="rounded" height={40} />
                                </Stack>
                            ) : (
                                <Box
                                    sx={{
                                        display: "flex",
                                        flexWrap: "wrap",
                                        gap: 1.5,
                                        "& > .row": {
                                            flex: "1 1 calc(50% - 12px)",
                                            minWidth: 260,
                                        },
                                    }}
                                >
                                    <Row
                                        className="row"
                                        icon={<PlaceIcon />}
                                        label="Route"
                                        value={
                                            <>
                                                <strong>Pickup:</strong> {summary.pickupAddress} —{" "}
                                                <strong>Pickoff:</strong> {summary.pickoffAddress}
                                            </>
                                        }
                                    />
                                    <Row
                                        className="row"
                                        icon={<PaymentIcon />}
                                        label="Payment Status"
                                        value={summary.paymentStatus}
                                    />

                                    <Row
                                        className="row"
                                        icon={<EventIcon />}
                                        label="Start Date"
                                        value={dayjs(summary.startDate).format("DD/MM/YYYY")}
                                    />
                                    <Row
                                        className="row"
                                        icon={<EventIcon />}
                                        label="Scheduled End"
                                        value={dayjs(summary.scheduledEndDate).format(
                                            "DD/MM/YYYY"
                                        )}
                                    />

                                    <Row
                                        className="row"
                                        icon={<EventIcon />}
                                        label="Dropoff Date"
                                        value={
                                            summary.releaseDate
                                                ? dayjs(summary.releaseDate).format("DD/MM/YYYY")
                                                : "Car not returned"
                                        }
                                    />
                                    <Row
                                        className="row"
                                        icon={<EuroIcon />}
                                        label="Amount paid"
                                        value={`${summary.amount} ${summary.currency || "€"}`}
                                    />

                                    <Row
                                        className="row"
                                        label="Billing Address"
                                        value={summary.billingAddress}
                                    />
                                    <Row
                                        className="row"
                                        label="Payment System"
                                        value={summary.paymentSystem || "—"}
                                    />

                                    <Row className="row" label="ZIP" value={summary.zipCode} />
                                    <Row className="row" label="Country" value={summary.country} />
                                </Box>
                            )}

                            {/* Azioni */}
                            <Stack direction="row" spacing={1.5} mt={3} justifyContent="flex-end">
                                <Button
                                    variant="outlined"
                                    onClick={() => navigate("/rental-history")}
                                    sx={{
                                        color: "white",
                                        borderColor: "rgba(255,255,255,0.3)",
                                        textTransform: "none",
                                        borderRadius: "10px",
                                        px: 2,
                                        "&:hover": {
                                            borderColor: "white",
                                            background: "rgba(255,255,255,0.08)",
                                        },
                                    }}
                                >
                                    Go Back
                                </Button>
                                <Button
                                    variant="contained"
                                    onClick={() => navigate("/vehicle-catalogue")}
                                    sx={{
                                        textTransform: "none",
                                        borderRadius: "10px",
                                        fontWeight: 700,
                                        px: 2.5,
                                        background:
                                            "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
                                        boxShadow: "0 6px 18px rgba(102,126,234,0.35)",
                                        "&:hover": {
                                            background:
                                                "linear-gradient(135deg, #5a67d8 0%, #6b46c1 100%)",
                                            boxShadow: "0 10px 28px rgba(102,126,234,0.55)",
                                            transform: "translateY(-1px)",
                                        },
                                    }}
                                >
                                    Vehicle Catalogue
                                </Button>
                            </Stack>
                        </CardContent>
                    </Card>
                </Container>
            </Box>
        </>
    );
}

/** Riga riutilizzabile (no Grid) */
function Row({
                 className,
                 icon,
                 label,
                 value,
             }: {
    className?: string;
    icon?: React.ReactNode;
    label: string;
    value: React.ReactNode;
}) {
    return (
        <Stack
            className={className}
            direction="row"
            spacing={1.5}
            alignItems="center"
            sx={{
                background: "rgba(255,255,255,0.04)",
                border: "1px solid rgba(255,255,255,0.08)",
                borderRadius: 1.5,
                p: 1.25,
            }}
        >
            {icon && (
                <Avatar
                    sx={{
                        width: 32,
                        height: 32,
                        fontSize: 18,
                        background: "rgba(255,255,255,0.08)",
                    }}
                >
                    {icon}
                </Avatar>
            )}
            <Box sx={{ overflow: "hidden" }}>
                <Typography variant="caption" sx={{ color: "rgba(255,255,255,0.6)" }}>
                    {label}
                </Typography>
                <Typography variant="body2" fontWeight={700} sx={{ wordBreak: "break-word" }}>
                    {value}
                </Typography>
            </Box>
        </Stack>
    );
}

export default SummaryPastOrder;
