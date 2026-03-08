import axios from 'axios';

const api = axios.create({
    baseURL: process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api/v1",
    headers: {
        sourceSystem: process.env.SOURCE_SYSTEM_NAME || 'FRONTEND',
    },
});

api.interceptors.request.use((config) => {
    // Add authentication token if available
    // const token = localStorage.getItem('token');
    // if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

export default api;
