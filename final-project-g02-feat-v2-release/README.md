## WA2 - 2024/2025 - Final Project - Group 02

### Instructions to run the project in IntelliJ Idea

## Local Mode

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

## Container Mode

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

### New Requirements and Features

In the Final Project, the existing microservice system is extended with additional features regarding:
- booking and availability management 

  Reservation and Car Assignment
    + customer can check car availability based on car rental period and car model
    + staff can cancel a reservation before pickup due to car unavailability and reassign another available vehicle, if any
    + notify customer via email about any modification/reminder/cancellation of a car reservation 
      
  Car Pickup and Handover
    + cancel reservation after car pickup timeout
    + notify customer via email about reservation cancellation due to car pickup timeout

  Car Return and Reconciliation
    + update car status parameters after car return: km driven, cleanliness evaluation, damage evaluation, customer reliability, maintenance scheduling (if needed)
    + [TODO] if a car is returned late or with issues, the system adjusts vehicle availability for future bookings, staff can reschedule upcoming bookings for that car, affected customers are notified

- car tracking and security
    + a new microservice **TrackingService** is developed. Each car periodically sends its GPS location data to the TrackingService and gets stored in a database including GPS coordinates, timestamp and car id (license plate).

- user management and authentication
    + customer can register, i.e. create an account

- [TODO] operational optimization 
    + automate vehicle assignment considering: 1. cleaning and maintenance requirements; 2. balance of mileage distribution among vehicles; 3. maximize fleet utilization

- [TODO] analytics and reporting
    + a new microservice **AnalyticsService** is developed. It provides to managers statistics on reservations and car usage, fleet utilization and customer behavior, maintenance needs, revenue, trends.

- observability and monitoring of system performance and health
    + collect system metrics considered critical performance indicators such as API usage, response times, error rates, etc.
    + aggregate and store logs from microservices
    + visualize metrics in real-time via a dashboard

- distributed tracing system - microservices gather and propagate contextual info while requests flow through the system

(Note: For full list of specs, please refer to *FinalProjectWA2-G02.pdf* in the repo root)

---

### Architecture and Technologies Used
Regarding:
- booking and availability management 

  The user notifications about a modification/cancellation of a reservation are based on an email service implemented in the microservice **ReservationService**.

  A pickup timeout service is implemented in the microservice **ReservationService** with a scheduled task to monitor pickup timeouts for car reservations.
  The car pickup reminder notifications are based on a 3-stage notification system, configured as follows:

    + pre-pickup reminder notification (15 min before scheduled pickup time)
    + warning notification (15 min after scheduled pickup time)
    + auto-cancellation notification (60 min after scheduled pickup time)

  Proper email templates for pickup reminders, warnings, and auto-cancellation are included.

  At the return of a car (once a car reservation ends) an operator evaluates the car status by filling up a form regarding the km driven, cleanliness level, any damages caused, possible maintenance scheduling and customer reliability score.

    + [TODO] if a car is returned late or with issues, the system adjusts vehicle availability for future bookings, staff can reschedule upcoming bookings for that car, affected customers are notified


- car tracking and security

  A new microservice **TrackingService** is developed. It is assumed that each car is equipped with a GPS system, i.e. an IoT device, which communicates with the TrackingService via the protocol MQTT (a lightweight protocol used in IoT). The message broker RabbitMQ is put in place in a separate container, with the cars being publishers, the frontend and the backend of the TrackingService being listeners. The backend receives the GPS data sent by the cars and stores it in a dedicated database. The frontend listens at a socket for data from the cars and visualizes the real-time car movements. 

  There are 3 types of simulations available in the frontend: real-time, historic and heatmap. 
    + the real-time simulation represents the real-time tracking data sent by the cars
      Passing the cursor over the car, values for fuel level, instantaneous velocity and driving style (good, medium, bad) are shown.
    + the historic simulation allows to select car, month, date and time and see the car movement history
    + the heatmap simulation considers the car tracking data by computing and storing the h3-geo areas with their frequencies on a monthly basis

  Since there are no actual cars or GPS systems available, a Python simulation file is provided for the web app demo.

- user management and authentication

  A customer can create an account by registering through a dedicated Keycloak registration form. The registration option in
  Keycloak has been enabled to provide a ready-made registration form, which then has been further customized by adding a field for the birthdate of the customer. All fields are set as mandatory to fill up at the time of registration. A check on the input value of the birthdate is performed through a dedicated script mounted to the container of Keycloak.

- operational optimization
  + automate vehicle assignment considering: 1. cleaning and maintenance requirements; 2. balance of mileage distribution among vehicles; 3. maximize fleet utilization
    
  [TODO]

- analytics and reporting
  + a new microservice **AnalyticsService** is developed. It provides to managers statistics on reservations and car usage, fleet utilization and customer behavior, maintenance needs, revenue, trends.
    
  [TODO]
  

- observability and monitoring of system performance and health

  To provide a system-wide monitoring of the health and performance, the Prometheus-Loki-Grafana stack is utilized:
    + Prometheus and Promtail are in charge of collecting system metrics such as API usage, response times, error rates, CPU usage, etc.
    + Loki is responsible to aggregate and store logs from the different microservices
    + Grafana visualizes the critical performance indicators in real time on a dashboard with a ready-made template.

- distributed tracing system

  OpenTelemetry is used to have microservices gather and propagate contextual info while requests flow through the system, thus allowing to track the journey of a request across the system.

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