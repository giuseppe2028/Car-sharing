import { useEffect } from "react";
import { useSearchParams } from "react-router-dom";
import {useUserRoleContext} from "../context/UserRoleContext.tsx";

export const SuccessPage = () => {
    const [searchParams] = useSearchParams();
    const {user} = useUserRoleContext();
    useEffect(() => {
        const token = searchParams.get("token");
        const payerId = searchParams.get("PayerID");
        console.log(user)
        console.log("SuccessPage - token:", token, "payerId:", payerId);
        if (token && payerId) {



            // Invia messaggio alla finestra principale
            if (window.opener) {
                window.opener.postMessage(
                    {
                        type: "PAYMENT_SUCCESS",
                        data: { token, payerId }
                    },
                    "*"
                );
                // Chiudi popup
                window.close();
            }
        }
    }, []);

    return <div>Pagamento completato. Puoi chiudere questa finestra.</div>;
};
