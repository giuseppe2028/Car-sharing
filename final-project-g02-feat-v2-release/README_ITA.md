# [WA2] Final Project - 2024/2025 -  Group 2

Instructions to run the project in IntelliJ Idea:

### Local Mode

1. In the root folder of the project, run the command:
   ```docker compose down -v```

2. Then, run the command:
   ```docker compose -f compose-local.yaml build```

3. Then, run the command:
   ```docker compose -f compose-local.yaml up -d```

4. Run the following services (each service can be run through the Run button in the top right corner of IntelliJ Idea)

- **ReservationService**
- **UserManagementService**
- **PaymentService**
- **APIGateway**
- **TrackingService**
- **AnalyticsService**

In case of errors with some service due to Flyway, do as follows. In the Gradle menu, select that service -> Tasks -> flyway. Run the following two commands:
```
flyway clean
flyway migrate
```

5. Open a browser window and enter the URL
   ```http://localhost:5173/ui```

6. To log in, click on the `login` button in the top right corner. You will be redirected to Keycloak's login page. You can:
- register as a customer by creating a new account (only if customer)

OR

- input the credentials of a specific user (see the end of the readme for a list of possible users).

7. You are now logged in as that specific user!

### Container Mode

1. Build every microservice through Gradle, by cli ( ./gradlew build -x test ) or through IntelliJ Idea (in the Gradle menu, select that service -> Tasks -> build -> build).


2. In the root folder of the project, run the command:
   ```docker compose down -v``` 


3. Then, run the command:
   ```docker compose -f compose.yaml build --no-cache ```


4. Finally, run the command:
   ```docker compose -f compose.yaml up -d```

5. Open a browser window and enter the URL
   ```http://localhost:5173/ui```

6. To log in, click on the `login` button in the top right corner. You will be redirected to Keycloak's login page. You can:
- register as a customer by creating a new account (only if customer)

---
# Nuovi Requisiti e Funzionalità

Nel Progetto Finale, il sistema a microservizi esistente viene esteso con ulteriori funzionalità riguardanti:

## 1. Gestione dei veicoli e dei modelli
  + Lo staff può aggiungere, modificare o rimuovere veicoli e modelli di auto dalla flotta
  + Lo staff può visualizzare lo stato attuale di ogni veicolo (disponibile, noleggiato, in manutenzione, ecc.) e i dettagli associati (km percorsi, livello di carburante, stato di pulizia, ecc.)

## 2. Gestione delle prenotazioni e della disponibilità
Il sistema gestisce le prenotazioni con un processo a tre fasi:

### Fase 1 - Prenotazione e Assegnazione dell’Auto
  + Il cliente può verificare la disponibilità delle auto in base al periodo di noleggio e al modello scelto
  + Lo staff può annullare una prenotazione prima del ritiro a causa dell’indisponibilità dell’auto e riassegnare un altro veicolo disponibile, se presente
    - Il cliente viene notificato via email riguardo qualsiasi modifica, promemoria o cancellazione della prenotazione

### Fase 2 - Ritiro e Consegna dell’Auto
  + Il cliente ritira l’auto presso la sede di noleggio entro la data e l'orario previsto.
  + La prenotazione viene annullata automaticamente se il cliente non ritira l’auto entro un certo periodo di tempo (timeout di ritiro)
    - Il cliente viene notificato via email dell’annullamento dovuto al mancato ritiro dell’auto

### Fase 3 - Restituzione e riconciliazione dell’auto
  + Aggiornamento dei parametri di stato del veicolo al termine del noleggio: km percorsi, livello di pulizia, valutazione dei danni, affidabilità del cliente, pianificazione della manutenzione (se necessaria)
  + Se un’auto viene restituita in ritardo o con problemi, il sistema aggiorna la disponibilità del veicolo per le prenotazioni future
    - Lo staff può riprogrammare le prenotazioni interessate e i clienti coinvolti vengono notificati


## 3. Tracciamento e sicurezza del veicolo
Viene sviluppato un nuovo microservizio **TrackingService**. 
Ogni auto invia periodicamente i propri dati GPS al TrackingService, che li memorizza in un database includendo coordinate GPS, timestamp e ID del veicolo (targa).

## 4. Gestione utenti e autenticazione
Il cliente può registrarsi tramite un form di registrazione dedicato in **Keycloak**. Successivamente potrà inserire le informazioni necessare per proseguire con l'acquisto di una prenotazione ovvero patente di guida, data di nascita, indirizzo di fatturazione.

Lo Staff può supervisionare la disponibilità della flotta, rivedere la cronologia dei clienti e gestire le prenotazioni.

I Managers possono monitorare le performance complessive del sistema, accedere ai logs e alle analisi statistiche fornite dall’AnalyticsService.

## 5. Gestione pagamenti
I pagamenti soono gestiti tramite PayPal. Viene integrato il flusso di pagamento PayPal nel microservizio **PaymentService** per consentire ai clienti di effettuare pagamenti sicuri per le loro prenotazioni.

## 6. Ottimizzazione operativa
  + Automatizzare l’assegnazione dei veicoli tenendo conto di:
    1. Requisiti di pulizia e manutenzione
    2. Bilanciamento del chilometraggio tra i veicoli
    3. Massimizzazione dell’utilizzo della flotta

## 7. Analisi e reportistica
Viene sviluppato un nuovo microservizio **AnalyticsService**. Vengono forniti tre tipi di analisi:
  1. Report sulle prenotazioni
  2. Report sull’utilizzo dei veicoli
  3. Report sui pagamenti 

# Funzionalità aggiuntive

## 8. Osservabilità e monitoraggio delle prestazioni e della salute del sistema
  + Raccolta di metriche considerate indicatori critici di performance, come uso delle API, tempi di risposta, tassi di errore, ecc.
  + Aggregazione e memorizzazione dei log provenienti dai microservizi
  + Visualizzazione in tempo reale delle metriche tramite una dashboard

## 9. **Tracciamento distribuito**
  + I microservizi raccolgono e propagano informazioni contestuali mentre le richieste attraversano il sistema. 

*(Nota: per l’elenco completo delle specifiche, fare riferimento al file **FinalProjectWA2-G02.pdf** nella root del repository)*

---

# Architettura e Tecnologie Utilizzate

## Gestione utenti e registrazione

Un cliente può creare un account registrandosi tramite un form di registrazione dedicato in **Keycloak**.  
L’opzione di registrazione in Keycloak è stata abilitata per fornire un modulo predefinito, poi personalizzato aggiungendo un campo per la *data di nascita* del cliente.  
Tutti i campi sono obbligatori al momento della registrazione.  
Un controllo sull’input della data di nascita viene eseguito tramite uno script dedicato montato nel container di Keycloak.


---

### 1) Abilitazione registrazione e profilo utente
La registrazione dei clienti è stata implementata tramite **Keycloak**, abilitando la funzionalità di *user self-registration* nel realm `carRental`.  
Durante la registrazione, ogni utente viene automaticamente associato al ruolo **CUSTOMER**, così da poter accedere alle funzionalità dedicate nel sistema.

È stato inoltre aggiunto un campo aggiuntivo **birthdate** nel profilo utente, configurato come obbligatorio e validato in formato ISO-date.  
Per garantire che l’utente sia maggiorenne, è stato creato un **tema personalizzato** di Keycloak che include uno script JavaScript (`themes/custom-theme/login/resources/js/script.js`) che impedisce la registrazione se l’età è inferiore ai 18 anni.

Il tema personalizzato è montato nel container Keycloak tramite la direttiva:
```yaml
volumes:
  - ./themes:/opt/keycloak/themes
```
e attivato dal pannello di amministrazione impostando custom-theme come Login theme.

Infine, la configurazione del realm carRental (con utenti, ruoli e attributi personalizzati) è stata esportata e salvata nella cartella keycloak.



---

 
## Gestione delle prenotazioni e della disponibilità

  Le notifiche agli utenti relative a modifiche o cancellazioni delle prenotazioni si basano su un servizio email implementato nel microservizio **ReservationService**.

  Un servizio di gestione dei timeout di ritiro è implementato all’interno del **ReservationService** tramite un task pianificato che monitora i timeout di ritiro delle auto prenotate.  
  Le notifiche di promemoria per il ritiro sono basate su un sistema di notifiche a 3 stadi, configurato come segue:

  + Notifica di promemoria pre-ritiro (15 minuti prima dell’orario previsto)
  + Notifica di avviso (15 minuti dopo l’orario previsto)
  + Notifica di cancellazione automatica (60 minuti dopo l’orario previsto)

  Sono inclusi template email specifici per promemoria, avvisi e cancellazioni automatiche.

  Al momento della restituzione di un’auto (una volta terminata la prenotazione), un operatore valuta lo stato del veicolo compilando un modulo relativo a km percorsi, livello di pulizia, eventuali danni, necessità di manutenzione e punteggio di affidabilità del cliente.

  + Se un’auto viene restituita in ritardo o con problemi, il sistema aggiorna la disponibilità del veicolo per le prenotazioni future; lo staff può riprogrammare le prenotazioni interessate e i clienti coinvolti vengono notificati

## Tracciamento e sicurezza del veicolo

  È stato sviluppato un nuovo microservizio **TrackingService**.  
  Si assume che ogni veicolo sia dotato di un sistema GPS, ossia un dispositivo IoT, che comunica con il TrackingService tramite il protocollo **MQTT** (un protocollo leggero usato in ambito IoT).

  Il message broker **RabbitMQ** è configurato in un container separato: le auto agiscono come *publisher*, mentre il frontend e il backend del TrackingService agiscono come *listener*.  
  Il backend riceve i dati GPS inviati dalle auto e li memorizza in un database dedicato.  
  Il frontend ascolta i dati provenienti dai veicoli tramite socket e visualizza i movimenti in tempo reale.

  Sono disponibili 3 tipi di simulazioni nel frontend: **real-time**, **storica** e **heatmap**.
  + la simulazione *real-time* rappresenta i dati GPS inviati in tempo reale dalle auto  
    Passando il cursore sopra un’auto, vengono mostrati livello carburante, velocità istantanea e stile di guida (buono, medio, scarso)
  + la simulazione *storica* consente di selezionare veicolo, mese, data e ora e visualizzare i movimenti passati
  + la simulazione *heatmap* elabora i dati GPS calcolando e salvando le aree **h3-geo** con le relative frequenze su base mensile

  Poiché non sono disponibili auto o sistemi GPS reali, viene fornito uno script Python di simulazione per la demo della web app.

## Analisi e reportistica
E' stato sviluppato un nuovo microservizio **AnalyticsService** che fornisce ai manager statistiche su prenotazioni, utilizzo dei veicoli, tassi di utilizzo della flotta, comportamento dei clienti, necessità di manutenzione, ricavi e trend.
L’**AnalyticsService** calcola metriche in tempo reale con un’architettura **event-driven** basata su **Kafka Streams**.  
Obiettivo: evitare di caricare i microservizi core con logiche di aggregazione, mantenendo snapshot interrogabili via REST.

### Configurazione principali
- **Exactly-once processing**: `processing.guarantee = exactly_once_v2`
- **State store su disco**: `state.dir = ~/.kstreams/analytics` (di default)
- **Thread**: 1 (dev), commit ogni 1000 ms
- **Serde di default**: `String` per key, `ByteArray` per value (override JSON dove serve)

Topic creati (via `KafkaStreamsConfig`):
- `vehicle-stats`
- `reservation-stats`
- `reservations.public.vehicles`
- `payments.analytics.status_changed`

### Flusso dati (alto livello)
1. **Evento business** (es. “pagamento PAID”, “reservation COMPLETED”, “maintenance UPDATED”) → pubblicato su Kafka dal relativo microservizio.
2. **Kafka Streams** consuma i topic d’interesse, **re-key** dove serve (es. per `vehicleId`) e calcola **aggregazioni incrementalmente** dentro **materialized state stores**.
3. Le snapshot aggregate vengono: **pubblicate** su topic di output (es. `vehicle-stats`, `payment-stats`) per renderli disponibili al controller.
4. Il controller REST dell’AnalyticsService espone endpoint che **leggono direttamente gli state store** (no query al DB).

### Topologie e metriche calcolate

#### Payment analytics (`PaymentStatusTopology`)
- **Sorgente**: `payments.analytics.status_changed` → `KStream<String, PaymentEvent>`
- **Chiave forzata “GLOBAL”**: tutti gli eventi vengono re-keyed a `"GLOBAL"` per mantenere una sola riga aggregata.
- **Aggregazione** in `KTable<String, PaymentAnalyticsDTO>` (store: `payment-analytics-store`):
    - `totalCreated`: conteggio pagamenti in stato `CREATED`
    - `totalPaid`: conteggio pagamenti in stato `PAID`
    - `totalCompleted`: conteggio pagamenti `COMPLETED`
    - `totalCancelled`: conteggio `CANCELLED`
    - `gmvCompleted`: somma importi dei `COMPLETED`
    - `avgTicketCompleted`: `gmvCompleted / totalCompleted` (media ticket)
- **Output**: snapshot su topic `payment-stats` (opzionale ma utile per debug/integrazioni).
- **Endpoint REST**:  
  `GET /api/v1/stats/payments` → legge `"GLOBAL"` da `payment-analytics-store`.

---

#### Vehicle & Maintenance Analytics (`VehicleStatusTopology`)
- **Sorgenti**:
    - `reservations.public.vehicles` → `KTable<String, VehicleEvent>` (stato veicolo, chiave = vehicleId)
    - `reservations.public.past_reservations` → `KStream<String, ReservationEvent>` (re-key su `vehicleId`)
    - `reservations.public.maintenance` → `KStream<String, MaintenanceEvent>` (re-key su `vehicle_id`)
- **Metriche da prenotazioni** (per `vehicleId`):
    - **Conteggi**:
        - `totalReservationsCount` (tutte)
        - `completedReservationsCount` (`status=COMPLETED`)
        - `canceledReservationsCount` (`status=CANCELLED`)
        - `deletedReservationsCount` (`status=DELETED`)
    - **Valutazioni**:
        - `ratingsCount`: numero di valutazioni > 0
        - `averageEvaluation`: media delle valutazioni > 0 (via somma+conteggio `SumCount`)
    - **Durate pianificate**:
        - `averagePlannedDurationDays`: media di `scheduled_end - start` (giorni)
    - **Rotta più frequente**:
        - `mostFrequentRoute` (`pickupAddress` → `dropoffAddress`, con max `count`)
    - **Km percorsi**:
        - `kilometersTravelled` = km base veicolo (`VehicleEvent`) + somma `kilometersDriven` da reservations

- **Metriche da manutenzioni** (per `vehicleId`) con contatori **cumulativi**:
    - `maintenancePendingCount` / `maintenanceCompletedCount` tramite aggregazione su eventi:
        - `MaintenanceUpserted` → pending +1
        - `MaintenanceCompleted` → completed +1
        - `MaintenanceUpdated` (transizione) → pending −1 **(min 0)**, completed +1
        - `MaintenanceDeleted` → pending −1 **(min 0)**

- **Join & Materializzazione**:
    - Tutte le KTable vengono **left-join** su una KTable “base” con `VehicleEvent`, costruendo una `VehicleAgg`
    - Mapping finale → `VehicleAnalyticsDTO`
    - Store materializzato: `vehicle-analytics-store`

- **Endpoint REST**:
    - `GET /api/v1/stats/vehicle/{vehicleId}` → legge `{vehicleId}` da `vehicle-analytics-store`

## Osservabilità e monitoraggio delle prestazioni e della salute del sistema

Per garantire un monitoraggio centralizzato della salute e delle prestazioni del sistema, viene utilizzato lo stack **Prometheus-Loki-Grafana**:
  + **Prometheus** e **Promtail** raccolgono metriche di sistema come uso delle API, tempi di risposta, tassi di errore, uso CPU, ecc.
  + **Loki** aggrega e archivia i log provenienti dai vari microservizi
  + **Grafana** visualizza in tempo reale gli indicatori chiave di performance su una dashboard con un template preconfigurato

## Tracciamento distribuito

Viene utilizzato **ZipKin** per consentire ai microservizi di raccogliere e propagare informazioni contestuali durante il flusso delle richieste nel sistema, permettendo di tracciare il percorso completo di una richiesta tra i vari microservizi.

---

### Login Credentials

Below, the credentials of the different user accounts are provided.

Each user has one specific role among the following ones - CUSTOMER, MANAGER, STAFF, FLEET_MANAGER.

Note: a customer can create an account on their own by registering. Staff, fleet managers and managers cannot create an account on their own, but have preconfigured accounts hardcoded in the dbs of both Keycloak and UserManagementService.

- a user with role CUSTOMER

  username: `john`

  password: `john`

- a user with role STAFF

  username: `staff1`

  password: `staff1`

- a user with role FLEET MANAGER

  username: `fleetmanager`

  password: `fleetmanager`

- a user with role MANAGER

  username: `manager1`

  password: `manager1`


- To log in as ADMIN in Keycloak, go to

  `http://localhost:9090`

  Then input the following credentials:
  
    username: `kcadmin`

    password: `kcpassword`
  
- PayPal sandbox credentials:
  
    username: `prova@polito.com`

    password: `Group02!`

## Access to Monitoring Tools

grafana:
http://localhost:3000/login -> admin, admin

prometheus:
http://localhost:9091/

zipkin:
http://localhost:9411/zipkin