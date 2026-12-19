// HomePage.jsx – the landing page: hero banner, categories and featured products.
// It loads data when the page opens, using useEffect + the product service.
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import HeroSection from '../../components/home/HeroSection/HeroSection';
import CategoryGrid from '../../components/home/CategoryGrid/CategoryGrid';
import ProductGrid from '../../components/product/ProductGrid/ProductGrid';
import { getCategories, getProducts } from '../../api/productService';
import './HomePage.css';

function HomePage() {
  // Three pieces of state: the data, a loading flag and a possible error.
  const [categories, setCategories] = useState([]);
  const [featured, setFeatured] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // useEffect with an empty dependency array [] runs ONCE, when the page first appears.
  useEffect(() => {
    // "ignore" prevents updating state if the user leaves the page before data arrives.
    let ignore = false;

    async function loadData() {
      try {
        // Promise.all runs both requests at the same time, which is faster.
        const [categoryData, productData] = await Promise.all([
          getCategories(),
          getProducts({ featured: true }),
        ]);
        if (!ignore) {
          setCategories(categoryData);
          setFeatured(productData.slice(0, 8));
        }
      } catch (err) {
        if (!ignore) setError('We could not load products. Please try again later.');
      } finally {
        if (!ignore) setLoading(false);
      }
    }

    loadData();
    return () => {
      ignore = true; // cleanup function
    };
  }, []);

  return (
    <>
      <HeroSection />

     <section className="section home__categories">
        <div className="container">
          <div className="section-head">
            <div>
              <span className="eyebrow">Browse</span>
              <h2 className="section-title">Shop by category</h2>
            </div>
            <Link to="/products" className="section-link">
              View all
            </Link>
          </div>
        {error ? (
  <p className="home__error" role="alert">
    We could not load categories. Please try again later.
  </p>
) : (
  <CategoryGrid
    categories={categories}
    loading={loading}
  />
)}
        </div>
      </section>

      <section className="section home__featured">
        <div className="container">
          <div className="section-head">
            <div>
              <span className="eyebrow">Handpicked</span>
              <h2 className="section-title">Featured products</h2>
            </div>
            <Link to="/products" className="section-link">
              Shop all products
            </Link>
          </div>

          {error ? (
            <p className="home__error">{error}</p>
          ) : (
            <ProductGrid products={featured} loading={loading} />
          )}
        </div>
      </section>
    </>
  );
}

export default HomePage;
