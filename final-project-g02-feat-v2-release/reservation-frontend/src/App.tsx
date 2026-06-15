import CarCatalogue from "./pages/CarCatalogue.tsx";
import {Navigate, Route, Routes} from "react-router-dom";
import VehicleCatalogue from "./pages/VehicleCatalogue.tsx";
import CarModelForm from "./pages/CarModelForm.tsx";
import VehiclePage from "./pages/VehiclePage.tsx";
import VehicleForm from "./pages/VehicleForm.tsx";
import UserProfile from "./pages/UserProfile.tsx";
import RentalHistory from "./pages/RentalHistory.tsx";
import RentalDashboard from "./pages/RentalDashboard.tsx";
import {SuccessPage} from "./pages/SuccessPage.tsx";
import {CancelPage} from "./pages/CancelPage.tsx";
import {SummaryActiveOrder} from "./pages/SummaryActiveOrder.tsx";
import {SummaryPastOrder} from "./pages/SummaryPastOrder.tsx";
import DashboardAnalytics from "./pages/DashboardAnalytics.tsx";

import {useUserRoleContext} from "./context/UserRoleContext.tsx";
import {JSX} from "react";
import {HistoryFleetMap} from "./components/HistoryFleetMap.tsx";
import {FleetMap} from "./components/FleetMap.tsx";
import {HeatMapHistory} from "./pages/HeatMapHistory.tsx";
import RentCarModel from "./pages/RentCarModel.tsx";
import Contacts from "./pages/Contacts.tsx";
import Home from "./pages/Home.tsx";

type UserRole = 'CUSTOMER' | 'FLEET_MANAGER' | 'MANAGER' | 'STAFF';

function App() {
    const {user} = useUserRoleContext();

    const STAFF_ROLES: UserRole[] = ['FLEET_MANAGER', 'MANAGER', 'STAFF'];

    const requireAuth = (element: JSX.Element) => {
        return user ? element : <Navigate to="/" replace/>;
    };

    const requireRole = (element: JSX.Element, allowed: UserRole[]) => {
        if (!user) return <Navigate to="/home" replace/>;
        if (!allowed.includes(user.role as UserRole)) {
            // fallback: portalo dove può stare
            return <Navigate to="/home" replace state={{denied: true}}/>;
        }
        return element;
    };


    return (
        <Routes>
            {/* Pubbliche / per tutti */}
            <Route path="/" element={<Navigate to="/home" replace/>}/>
            <Route path="/home" element={<Home/>}/>
            <Route path="/contacts" element={<Contacts/>}/>
            <Route path="/car-catalogue" element={<CarCatalogue/>}/>
            <Route path="/rent-car-model/:carModelId" element={<RentCarModel/>}/>


            <Route path="/past-reservation-summary/:reservationId" element={requireAuth(<SummaryPastOrder/>)}/>
            <Route path="/reservations-dashboard" element={requireAuth(<RentalDashboard/>)}/>

            {/* Solo autenticati (qualsiasi ruolo) */}
            <Route path="/rental-history" element={requireAuth(<RentalHistory/>)}/>
            <Route path="/vehicle/:vehicleId" element={requireAuth(<VehiclePage/>)}/>
            <Route path="/user-profile" element={requireAuth(<UserProfile/>)}/>
            <Route path="/payment-success" element={<SuccessPage/>}/>
            <Route path="/payment-cancel" element={requireAuth(<CancelPage/>)}/>
            <Route path="/active-reservation-summary/:reservationId" element={requireAuth(<SummaryActiveOrder/>)}/>
            <Route path="/past-reservation-summary/:reservationId" element={requireAuth(<SummaryPastOrder/>)}/>

            {/* Vietate ai CUSTOMER (solo FLEET_MANAGER | MANAGER | STAFF) */}
            <Route path="/analytics" element={requireRole(<DashboardAnalytics/>, STAFF_ROLES)}/>
            <Route path="/monitor" element={requireRole(<FleetMap/>, STAFF_ROLES)}/>
            <Route path="/monitor/history" element={requireRole(<HistoryFleetMap/>,STAFF_ROLES)}/>
            <Route path="/monitor/history/heatmap" element={requireRole(<HeatMapHistory/>,STAFF_ROLES)}/>
            <Route path="/vehicle-catalogue" element={requireRole(<VehicleCatalogue/>,STAFF_ROLES)}/>
            <Route path="/add-vehicle" element={requireRole(<VehicleForm/>,STAFF_ROLES)}/>
            <Route path="/add-car-model" element={requireRole(<CarModelForm/>,STAFF_ROLES)}/>

        </Routes>
    );
}

export default App
