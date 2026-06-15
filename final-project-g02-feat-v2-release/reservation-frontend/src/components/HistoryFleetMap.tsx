import { useState, useEffect } from "react";
import { MapContainer, TileLayer, Marker, Popup, useMap, ZoomControl } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import * as L from "leaflet";
import "../styles/marker.css";
import "react-datepicker/dist/react-datepicker.css";
import { getAllHistoryWayPoints } from "../services/trackingService.ts";
import {Box, Button, Divider, Fade, Modal, TextField, Typography} from "@mui/material";
import DatePicker from "react-datepicker";
import {useNavigate} from "react-router-dom";

type CarWaypoint = {
    carId: number;
    latitude: number;
    longitude: number;
    speed: number;
    fuel: number;
    drivingStyle: 1 | 2 | 3;
    trackingTime: string;
};

export function HistoryFleetMap() {

    const [isEmpty,setIsEmpty] = useState(false)
    const [isStop, setIsStop] = useState(true);
    const [index, setIndex] = useState(0);
    const [isTimeRequested, setIsTimeRequested] = useState(false);
    const [cars, setCars] = useState<CarWaypoint[]>([]);
    const [searchCar, setSearchCar] = useState<string | null>(null);
    const navigate = useNavigate();
    const carImagePath =  import.meta.env.VITE_ENV === 'docker' ? "../../car-1.png" : 'http://localhost:8083/static/car-1.png';

    const [dateTime, setDateTime] = useState<Date>(new Date());

    useEffect(() => {
        setIsTimeRequested(false);
    }, [searchCar,dateTime]);


    const handleDateChange = (date: Date | null) => {
        if (!date) return;
        const newDateTime = new Date(dateTime);
        newDateTime.setFullYear(date.getFullYear(), date.getMonth(), date.getDate());
        setDateTime(newDateTime);
    };

    const handleTimeChange = (date: Date | null) => {
        if (!date) return;
        const newDateTime = new Date(dateTime);
        newDateTime.setHours(date.getHours(), date.getMinutes());
        setDateTime(newDateTime);
    };


    const carIcon = L.icon({
        iconUrl: carImagePath,
        iconSize: [32, 32],
        iconAnchor: [16, 16],
        popupAnchor: [0, -16],
    });


    const fetchWayPoints = async () => {
        try {
            if(!searchCar) setIsEmpty(true)
            if (searchCar && dateTime) {
                const data = await getAllHistoryWayPoints(searchCar, dateTime);
                if(data.length == 0) setIsEmpty(true)
                setCars(data);
                setIndex(0);
            }
        } catch (err) {
            console.error(err);
        }
    };

    useEffect(() => {
        console.log(`aca ${isTimeRequested} ${isStop} ${cars.length}`)
        let interval: NodeJS.Timeout;

        if (isTimeRequested && !isStop && cars.length > 0) {
            interval = setInterval(() => {
                setIndex((prev) => {
                    if (prev < cars.length - 1) {
                        return prev + 1;
                    } else {
                        clearInterval(interval);
                        setIsStop(true);
                        return 0;
                    }
                });
            }, 1000);
        }
        return () => clearInterval(interval);
    }, [isTimeRequested, isStop, cars]);

    function ViewHistoryButton() {
        const map = useMap();

        useEffect(() => {

            const control = new L.Control({ position: "topright" });

            control.onAdd = () => {
                const div = L.DomUtil.create("div", "leaflet-bar leaflet-control leaflet-control-custom");
                div.innerHTML = `<span style="
                    background:#fff;
                    border:none;
                    padding:6px 10px;
                    font-size:16px;
                    font-weight:bold;
                    color: #1a1a1a;
                ">Time: ${cars[index] ? cars[index].trackingTime.split(".")[0] : "--"}</span>`;

                const heatmapBtn = document.createElement("button");
                heatmapBtn.textContent = "Heatmap";
                heatmapBtn.style.background = "#6b6dc9";
                heatmapBtn.style.color = "white";
                heatmapBtn.style.border = "none";
                heatmapBtn.style.borderRadius = "4px";
                heatmapBtn.style.padding = "4px 8px";
                heatmapBtn.style.cursor = "pointer";
                heatmapBtn.style.fontSize = "14px";

                // 👉 Comportamento al click
                heatmapBtn.onclick = () => {
                    navigate("heatmap") // <-- qui vai alla pagina heatmap
                };

                div.appendChild(heatmapBtn);
                return div;
            };

            control.addTo(map);
            return () => {
                control.remove();
            };
        }, [map, index, cars]);

        return null;
    }

    const onReplayClick = () => {
        console.log(isEmpty)
        if (!isTimeRequested) {
            setIsTimeRequested(true);
            fetchWayPoints();
        } else {
            setIsStop((prev) => !prev);
        }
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
                            onClick={() => {setIsEmpty(false);setIsTimeRequested(false)}}
                        >
                            Chiudi
                        </Button>
                    </Box>
                </Fade>
            </Modal>

            {/* MAP TILE */}
            <TileLayer
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                attribution="&copy; OpenStreetMap contributors"
            />

            <ViewHistoryButton />

            {/* CONTROL PANEL */}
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
                }}
            >
                <TextField
                    size="small"
                    placeholder="Search carId..."
                    value={searchCar ?? ""}
                    onChange={(e) => {
                        const value = e.target.value;
                        setSearchCar(value === "" ? null : value);
                    }}
                />
                <div style={{ display: "flex", gap: "1rem", flexWrap: "wrap" }}>
                    {/* Date Picker */}
                    <div>
                        <label style={{ display: "block", marginBottom: "4px", color: "white" }}>
                            Data
                        </label>
                        <DatePicker
                            selected={dateTime}
                            onChange={(date) => handleDateChange(date)}
                            dateFormat="dd/MM/yyyy"
                            placeholderText="Seleziona data"
                            className="custom-datepicker"
                        />
                    </div>

                    {/* Time Picker */}
                    <div>
                        <label style={{ display: "block", marginBottom: "4px", color: "white" }}>
                            Ora
                        </label>
                        <DatePicker
                            selected={dateTime}
                            onChange={(date) => handleTimeChange(date)}
                            showTimeSelect
                            showTimeSelectOnly
                            timeIntervals={15}
                            timeCaption="Ora"
                            dateFormat="HH:mm"
                            className="custom-datepicker"
                        />
                    </div>
                </div>



                <Button
                    variant="contained"
                    size="small"
                    onClick={onReplayClick}
                    sx={{ fontSize: 14 }}
                >
                    {isStop ? "Play" : "Pause"}
                </Button>
            </Box>

            <ZoomControl position="topright" />
            {cars[0] && <MapUpdater position={[cars[0].latitude, cars[0].longitude]} />}

            {/* MARKER */}
            {cars[index] && (
                <Marker
                    key={cars[index].carId}
                    position={[cars[index].latitude, cars[index].longitude]}
                    icon={carIcon}
                >
                    <Popup>
                        <Box
                            sx={{
                                width: 200,
                                fontFamily: "Roboto, sans-serif",
                                fontSize: 14,
                                display: "flex",
                                flexDirection: "column",
                                gap: 1,
                            }}
                        >
                            <Typography fontWeight="bold">{cars[index].carId}</Typography>
                            <Divider />
                            <Typography>Velocità: {cars[index].speed} km/h</Typography>
                            <Typography>Fuel: {Math.round(cars[index].fuel * 100)}%</Typography>
                            <Box sx={{ display: "flex", gap: 1, alignItems: "center" }}>
                                <span>Driving style:</span>
                                {cars[index].drivingStyle === 1 ? (
                                    <span style={{ color: "green" }}>😀</span>
                                ) : cars[index].drivingStyle === 2 ? (
                                    <span style={{ color: "orange" }}>😐</span>
                                ) : (
                                    <span style={{ color: "red" }}>😡</span>
                                )}
                            </Box>
                        </Box>
                    </Popup>
                </Marker>
            )}
        </MapContainer>

    );
}


function MapUpdater({ position }: { position: [number, number] }) {
    const map = useMap();

    useEffect(() => {
        if (position) {
            map.setView(position, 15, { animate: true }); // 15 = livello zoom
        }
    }, [position, map]);

    return null;
}
