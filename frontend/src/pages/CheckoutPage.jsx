
import { useState, useRef } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";
import { placeOrder } from "../api/orderService";
import {
  createPaymentOrder,
  verifyPayment
} from "../api/paymentService";
import "./OrderPages.css";

export default function CheckoutPage() {
  const { items, subtotal, clearCart } = useCart();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: user?.name || "",
    phone: "",
    address: "",
    city: "",
    state: "",
    pinCode: "",
    paymentMethod: "CASH_ON_DELIVERY"
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [pendingOrder, setPendingOrder] = useState(null);
  const [verificationData, setVerificationData] = useState(null);

  const busy = useRef(false);

  const shipping = subtotal >= 999 ? 0 : 99;
  const total = subtotal + shipping;

  const money = (value) =>
    Number(value).toLocaleString("en-IN", {
      style: "currency",
      currency: "INR"
    });

  function handleChange(e) {
    setForm(previous => ({
      ...previous,
      [e.target.name]: e.target.value
    }));
  }

  function finishOrder(orderId) {
    clearCart();

    navigate(`/order-success/${orderId}`, {
      replace: true
    });
  }

  async function openRazorpay(order) {
    if (typeof window.Razorpay !== "function") {
      throw new Error("Razorpay SDK is not loaded.");
    }

    const payment = await createPaymentOrder(order.id);

    return new Promise((resolve, reject) => {
      let verifying = false;

      const options = {
        key: payment.keyId,
        amount: payment.amount,
        currency: payment.currency,

        name: "NEXORA",
        description: `Payment for Order #${order.id}`,
        order_id: payment.razorpayOrderId,

        prefill: {
          name: form.fullName,
          email: user?.email || "",
          contact: form.phone
        },

        theme: {
          color: "#6366f1"
        },

        handler: async function (response) {
          verifying = true;

          const data = {
            orderId: order.id,
            razorpayOrderId: response.razorpay_order_id,
            razorpayPaymentId: response.razorpay_payment_id,
            razorpaySignature: response.razorpay_signature
          };

          setVerificationData(data);

          try {
            await verifyPayment(data);
            resolve();
          } catch (err) {
            reject(err);
          }
        },

        modal: {
          ondismiss: function () {
            if (!verifying) {
              reject(
                new Error(
                  "Payment window closed. Your order is pending."
                )
              );
            }
          }
        }
      };

      const razorpay = new window.Razorpay(options);

      razorpay.on("payment.failed", function () {
        setError(
          "Payment attempt failed. Retry inside Razorpay or close the payment window."
        );
      });

      razorpay.open();
    });
  }

  async function handleSubmit(e) {
    e.preventDefault();

    if (busy.current || (!items.length && !pendingOrder)) {
      return;
    }

    busy.current = true;
    setLoading(true);
    setError("");

    try {
      // Retry verification without charging again
      if (verificationData) {
        await verifyPayment(verificationData);
        finishOrder(verificationData.orderId);
        return;
      }

      // Check SDK before creating an online order
      if (
        form.paymentMethod !== "CASH_ON_DELIVERY" &&
        typeof window.Razorpay !== "function"
      ) {
        throw new Error("Razorpay SDK is not loaded.");
      }

      // Reuse existing pending order when retrying
      let order = pendingOrder;

      if (!order) {
        order = await placeOrder({
          ...form,
          items: items.map(item => ({
            productId: item.id,
            quantity: item.quantity
          }))
        });
      }

      // Cash on Delivery
      if (form.paymentMethod === "CASH_ON_DELIVERY") {
        finishOrder(order.id);
        return;
      }

      // Online Payment
      setPendingOrder(order);

      await openRazorpay(order);

      finishOrder(order.id);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Unable to complete your order. Please try again."
      );
    } finally {
      busy.current = false;
      setLoading(false);
    }
  }

  if (!items.length && !pendingOrder) {
    return (
      <div className="order-container">
        <h1>Your cart is empty</h1>
        <Link to="/products">Continue Shopping</Link>
      </div>
    );
  }

  const summaryItems = pendingOrder?.items || items;

  return (
    <div className="order-container">
      <h1>Secure Checkout</h1>

      <p className="order-muted">
        Complete your delivery details
      </p>

      <form
        className="checkout-grid"
        onSubmit={handleSubmit}
      >
        <section className="order-card">
          <fieldset
            disabled={loading || !!pendingOrder}
            style={{ border: 0, padding: 0, margin: 0 }}
          >
            <h2>Shipping Address</h2>

            <label>Full Name</label>
            <input
              name="fullName"
              value={form.fullName}
              onChange={handleChange}
              maxLength={100}
              required
            />

            <label>Mobile Number</label>
            <input
              name="phone"
              type="tel"
              pattern="[6-9][0-9]{9}"
              value={form.phone}
              onChange={handleChange}
              placeholder="10-digit mobile number"
              required
            />

            <label>Complete Address</label>
            <textarea
              name="address"
              value={form.address}
              onChange={handleChange}
              maxLength={500}
              required
            />

            <label>City</label>
            <input
              name="city"
              value={form.city}
              onChange={handleChange}
              maxLength={100}
              required
            />

            <label>State</label>
            <input
              name="state"
              value={form.state}
              onChange={handleChange}
              maxLength={100}
              required
            />

            <label>PIN Code</label>
            <input
              name="pinCode"
              pattern="[1-9][0-9]{5}"
              value={form.pinCode}
              onChange={handleChange}
              required
            />

            <h2>Payment Method</h2>

            {/* Cash on Delivery */}
            <div className="payment-option">
              <label>
                <input
                  type="radio"
                  name="paymentMethod"
                  value="CASH_ON_DELIVERY"
                  checked={
                    form.paymentMethod === "CASH_ON_DELIVERY"
                  }
                  onChange={handleChange}
                  style={{ width: "auto" }}
                />
                {" "}Cash on Delivery
              </label>

              <p>Pay when your order arrives.</p>
            </div>

            {/* Razorpay Online Payment */}
            <div className="payment-option">
              <label>
                <input
                  type="radio"
                  name="paymentMethod"
                  value="UPI"
                  checked={form.paymentMethod === "UPI"}
                  onChange={handleChange}
                  style={{ width: "auto" }}
                />
                {" "}Online Payment — Razorpay
              </label>

              <p>Pay securely using Razorpay (Test Mode).</p>
            </div>
          </fieldset>
        </section>

        <section className="order-card">
          <h2>Order Summary</h2>

          {summaryItems.map(item => (
            <div className="order-product" key={item.id}>
              <img
                src={item.imageUrl}
                alt={item.productName || item.name}
              />

              <div>
                <strong>
                  {item.productName || item.name}
                </strong>

                <p>Quantity: {item.quantity}</p>

                <p>
                  {money(
                    item.lineTotal ??
                    item.price * item.quantity
                  )}
                </p>
              </div>
            </div>
          ))}

          <div className="order-row">
            <span>Subtotal</span>
            <strong>
              {money(pendingOrder?.subtotal ?? subtotal)}
            </strong>
          </div>

          <div className="order-row">
            <span>Shipping</span>

            <strong>
              {(pendingOrder?.shippingFee ?? shipping) === 0
                ? "FREE"
                : money(pendingOrder?.shippingFee ?? shipping)}
            </strong>
          </div>

          <hr />

          <div className="order-row">
            <h3>Total</h3>
            <h3>
              {money(pendingOrder?.totalAmount ?? total)}
            </h3>
          </div>

          {pendingOrder && (
            <p className="order-muted">
              Pending Order #{pendingOrder.id}
            </p>
          )}

          {error && (
            <p className="order-error">{error}</p>
          )}

          {verificationData && !loading && (
            <p className="order-muted">
              Payment details received. Retry verification
              instead of making another payment.
            </p>
          )}

          <button
            className="order-button"
            type="submit"
            disabled={loading}
          >
            {loading
              ? "Processing..."
              : verificationData
                ? "Retry Verification"
                : pendingOrder
                  ? "Retry Payment"
                  : form.paymentMethod === "CASH_ON_DELIVERY"
                    ? "Place Order"
                    : `Pay ${money(total)}`}
          </button>

          {pendingOrder && !loading && (
            <p>
              <Link to="/my-orders">View My Orders</Link>
            </p>
          )}
        </section>
      </form>
    </div>
  );
}
