
import { Link } from 'react-router-dom';
import './Logo.css';

function Logo({ light = false }) {
  return (
    <Link
      to="/"
      className={`logo ${light ? 'logo--light' : ''}`}
      aria-label="NEXORA home"
    >
      <span className="logo__mark" aria-hidden="true">
        <span>N</span>
      </span>

      <span className="logo__text">
        NEXORA
      </span>
    </Link>
  );
}

export default Logo;
