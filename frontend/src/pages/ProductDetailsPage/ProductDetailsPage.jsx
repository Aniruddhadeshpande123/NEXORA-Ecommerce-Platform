// ProductDetailsPage.jsx – the page for ONE product, e.g. /products/3
//
// How it works:
//   1. useParams() reads the ":id" part of the URL  -> "3"
//   2. useEffect calls getProductById(3)            -> GET /api/products/3
//   3. While waiting we show a loading skeleton; if the product doesn't
//      exist (404) we show a "not found" message.
//   4. We also load "related products" from the same category.
import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { FiShoppingBag, FiTruck, FiShield, FiRefreshCw, FiChevronRight, FiCheck } from 'react-icons/fi';
import ProductImage from '../../components/common/ProductImage/ProductImage';
import RatingStars from '../../components/common/RatingStars/RatingStars';
import QuantitySelector from '../../components/common/QuantitySelector/QuantitySelector';
import ProductGrid from '../../components/product/ProductGrid/ProductGrid';
import { getProductById, getProducts } from '../../api/productService';
import { useCart } from '../../context/CartContext';
import { formatPrice } from '../../utils/formatPrice';
import './ProductDetailsPage.css';

function ProductDetailsPage() {
  const { id } = useParams(); // the {id} from the URL, as text
  const navigate = useNavigate(); // lets us change page from code
  const { addToCart, items } = useCart();

  const [product, setProduct] = useState(null);
  const [related, setRelated] = useState([]);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [notFound, setNotFound] = useState(false);
  const [added, setAdded] = useState(false);

  // Runs every time the id in the URL changes (e.g. clicking a related product).
  useEffect(() => {
    let ignore = false;
    setLoading(true);
    setNotFound(false);
    setQuantity(1);

    async function load() {
      try {
        const data = await getProductById(id);
        if (ignore) return;
        setProduct(data);

        // Related = same category, without the current product, max 4.
        const sameCategory = await getProducts({ category: data.category });
        if (!ignore) {
          setRelated(sameCategory.filter((p) => p.id !== data.id).slice(0, 4));
        }
      } catch (error) {
        if (!ignore) setNotFound(true); // 404 or network problem
      } finally {
        if (!ignore) setLoading(false);
      }
    }

    load();
    return () => {
      ignore = true;
    };
  }, [id]);

  // Hide the "Added" message after 2 seconds.
  useEffect(() => {
    if (!added) return undefined;
    const timer = setTimeout(() => setAdded(false), 2000);
    return () => clearTimeout(timer);
  }, [added]);

  // ---------- Loading state ----------
  if (loading) {
    return (
      <div className="container details">
        <div className="details__grid">
          <div className="details__skeleton details__skeleton--image" />
          <div>
            <div className="details__skeleton details__skeleton--line" />
            <div className="details__skeleton details__skeleton--title" />
            <div className="details__skeleton details__skeleton--line" />
          </div>
        </div>
      </div>
    );
  }

  // ---------- Not found state ----------
  if (notFound || !product) {
    return (
      <div className="container details details__missing">
        <h1>Product not found</h1>
        <p>This product doesn’t exist or may have been removed.</p>
        <Link to="/products" className="btn btn-primary">
          Back to shop
        </Link>
      </div>
    );
  }

  // ---------- Normal page ----------
  // How many of this product are already in the cart? The user can't add
  // more than what's left in stock.
  const inCart = items.find((item) => item.id === product.id)?.quantity || 0;
  const canAdd = Math.max(0, product.stock - inCart);
  const outOfStock = product.stock <= 0;

  const discount = product.originalPrice
    ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
    : 0;

  function handleAddToCart() {
    addToCart(product, quantity);
    setAdded(true);
    setQuantity(1);
  }

  function handleBuyNow() {
    if (canAdd > 0) addToCart(product, quantity);
    navigate('/cart'); // go straight to the cart page
  }

  // Stock message: different text depending on how many are left.
  let stockText = 'In stock';
  let stockClass = 'is-ok';
  if (outOfStock) {
    stockText = 'Out of stock';
    stockClass = 'is-out';
  } else if (product.stock <= 5) {
    stockText = `Only ${product.stock} left. Order soon`;
    stockClass = 'is-low';
  }

  return (
    <div className="container details">
      {/* Breadcrumb: shows where you are and lets you go back */}
      <nav className="details__crumbs" aria-label="Breadcrumb">
        <Link to="/">Home</Link>
        <FiChevronRight />
        <Link to="/products">Shop</Link>
        <FiChevronRight />
        <Link to={`/products?category=${product.category}`} className="details__crumb-cat">
          {product.category.replace('-', ' ')}
        </Link>
        <FiChevronRight />
        <span>{product.name}</span>
      </nav>

      <div className="details__grid">
        <div className="details__media">
          <ProductImage src={product.imageUrl} alt={product.name} category={product.category} size="lg" />
          {product.badge && <span className="details__badge">{product.badge}</span>}
        </div>

        <div className="details__info">
          <span className="details__brand">{product.brand}</span>
          <h1 className="details__name">{product.name}</h1>
          <RatingStars rating={product.rating} reviewCount={product.reviewCount} />

          <div className="details__price">
            <strong>{formatPrice(product.price)}</strong>
            {discount > 0 && (
              <>
                <s>{formatPrice(product.originalPrice)}</s>
                <span className="details__save">Save {discount}%</span>
              </>
            )}
          </div>
          <p className="details__tax">Inclusive of all taxes</p>

          <p className="details__description">{product.description}</p>

          <p className={`details__stock ${stockClass}`}>
            <span className="details__dot" /> {stockText}
          </p>

          <div className="details__buy">
            <QuantitySelector
              value={quantity}
              onChange={setQuantity}
              max={Math.max(1, canAdd)}
            />
            <button
              type="button"
              className={`btn btn-dark details__add ${added ? 'is-added' : ''}`}
              onClick={handleAddToCart}
              disabled={outOfStock || canAdd === 0}
            >
              {added ? <FiCheck /> : <FiShoppingBag />}
              {added ? 'Added to cart' : 'Add to cart'}
            </button>
            <button
              type="button"
              className="btn btn-primary details__now"
              onClick={handleBuyNow}
              disabled={outOfStock}
            >
              Buy now
            </button>
          </div>

          {inCart > 0 && (
            <p className="details__incart">
              You have {inCart} in your cart. <Link to="/cart">View cart</Link>
            </p>
          )}

          <ul className="details__perks">
            <li>
              <FiTruck /> Free delivery on orders above ₹999
            </li>
            <li>
              <FiRefreshCw /> 7-day easy returns
            </li>
            <li>
              <FiShield /> 1-year brand warranty
            </li>
          </ul>
        </div>
      </div>

      {related.length > 0 && (
        <section className="details__related">
          <h2 className="section-title">You may also like</h2>
          <ProductGrid products={related} />
        </section>
      )}
    </div>
  );
}

export default ProductDetailsPage;
