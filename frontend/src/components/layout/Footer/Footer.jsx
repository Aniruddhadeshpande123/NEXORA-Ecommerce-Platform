// Footer.jsx – the dark footer at the bottom of every page.
import { Link } from 'react-router-dom';
import Logo from '../../common/Logo/Logo';
import './Footer.css';

function Footer() {
  // new Date().getFullYear() keeps the copyright year up to date automatically.
  const year = new Date().getFullYear();

  return (
    <footer className="footer">
      <div className="container footer__grid">
        <div className="footer__brand">
          <Logo light />
          <p>
            Premium technology and lifestyle products, delivered across India with secure checkout
            and easy returns.
          </p>
        </div>

        <div>
          <h4>Shop</h4>
          <Link to="/products">All products</Link>
          <Link to="/products?category=smartphones">Smartphones</Link>
          <Link to="/products?category=laptops">Laptops</Link>
          <Link to="/products?category=audio">Audio</Link>
        </div>

        <div>
          <h4>Account</h4>
          <Link to="/login">Login</Link>
          <Link to="/register">Create account</Link>
          <Link to="/cart">Your cart</Link>
        </div>

        <div>
          <h4>Company</h4>
          <Link to="/admin">Admin dashboard</Link>
          <span>Support: help@nexora.dev</span>
        </div>
      </div>

      <div className="container footer__bottom">
        <span>© {year} NEXORA. All rights reserved.</span>
        <span>Built with React and Spring Boot</span>
      </div>
    </footer>
  );
}

export default Footer;
