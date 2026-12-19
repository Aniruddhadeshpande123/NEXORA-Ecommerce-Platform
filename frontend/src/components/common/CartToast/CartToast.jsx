
import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  FiCheckCircle,
  FiX,
  FiArrowRight
} from 'react-icons/fi';

import { useCart } from '../../../context/CartContext';

import './CartToast.css';

function CartToast() {
  const { notification, dismissNotification } = useCart();

  useEffect(() => {
    if (!notification) return;

    const timer = setTimeout(() => {
      dismissNotification(notification.id);
    }, 4000);

    return () => clearTimeout(timer);
  }, [notification, dismissNotification]);

  if (!notification) return null;

  return (
    <aside
      key={notification.id}
      className="cart-toast"
      aria-label="Shopping cart notification"
    >
      <div className="cart-toast__header">

        <div className="cart-toast__icon">
          <FiCheckCircle />
        </div>

        <div
          className="cart-toast__content"
          role="status"
        >
          <strong>Added to your bag!</strong>

          <p>{notification.name}</p>

          <span>Successfully added to cart</span>
        </div>

        <button
          type="button"
          className="cart-toast__close"
          onClick={() =>
            dismissNotification(notification.id)
          }
          aria-label="Close notification"
        >
          <FiX />
        </button>

      </div>

      <Link
        to="/cart"
        className="cart-toast__action"
        onClick={() =>
          dismissNotification(notification.id)
        }
      >
        View bag
        <FiArrowRight />
      </Link>

      <div
        className="cart-toast__progress"
        aria-hidden="true"
      />
    </aside>
  );
}

export default CartToast;
