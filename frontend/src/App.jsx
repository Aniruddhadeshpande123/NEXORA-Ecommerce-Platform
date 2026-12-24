
import { Routes, Route, Link } from "react-router-dom";
import { useAuth } from "./context/AuthContext";

import Layout from "./components/layout/Layout";
import ProtectedRoute from "./components/ProtectedRoute";

import HomePage from "./pages/HomePage/HomePage";
import ProductsPage from "./pages/ProductsPage/ProductsPage";
import ProductDetailsPage from "./pages/ProductDetailsPage/ProductDetailsPage";
import CartPage from "./pages/CartPage/CartPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import NotFoundPage from "./pages/NotFoundPage/NotFoundPage";

import CheckoutPage from "./pages/CheckoutPage";
import OrderSuccessPage from "./pages/OrderSuccessPage";
import MyOrdersPage from "./pages/MyOrdersPage";
import AdminDashboardPage from "./pages/AdminDashboardPage";

function CustomerOnly({ children }) {
  const { user } = useAuth();

  return (
    <ProtectedRoute>
      {user?.role !== "USER" ? (
        <div className="order-container">
          <div className="order-card success-card">
            <h1>Customer Account Required</h1>
            <p>Please use a customer account to shop and place orders.</p>
            <Link className="order-button" to="/admin">
              Admin Dashboard
            </Link>
          </div>
        </div>
      ) : children}
    </ProtectedRoute>
  );
}

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>

        {/* Public pages */}
        <Route path="/" element={<HomePage />} />
        <Route path="/products" element={<ProductsPage />} />
        <Route path="/products/:id" element={<ProductDetailsPage />} />
        <Route path="/cart" element={<CartPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* Customer checkout */}
        <Route
          path="/checkout"
          element={
            <CustomerOnly>
              <CheckoutPage />
            </CustomerOnly>
          }
        />

        {/* Order confirmation */}
        <Route
          path="/order-success/:id"
          element={
            <CustomerOnly>
              <OrderSuccessPage />
            </CustomerOnly>
          }
        />

        {/* Customer orders */}
        <Route
          path="/my-orders"
          element={
            <CustomerOnly>
              <MyOrdersPage />
            </CustomerOnly>
          }
        />

        {/* Admin dashboard */}
        <Route
          path="/admin"
          element={
            <ProtectedRoute adminOnly={true}>
              <AdminDashboardPage />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<NotFoundPage />} />

      </Route>
    </Routes>
  );
}

export default App;
