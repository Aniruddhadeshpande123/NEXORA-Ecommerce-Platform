// NotFoundPage.jsx – shown when the URL does not match any route (404).
import { Link } from 'react-router-dom';
import { FiCompass } from 'react-icons/fi';
import './NotFoundPage.css';

function NotFoundPage() {
  return (
    <div className="container status-page">
      <span className="status-page__icon">
        <FiCompass />
      </span>
      <h1>Page not found</h1>
      <p>The page you are looking for does not exist or has moved.</p>
      <Link to="/" className="btn btn-primary">
        Back to home
      </Link>
    </div>
  );
}

export default NotFoundPage;
