// ProductCard.jsx – one product tile: image, brand, name, rating, price
// and an "Add to cart" button. It receives the product through "props"
// (inputs passed from the parent component, like function arguments).
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { FiShoppingBag, FiCheck } from 'react-icons/fi';
import ProductImage from '../../common/ProductImage/ProductImage';
import RatingStars from '../../common/RatingStars/RatingStars';
import { useCart } from '../../../context/CartContext';
import { formatPrice } from '../../../utils/formatPrice';
import './ProductCard.css';

function ProductCard({ product }) {
  const { addToCart } = useCart();
  // "justAdded" shows a short "Added" confirmation after clicking the button.
  const [justAdded, setJustAdded] = useState(false);

  // After 1.5 seconds, switch the button back to normal.
  // The cleanup function cancels the timer if the card disappears first.
  useEffect(() => {
    if (!justAdded) return undefined;
    const timer = setTimeout(() => setJustAdded(false), 1500);
    return () => clearTimeout(timer);
  }, [justAdded]);

  const outOfStock = product.stock <= 0;
  const discount = product.originalPrice
    ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
    : 0;

  function handleAdd() {
    addToCart(product, 1);
    setJustAdded(true);
  }

  return (
    <article className="product-card">
      <Link to={`/products/${product.id}`} className="product-card__media">
        <ProductImage src={product.imageUrl} alt={product.name} category={product.category} />
        {product.badge && <span className="product-card__badge">{product.badge}</span>}
      </Link>

      <div className="product-card__body">
        <span className="product-card__brand">{product.brand}</span>
        <Link to={`/products/${product.id}`} className="product-card__name">
          {product.name}
        </Link>
        <RatingStars rating={product.rating} reviewCount={product.reviewCount} />

        <div className="product-card__footer">
          <div className="product-card__price">
            <strong>{formatPrice(product.price)}</strong>
            {discount > 0 && (
              <span className="product-card__old">
                <s>{formatPrice(product.originalPrice)}</s>
                <em>{discount}% off</em>
              </span>
            )}
          </div>

          <button
            type="button"
            className={`product-card__add ${justAdded ? 'is-added' : ''}`}
            onClick={handleAdd}
            disabled={outOfStock}
            aria-label={`Add ${product.name} to cart`}
          >
            {justAdded ? <FiCheck /> : <FiShoppingBag />}
            <span>{outOfStock ? 'Sold out' : justAdded ? 'Added' : 'Add to cart'}</span>
          </button>
        </div>
      </div>
    </article>
  );
}

export default ProductCard;
