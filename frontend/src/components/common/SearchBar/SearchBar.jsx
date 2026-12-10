// SearchBar.jsx – a search box that sends the user to the products page
// with their search term in the URL, e.g. /products?search=headphones
//
// Keeping the search term in the URL (instead of only in state) means the
// results page can be refreshed, bookmarked or shared and still work.
import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { FiSearch } from 'react-icons/fi';
import './SearchBar.css';

function SearchBar({ className = '' }) {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  // "Controlled input": React state holds the text, and the input shows it.
  const [term, setTerm] = useState(searchParams.get('search') || '');

  // If the URL changes (for example the user clicks a category link),
  // update the text in the box to match.
  useEffect(() => {
    setTerm(searchParams.get('search') || '');
  }, [searchParams]);

  function handleSubmit(event) {
    event.preventDefault(); // stop the browser from reloading the page
    const trimmed = term.trim();
    navigate(trimmed ? `/products?search=${encodeURIComponent(trimmed)}` : '/products');
  }

  return (
    <form className={`search ${className}`} onSubmit={handleSubmit} role="search">
      <FiSearch className="search__icon" aria-hidden="true" />
      <input
        type="search"
        className="search__input"
        placeholder="Search phones, laptops, audio…"
        value={term}
        onChange={(e) => setTerm(e.target.value)}
        aria-label="Search products"
      />
      <button type="submit" className="search__button">
        Search
      </button>
    </form>
  );
}

export default SearchBar;
