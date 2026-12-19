
import { Link } from 'react-router-dom';
import { FiArrowUpRight } from 'react-icons/fi';
import { getCategoryIcon } from '../../../utils/categoryIcons';

import './CategoryGrid.css';

function CategoryGrid({ categories, loading }) {
  if (loading) {
    return (
      <div
        className="category-grid category-grid--loading"
        aria-busy="true"
        aria-label="Loading categories"
      />
    );
  }

  return (
    <div className="category-grid">
      {categories.map(category => {
        const Icon = getCategoryIcon(category.slug);

        return (
          <Link
            key={category.id}
            to={`/products?category=${category.slug}`}
            className={`category-tile category-tile--${category.slug}`}
          >
            <span
              className="category-tile__arrow"
              aria-hidden="true"
            >
              <FiArrowUpRight />
            </span>

            <span
              className="category-tile__icon"
              aria-hidden="true"
            >
              <Icon />
            </span>

            <span className="category-tile__name">
              {category.name}
            </span>

            <span className="category-tile__count">
              {category.productCount}{' '}
              {category.productCount === 1
                ? 'product'
                : 'products'}
            </span>

            <span className="category-tile__explore">
              Explore collection
            </span>
          </Link>
        );
      })}
    </div>
  );
}

export default CategoryGrid;
