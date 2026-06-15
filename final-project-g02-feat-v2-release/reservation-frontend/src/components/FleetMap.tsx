import {useState, useEffect} from "react";
import mqtt from "mqtt";
import {MapContainer, TileLayer, Marker, Popup, useMap} from "react-leaflet";
import "leaflet/dist/leaflet.css";
import L from "leaflet";
import "../styles/marker.css";
import {useNavigate} from "react-router-dom";
import Header from "./Header.tsx";

interface CarMap {
    carId: string;
    latitude: number;
    longitude: number;
    speed?: number;
    fuel:number,
    drivingStyle:number
}


export function FleetMap() {
    const carImagePath =  import.meta.env.VITE_ENV === 'docker' ? "../../car-1.png" : 'http://localhost:8083/static/car-1.png';
    const [cars, setCars] = useState<CarMap[]>([]);
    const navigate = useNavigate();
    const carIcon = L.icon({
        iconUrl: carImagePath,
        iconSize: [32, 32],
        iconAnchor: [16, 16],
        popupAnchor: [0, -16],
    });

    useEffect(() => {
        const client = mqtt.connect(import.meta.env.VITE_MQTT_URL, {
            username: "guest",
            password: "guest"
        });
        client.on("connect", () => {
            console.log(`Connected to MQTT broker at ${import.meta.env.VITE_MQTT_URL}`);
            client.subscribe("fleet/tracking");
        });

        client.on("message", (_, message) => {
            const data = JSON.parse(message.toString());
            setCars(prev => {
                const existing = prev.find(c => c.carId === data.carId);
                if (existing) {
                    return prev.map(c => (c.carId === data.carId ? data : c));
                } else {
                    return [...prev, data];
                }
            });
        });

        return () => {
            client.end();
        }
    }, []);

    // --- Custom control con bottone ---
    function ViewHistoryButton() {
        const map = useMap();

        useEffect(() => {
            const control = new L.Control({position: "topright"});

            control.onAdd = () => {
                const div = L.DomUtil.create("div", "leaflet-bar leaflet-control leaflet-control-custom");
                div.innerHTML = `
  <button style="
    background: #2563eb; /* blu professionale */
    color: #ffffff;
    border: none;
    padding: 10px 18px;
    cursor: pointer;
    font-size: 14px;
    font-weight: 500;
    border-radius: 6px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.08);
    transition: background 0.3s ease, transform 0.2s ease, box-shadow 0.3s ease;
  "
  onmouseover="this.style.background='#1e40af'; this.style.transform='translateY(-1px)'; this.style.boxShadow='0 4px 8px rgba(0,0,0,0.12)';"
  onmouseout="this.style.background='#2563eb'; this.style.transform='translateY(0)'; this.style.boxShadow='0 2px 4px rgba(0,0,0,0.08)';"
  >
    View History
  </button>
`;


                // Previeni lo stop della mappa quando clicchi
                L.DomEvent.disableClickPropagation(div);

                div.onclick = () => {
                    navigate("/monitor/history")
                };

                return div;
            };

            control.addTo(map);

            return () => {
                control.remove();
            };
        }, [map]);

        return null;
    }

    return (
        <div style={{ height: "100vh", display: "flex", flexDirection: "column" }}>
            <Header />
        <MapContainer center={[45.0703, 7.6869]} zoom={13} style={{height: "100vh"}}>
            <TileLayer
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                attribution="&copy; OpenStreetMap contributors"
            />

            {/* Aggiungo il pulsante custom */}
            <ViewHistoryButton/>

            {cars.map(car => (
                <Marker key={car.carId} position={[car.latitude, car.longitude]} icon={carIcon}>
                    <Popup>
                        <div style={{
                            width: '200px',
                            fontFamily: 'Arial, sans-serif',
                            fontSize: '14px',
                            lineHeight: '1.4'
                        }}>
                            <div style={{fontWeight: 'bold', marginBottom: '4px'}}>
                                {car.carId}
                            </div>
                            <hr style={{border: 'none', borderTop: '1px solid #ccc', margin: '4px 0'}}/>
                            <div style={{display: 'flex', justifyContent: 'space-between'}}>
                                <span>Velocità: {car.speed} km/h</span>
                            </div>
                            <div>
                                <span>Fuel: {Math.round(car.fuel * 100)}%</span>
                            </div>
                            <div style={{marginTop: '6px', display: 'flex', gap: '4px'}}>
                                <span>Guide style:</span>
                                {car.drivingStyle === 1 ? (
                                    <span style={{color: 'green'}}>😀</span>
                                ) : car.drivingStyle === 2 ? (
                                    <span style={{color: 'orange'}}>😐</span>
                                ) : (
                                    <span style={{color: 'red'}}>😡</span>
                                )}
                            </div>
                        </div>
                    </Popup>
                </Marker>
            ))}
        </MapContainer>
        </div>
    );
}
