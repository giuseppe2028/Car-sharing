import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.tsx'
import {createBrowserRouter, RouterProvider} from "react-router-dom";
import React from 'react';
import {UserRoleProvider} from "./context/UserRoleContext.tsx";

const router = createBrowserRouter(
    [
        { path: "/*", element: <App /> }
    ],
    {
        basename: "/ui"
    }
);
createRoot(document.getElementById('root')!).render(
    <React.StrictMode>
        <UserRoleProvider>
            <RouterProvider router={router} />
        </UserRoleProvider>
    </React.StrictMode>
)
