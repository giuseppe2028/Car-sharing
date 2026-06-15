import paho.mqtt.client as mqtt
import json
import random
import time
from datetime import datetime,timedelta
from dateutil.relativedelta import relativedelta

# Configurazione MQTT
BROKER = "rabbitmq"  # usa "rabbitmq" se in docker-compose
PORT = 1883
USERNAME = "guest"
PASSWORD = "guest"
TOPIC = "fleet/tracking"

# Connessione MQTT
client = mqtt.Client(client_id="car-simulator")
client.username_pw_set(USERNAME, PASSWORD)
client.connect(BROKER, PORT, 60)

# Configurazione flotte
NUM_CARS = 10
GARAGE_COORDS = (45.0703, 7.6869)  # Torino centro
MOVING_CARS = 6
STATIC_CARS = NUM_CARS - MOVING_CARS

cars = []

# Auto in garage (statiche)
for i in range(STATIC_CARS):
    cars.append({
        "carId": f"CARG{i+1:02d}",
        "latitude": GARAGE_COORDS[0],
        "longitude": GARAGE_COORDS[1],
        "moving": False,
        "speed": 0,
        "guideStyle": random.randint(1, 3),
        "fuel": round(random.uniform(0.5, 1.0), 2)
    })

# Auto in movimento (attorno a Torino)
for i in range(MOVING_CARS):
    start_lat = GARAGE_COORDS[0] + random.uniform(-0.05, 0.05)
    start_lon = GARAGE_COORDS[1] + random.uniform(-0.05, 0.05)
    cars.append({
        "carId": f"CARM{i+1:02d}",
        "latitude": start_lat,
        "longitude": start_lon,
        "moving": True,
        "speed": random.randint(20, 60),  # velocità iniziale km/h
        "guideStyle": random.randint(1, 3),  # 1=lento, 2=medio, 3=aggressivo
        "fuel": round(random.uniform(0.3, 1.0), 2)  # livello carburante 0-1
    })

def move_car(car):
    """Aggiorna posizione per macchine in movimento"""
    if not car["moving"]:
        return
    # Piccolo spostamento random
    car["latitude"] += random.uniform(-0.001, 0.001)
    car["longitude"] += random.uniform(-0.001, 0.001)
    # Aggiorna velocità leggermente
    car["speed"] = max(0, min(120, car["speed"] + random.randint(-5, 5)))
    # Consumo carburante proporzionale alla velocità
    car["fuel"] = max(0, car["fuel"] - car["speed"] * 0.0005)

def send_tracking_data(car):
    #tracking_time = (datetime.utcnow() - relativedelta(months=1, days = 5) + timedelta(seconds=1)).isoformat()

    """Invia il messaggio al topic MQTT"""
    dto = {
        "carId": car["carId"],
        "longitude": round(car["longitude"], 6),
        "latitude": round(car["latitude"], 6),
        "speed": car["speed"],
        "guideStyle": car["guideStyle"],
        "fuel": round(car["fuel"], 2),
       # "trackingTime":tracking_time
        "trackingTime": datetime.utcnow().isoformat()
    }
    message = json.dumps(dto)
    client.publish(TOPIC, message)
    print(f"📡 Sent to MQTT: {message}")

try:
    while True:
        for car in cars:
            move_car(car)
            send_tracking_data(car)
        time.sleep(2)  # ogni 2 secondi invia update
except KeyboardInterrupt:
    print("Simulazione interrotta.")
finally:
    client.disconnect()
