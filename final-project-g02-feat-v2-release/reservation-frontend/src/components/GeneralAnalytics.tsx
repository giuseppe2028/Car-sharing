
// =============================================
// File: src/components/analytics/GeneralAnalytics.tsx
// Refactor of your current page into a reusable component
// =============================================
import { useEffect, useMemo, useState, ReactNode } from "react";
import { GeneralAnalytics as GeneralAnalyticsModel } from "../models/GeneralAnalytics.ts";
import { getGeneralAnalytics } from "../services/analyticsApi.ts";
import { useUserRoleContext } from "../context/UserRoleContext.tsx";
import {
    ResponsiveContainer,
    PieChart,
    Pie,
    Tooltip,
    Legend,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
} from "recharts";

function Panel({ title, children, style }: { title?: string; children: ReactNode; style?: React.CSSProperties }) {
    return (
        <section
            style={{
                background: "#e0f3ff",
                border: "1px solid #3a3f4b",
                borderRadius: 14,
                padding: 8,
                boxShadow: "0 6px 18px rgba(0,0,0,0.35)",
                color: "black",
                ...style,
            }}
        >
            {title && (
                <h3 style={{ fontSize: 16, fontWeight: 600, margin: "0 0 8px 0", opacity: 0.9, padding: "0 10px" }}>
                    {title}
                </h3>
            )}
            {children}
        </section>
    );
}

const CHART = {
    completed: "#22c55e",
    pending: "#f59e0b",
    canceled: "#ef4444",
    best: "#10b981",
    worst: "#ef4444",
    route: "#60a5fa",
    axis: "#334155",
    grid: "#cbd5e1",
    tooltipBg: "white",
    tooltipFg: "black",
};

export default function GeneralAnalytics() {
    const [analytics, setAnalytics] = useState<GeneralAnalyticsModel | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const { user } = useUserRoleContext();

    useEffect(() => {
        setLoading(true);
        getGeneralAnalytics(user?.csrf || "")
            .then((data) => {
                console.log("Analytics data:", data);
                setAnalytics(data);
            })
            .catch((err) => {
                console.error("Error fetching analytics:", err);
                setAnalytics(null);
            })
            .finally(() => setLoading(false));
    }, [user?.csrf]);

    const totalReservations = useMemo(() => {
        if (!analytics?.reservationCountsByStatus) return 0;
        return Object.values(analytics.reservationCountsByStatus).reduce((a, b) => a + b, 0);
    }, [analytics]);

    const statusData = useMemo(
        () =>
            analytics?.reservationCountsByStatus
                ? Object.entries(analytics.reservationCountsByStatus).map(([status, count]) => ({
                    name: status,
                    value: count,
                    fill:
                        status === "COMPLETED"
                            ? CHART.completed
                            : status === "PENDING"
                                ? CHART.pending
                                : CHART.canceled,
                }))
                : [],
        [analytics]
    );

    const routeData = useMemo(
        () =>
            analytics?.maxRoute
                ? [
                    {
                        name: analytics.maxRoute.city,
                        value: analytics.maxRoute.count,
                    },
                ]
                : [],
        [analytics]
    );

    const gridCss = `
    .charts-grid{display:grid;grid-template-columns:1fr;gap:16px;}
    @media (min-width:768px){.charts-grid{grid-template-columns:repeat(2,minmax(0,1fr));}}
    @media (min-width:1280px){.charts-grid{grid-template-columns:repeat(4,minmax(0,1fr));}}
  `;

    if (loading) {
        return <div style={{ color: "#e2e8f0", padding: 16 }}>Loading…</div>;
    }

    return (
        <div>
            <style>{gridCss}</style>

            {/* OVERVIEW */}
            <Panel title="Overview" style={{ marginBottom: 16 }}>
                <div style={{ overflowX: "auto" }}>
                    <table style={{ width: "100%", fontSize: 14, borderCollapse: "collapse" }}>
                        <tbody>
                        {[
                            ["Total Reservations", totalReservations],
                            [
                                "Avg Planned Duration",
                                `${analytics ? analytics.avgDuration.toFixed(2) : "-"} days`,
                            ],
                            ["Most Frequent Pickup", analytics?.maxPickupCity?.city ?? "-"],
                            ["Most Frequent Dropoff", analytics?.maxDropoffCity?.city ?? "-"],
                            [
                                "Top Route",
                                analytics?.maxRoute
                                    ? `${analytics.maxRoute.city} (${analytics.maxRoute.count})`
                                    : "-",
                            ],
                        ].map(([k, v], i) => (
                            <tr key={i} style={{ borderTop: "1px solid #3a3f4b" }}>
                                <td style={{ padding: "10px 16px", color: "#0b1220", width: 240 }}>{k}</td>
                                <td style={{ padding: "10px 0" }}>{v as string | number}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            </Panel>

            {/* GRID */}
            {analytics && (
                <div className="charts-grid">
                    {/* Donut: Status */}
                    <Panel title="Status Breakdown">
                        <div style={{ height: 250 }}>
                            <ResponsiveContainer width="100%" height="100%">
                                <PieChart>
                                    <Pie
                                        data={statusData}
                                        dataKey="value"
                                        nameKey="name"
                                        cx="50%"
                                        cy="50%"
                                        innerRadius={45}
                                        outerRadius={75}
                                        isAnimationActive
                                        label={(d: any) => (d && d.value ? `${d.value}` : "")}
                                        labelLine={false}
                                    />
                                    <Tooltip
                                        contentStyle={{
                                            backgroundColor: CHART.tooltipBg,
                                            color: CHART.tooltipFg,
                                            border: "none",
                                        }}
                                    />
                                    <Legend wrapperStyle={{ fontSize: 11 }} />
                                </PieChart>
                            </ResponsiveContainer>
                        </div>
                    </Panel>

                    {/* Bar: Route */}
                    <Panel title="Most Frequent Route">
                        <div style={{ height: 250 }}>
                            <ResponsiveContainer width="100%" height="100%">
                                <BarChart data={routeData}>
                                    <CartesianGrid stroke={CHART.grid} strokeDasharray="3 3" vertical={false} />
                                    <XAxis dataKey="name" tick={{ fill: CHART.axis, fontSize: 11 }} interval={0} />
                                    <YAxis allowDecimals={false} tick={{ fill: CHART.axis, fontSize: 11 }} domain={[0, "dataMax + 1"]} />
                                    <Tooltip
                                        contentStyle={{
                                            backgroundColor: CHART.tooltipBg,
                                            color: CHART.tooltipFg,
                                            border: "none",
                                        }}
                                    />
                                    <Bar dataKey="value" fill={CHART.route} radius={[6, 6, 0, 0]} />
                                </BarChart>
                            </ResponsiveContainer>
                        </div>
                    </Panel>

                    {/* Panel: Best Eval */}
                    <Panel title="Best Evaluation">
                        <div style={{ fontSize: 14 }}>
                            {analytics.bestEval ? (
                                <ul style={{ paddingLeft: 16 }}>
                                    <li>
                                        Vehicle: {analytics.bestEval.carModel} ({analytics.bestEval.licensePlate})
                                    </li>
                                    <li>Score: {analytics.bestEval.evaluationScore}</li>
                                    <li>Pickup: {analytics.bestEval.pickupAddress}</li>
                                    <li>Dropoff: {analytics.bestEval.dropoffAddress}</li>
                                </ul>
                            ) : (
                                <div style={{ color: "#475569" }}>Nessuna valutazione</div>
                            )}
                        </div>
                    </Panel>

                    {/* Panel: Worst Eval */}
                    <Panel title="Worst Evaluation">
                        <div style={{ fontSize: 14 }}>
                            {analytics.worstEval ? (
                                <ul style={{ paddingLeft: 16 }}>
                                    <li>
                                        Vehicle: {analytics.worstEval.carModel} ({analytics.worstEval.licensePlate})
                                    </li>
                                    <li>Score: {analytics.worstEval.evaluationScore}</li>
                                    <li>Pickup: {analytics.worstEval.pickupAddress}</li>
                                    <li>Dropoff: {analytics.worstEval.dropoffAddress}</li>
                                </ul>
                            ) : (
                                <div style={{ color: "#475569" }}>Nessuna valutazione</div>
                            )}
                        </div>
                    </Panel>
                </div>
            )}
        </div>
    );
}
