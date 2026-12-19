
import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { FiSearch, FiX, FiArrowRight } from 'react-icons/fi';

import './SearchBar.css';

function SearchBar({ className = '' }) {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const [term, setTerm] = useState(
    searchParams.get('search') || ''
  );

  useEffect(() => {
    setTerm(searchParams.get('search') || '');
  }, [searchParams]);

  function handleSubmit(event) {
    event.preventDefault();

    const trimmed = term.trim();

    navigate(
      trimmed
        ? `/products?search=${encodeURIComponent(trimmed)}`
        : '/products'
    );
  }

  return (
    <form
      className={`search ${className}`}
      onSubmit={handleSubmit}
      role="search"
    >
      <FiSearch
        className="search__icon"
        aria-hidden="true"
      />

      <input
        type="search"
        className="search__input"
        placeholder="Discover your next upgrade..."
        value={term}
        onChange={(event) => setTerm(event.target.value)}
        aria-label="Search products"
      />

      {term && (
        <button
          type="button"
          className="search__clear"
          onClick={() => setTerm('')}
          aria-label="Clear search"
        >
          <FiX aria-hidden="true" />
        </button>
      )}

      <button
        type="submit"
        className="search__button"
      >
        <span>Search</span>
        <FiArrowRight aria-hidden="true" />
      </button>

    </form>
  );
}

export default SearchBar;
