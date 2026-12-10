
import { Link, useParams } from "react-router-dom";
import "./OrderPages.css";

export default function OrderSuccessPage() {
  const { id } = useParams();

  return (
    <div className="order-container">
      <div className="order-card success-card">

        <div className="success-icon">✓</div>

        <h1>Order Placed Successfully!</h1>

        <p>Thank you for shopping with NEXORA.</p>

        <h2>Order #{id}</h2>

        <p>
          Your order has been submitted for processing.
          You can track its status from My Orders.
        </p>

        <Link className="order-button" to="/my-orders">
          View My Orders
        </Link>

        <Link className="order-button secondary-button"
              to="/products">
          Continue Shopping
        </Link>

      </div>
    </div>
  );
}
