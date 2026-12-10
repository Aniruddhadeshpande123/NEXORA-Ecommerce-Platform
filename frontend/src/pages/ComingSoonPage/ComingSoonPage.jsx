// ComingSoonPage.jsx – a temporary placeholder for pages built in later stages.
// It receives the page title and stage number as props from App.jsx.
// We will replace each route with the real page as we build it.
import { Link } from 'react-router-dom';
import { FiTool } from 'react-icons/fi';
import { useCart } from '../../context/CartContext';
import '../NotFoundPage/NotFoundPage.css';

function ComingSoonPage({ title, stage }) {
  const { itemCount } = useCart();

  return (
    <div className="container status-page">
      <span className="status-page__icon">
        <FiTool />
      </span>
      <h1>{title}</h1>
      <p>
        This page is built in Stage {stage}. Your cart already works: it has{' '}
        <strong>{itemCount}</strong> item{itemCount === 1 ? '' : 's'} saved.
      </p>
      <Link to="/products" className="btn btn-primary">
        Continue shopping
      </Link>
    </div>
  );
}

export default ComingSoonPage;
