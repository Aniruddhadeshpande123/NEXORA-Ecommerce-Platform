
import axiosClient from "./axiosClient";

export async function placeOrder(data) {
    const response = await axiosClient.post("/orders", data);
    return response.data;
}

export async function getMyOrders() {
    const response = await axiosClient.get("/orders");
    return response.data;
}

export async function getMyOrder(id) {
    const response = await axiosClient.get(`/orders/${id}`);
    return response.data;
}

export async function getAllOrders() {
    const response = await axiosClient.get("/admin/orders");
    return response.data;
}

export async function updateOrderStatus(id, status) {
    const response = await axiosClient.put(
        `/admin/orders/${id}/status`,
        null,
        { params: { status } }
    );
    return response.data;
}

// Customer order cancellation
export async function cancelOrder(id) {
    const response = await axiosClient.put(
        `/orders/${id}/cancel`
    );
    return response.data;
}
