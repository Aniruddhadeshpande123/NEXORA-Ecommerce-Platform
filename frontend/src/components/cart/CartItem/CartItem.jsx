// CartItem.jsx – ONE row on the Cart page: image, name, price, quantity
// control, line total and a remove button.
//
// It receives one cart "item" as a prop and talks to CartContext directly
// (useCart) to change the quantity or remove the item, so the Cart page
// doesn't have to pass those functions down.
import { Link } from 'react-router-dom';
import { FiTrash2 } from 'react-icons/fi';
import ProductImage from '../../common/ProductImage/ProductImage';
import QuantitySelector from '../../common/QuantitySelector/QuantitySelector';
import { useCart } from '../../../context/CartContext';
import { formatPrice } from '../../../utils/formatPrice';
import './CartItem.css';

function CartItem({ item }) {
  const { updateQuantity, removeFromCart } = useCart();

  // Line total = price of one unit × how many units
  const lineTotal = item.price * item.quantity;

  return (
    <li className="cart-item">
      <Link to={`/products/${item.id}`} className="cart-item__image">
        <ProductImage src={item.imageUrl} alt={item.name} category={item.category} />
      </Link>

      <div className="cart-item__info">
        <span className="cart-item__brand">{item.brand}</span>
        <Link to={`/products/${item.id}`} className="cart-item__name">
          {item.name}
        </Link>
        <span className="cart-item__unit">{formatPrice(item.price)} each</span>

        <div className="cart-item__controls">
          <QuantitySelector
            size="sm"
            value={item.quantity}
            max={item.stock}
            // When the user clicks + or −, save the new quantity in the cart
            onChange={(newQuantity) => updateQuantity(item.id, newQuantity)}
          />
          <button
            type="button"
            className="cart-item__remove"
            onClick={() => removeFromCart(item.id)}
            aria-label={`Remove ${item.name} from cart`}
          >
            <FiTrash2 /> <span>Remove</span>
          </button>
        </div>

        {/* Friendly warning when the user has reached the stock limit */}
        {item.quantity >= item.stock && (
          <span className="cart-item__limit">Only {item.stock} in stock</span>
        )}
      </div>

      <strong className="cart-item__total">{formatPrice(lineTotal)}</strong>
    </li>
  );
}

export default CartItem;
