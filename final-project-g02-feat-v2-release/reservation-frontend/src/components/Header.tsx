import {useNavigate, useLocation} from "react-router-dom";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";
import AccountCircleIcon from '@mui/icons-material/AccountCircle';
import Button from "@mui/material/Button";
import {NewButton} from "./NewButton.tsx";

const Header = () => {
    const navigate = useNavigate();
    const location = useLocation();
    const {user} = useUserRoleContext();

    return (
        <div
            style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                padding: "0rem 1rem",
                backgroundColor: "#130d1c",
            }}
        >
            {/* Titolo */}
            <div style={{display: "flex", flexDirection: "column",}}>
                <h2>
                    <a onClick={() => navigate("/")} style={{color: "white", margin: 0, cursor: "pointer"}}>
                        Car Rental Agency
                    </a>
                </h2>

            </div>

            {/* Link di navigazione */}
            <div style={{display: "flex", flexDirection: "row", gap: "2rem", alignItems: "center"}}>
                {
                    (
                        user?.role != "CUSTOMER"
                        && user?.role != null

                    ) && (
                        <a
                            onClick={() => navigate("/vehicle-catalogue")}
                            style={{
                                textDecoration: "none",
                                color: location.pathname === "/vehicle-catalogue" ? "#00bfff" : "white",
                                cursor: "pointer",
                                fontWeight: "bold",
                            }}
                        >
                            Vehicle Catalogue
                        </a>
                    )
                }

                <a
                    onClick={() => navigate("/car-catalogue")}
                    style={{
                        textDecoration: "none",
                        color: location.pathname === "/car-catalogue" ? "#00bfff" : "white",
                        cursor: "pointer",
                        fontWeight: "bold",
                    }}
                >
                    Car Catalogue
                </a>

                {(user?.role == "MANAGER" || user?.role == "STAFF") && (
                    <div style={{display: "flex", flexDirection: "row", gap: "2rem"}}>
                        <a
                            onClick={() => navigate("/reservations-dashboard")}
                            style={{
                                textDecoration: "none",
                                color: location.pathname === "/reservations-dashboard" ? "#00bfff" : "white",
                                cursor: "pointer",
                                fontWeight: "bold",
                            }}
                        >
                            Admin Dashboard
                        </a>

                        <a
                            onClick={() => navigate("/analytics")}
                            style={{
                                textDecoration: "none",
                                color: location.pathname === "/analytics" ? "#00bfff" : "white",
                                cursor: "pointer",
                                fontWeight: "bold",
                            }}
                        >
                            Analytics
                        </a>


                    </div>
                )}

                {user?.role == "FLEET_MANAGER" && (

                    <div style={{display: "flex", flexDirection: "row", gap: "2rem"}}>

                        <a
                            onClick={() => navigate("/monitor")}
                            style={{
                                textDecoration: "none",
                                color: location.pathname === "/monitor" ? "#00bfff" : "white",
                                cursor: "pointer",
                                fontWeight: "bold",
                            }}
                        >
                            Tracking Vehicle
                        </a>
                    </div>
                )}

                {user?.role === "CUSTOMER" && (
                    <a
                        onClick={() => navigate("/rental-history")}
                        style={{
                            textDecoration: "none",
                            color: location.pathname === "/rental-history" ? "#00bfff" : "white",
                            cursor: "pointer",
                            fontWeight: "bold",
                        }}
                    >
                        Rental History
                    </a>

                )}

                {
                    user ? (
                        <div style={{display: "flex", flexDirection: "row", alignItems: "center", gap: 2}}>
                            <Button
                                onClick={() => navigate("/user-profile")}
                                style={{
                                    textDecoration: "none",
                                    color: location.pathname === "/user-profile" ? "#00bfff" : "white",
                                    cursor: "pointer",
                                    fontWeight: "bold",
                                    padding: 0,
                                    marginBottom: "5px",
                                }}
                            >
                                <AccountCircleIcon sx={{marginRight: 1}}></AccountCircleIcon>
                                {user ? "  " + user.role : "- Guest Mode"}

                            </Button>


                            <span style={{marginLeft: "1rem"}}>
                                                            <LogoutButton/>

                            </span>
                        </div>

                    ) : (
                        <LoginButton/>
                    )
                }

            </div>
        </div>
    );
};

function LogoutButton() {
    //     const me = useContext(UserContext)
    const {user} = useUserRoleContext()
    return (
        <form action="http://localhost:8083/logout" method="post">
            <input type="hidden" name="_csrf" value={user?.csrf as string}/>
            <NewButton  type="submit"  customVariant="delete">Logout</NewButton>
        </form>
    )
}

function LoginButton() {
    return (
        <NewButton customVariant="confirm"
                   onClick={() => window.location.href = "http://localhost:8083/api/v1/login"}>Login</NewButton>
    )
}

export default Header;
