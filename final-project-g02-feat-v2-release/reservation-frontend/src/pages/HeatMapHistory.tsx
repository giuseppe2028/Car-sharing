
import {GeoJSON, MapContainer, TileLayer, ZoomControl} from "react-leaflet";
import {Box, Button, Fade, FormControl, InputLabel, MenuItem, Modal, Select, Typography} from "@mui/material";
import {useState} from "react";
import dayjs from "dayjs";
import {getFrequentedAreas} from "../services/trackingService.ts";
import {AreaFeature, AreaFeatureCollection} from "../models/AreaFeature.ts";

interface FrequentedArea {
    month: number;
    year: number;
    count: number;
    coordinate: { lat: number; lng: number }[];
}


export function HeatMapHistory() {


    const today = dayjs();

    const [year, setYear] = useState<number>(today.year());
    const [month, setMonth] = useState<number>(today.month() + 1);

    const currentYear = new Date().getFullYear();
    const years = Array.from({ length: currentYear - 2000 + 1 }, (_, i) => 2000 + i);

    const [areasDatas, setAreasDatas] = useState<AreaFeatureCollection>({
        type: "FeatureCollection",
        features: []
    });

    const [isEmpty,setIsEmpty] = useState(false)

    const months = [
        { value: 1, label: "January" },
        { value: 2, label: "February" },
        { value: 3, label: "March" },
        { value: 4, label: "April" },
        { value: 5, label: "May" },
        { value: 6, label: "June" },
        { value: 7, label: "July" },
        { value: 8, label: "August" },
        { value: 9, label: "September" },
        { value: 10, label: "October" },
        { value: 11, label: "November" },
        { value: 12, label: "December" },
    ];
    const getColor = (d: number) => {
        return d > 100 ? "rgba(128,0,38,0.3)" :
            d > 50  ? "rgba(189,0,38,0.3)" :
                d > 20  ? "rgba(227,26,28,0.3)" :
                    d > 10  ? "rgba(252,78,42,0.3)" :
                        d > 5   ? "rgba(253,141,60,0.3)" :
                            d > 0   ? "rgba(254,178,76,0.3)" :
                                "rgba(255,237,160,0.3)";
    };
    const fetchDatas = async () => {
        const data:FrequentedArea[] = await getFrequentedAreas(month, year);
        if(data.length == 0) setIsEmpty(true)
        const features: AreaFeature[] = data.map((el, index) => ({
            type: "Feature",
            id: index,
            properties: {
                density: el.count,
                month: el.month,
                year: el.year
            },
            geometry: {
                type: "Polygon",
                coordinates: [
                    el.coordinate.map(c => [c.lng, c.lat])
                ]
            }
        }));

        setAreasDatas({
            type: "FeatureCollection",
            features
        });
    };


    return (
        <MapContainer
            center={[45.0703, 7.6869]}
            zoom={13}
            style={{ height: "100vh" }}
            zoomControl={false}
        >
            {/* MODAL */}
            <Modal
                open={isEmpty}
                onClose={() => setIsEmpty(false)}
                aria-labelledby="modal-title"
                aria-describedby="modal-description"
                closeAfterTransition
                slots={{ backdrop: Box }}
                slotProps={{
                    backdrop: {
                        sx: {
                            position: "fixed",
                            inset: 0,
                            backgroundColor: "rgba(0,0,0,0.5)",
                        },
                    },
                }}
            >
                <Fade in={isEmpty}>
                    <Box
                        sx={{
                            position: "absolute",
                            top: "50%",
                            left: "50%",
                            transform: "translate(-50%, -50%)",
                            width: 380,
                            bgcolor: "background.paper",
                            borderRadius: 3,
                            boxShadow: 24,
                            p: 4,
                            display: "flex",
                            flexDirection: "column",
                            alignItems: "center",
                            gap: 2,
                            outline: "none",
                            fontFamily: "Roboto, sans-serif",
                        }}
                    >
                        <Typography id="modal-title" variant="h6" fontWeight="bold" color="black">
                            Nessun dato trovato
                        </Typography>
                        <Typography
                            id="modal-description"
                            sx={{ textAlign: "center", fontSize: 14 }}
                            color="black"
                        >
                            Non sono presenti waypoints per la data selezionata.
                        </Typography>
                        <Button
                            variant="contained"
                            color="primary"
                            onClick={() => {setIsEmpty(false);}}
                        >
                            Chiudi
                        </Button>
                    </Box>
                </Fade>
            </Modal>
             <TileLayer
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                attribution="&copy; OpenStreetMap contributors"
            />
            {areasDatas.features.length > 0 && (
                <GeoJSON
                    data={areasDatas}
                    style={(feature) => ({
                        fillColor: getColor(feature?.properties.density),
                        weight: 2,
                        opacity: 1,
                        color: "white",
                        dashArray: "3",
                        fillOpacity: 0.7
                    })}
                    onEachFeature={(feature, layer) => {
                        layer.bindPopup(
                            `Month: ${feature.properties.month}<br>
                 Year: ${feature.properties.year}<br>
                 Density: ${feature.properties.density}`
                        );
                    }}
                />
            )}
            <Box
                sx={{
                    position: "absolute",
                    top: 10,
                    left: 10,
                    zIndex: 1000,
                    p: 2,
                    bgcolor: "white",
                    borderRadius: 2,
                    boxShadow: 3,
                    display: "flex",
                    flexDirection: "column",
                    gap: 1.5,
                    fontFamily: "Roboto, sans-serif",
                    width: 220,
                }}
            >
                {/* Dropdown Anno */}
                <FormControl size="small" fullWidth>
                    <InputLabel id="year-label">Year</InputLabel>
                    <Select
                        labelId="year-label"
                        value={year}
                        label="Year"
                        onChange={(e) => setYear(e.target.value as number)}
                    >
                        {years.map((y) => (
                            <MenuItem key={y} value={y}>
                                {y}
                            </MenuItem>
                        ))}
                    </Select>
                </FormControl>

                {/* Dropdown Mese */}
                <FormControl size="small" fullWidth>
                    <InputLabel id="month-label">Month</InputLabel>
                    <Select
                        labelId="month-label"
                        value={month}
                        label="Month"
                        onChange={(e) => setMonth(e.target.value as number)}
                    >
                        {months.map((m) => (
                            <MenuItem key={m.value} value={m.value}>
                                {m.label}
                            </MenuItem>
                        ))}
                    </Select>
                </FormControl>

                {/* Bottone Search */}
                <Button
                    variant="contained"
                    size="medium"
                    fullWidth
                    onClick={fetchDatas}
                    sx={{ fontSize: 14 }}
                >
                    Search
                </Button>
            </Box>

            <ZoomControl position="topright" />

        </MapContainer>

    );
}
