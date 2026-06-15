import { useEffect, useMemo, useState, useRef } from "react";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";
import {
    ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, Cell,
} from "recharts";
import { getVehicles } from "../services/carAPI.ts";
import { getVehicleAnalytics } from "../services/analyticsApi.ts";
import { VehicleAnalyticsDTO } from "../models/VehicleAnalytics.ts";

type VehicleLite = {
    id: number;
    licensePlate: string;
    carModel: string;
};

const statusColorMap: Record<string, string> = {
    Completed: "#22c55e",
    Canceled:  "#eab308",
    Deleted:   "#ef4444",
};

const maintColorMap: Record<string, string> = {
    Pending:   "#eab308",
    Completed: "#22c55e",
};

function extractVehiclesRows(paginated: any): any[] {
    if (!paginated) return [];
    if (Array.isArray(paginated.items)) return paginated.items;
    if (Array.isArray(paginated.content)) return paginated.content;
    if (Array.isArray(paginated.data)) return paginated.data;
    if (paginated.data?.list && Array.isArray(paginated.data.list)) return paginated.data.list;
    return [];
}

const Panel: React.FC<{ title: string; children: React.ReactNode }> = ({ title, children }) => (
    <section
        style={{
            background: "#e0f3ff",
            border: "1px solid #3a3f4b",
            borderRadius: 14,
            padding: 12,
            boxShadow: "0 6px 18px rgba(0,0,0,0.35)",
            color: "black",
        }}
    >
        <h3 style={{ fontSize: 16, fontWeight: 600, margin: "0 0 8px 0", padding: "0 10px" }}>{title}</h3>
        {children}
    </section>
);

const Stat: React.FC<{ label: string; value: string | number }> = ({ label, value }) => (
    <div
        style={{
            background: "white",
            border: "1px solid #d1d5db",
            borderRadius: 12,
            padding: "10px 12px",
            minWidth: 160,
        }}
    >
        <div style={{ fontSize: 12, color: "#6b7280" }}>{label}</div>
        <div style={{ fontSize: 20, fontWeight: 700 }}>{value}</div>
    </div>
);

export default function VehicleAnalytics() {
    const [vehicles, setVehicles] = useState<VehicleLite[]>([]);
    const [selectedId, setSelectedId] = useState<number | "">("");
    const [analytics, setAnalytics] = useState<VehicleAnalyticsDTO | null>(null);

    const [loadingVehicles, setLoadingVehicles] = useState(true);
    const [loadingKpi, setLoadingKpi] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const { user } = useUserRoleContext();

    // === NEW: stato per l'autocomplete al posto della <select> ===
    const [searchTerm, setSearchTerm] = useState("");
    const [openList, setOpenList] = useState(false);
    const inputRef = useRef<HTMLInputElement | null>(null);

    // carica la combo veicoli
    useEffect(() => {
        let alive = true;
        (async () => {
            setLoadingVehicles(true);
            setError(null);
            try {
                const csrf = user?.csrf ?? "";
                const resp = await getVehicles(0, 1000, csrf);
                const rows = extractVehiclesRows(resp);
                const lite: VehicleLite[] = rows
                    .map((v: any) => ({
                        id: v.id,
                        licensePlate: v.licensePlate ?? v.plate ?? v.license_plate ?? "N/A",
                        carModel: v.carModel?.model ?? v.carModel ?? v.model ?? "N/A",
                    }))
                    .filter((x: VehicleLite) => typeof x.id === "number" && !!x.licensePlate);

                if (!alive) return;
                setVehicles(lite);
                if (lite.length && selectedId === "") {
                    setSelectedId(lite[0].id);
                    setSearchTerm(`${lite[0].carModel} — ${lite[0].licensePlate} - ${lite[0].id}`);
                }
            } catch (e: any) {
                if (!alive) return;
                setError(e?.message ?? "Failed to load vehicles");
            } finally {
                if (!alive) return;
                setLoadingVehicles(false);
            }
        })();
        return () => { alive = false; };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    const filtered = useMemo(() => {
        const q = searchTerm.trim().toLowerCase();
        if (!q) return vehicles.slice(0, 30); // primi 10 se vuoto
        return vehicles
            .filter(v =>
                (v.carModel || "").toLowerCase().includes(q) ||
                (v.licensePlate || "").toLowerCase().includes(q) ||
                String(v.id).includes(q)
            )
            .slice(0, 10);
    }, [vehicles, searchTerm]);

    const labelFor = (v: VehicleLite) => `${v.carModel} — ${v.licensePlate}`;

    const pickVehicle = (v: VehicleLite) => {
        setSelectedId(v.id);
        setSearchTerm(labelFor(v));   // mostro la scelta nell'input
        setOpenList(false);
        // mantengo il flusso: l'utente clicca poi "Analyze"
        // se vuoi auto-analizzare subito, qui potresti chiamare handleAnalyze()
    };

    const handleAnalyze = async () => {
        if (selectedId === "") return;
        setError(null);
        setLoadingKpi(true);
        setAnalytics(null);
        try {
            const csrf = user?.csrf ?? "";
            const res = await getVehicleAnalytics(Number(selectedId), csrf);
            setAnalytics(res);
        } catch (e: any) {
            if (e?.status === 404) {
                setError("Non sono presenti statistiche al momento per questo veicolo.");
            } else {
                const msg = String(e?.message ?? "");
                if (/(^|[\s:])404(\s|$)/.test(msg)) {
                    setError("Non sono presenti statistiche al momento per questo veicolo.");
                } else {
                    setError(e?.message ?? "Failed to load analytics");
                }
            }
        } finally {
            setLoadingKpi(false);
        }
    };

    // Serie per i grafici
    const reservationStatusSeries = useMemo(() => {
        if (!analytics) return [];
        return [
            { name: "Completed", count: analytics.completedReservationsCount },
            { name: "Canceled",  count: analytics.canceledReservationsCount },
            { name: "Deleted",   count: analytics.deletedReservationsCount },
        ];
    }, [analytics]);

    const maintenanceSeries = useMemo(() => {
        if (!analytics) return [];
        return [
            { name: "Pending",   count: analytics.maintenancePendingCount },
            { name: "Completed", count: analytics.maintenanceCompletedCount },
        ];
    }, [analytics]);

    return (
        <div style={{ display: "grid", gridTemplateColumns: "1fr", gap: 16 }}>
            {/* Header: selezione veicolo (autocomplete) */}
            <section
                style={{
                    display: "flex",
                    gap: 12,
                    alignItems: "center",
                    background: "#0b1220",
                    border: "1px solid #334155",
                    borderRadius: 14,
                    padding: 12,
                    color: "#e2e8f0",
                    position: "relative",
                }}
            >
                <div style={{ fontWeight: 700, fontSize: 16 }}>Select a vehicle to analyze it.</div>
                <div style={{ flex: 1 }} />

                {loadingVehicles ? (
                    <span>Caricamento veicoli…</span>
                ) : (
                    <>
                        <label htmlFor="vehicle-search" style={{ marginRight: 8 }}>
                            Vehicle:
                        </label>

                        <div style={{ display: "flex", flexDirection:"row", gap: 50, alignItems: "center" }}>

                            {/* === INPUT AUTOCOMPLETE (rimpiazza la <select>) === */}
                            <div style={{ maxWidth: 250 }}>
                                <input
                                    id="vehicle-search"
                                    ref={inputRef}
                                    type="text"
                                    value={searchTerm}
                                    placeholder="Cerca per modello, targa o ID…"
                                    onChange={(e) => { setSearchTerm(e.target.value); setOpenList(true); }}
                                    onFocus={() => setOpenList(true)}
                                    onKeyDown={(e) => {
                                        if (e.key === "Enter" && filtered.length > 0) {
                                            pickVehicle(filtered[0]);
                                            // evita submit di form eventuali
                                            e.preventDefault();
                                        } else if (e.key === "Escape") {
                                            setOpenList(false);
                                            (e.target as HTMLInputElement).blur();
                                        }
                                    }}
                                    style={{
                                        background: "white",
                                        color: "black",
                                        border: "1px solid #94a3b8",
                                        borderRadius: 8,
                                        padding: "6px 10px",
                                        width: "100%",
                                        marginLeft: 8,
                                    }}
                                />

                                {openList && filtered.length > 0 && (
                                    <div
                                        style={{
                                            position: "absolute",
                                            top: "110%",
                                            left: 0,
                                            right: 0,
                                            background: "white",
                                            color: "black",
                                            border: "1px solid #94a3b8",
                                            borderRadius: 8,
                                            boxShadow: "0 8px 18px rgba(0,0,0,0.25)",
                                            zIndex: 30,
                                            maxHeight: 260,
                                            overflowY: "auto",
                                        }}
                                        onMouseDown={(e) => e.preventDefault()} // evita blur quando clicchi
                                    >
                                        {filtered.map((v) => (
                                            <div
                                                key={v.id}
                                                onClick={() => pickVehicle(v)}
                                                style={{
                                                    padding: "8px 10px",
                                                    cursor: "pointer",
                                                    display: "flex",
                                                    justifyContent: "space-between",
                                                    alignItems: "center",
                                                }}
                                                title={labelFor(v)}
                                            >
                                                <span style={{ fontWeight: 600 }}>{v.carModel}</span>
                                                <span style={{ opacity: 0.8, fontSize: 12 }}>
                        {v.licensePlate} · ID {v.id}
                      </span>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>

                            <div>
                                <button
                                    onClick={handleAnalyze}
                                    disabled={selectedId === "" || loadingKpi}
                                    style={{
                                        background: "#22c55e",
                                        color: "white",
                                        fontWeight: 700,
                                        border: "1px solid #16a34a",
                                        borderRadius: 10,
                                        padding: "8px 14px",
                                        cursor: selectedId === "" || loadingKpi ? "not-allowed" : "pointer",
                                    }}
                                >
                                    {loadingKpi ? "Analyzing…" : "Analyze"}
                                </button>

                            </div>

                        </div>

                    </>
                )}
            </section>

            {/* Errori */}
            {error && (
                <div
                    style={{
                        background: "#fee2e2",
                        border: "1px solid #ef4444",
                        color: "#991b1b",
                        padding: 12,
                        borderRadius: 12,
                    }}
                >
                    {error}
                </div>
            )}

            {/* KPI + Grafici */}
            {analytics && (
                <>
                    <Panel title={`Overview — ${analytics.licensePlate} (#${analytics.vehicleId})`}>
                        <div style={{display: "flex", gap: 16, padding: "1rem", flexWrap: "wrap" }}>
                            <Stat label="Travelled Km" value={analytics.kilometersTravelled.toLocaleString()} />
                            <Stat label="Pending cleanings" value={analytics.pendingCleaning ? "Sì" : "No"} />
                            <Stat label="Pending repairs" value={analytics.pendingRepairsFlag ? "Sì" : "No"} />
                            <Stat label="Min. Score" value={analytics.minimumScore} />
                            <Stat label="Availability" value={analytics.availability} />
                            <Stat
                                label="Avg Rating"
                                value={analytics.averageEvaluation != null ? analytics.averageEvaluation.toFixed(2) : "—"}
                            />
                            <Stat label="Ratings count" value={analytics.ratingsCount} />
                            <Stat label="Tot. reservation" value={analytics.totalReservationsCount} />
                            {typeof analytics.activeReservationsOpenCount === "number" && (
                                <Stat label="Active reservation" value={analytics.activeReservationsOpenCount} />
                            )}
                            {typeof analytics.daysSinceLastDelivery === "number" && (
                                <Stat label="Days since last delivery" value={analytics.daysSinceLastDelivery} />
                            )}
                        </div>
                    </Panel>

                    <Panel title="Status for reservations">
                        <div style={{ height: 260 }}>
                            <ResponsiveContainer width="100%" height="100%">
                                <BarChart data={reservationStatusSeries}>
                                    <CartesianGrid stroke="#cbd5e1" strokeDasharray="10 4" vertical={false} />
                                    <XAxis dataKey="name" tick={{ fill: "black", fontSize: 11 }} />
                                    <YAxis allowDecimals={false} tick={{ fill: "black", fontSize: 11 }} />
                                    <Tooltip />
                                    <Legend />
                                    <Bar dataKey="count" name="Status" radius={[6, 6, 0, 0]}>
                                        {reservationStatusSeries.map((d, i) => (
                                            <Cell key={`rs-${i}`} fill={statusColorMap[d.name] || "#64748b"} />
                                        ))}
                                    </Bar>
                                </BarChart>
                            </ResponsiveContainer>
                        </div>
                    </Panel>

                    <Panel title="Maintenance">
                        <div style={{ display: "flex", gap: 12, flexWrap: "wrap", marginBottom: 12 }}>
                            <Stat label="Pending" value={analytics.maintenancePendingCount} />
                            <Stat label="Completed" value={analytics.maintenanceCompletedCount} />
                           {/* <Stat
                                label="Next scheduled"
                                value={analytics.nextScheduledMaintenanceDate ? new Date(analytics.nextScheduledMaintenanceDate).toLocaleDateString() : "—"}
                            />*/}
                        </div>
                        <div style={{ height: 220 }}>
                            <ResponsiveContainer width="100%" height="100%">
                                <BarChart data={maintenanceSeries}>
                                    <CartesianGrid stroke="#cbd5e1" strokeDasharray="3 3" vertical={false} />
                                    <XAxis dataKey="name" tick={{ fill: "#334155", fontSize: 11 }} />
                                    <YAxis allowDecimals={false} tick={{ fill: "#334155", fontSize: 11 }} />
                                    <Tooltip />
                                    <Legend />
                                    <Bar dataKey="count" name="Status" radius={[6, 6, 0, 0]}>
                                        {maintenanceSeries.map((d, i) => (
                                            <Cell key={`m-${i}`} fill={maintColorMap[d.name] || "#64748b"} />
                                        ))}
                                    </Bar>
                                </BarChart>
                            </ResponsiveContainer>
                        </div>
                    </Panel>

                    <Panel title="Routes / Avg. Duration / Last delivery">
                        <div style={{
                            display: "grid",
                            gridTemplateColumns: "repeat(auto-fit, minmax(260px, 1fr))",
                            gap: 12
                        }}>
                            {/*          <div style={{ background: "white", border: "1px solid #d1d5db", borderRadius: 12, padding: 12 }}>
                                <div style={{ fontWeight: 700, marginBottom: 6 }}>Defects</div>
                                <div style={{ marginBottom: 8 }}>
                                    <strong>Total:</strong> {analytics.pastDefectsCount}
                                </div>
                                <div>
                                    <strong>Last:</strong>{" "}
                                    {analytics.lastDefect
                                        ? `${new Date(analytics.lastDefect.date).toLocaleDateString()} — ${analytics.lastDefect.description}`
                                        : "—"}
                                </div>
                            </div>*/}

                            <div style={{
                                background: "white",
                                border: "1px solid #d1d5db",
                                borderRadius: 12,
                                padding: 12
                            }}>
                                <div style={{fontWeight: 700, marginBottom: 6}}>Most frequent route</div>
                                {analytics.mostFrequentRoute ? (
                                    <div>
                                        <div><strong>From:</strong> {analytics.mostFrequentRoute.pickup}</div>
                                        <div><strong>To:</strong> {analytics.mostFrequentRoute.dropoff}</div>
                                        <div><strong>Count:</strong> {analytics.mostFrequentRoute.count}</div>
                                    </div>
                                ) : ("—")}
                            </div>


                            <div style={{display: "flex", gap: 12, flexWrap: "wrap"}}>
                                <Stat
                                    label="Average duration"
                                    value={analytics.averagePlannedDurationDays != null ? analytics.averagePlannedDurationDays.toFixed(2) : "—"}
                                />
                                <Stat
                                    label="Last delivery"
                                    value={analytics.lastReservationDeliveredAt ? new Date(analytics.lastReservationDeliveredAt).toLocaleString() : "—"}
                                />
                            </div>

                            {/*<div style={{ background: "white", border: "1px solid #d1d5db", borderRadius: 12, padding: 12 }}>
                                <div style={{ fontWeight: 700, marginBottom: 6 }}>Last evaluation</div>
                                {analytics.lastEvaluation ? (
                                    <div>
                                        <div><strong>Date:</strong> {new Date(analytics.lastEvaluation.deliveredAt).toLocaleString()}</div>
                                        <div><strong>Score:</strong> {analytics.lastEvaluation.score}</div>
                                        <div><strong>Note:</strong> {analytics.lastEvaluation.description ? analytics.lastEvaluation.description : "—"}</div>
                                    </div>
                                ) : ("—")}
                            </div>*/}
                        </div>

                    </Panel>
                </>
            )}
        </div>
    );
}
