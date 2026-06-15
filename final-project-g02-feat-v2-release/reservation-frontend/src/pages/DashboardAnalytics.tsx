// src/pages/DashboardAnalytics.tsx
import { useState } from "react";
import Header from "../components/Header";
import { motion, AnimatePresence } from "framer-motion";
import GeneralAnalytics from "../components/GeneralAnalytics";
import VehicleAnalytics from "../components/VehicleAnalytics";
import PaymentAnalytics from "../components/PaymentAnalytics";
import Footer from "../components/Footer.tsx";
import {Box} from "@mui/material";

type Mode = "general" | "vehicle" | "payments";

const Segmented = ({ value, onChange }: { value: Mode; onChange: (v: Mode) => void }) => {
    const items: { key: Mode; label: string }[] = [
        { key: "general", label: "General" },
        { key: "vehicle", label: "Vehicles" },
        { key: "payments", label: "Payments" },
    ];

    return (
        <div
            style={{
                display: "inline-flex",
                background: "#0f172a",
                border: "1px solid #334155",
                borderRadius: 9999,
                padding: 4,
                position: "relative",
                gap: 4,
            }}
        >
            {items.map(({ key, label }) => {
                const active = value === key;
                return (
                    <button
                        key={key}
                        onClick={() => onChange(key)}
                        style={{
                            position: "relative",
                            border: 0,
                            outline: "none",
                            cursor: "pointer",
                            padding: "10px 16px",
                            borderRadius: 9999,
                            fontWeight: 600,
                            fontSize: 14,
                            color: active ? "#0b1220" : "#e2e8f0",
                            background: active ? "#38bdf8" : "transparent",
                            transition: "all .2s ease",
                        }}
                    >
                        {label}
                    </button>
                );
            })}
        </div>
    );
};

export default function DashboardAnalytics() {
    const [mode, setMode] = useState<Mode>("general");

    return (
        <>
            <Box
                sx={{
                    minHeight: '100dvh',
                    display: 'flex',
                    flexDirection: 'column',
                    background: 'linear-gradient(135deg, #0f0f23 0%, #1a1a2e 50%, #16213e 100%)',
                }}
            >

            <Header />
                <div
                    style={{
                        maxWidth: 1400,            // <--- da 1200 a 1400 per più larghezza
                        margin: "0 auto",
                        padding: "48px 32px",      // <--- più spazio interno
                    }}
                >                {/* Page header */}
                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 16 }}>
                    <div>
                        <h1 style={{ fontSize: 28, fontWeight: 800, color: "white", margin: 0 }}>Dashboard Analytics</h1>
                        <p style={{ color: "#a9a9a9", fontSize: 14, marginTop: 6 }}>
                            Switch between general KPIs, vehicle-level insights and payments.
                        </p>
                    </div>

                    <Segmented value={mode} onChange={setMode} />
                </div>

                {/* Content with animated transition */}
                <div style={{ position: "relative", minHeight: 340 }}>
                    <AnimatePresence mode="wait">
                        {mode === "general" && (
                            <motion.div
                                key="general"
                                initial={{ opacity: 0, x: -16 }}
                                animate={{ opacity: 1, x: 0 }}
                                exit={{ opacity: 0, x: 16 }}
                                transition={{ duration: 0.25, ease: "easeOut" }}
                            >
                                <GeneralAnalytics />
                            </motion.div>
                        )}

                        {mode === "vehicle" && (
                            <motion.div
                                key="vehicle"
                                initial={{ opacity: 0, x: 16 }}
                                animate={{ opacity: 1, x: 0 }}
                                exit={{ opacity: 0, x: -16 }}
                                transition={{ duration: 0.25, ease: "easeOut" }}
                            >
                                <VehicleAnalytics />
                            </motion.div>
                        )}

                        {mode === "payments" && (
                            <motion.div
                                key="payments"
                                initial={{ opacity: 0, y: 16 }}
                                animate={{ opacity: 1, y: 0 }}
                                exit={{ opacity: 0, y: -16 }}
                                transition={{ duration: 0.25, ease: "easeOut" }}
                            >
                                <PaymentAnalytics />
                            </motion.div>
                        )}
                    </AnimatePresence>
                </div>
            </div>
                <Box sx={{ mt: 'auto' }}>
                    <Footer />
                </Box>            </Box>

        </>
    );
}
