
import axiosClient from "./axiosClient";

// Get all registered customers
export const getCustomers = async () => {
    const response = await axiosClient.get("/admin/customers");
    return response.data;
};

// Get total customer count
export const getCustomerCount = async () => {
    const response = await axiosClient.get("/admin/customers/count");
    return response.data;
};

// Search customers by name or email
export const searchCustomers = async (keyword) => {
    const response = await axiosClient.get("/admin/customers/search", {
        params: { keyword }
    });
    return response.data;
};
