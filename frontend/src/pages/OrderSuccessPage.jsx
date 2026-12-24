import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { getMyOrder } from "../api/orderService";
import "./OrderPages.css";

export default function OrderSuccessPage() {
  const { id } = useParams();

  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    setLoading(true);
    setOrder(null);
    setError("");

    async function loadOrder() {
      try {
        if (!/^[1-9][0-9]*$/.test(id)) {
          throw new Error("Invalid order ID.");
        }

        const result = await getMyOrder(id);

        if (active) {
          setOrder(result);
        }
      } catch {
        if (active) {
          setError(
            "Unable to verify this order. Please check My Orders."
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    loadOrder();

    return () => {
      active = false;
    };
  }, [id]);

  const confirmed =
    order &&
    String(order.id) === id &&
    ["CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED"]
      .includes(order.status) &&
    (
      order.paymentMethod === "COD" ||
      (
        order.paymentMethod === "RAZORPAY" &&
        order.paymentStatus === "PAID"
      )
    );

  return (
    <div className="order-container">
      <div className="order-card success-card">

        {loading ? (
          <h1>Verifying your order...</h1>
        ) : error ? (
          <>
            <h1>Order Verification Unavailable</h1>
            <p className="order-error">{error}</p>
          </>
        ) : confirmed ? (
          <>
            <div className="success-icon">{"\u2713"}</div>
            <h1>Order Placed Successfully!</h1>
            <p>Thank you for shopping with NEXORA.</p>
            <h2>Order #{order.id}</h2>
            <p>Order Status: {order.status}</p>
            <p>
              {order.paymentMethod === "COD"
                ? "Payment Method: Cash on Delivery"
                : "Online payment confirmed."}
            </p>
          </>
        ) : (
          <>
            <h1>Order Not Confirmed</h1>
            <p>Order Status: {order?.status || "Unknown"}</p>
            <p>
              Check My Orders for the latest status before
              placing another order or making another payment.
            </p>
          </>
        )}

        <Link className="order-button" to="/my-orders">
          View My Orders
        </Link>

        <Link
          className="order-button secondary-button"
          to="/products"
        >
          Continue Shopping
        </Link>

      </div>
    </div>
  );
}