
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  FiShoppingBag,
  FiCheck,
  FiArrowUpRight
} from 'react-icons/fi';

import ProductImage from '../../common/ProductImage/ProductImage';
import RatingStars from '../../common/RatingStars/RatingStars';
import { useCart } from '../../../context/CartContext';
import { formatPrice } from '../../../utils/formatPrice';

import './ProductCard.css';

function ProductCard({ product }) {
  const { addToCart, items } = useCart();

  const [justAdded, setJustAdded] = useState(false);
  const timerRef = useRef(null);

  const cartQuantity =
    items.find(item => item.id === product.id)?.quantity ?? 0;

  const outOfStock = product.stock <= 0;

  const stockLimitReached =
    !outOfStock && cartQuantity >= product.stock;

  const discount = product.originalPrice > product.price
    ? Math.round(
        ((product.originalPrice - product.price) /
          product.originalPrice) * 100
      )
    : 0;

  useEffect(() => {
    return () => clearTimeout(timerRef.current);
  }, []);

  function handleAdd() {
    if (outOfStock || stockLimitReached) return;

    addToCart(product, 1);

    setJustAdded(true);

    clearTimeout(timerRef.current);

    timerRef.current = setTimeout(() => {
      setJustAdded(false);
    }, 1800);
  }

  const buttonText = outOfStock
    ? 'Sold out'
    : justAdded
      ? 'Added to cart'
      : stockLimitReached
        ? 'Stock limit reached'
        : 'Add to cart';

  return (
    <article
      className={`product-card product-card--${product.category}`}
    >
      <Link
        to={`/products/${product.id}`}
        className="product-card__media"
      >
        <ProductImage
          src={product.imageUrl}
          alt={product.name}
          category={product.category}
        />

        {product.badge && (
          <span className="product-card__badge">
            {product.badge}
          </span>
        )}

        <span className="product-card__explore">
          <FiArrowUpRight />
        </span>
      </Link>

      <div className="product-card__body">

        <span className="product-card__brand">
          {product.brand}
        </span>

        <Link
          to={`/products/${product.id}`}
          className="product-card__name"
        >
          {product.name}
        </Link>

        <RatingStars
          rating={product.rating}
          reviewCount={product.reviewCount}
        />

        <div className="product-card__footer">

          <div className="product-card__price">

            <strong>
              {formatPrice(product.price)}
            </strong>

            {discount > 0 && (
              <span className="product-card__old">
                <s>
                  {formatPrice(product.originalPrice)}
                </s>

                <em>{discount}% off</em>
              </span>
            )}

          </div>

          <button
            type="button"
            className={`product-card__add ${
              justAdded ? 'is-added' : ''
            }`}
            onClick={handleAdd}
            disabled={outOfStock || stockLimitReached || justAdded}
            aria-label={`${buttonText}: ${product.name}`}
          >
            {justAdded ? <FiCheck /> : <FiShoppingBag />}

            <span>{buttonText}</span>
          </button>

          <span
            className="product-card__announcement"
            role="status"
          >
            {justAdded
              ? `${product.name} added to your cart`
              : ''}
          </span>

        </div>
      </div>
    </article>
  );
}

export default ProductCard;
