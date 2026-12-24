
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  getMyOrders,
  cancelOrder
} from "../api/orderService";

import "./OrderPages.css";

const stages = [
  "PENDING",
  "CONFIRMED",
  "PROCESSING",
  "SHIPPED",
  "DELIVERED"
];

const cancellableStatuses = [
  "CONFIRMED",
  "CANCEL_PENDING"
];

export default function MyOrdersPage() {

  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [cancellingId, setCancellingId] = useState(null);

  async function loadOrders() {
    setLoading(true);
    setError("");

    try {
      setOrders(await getMyOrders());
    } catch {
      setError("Unable to load your orders.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadOrders();
  }, []);

  // Cancel customer order
  async function handleCancelOrder(orderId) {

    const confirmed = window.confirm(
      `Are you sure you want to cancel Order #${orderId}?`
    );

    if (!confirmed) return;

    setCancellingId(orderId);
    setError("");
    setSuccess("");

    try {

      const updatedOrder = await cancelOrder(orderId);

      setOrders(previousOrders =>
        previousOrders.map(order =>
          order.id === orderId
            ? updatedOrder
            : order
        )
      );

      setSuccess(
        updatedOrder.status === "CANCELLED"
          ? `Order #${orderId} cancelled successfully.`
          : `Cancellation requested for Order #${orderId}. Refresh to check status.`
      );

    } catch (err) {

      setError(
        err.response?.data?.message ||
        "Unable to cancel this order. Please refresh and try again."
      );

    } finally {
      setCancellingId(null);
    }
  }

  return (
    <div className="order-container">

      <h1>My Orders</h1>

      <p className="order-muted">
        View your purchase history and delivery status.
      </p>

      <button
        className="order-button"
        onClick={loadOrders}
        disabled={loading || cancellingId !== null}
      >
        Refresh Orders
      </button>

      {loading && <p>Loading orders...</p>}

      {error && (
        <p className="order-error" role="alert">
          {error}
        </p>
      )}

      {success && (
        <div className="order-cancel-success" role="status">
          {success}
        </div>
      )}

      {!loading && !error && orders.length === 0 && (
        <div className="order-card">
          <h2>No orders yet</h2>
          <Link to="/products">Start Shopping</Link>
        </div>
      )}

      {orders.map(order => (

        <div className="order-card" key={order.id}>

          <div className="order-row">

            <h2>Order #{order.id}</h2>

            <span className={
              order.status === "CANCELLED"
                ? "order-status cancelled"
                : "order-status"
            }>
              {order.status.replaceAll("_", " ")}
            </span>

          </div>

          <p className="order-muted">
            {new Date(order.createdAt).toLocaleString()}
          </p>

          {order.items.map(item => (

            <div className="order-product" key={item.productId ?? item.id}>

              <img
                src={item.imageUrl}
                alt={item.productName}
              />

              <div>

                <strong>{item.productName}</strong>

                <p>Quantity: {item.quantity}</p>

                <p>
                  ₹{Number(item.lineTotal)
                    .toLocaleString("en-IN")}
                </p>

              </div>

            </div>
          ))}

          <div className="order-row">

            <strong>Total Amount</strong>

            <strong>
              ₹{Number(order.totalAmount)
                .toLocaleString("en-IN")}
            </strong>

          </div>

          <p>
            Payment: {order.paymentMethod === "COD"
              ? "Cash on Delivery"
              : "Razorpay Online Payment"}
            {" | "}{order.paymentStatus}
          </p>

          {order.status !== "CANCELLED" && (

            <div className="tracking-grid">

              {stages.map((stage, index) => (

                <div
                  key={stage}
                  className={
                    index <= stages.indexOf(order.status)
                      ? "tracking-step active"
                      : "tracking-step"
                  }
                >
                  {stage.replaceAll("_", " ")}
                </div>

              ))}

            </div>
          )}

          {/* Cancel Order Button */}

          {order.paymentMethod === "COD" &&
          order.paymentStatus === "PENDING" &&
          cancellableStatuses.includes(order.status) && (

            <div className="order-cancel-section">

              <p className="order-muted">
                Cancellation is available for eligible unpaid COD orders.
              </p>

              <button
                className="cancel-order-button"
                disabled={loading || cancellingId !== null}
                onClick={() => handleCancelOrder(order.id)}
              >
                {cancellingId === order.id
                  ? "Cancelling..."
                  : "Cancel Order"}
              </button>

            </div>
          )}

          {/* Cancelled Order Message */}

          {order.status === "CANCELLED" && (

            <div className="cancelled-order-message">

              <strong>Order Cancelled</strong>

              <p>
                This order has been cancelled.
                No payment is required.
              </p>

            </div>
          )}

        </div>
      ))}

    </div>
  );
}
