
import axiosClient from "./axiosClient";

// Get all payments or filter by payment status
export const getAdminPayments = async (status = "") => {

    const response = await axiosClient.get(
        "/admin/payments",
        {
            params: status ? { status } : {}
        }
    );

    return response.data;
};

// Get payment dashboard statistics
export const getAdminPaymentSummary = async () => {

    const response = await axiosClient.get(
        "/admin/payments/summary"
    );

    return response.data;
};
