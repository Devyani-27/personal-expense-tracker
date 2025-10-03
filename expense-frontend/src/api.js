// src/api.js
import axios from "axios";

const API = axios.create({
  baseURL: "http://localhost:8080/api", // ✅ include /api if your backend paths start with it
  headers: {
    "Content-Type": "application/json",
  },
});

// Attach token to every request except auth endpoints
API.interceptors.request.use(
  (config) => {
    const stored = localStorage.getItem("user");
    if (stored) {
      try {
        const user = JSON.parse(stored);
        if (user?.token) {
          if (!config.url?.includes("/auth")) {
            config.headers["Authorization"] = `Bearer ${user.token}`;
          }
        }
      } catch (e) {
        console.warn("Invalid user in localStorage");
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

export default API;
