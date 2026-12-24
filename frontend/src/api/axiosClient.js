import axios from "axios";

const axiosClient = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_URL ||
    "http://127.0.0.1:8085/api",

  timeout: 65000,

  headers: {
    "Content-Type": "application/json",
  },
});

// Request interceptor: attach JWT automatically
axiosClient.interceptors.request.use(
  (config) => {
    try {
      const user = JSON.parse(
        localStorage.getItem("nexora_user")
      );

      const isAuthRequest =
        config.url === "/auth/login" ||
        config.url === "/auth/register";

      if (user?.token && !isAuthRequest) {
        config.headers.Authorization =
          `Bearer ${user.token}`;
      }
    } catch {
      localStorage.removeItem("nexora_user");
    }

    return config;
  },

  (error) => Promise.reject(error)
);

// Response interceptor: handle unauthorized sessions
axiosClient.interceptors.response.use(
  (response) => response,

  (error) => {
    const status = error.response?.status;
    const url = error.config?.url;

    const isAuthRequest =
      url === "/auth/login" ||
      url === "/auth/register";

    if (
      status === 401 &&
      !isAuthRequest &&
      localStorage.getItem("nexora_user")
    ) {
      localStorage.removeItem("nexora_user");
      window.location.assign("/login");
    }

    return Promise.reject(error);
  }
);

export default axiosClient;