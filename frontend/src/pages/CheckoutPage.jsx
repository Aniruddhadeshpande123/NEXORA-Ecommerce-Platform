
import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";
import { placeOrder } from "../api/orderService";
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

  const shipping = subtotal >= 999 ? 0 : 99;
  const total = subtotal + shipping;

  const money = (value) =>
    Number(value).toLocaleString("en-IN", {
      style: "currency",
      currency: "INR"
    });

  function handleChange(e) {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  }

  async function handleSubmit(e) {
    e.preventDefault();

    if (loading || !items.length) return;

    setLoading(true);
    setError("");

    try {
      const order = await placeOrder({
        ...form,
        items: items.map(item => ({
          productId: item.id,
          quantity: item.quantity
        }))
      });

      clearCart();
      navigate(`/order-success/${order.id}`, {
        replace: true
      });

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to place order. Please check stock and details."
      );
    } finally {
      setLoading(false);
    }
  }

  if (!items.length) {
    return (
      <div className="order-container">
        <h1>Your cart is empty</h1>
        <Link to="/products">Continue Shopping</Link>
      </div>
    );
  }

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

          <div className="payment-option">
            Cash on Delivery
            <p>Pay when your order arrives.</p>
          </div>
        </section>

        <section className="order-card">
          <h2>Order Summary</h2>

          {items.map(item => (
            <div className="order-product" key={item.id}>
              <img src={item.imageUrl} alt={item.name} />
              <div>
                <strong>{item.name}</strong>
                <p>Quantity: {item.quantity}</p>
                <p>{money(item.price * item.quantity)}</p>
              </div>
            </div>
          ))}

          <div className="order-row">
            <span>Subtotal</span>
            <strong>{money(subtotal)}</strong>
          </div>

          <div className="order-row">
            <span>Shipping</span>
            <strong>
              {shipping === 0 ? "FREE" : money(shipping)}
            </strong>
          </div>

          <hr />

          <div className="order-row">
            <h3>Total</h3>
            <h3>{money(total)}</h3>
          </div>

          {error && <p className="order-error">{error}</p>}

          <button
            className="order-button"
            type="submit"
            disabled={loading}
          >
            {loading ? "Placing Order..." : "Place Order"}
          </button>
        </section>
      </form>
    </div>
  );
}
