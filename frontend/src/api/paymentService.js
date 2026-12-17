
import axiosClient from "./axiosClient";

// Create Razorpay payment order
export async function createPaymentOrder(orderId) {
  const response = await axiosClient.post(
    "/payments/create-order",
    { orderId }
  );

  return response.data;
}

// Verify Razorpay payment
export async function verifyPayment(paymentData) {
  const response = await axiosClient.post(
    "/payments/verify",
    paymentData
  );

  return response.data;
}
