import { useState } from 'react';
import { Link } from 'react-router-dom';

import {
  FiArrowRight,
  FiTruck,
  FiShield,
  FiPackage,
  FiSmartphone,
  FiHeadphones,
  FiWatch,
} from 'react-icons/fi';

import './HeroSection.css';

const SHOWCASE = [
  {
    name: 'iPhone 16 Pro Max',
    brand: 'APPLE',
    category: 'smartphones',
    image: '/images/products/smartphones/iphone-16-pro-max.avif',
    description: 'Precision meets performance.',
    icon: FiSmartphone,
  },
  {
    name: 'Sony WH-1000XM5',
    brand: 'SONY',
    category: 'audio',
    image: '/images/products/audio/sony-wh-1000xm5.jpg',
    description: 'Experience exceptional sound.',
    icon: FiHeadphones,
  },
  {
    name: 'Apple Watch Ultra 2',
    brand: 'APPLE',
    category: 'wearables',
    image: '/images/products/wearables/apple-watch-ultra-2.jpg',
    description: 'Engineered for every adventure.',
    icon: FiWatch,
  },
];

const PERKS = [
  {
    icon: FiTruck,
    title: 'Free delivery',
    description: 'On orders above ₹999',
  },
  {
    icon: FiShield,
    title: 'Protected accounts',
    description: 'Secure authentication',
  },
  {
    icon: FiPackage,
    title: 'Order tracking',
    description: 'Track your purchases',
  },
];

function HeroSection() {
  const [active, setActive] = useState(0);
  const [imageFailed, setImageFailed] = useState(false);

  const product = SHOWCASE[active];
  const ProductIcon = product.icon;

  function selectProduct(index) {
    if (index !== active) {
      setImageFailed(false);
      setActive(index);
    }
  }

  return (
    <section className="hero">
      <div className="container">

       <div
  className={`hero__banner hero__banner--${product.category}`}
>

          <div className="hero__content">

            <span className="hero__eyebrow">
              THE NEXORA COLLECTION
            </span>

            <h1 className="hero__title">
              Technology.
              <span>Beautifully refined.</span>
            </h1>

            <p className="hero__description">
              Discover exceptional technology,
              timeless design and premium products
              crafted for your everyday life.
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
                to={`/products?category=${product.category}`}
                className="hero__secondary"
              >
                Discover More
              </Link>

            </div>

            <div className="hero__stats">

              <div>
                <strong>36+</strong>
                <span>Products</span>
              </div>

              <div>
                <strong>6</strong>
                <span>Categories</span>
              </div>

              <div>
                <strong>COD + Online</strong>
                <span>Payment options</span>
              </div>

            </div>

          </div>

          <div className="hero__showcase">

            <div
              className="hero__product"
              key={product.name}
            >
              <span className="hero__brand">
                {product.brand}
              </span>

             <div className="hero__image-stage">

  <span className="hero__live-label">
    <span className="hero__live-dot" />
    Featured collection
  </span>

                {imageFailed ? (
                  <ProductIcon
                    className="hero__image-fallback"
                    aria-hidden="true"
                  />
                ) : (
                  <img
                    src={product.image}
                    alt={product.name}
                    className="hero__product-image"
                    onError={() => setImageFailed(true)}
                    fetchPriority="high"
                  />
                )}

              </div>

              <div className="hero__product-info">
                <h2>{product.name}</h2>
                <p>{product.description}</p>
              </div>

            </div>

            <div
              className="hero__selectors"
              aria-label="Featured products"
            >
              {SHOWCASE.map((item, index) => {
                const Icon = item.icon;

                return (
                  <button
                    key={item.name}
                    type="button"
                    className={
                      `hero__selector ${
                        active === index
                          ? 'is-active'
                          : ''
                      }`
                    }
                    onClick={() => selectProduct(index)}
                    aria-label={item.name}
                    aria-pressed={active === index}
                    title={item.name}
                  >
                    <Icon />
                  </button>
                );
              })}
            </div>

          </div>

        </div>

        <div className="hero__perks">

          {PERKS.map((perk) => {
            const Icon = perk.icon;

            return (
              <div
                className="hero__perk"
                key={perk.title}
              >
                <span className="hero__perk-icon">
                  <Icon />
                </span>

                <div>
                  <h3>{perk.title}</h3>
                  <p>{perk.description}</p>
                </div>
              </div>
            );
          })}

        </div>

      </div>
    </section>
  );
}

export default HeroSection;