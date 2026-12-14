
import api from "./api";

export const getAllEvents = async () => {
    const response = await api.get("/api/events");
    return response.data;
};

export const getActiveEvents = async () => {
    const response = await api.get("/api/events/active");
    return response.data;
};

export const getEventById = async (id) => {
    const response = await api.get(`/api/events/${id}`);
    return response.data;
};
