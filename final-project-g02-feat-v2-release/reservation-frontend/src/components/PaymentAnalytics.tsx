// src/components/PaymentAnalytics.tsx
import { useEffect, useMemo, useState, ReactNode } from "react";
import { useUserRoleContext } from "../context/UserRoleContext";
import { getPaymentAnalytics } from "../services/analyticsApi";
import { PaymentAnalyticsDTO } from "../models/PaymentAnalytics";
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
                <h3 style={{ fontSize: 16, fontWeight: 600, margin: "0 0 8px 0", opacity: 0.9, padding: "0 10px" }}>{title}</h3>
            )}
            {children}
        </section>
    );
}

const CHART = {
    created: "#60a5fa",
    paid: "#06b6d4",
    completed: "#22c55e",
    cancelled: "#ef4444",
    axis: "#334155",
    grid: "#cbd5e1",
    tooltipBg: "white",
    tooltipFg: "black",
};

export default function PaymentAnalytics() {
    const { user } = useUserRoleContext();
    const [data, setData] = useState<PaymentAnalyticsDTO | null>(null);
    const [loading, setLoading] = useState<boolean>(true);

    useEffect(() => {
        setLoading(true);
        getPaymentAnalytics(user?.csrf || "")
            .then(setData)
            .catch((e:any) => {
                console.error("Error fetching payment analytics:", e);
                setData(null);
            })
            .finally(() => setLoading(false));
    }, [user?.csrf]);

    const statusDonut = useMemo(() => {
        if (!data) return [];
        return [
            { name: "Created", value: data.totalCreated, fill: CHART.created },
            { name: "Paid", value: data.totalPaid, fill: CHART.paid },
            { name: "Completed", value: data.totalCompleted, fill: CHART.completed },
            { name: "Cancelled", value: data.totalCancelled, fill: CHART.cancelled },
        ];
    }, [data]);

    const funnelBar = useMemo(() => {
        if (!data) return [];
        return [
            { name: "Created", value: data.totalCreated },
            { name: "Paid", value: data.totalPaid },
            { name: "Completed", value: data.totalCompleted },
            { name: "Cancelled", value: data.totalCancelled },
        ];
    }, [data]);

    const gridCss = `
    .charts-grid{display:grid;grid-template-columns:1fr;gap:16px;}
    @media (min-width:768px){.charts-grid{grid-template-columns:repeat(2,minmax(0,1fr));}}
    @media (min-width:1280px){.charts-grid{grid-template-columns:repeat(3,minmax(0,1fr));}}
  `;

    if (loading) return <div style={{ color: "#e2e8f0", padding: 16 }}>Loading…</div>;

    return (
        <div>
            <style>{gridCss}</style>

            {/* KPIs */}
            <Panel title="Payments Overview" style={{ marginBottom: 16 }}>
                <div
                    style={{
                        display: "grid",
                        gridTemplateColumns: "repeat(2, minmax(0, 1fr))",
                        gap: 12,
                    }}
                >
                    <Kpi label="GMV (Completed)" value={formatCurrency(data?.gmvCompleted ?? 0)} />
                    <Kpi label="Avg Ticket (Completed)" value={formatCurrency(data?.avgTicketCompleted ?? 0)} />
                </div>
            </Panel>

            {/* GRID */}
            <div className="charts-grid">
                {/* Donut */}
                <Panel title="Status Breakdown">
                    <div style={{ height: 260 }}>
                        <ResponsiveContainer width="100%" height="100%">
                            <PieChart>
                                <Pie
                                    data={statusDonut}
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
                                    contentStyle={{ backgroundColor: CHART.tooltipBg, color: CHART.tooltipFg, border: "none" }}
                                />
                                <Legend wrapperStyle={{ fontSize: 11 }} />
                            </PieChart>
                        </ResponsiveContainer>
                    </div>
                </Panel>

                {/* Funnel (bar) */}
                <Panel title="Funnel (Created → Paid → Completed)">
                    <div style={{ height: 260 }}>
                        <ResponsiveContainer width="100%" height="100%">
                            <BarChart data={funnelBar}>
                                <CartesianGrid stroke={CHART.grid} strokeDasharray="3 3" vertical={false} />
                                <XAxis dataKey="name" tick={{ fill: CHART.axis, fontSize: 11 }} />
                                <YAxis allowDecimals={false} tick={{ fill: CHART.axis, fontSize: 11 }} />
                                <Tooltip
                                    contentStyle={{ backgroundColor: CHART.tooltipBg, color: CHART.tooltipFg, border: "none" }}
                                />
                                <Bar dataKey="value" radius={[6, 6, 0, 0]}>
                                    {/* i colori per barra, coerenti con la donut */}
                                    {/* Created, Paid, Completed, Cancelled */}
                                </Bar>
                            </BarChart>
                        </ResponsiveContainer>
                    </div>
                </Panel>

                {/* Statistiche aggiuntive (semplici) */}
                <Panel title="Counts">
                    <table style={{ width: "100%", fontSize: 14, borderCollapse: "collapse" }}>
                        <tbody>
                        {[
                            ["Created", data?.totalCreated ?? 0],
                            ["Paid", data?.totalPaid ?? 0],
                            ["Completed", data?.totalCompleted ?? 0],
                            ["Cancelled", data?.totalCancelled ?? 0],
                        ].map(([k, v], i) => (
                            <tr key={i} style={{ borderTop: "1px solid #3a3f4b" }}>
                                <td style={{ padding: "10px 16px", color: "#0b1220", width: 220 }}>{k}</td>
                                <td style={{ padding: "10px 0" }}>{v as number}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </Panel>
            </div>
        </div>
    );
}

function Kpi({ label, value }: { label: string; value: string }) {
    return (
        <div
            style={{
                background: "#0b1220",
                color: "#e2e8f0",
                borderRadius: 12,
                padding: "14px 16px",
                border: "1px solid #334155",
            }}
        >
            <div style={{ fontSize: 12, opacity: 0.8, marginBottom: 6 }}>{label}</div>
            <div style={{ fontSize: 22, fontWeight: 800 }}>{value}</div>
        </div>
    );
}

function formatCurrency(n: number): string {
    try {
        return new Intl.NumberFormat(undefined, { style: "currency", currency: "EUR", maximumFractionDigits: 2 }).format(
            n || 0
        );
    } catch {
        return `${(n || 0).toFixed(2)} €`;
    }
}
