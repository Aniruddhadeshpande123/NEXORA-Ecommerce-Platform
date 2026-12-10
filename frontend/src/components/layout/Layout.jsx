// Layout.jsx – the frame shared by every page: Navbar on top, Footer at the
// bottom, and the current page in between.
import { useEffect } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import Navbar from './Navbar/Navbar';
import Footer from './Footer/Footer';

function Layout() {
  const { pathname } = useLocation();

  // When the page (URL path) changes, scroll back to the top,
  // like a normal website would.
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [pathname]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Navbar />
      {/* <Outlet /> is where React Router places the matching child page */}
      <main style={{ flex: 1 }}>
        <Outlet />
      </main>
      <Footer />
    </div>
  );
}

export default Layout;
