// CategoryGrid.jsx – a row of clickable category tiles.
// Clicking a tile opens the shop filtered by that category,
// e.g. /products?category=laptops
import { Link } from 'react-router-dom';
import { getCategoryIcon } from '../../../utils/categoryIcons';
import './CategoryGrid.css';

function CategoryGrid({ categories, loading }) {
  if (loading) {
    return <div className="category-grid category-grid--loading" aria-busy="true" />;
  }

  return (
    <div className="category-grid">
      {categories.map((category) => {
        // Components must start with a capital letter, so we store the icon in "Icon".
        const Icon = getCategoryIcon(category.slug);
        return (
          <Link key={category.id} to={`/products?category=${category.slug}`} className="category-tile">
            <span className="category-tile__icon">
              <Icon />
            </span>
            <span className="category-tile__name">{category.name}</span>
            <span className="category-tile__count">
              {category.productCount} {category.productCount === 1 ? 'product' : 'products'}
            </span>
          </Link>
        );
      })}
    </div>
  );
}

export default CategoryGrid;
