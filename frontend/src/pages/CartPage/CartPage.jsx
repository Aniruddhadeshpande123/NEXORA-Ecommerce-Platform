// CartPage.jsx – shows everything in the cart, lets the user change
// quantities or remove items, and calculates the order summary.
//
// All cart data comes from CartContext (useCart), the same place the
// "Add to cart" buttons write to. That's why the cart is always in sync.
import { Link, useNavigate } from 'react-router-dom';
import { FiShoppingBag, FiArrowLeft, FiLock } from 'react-icons/fi';
import CartItem from '../../components/cart/CartItem/CartItem';
import { useCart } from '../../context/CartContext';
import { formatPrice } from '../../utils/formatPrice';
import './CartPage.css';

// Shop rules, written once so they're easy to change later.
const FREE_SHIPPING_FROM = 999; // free delivery at or above ₹999
const SHIPPING_FEE = 99;

function CartPage() {
  const { items, itemCount, subtotal, clearCart } = useCart();
  const navigate = useNavigate();

  // ---------- Empty cart ----------
  if (items.length === 0) {
    return (
      <div className="container cart-empty">
        <span className="cart-empty__icon">
          <FiShoppingBag />
        </span>
        <h1>Your cart is empty</h1>
        <p>Looks like you haven’t added anything yet. Let’s fix that.</p>
        <Link to="/products" className="btn btn-primary">
          Start shopping
        </Link>
      </div>
    );
  }

  // ---------- Order summary maths ----------
  const shipping = subtotal >= FREE_SHIPPING_FROM ? 0 : SHIPPING_FEE;
  const total = subtotal + shipping;
  const amountForFreeShipping = FREE_SHIPPING_FROM - subtotal; // > 0 means not reached yet

  // Ask before emptying the whole cart. window.confirm shows the
  // browser's OK / Cancel box and returns true or false.
  function handleClear() {
    if (window.confirm('Remove all items from your cart?')) {
      clearCart();
    }
  }

  return (
    <div className="container cart">
      <header className="cart__header">
        <div>
          <span className="eyebrow">Your bag</span>
          <h1 className="cart__title">Shopping cart</h1>
          <p className="cart__count">
            {itemCount} item{itemCount === 1 ? '' : 's'}
          </p>
        </div>
        <button type="button" className="cart__clear" onClick={handleClear}>
          Clear cart
        </button>
      </header>

      <div className="cart__layout">
        {/* Left: the list of items */}
        <section className="cart__items" aria-label="Items in your cart">
          <ul>
            {items.map((item) => (
              <CartItem key={item.id} item={item} />
            ))}
          </ul>
          <Link to="/products" className="cart__continue">
            <FiArrowLeft /> Continue shopping
          </Link>
        </section>

        {/* Right: the order summary box */}
        <aside className="cart__summary" aria-label="Order summary">
          <h2>Order summary</h2>

          <div className="cart__row">
            <span>Subtotal ({itemCount} items)</span>
            <span>{formatPrice(subtotal)}</span>
          </div>
          <div className="cart__row">
            <span>Delivery</span>
            <span className={shipping === 0 ? 'cart__free' : ''}>
              {shipping === 0 ? 'FREE' : formatPrice(shipping)}
            </span>
          </div>

          {amountForFreeShipping > 0 && (
            <p className="cart__hint">
              Add {formatPrice(amountForFreeShipping)} more for free delivery.
            </p>
          )}

          <div className="cart__row cart__row--total">
            <span>Total</span>
            <span>{formatPrice(total)}</span>
          </div>

          {/* Checkout needs a logged-in customer, which we build in Stage 3.
              For now the button takes the user to the login page. */}
          <button type="button" className="btn btn-primary cart__checkout" onClick={() => navigate("/checkout")}>
            <FiLock /> Proceed to checkout
          </button>
          <p className="cart__note">You’ll sign in before placing your order.</p>
        </aside>
      </div>
    </div>
  );
}

export default CartPage;
