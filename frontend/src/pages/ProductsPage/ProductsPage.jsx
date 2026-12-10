// ProductsPage.jsx – the shop page: browse, search, filter by category and sort.
//
// The search term and category are stored in the URL query string:
//   /products?search=phone&category=smartphones
// useSearchParams() reads and updates them. Whenever they change,
// useEffect fetches the matching products again.
import { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { FiX } from 'react-icons/fi';
import ProductGrid from '../../components/product/ProductGrid/ProductGrid';
import { getCategories, getProducts } from '../../api/productService';
import './ProductsPage.css';

const SORT_OPTIONS = [
  { value: 'featured', label: 'Featured' },
  { value: 'price-asc', label: 'Price: low to high' },
  { value: 'price-desc', label: 'Price: high to low' },
  { value: 'rating', label: 'Top rated' },
];

function ProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const search = searchParams.get('search') || '';
  const category = searchParams.get('category') || '';

  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [sort, setSort] = useState('featured');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Load the category list once.
  useEffect(() => {
    getCategories().then(setCategories).catch(() => setCategories([]));
  }, []);

  // Load products every time the search term or category changes.
  useEffect(() => {
    let ignore = false;
    setLoading(true);
    setError('');

    getProducts({ search, category })
      .then((data) => {
        if (!ignore) setProducts(data);
      })
      .catch(() => {
        if (!ignore) setError('We could not load products. Please try again later.');
      })
      .finally(() => {
        if (!ignore) setLoading(false);
      });

    return () => {
      ignore = true;
    };
  }, [search, category]); // <- the "dependency array": re-run when these change

  // Sorting happens in the browser. useMemo avoids re-sorting on every render.
  const sortedProducts = useMemo(() => {
    const list = [...products]; // copy first: never sort the original state array
    if (sort === 'price-asc') list.sort((a, b) => a.price - b.price);
    if (sort === 'price-desc') list.sort((a, b) => b.price - a.price);
    if (sort === 'rating') list.sort((a, b) => b.rating - a.rating);
    return list;
  }, [products, sort]);

  // Change one URL parameter while keeping the others.
  function updateParam(key, value) {
    const next = new URLSearchParams(searchParams);
    if (value) next.set(key, value);
    else next.delete(key);
    setSearchParams(next);
  }

  const activeCategory = categories.find((c) => c.slug === category);
  const title = search
    ? `Results for “${search}”`
    : activeCategory
      ? activeCategory.name
      : 'All products';

  return (
    <div className="container shop">
      <header className="shop__header">
        <div>
          <span className="eyebrow">Shop</span>
          <h1 className="shop__title">{title}</h1>
          <p className="shop__count">
            {loading ? 'Loading…' : `${sortedProducts.length} product${sortedProducts.length === 1 ? '' : 's'}`}
          </p>
        </div>

        <label className="shop__sort">
          <span>Sort by</span>
          <select value={sort} onChange={(e) => setSort(e.target.value)}>
            {SORT_OPTIONS.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </label>
      </header>

      {/* Category filter "chips" */}
      <div className="shop__filters" role="group" aria-label="Filter by category">
        <button
          type="button"
          className={`chip ${!category ? 'is-active' : ''}`}
          onClick={() => updateParam('category', '')}
        >
          All
        </button>
        {categories.map((c) => (
          <button
            key={c.id}
            type="button"
            className={`chip ${category === c.slug ? 'is-active' : ''}`}
            onClick={() => updateParam('category', c.slug)}
          >
            {c.name}
          </button>
        ))}
      </div>

      {search && (
        <button type="button" className="shop__clear" onClick={() => updateParam('search', '')}>
          <FiX /> Clear search “{search}”
        </button>
      )}

      {error ? (
        <p className="shop__error">{error}</p>
      ) : (
        <ProductGrid
          products={sortedProducts}
          loading={loading}
          emptyMessage="No products match your search. Try a different word or category."
        />
      )}
    </div>
  );
}

export default ProductsPage;
