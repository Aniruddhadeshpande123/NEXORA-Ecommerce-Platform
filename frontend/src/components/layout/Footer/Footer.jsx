
import { Link } from 'react-router-dom';

import {
  FiTruck,
  FiShield,
  FiPackage,
  FiArrowUpRight,
  FiCreditCard
} from 'react-icons/fi';

import Logo from '../../common/Logo/Logo';

import './Footer.css';

function Footer() {
  const year = new Date().getFullYear();

  return (
    <footer className="footer">

      {/* Shopping benefits */}

      <div className="container footer__benefits">

        <div className="footer__benefit">
          <span className="footer__benefit-icon">
            <FiTruck />
          </span>

          <div>
            <strong>Free delivery</strong>
            <p>On orders of ₹999 or more</p>
          </div>
        </div>

        <div className="footer__benefit">
          <span className="footer__benefit-icon">
            <FiShield />
          </span>

          <div>
            <strong>Protected accounts</strong>
            <p>Secure authentication</p>
          </div>
        </div>

        <div className="footer__benefit">
          <span className="footer__benefit-icon">
            <FiPackage />
          </span>

          <div>
            <strong>Order tracking</strong>
            <p>Track your purchases</p>
          </div>
        </div>

      </div>

      {/* Main footer navigation */}

      <div className="container footer__grid">

        <div className="footer__brand">

          <Logo />

          <p>
            Exceptional technology. Thoughtfully selected
            for your everyday life.
          </p>

          <span className="footer__tagline">
            Technology. Beautifully refined.
          </span>

          <Link
            to="/products"
            className="footer__discover"
          >
            Discover our collection
            <FiArrowUpRight />
          </Link>

        </div>

        <div className="footer__column">

          <h4>Explore</h4>

          <Link to="/products">
            All products
          </Link>

          <Link to="/products?category=smartphones">
            Smartphones
          </Link>

          <Link to="/products?category=laptops">
            Laptops
          </Link>

          <Link to="/products?category=audio">
            Audio
          </Link>

          <Link to="/products?category=wearables">
            Wearables
          </Link>

          <Link to="/products?category=cameras">
            Cameras
          </Link>

          <Link to="/products?category=home-living">
            Home & Living
          </Link>

        </div>

        <div className="footer__column">

          <h4>Your account</h4>

          <Link to="/login">
            Login
          </Link>

          <Link to="/register">
            Create account
          </Link>

          <Link to="/cart">
            Shopping bag
          </Link>

          <Link to="/my-orders">
            My orders
          </Link>

        </div>

        <div className="footer__column">

          <h4>Payment options</h4>

          <div className="footer__payment">

            <span className="footer__payment-icon">
              <FiPackage />
            </span>

            <span>Cash on delivery</span>

          </div>

          <div className="footer__payment">

            <span className="footer__payment-icon">
              <FiCreditCard />
            </span>

            <span>Online payments</span>

          </div>

          <span className="footer__test-mode">
            Online payments: Test mode
          </span>

        </div>

      </div>

      {/* Copyright section */}

      <div className="container footer__bottom">

        <span>
          {'\u00A9'} {year} NEXORA.
          All rights reserved.
        </span>

        <span>
          Built with React &amp; Spring Boot
        </span>

      </div>

    </footer>
  );
}

export default Footer;
