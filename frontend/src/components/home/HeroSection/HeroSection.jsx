
import {
  Component,
  lazy,
  Suspense,
  useEffect,
  useState
} from 'react';

import { Link } from 'react-router-dom';

import {
  FiArrowRight,
  FiTruck,
  FiShield,
  FiPackage,
  FiZap,
  FiMousePointer,
  FiSmartphone
} from 'react-icons/fi';

import './HeroSection.css';

// Load the heavy 3D module separately
const AuroraScene = lazy(
  () => import('./scene/AuroraScene')
);

const PERKS = [
  {
    icon: FiTruck,
    title: 'Free delivery',
    text: 'On orders of ₹999 or more'
  },
  {
    icon: FiShield,
    title: 'Protected accounts',
    text: 'Secure customer authentication'
  },
  {
    icon: FiPackage,
    title: 'Order tracking',
    text: 'Track your order status'
  }
];

// Lightweight fallback for unsupported devices
function SceneFallback({ loading = false }) {
  return (
    <div className="hero__fallback">
      <div className="hero__fallback-orbit" />

      <FiSmartphone
        className="hero__fallback-phone"
        aria-hidden="true"
      />

      <span>
        {loading
          ? 'Loading Aurora Experience...'
          : 'The Aurora Experience'}
      </span>
    </div>
  );
}

// Prevent a 3D rendering error from breaking the homepage
class SceneErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { failed: false };
  }

  static getDerivedStateFromError() {
    return { failed: true };
  }

  render() {
    if (this.state.failed) {
      return <SceneFallback />;
    }

    return this.props.children;
  }
}

// Respect the user's reduced-motion preference
function useReducedMotion() {
  const [reduced, setReduced] = useState(() =>
    window.matchMedia(
      '(prefers-reduced-motion: reduce)'
    ).matches
  );

  useEffect(() => {
    const query = window.matchMedia(
      '(prefers-reduced-motion: reduce)'
    );

    const update = (event) => {
      setReduced(event.matches);
    };

    query.addEventListener('change', update);

    return () => {
      query.removeEventListener('change', update);
    };
  }, []);

  return reduced;
}

function HeroSection() {
  const reducedMotion = useReducedMotion();

  return (
    <section className="hero">
      <div className="container">

        <div className="hero__banner">

          {/* Left content section */}
          <div className="hero__content">

            <span className="hero__tag">
              <FiZap />
              THE AURORA EXPERIENCE
            </span>

            <h1 className="hero__title">
              Technology.
              <span>Reimagined.</span>
            </h1>

            <p className="hero__text">
              Discover technology in a whole new
              dimension. Explore premium smartphones,
              laptops, audio, wearables and more.
            </p>

            <div className="hero__actions">

              <Link
                to="/products"
                className="hero__primary"
              >
                Explore Collection
                <FiArrowRight />
              </Link>

              <Link
                to="/products?category=audio"
                className="hero__secondary"
              >
                Discover Audio
              </Link>

            </div>

            <div className="hero__stats">

              <div>
                <strong>36+</strong>
                <small>Products</small>
              </div>

              <div>
                <strong>6</strong>
                <small>Categories</small>
              </div>

              <div>
                <strong>COD + Online</strong>
                <small>Payment options</small>
              </div>

            </div>

          </div>

          {/* Integrated 3D showcase */}
          <div className="hero__visual">

            <div className="hero__scene">

              {reducedMotion ? (
                <SceneFallback />
              ) : (
                <SceneErrorBoundary>
                  <Suspense
                    fallback={
                      <SceneFallback loading />
                    }
                  >
                    <AuroraScene />
                  </Suspense>
                </SceneErrorBoundary>
              )}

            </div>

            <div className="hero__scene-label">
              <span className="hero__status-dot" />
              AURORA SERIES
            </div>

            <div className="hero__scene-caption">
              <small>NEXORA DESIGN LAB</small>
              <strong>Beyond Ordinary.</strong>

              {!reducedMotion && (
                <span className="hero__interaction">
                  <FiMousePointer />
                  Move your pointer to explore
                </span>
              )}
            </div>

            <span className="hero__scene-index">
              01 / EXPERIENCE
            </span>

          </div>

        </div>

        {/* Customer benefits */}
        <ul className="hero__perks">

          {PERKS.map(({ icon: Icon, title, text }) => (
            <li key={title}>

              <span className="hero__perk-icon">
                <Icon aria-hidden="true" />
              </span>

              <div>
                <strong>{title}</strong>
                <span>{text}</span>
              </div>

            </li>
          ))}

        </ul>

      </div>
    </section>
  );
}

export default HeroSection;
