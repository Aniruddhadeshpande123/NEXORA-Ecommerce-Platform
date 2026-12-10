
// Navbar.jsx – the top navigation bar shown on every page.

import { useEffect, useState } from 'react';
import { Link, NavLink, useLocation } from 'react-router-dom';
import { FiShoppingBag, FiMenu, FiX } from 'react-icons/fi';
import Logo from '../../common/Logo/Logo';
import SearchBar from '../../common/SearchBar/SearchBar';
import { useCart } from '../../../context/CartContext';
import UserMenu from '../UserMenu';
import './Navbar.css';

const NAV_LINKS = [
  { to: '/', label: 'Home', end: true },
  { to: '/products', label: 'Shop' },
];

function Navbar() {
  const { itemCount } = useCart();
  const [menuOpen, setMenuOpen] = useState(false);
  const location = useLocation();

  // Close the mobile menu when the user navigates.
  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname, location.search]);

  // Highlight the currently active page.
  const linkClass = ({ isActive }) =>
    `navbar__link ${isActive ? 'is-active' : ''}`;

  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <Logo />

        <nav className="navbar__links" aria-label="Main">
          {NAV_LINKS.map((link) => (
            <NavLink
              key={link.to}
              to={link.to}
              end={link.end}
              className={linkClass}
            >
              {link.label}
            </NavLink>
          ))}
        </nav>

        <SearchBar className="navbar__search" />

        <div className="navbar__actions">

          {/* Authentication menu */}
          <UserMenu />

          {/* Shopping cart */}
          <Link
            to="/cart"
            className="navbar__cart"
            aria-label={`Cart, ${itemCount} items`}
          >
            <FiShoppingBag />

            {itemCount > 0 && (
              <span className="navbar__badge">
                {itemCount}
              </span>
            )}
          </Link>

          {/* Mobile menu toggle */}
          <button
            type="button"
            className="navbar__toggle"
            onClick={() => setMenuOpen((open) => !open)}
            aria-expanded={menuOpen}
            aria-label={menuOpen ? 'Close menu' : 'Open menu'}
          >
            {menuOpen ? <FiX /> : <FiMenu />}
          </button>

        </div>
      </div>

      {/* Mobile search bar */}
      <div className="container navbar__mobile-search">
        <SearchBar />
      </div>

      {/* Mobile navigation menu */}
      {menuOpen && (
        <div className="navbar__drawer">
          <nav
            className="container navbar__drawer-inner"
            aria-label="Mobile"
          >
            {NAV_LINKS.map((link) => (
              <NavLink
                key={link.to}
                to={link.to}
                end={link.end}
                className={linkClass}
              >
                {link.label}
              </NavLink>
            ))}

            <div className="navbar__drawer-actions">
              <UserMenu />
            </div>

          </nav>
        </div>
      )}
    </header>
  );
}

export default Navbar;
