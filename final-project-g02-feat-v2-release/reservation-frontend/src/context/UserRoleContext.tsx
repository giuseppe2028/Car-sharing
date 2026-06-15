import { createContext, ReactNode, useContext, useState, useEffect } from 'react';
import { UserRole } from "../models/Enums.ts";
import {getUserByUsername, addUser, checkUserExists} from "../services/userAPI.ts";

interface User {
    id: number;
    role: UserRole;
    username: string;
    csrf?: string;
}

interface UserRoleContextType {
    user: User | null;
    setUser: (user: User) => void;
}

const UserRoleContext = createContext<UserRoleContextType | undefined>(undefined);

export const UserRoleProvider = ({ children }: { children: ReactNode }) => {
    const [user, setUser] = useState<User | null>(null);

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const res = await fetch("http://localhost:8083/me", {
                    credentials: "include",
                });
                console.log(res);
                if (res.ok) {
                    const data = await res.json();
                    if (data.principal !== null) {

                        console.log("Data from /me endpoint:", data);
                       const existsUser = await checkUserExists(data.name, data._csrf);
                       if (!existsUser) {
                           await addUser(data._csrf)
                       }
                       let userFromUsername = await getUserByUsername(data.name, data._csrf);
                        userFromUsername.csrf = data._csrf
                        console.log("yyyyy",userFromUsername, data._csrf);

                        setUser(userFromUsername);
                    } else {
                        setUser(null);
                    }
                } else {
                    console.warn("Utente non autenticato");
                    setUser(null);
                }
            } catch (error) {
                console.error("Errore nel recupero dell'utente:", error);
                // setUser(null);
            }
        };

        fetchUser();
    }, []);


    // Facoltativo: salva in localStorage se vuoi
    useEffect(() => {
        console.log("User state changed:", user);
        if (user) {
            localStorage.setItem('user', JSON.stringify(user));
        } else {
            localStorage.removeItem('user');
        }
    }, [user]);

    return (
        <UserRoleContext.Provider value={{ user, setUser }}>
            {children}
        </UserRoleContext.Provider>
    );
};

export function useUserRoleContext() {
    const context = useContext(UserRoleContext);
    if (!context) {
        throw new Error('useUserRoleContext must be used within a UserRoleProvider');
    }
    return context;
}
