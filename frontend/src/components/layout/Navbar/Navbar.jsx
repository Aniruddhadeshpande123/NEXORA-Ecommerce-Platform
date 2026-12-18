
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
  const [scrolled, setScrolled] = useState(false);

  const location = useLocation();

  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname, location.search]);

  useEffect(() => {
    const handleScroll = () => {
      setScrolled(window.scrollY > 20);
    };

    handleScroll();

    window.addEventListener('scroll', handleScroll, {
      passive: true,
    });

    return () => {
      window.removeEventListener('scroll', handleScroll);
    };
  }, []);

  useEffect(() => {
    const handleKeyDown = (event) => {
      if (event.key === 'Escape') {
        setMenuOpen(false);
      }
    };

    window.addEventListener('keydown', handleKeyDown);

    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, []);

  const linkClass = ({ isActive }) =>
    `navbar__link ${isActive ? 'is-active' : ''}`;

  return (
    <header
      className={`navbar ${scrolled ? 'navbar--scrolled' : ''}`}
    >
      <div className="container navbar__inner">

        <Logo light />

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

          <div className="navbar__account">
            <UserMenu />
          </div>

          <Link
            to="/cart"
            className="navbar__cart"
            aria-label={`Cart, ${itemCount} items`}
          >
            <FiShoppingBag aria-hidden="true" />

            {itemCount > 0 && (
              <span
                key={itemCount}
                className="navbar__badge"
              >
                {itemCount}
              </span>
            )}
          </Link>

          <button
            type="button"
            className="navbar__toggle"
            onClick={() => setMenuOpen((open) => !open)}
            aria-expanded={menuOpen}
            aria-controls="nexora-mobile-menu"
            aria-label={menuOpen ? 'Close menu' : 'Open menu'}
          >
            {menuOpen ? <FiX /> : <FiMenu />}
          </button>

        </div>
      </div>

      <div className="container navbar__mobile-search">
        <SearchBar />
      </div>

      <div
        id="nexora-mobile-menu"
        className="navbar__drawer"
        hidden={!menuOpen}
      >
        {menuOpen && (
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
                onClick={() => setMenuOpen(false)}
              >
                {link.label}
              </NavLink>
            ))}

            <div className="navbar__drawer-actions">
              <UserMenu />
            </div>
          </nav>
        )}
      </div>

      <div className="navbar__aurora" aria-hidden="true" />

    </header>
  );
}

export default Navbar;
