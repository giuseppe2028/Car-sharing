import { useEffect } from "react";
import { XCircle } from "lucide-react";
import Footer from "../components/Footer.tsx";

export const CancelPage = () => {
    useEffect(() => {
        if (window.opener) {
            window.opener.postMessage({ type: "PAYMENT_CANCELLED" }, "*");
        }
    }, []);

    return (
        <div className="bg-gray-100 flex items-center justify-center min-h-screen">
            <div className="bg-white shadow-lg rounded-2xl p-8 max-w-md text-center">
                <XCircle className="text-red-500 w-16 h-16 mx-auto mb-4" />
                <h1 className="text-2xl font-bold mb-2">Payment Canceled</h1>
                <p className="text-gray-600 mb-6">
                    Il pagamento è stato annullato o non è andato a buon fine. Nessun importo è stato addebitato.
                </p>
                <a
                    href="/"
                    className="inline-block bg-red-500 hover:bg-red-600 text-white font-semibold px-6 py-2 rounded-lg transition"
                >
                    Go Back
                </a>
            </div>

            <Footer/>

        </div>
    );
};
