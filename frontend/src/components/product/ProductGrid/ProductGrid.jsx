// ProductGrid.jsx – lays out a list of ProductCards in a responsive grid.
// It also handles the two "special" states every list needs:
//   loading – show grey skeleton cards while data is on its way
//   empty   – show a friendly message when there are no results
import ProductCard from '../ProductCard/ProductCard';
import './ProductGrid.css';

function ProductGrid({ products, loading = false, skeletonCount = 8, emptyMessage = 'No products found.' }) {
  if (loading) {
    return (
      <div className="product-grid" aria-busy="true">
        {/* Array.from creates [0, 1, 2, ...] so we can draw N skeletons */}
        {Array.from({ length: skeletonCount }).map((_, i) => (
          <div key={i} className="product-skeleton">
            <div className="product-skeleton__image" />
            <div className="product-skeleton__line" />
            <div className="product-skeleton__line product-skeleton__line--short" />
          </div>
        ))}
      </div>
    );
  }

  if (!products.length) {
    return <p className="product-grid__empty">{emptyMessage}</p>;
  }

  return (
    <div className="product-grid">
      {/* .map() turns each product object into a <ProductCard>.
          "key" helps React track each item efficiently — always use a unique id. */}
      {products.map((product) => (
        <ProductCard key={product.id} product={product} />
      ))}
    </div>
  );
}

export default ProductGrid;
