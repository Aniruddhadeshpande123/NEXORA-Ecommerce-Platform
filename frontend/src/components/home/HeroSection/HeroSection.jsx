
import { Link } from 'react-router-dom';
import {
  FiArrowRight,
  FiTruck,
  FiShield,
  FiPackage,
  FiZap
} from 'react-icons/fi';

import './HeroSection.css';

const PERKS = [
  {
    icon: FiTruck,
    title: 'Free delivery',
    text: 'On orders of ₹999 or more'
  },
  {
    icon: FiShield,
    title: 'Secure authentication',
    text: 'Protected customer accounts'
  },
  {
    icon: FiPackage,
    title: 'Order tracking',
    text: 'Track your order status'
  }
];

function HeroSection() {
  return (
    <section className="hero">
      <div className="container">

        <div className="hero__banner">

          <div className="hero__content">

            <span className="hero__tag">
              <FiZap /> THE NEXT GENERATION OF SHOPPING
            </span>

            <h1 className="hero__title">
              Technology.
              <br />
              <span>Reimagined.</span>
            </h1>

            <p className="hero__text">
              Experience a new dimension of shopping.
              Discover premium smartphones, laptops,
              audio, wearables and more — all in one place.
            </p>

            <div className="hero__actions">
              <Link
                to="/products"
                className="btn btn-primary"
              >
                Explore Collection <FiArrowRight />
              </Link>

              <Link
                to="/products?category=audio"
                className="btn hero__btn-light"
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
                <strong>COD</strong>
                <small>Payment</small>
              </div>
            </div>

          </div>

          <div
            className="hero__visual"
            aria-hidden="true"
          >
            <div className="hero__orb" />
            <div className="hero__ring hero__ring--one" />
            <div className="hero__ring hero__ring--two" />
            <div className="hero__platform" />

            <div className="hero__showcase">
              <img
                src="/images/products/smartphones/iphone-16-pro-max.avif"
                alt=""
                className="hero__product-image"
              />
            </div>

            <div className="hero__floating hero__floating--audio">
              <img
                src="/images/products/audio/sony-wh-1000xm5.jpg"
                alt=""
              />
            </div>

            <div className="hero__floating hero__floating--watch">
              <img
                src="/images/products/wearables/apple-watch-ultra-2.jpg"
                alt=""
              />
            </div>

            <div className="hero__chip hero__chip--top">
              <FiZap /> Premium Technology
            </div>

            <div className="hero__chip hero__chip--bottom">
              <small>Discover the future</small>
              <strong>iPhone 16 Pro Max</strong>
              <em>Explore the collection</em>
            </div>

          </div>
        </div>

        <ul className="hero__perks">
          {PERKS.map(({ icon: Icon, title, text }) => (
            <li key={title}>
              <span className="hero__perk-icon">
                <Icon />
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
