import dayjs from "dayjs";

const API_BASE_URL_TRACKING= "http://localhost:8083/api/v1/tracking";


export const getAllHistoryWayPoints = async (
    carId: string,
    from: Date
): Promise<any> => {
    const fromParam = dayjs(from).format("YYYY-MM-DDTHH:mm:ss");
    const toParam = dayjs(from).format("YYYY-MM-DD")+"T23:59:59";
    const response = await fetch(
        `${API_BASE_URL_TRACKING}/${carId}?from=${encodeURIComponent(fromParam)}&to=${toParam}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                // "X-CSRF-TOKEN": csrf,
            },
        }
    );

    if (!response.ok) {
        throw new Error("Failed to fetch active reservations");
    }
    const result = await response.json();
    console.log(result);
    return result;
};


export const getFrequentedAreas = async (
    month:number ,
    year:number
): Promise<any> => {

    const response = await fetch(
        `${API_BASE_URL_TRACKING}/frequentedArea?month=${month}&year=${year}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
                // "X-CSRF-TOKEN": csrf,
            },
        }
    );

    if (!response.ok) {
        throw new Error("Failed to fetch active reservations");
    }
    const result = await response.json();
    console.log(result);
    return result;
};