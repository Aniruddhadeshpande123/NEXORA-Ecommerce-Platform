import axiosClient from "./axiosClient";

// Sends the register form to the backend
export const registerUser = (data) =>
  axiosClient.post("/auth/register", data).then((res) => res.data);

// Sends email + password to the backend
export const loginUser = (data) =>
  axiosClient.post("/auth/login", data).then((res) => res.data);