
import { useId } from 'react';
import { Link } from 'react-router-dom';
import './Logo.css';

function Logo({ light = false }) {
  const gradientId = useId();

  return (
    <Link
      to="/"
      className={`logo ${light ? 'logo--light' : ''}`}
      aria-label="NEXORA home"
    >
      <span className="logo__mark" aria-hidden="true">
        <svg
          viewBox="0 0 48 48"
          className="logo__symbol"
          fill="none"
          focusable="false"
        >
          <defs>
            <linearGradient
              id={gradientId}
              x1="0%"
              y1="100%"
              x2="100%"
              y2="0%"
            >
              <stop offset="0%" stopColor="#00e5c3" />
              <stop offset="50%" stopColor="#48b8e8" />
              <stop offset="100%" stopColor="#9b6dff" />
            </linearGradient>
          </defs>

          <path
            d="M12 35 V13 L36 35 V13"
            stroke={`url(#${gradientId})`}
            strokeWidth="5.5"
            strokeLinejoin="bevel"
            strokeLinecap="square"
          />

          <path
            d="M7 19 L13 7 M35 41 L41 29"
            stroke="#00e5c3"
            strokeWidth="1.5"
            opacity="0.7"
          />
        </svg>
      </span>

      <span className="logo__wordmark">
        <span className="logo__text">
          NEXORA<span className="logo__dot">.</span>
        </span>

        <span className="logo__tagline">
          ENGINEERED FOR TOMORROW
        </span>
      </span>
    </Link>
  );
}

export default Logo;
