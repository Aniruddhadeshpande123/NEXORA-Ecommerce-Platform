
import { useEffect, useState } from "react";

import AdminCustomerManager from "./AdminCustomerManager";
import AdminProductManager from "./AdminProductManager";
import AdminPaymentManager from "./AdminPaymentManager";

import { getCustomerCount } from "../api/customerService";
import {
  getAllOrders,
  updateOrderStatus
} from "../api/orderService";
import { getProducts } from "../api/productService";

import "./OrderPages.css";

const nextStatus = {
  CONFIRMED: "PROCESSING",
  PROCESSING: "SHIPPED",
  SHIPPED: "DELIVERED"
};

const paymentLabels = {
  COD: "Cash on Delivery",
  RAZORPAY: "Online Payment"
};

export default function AdminDashboardPage() {

  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [customerCount, setCustomerCount] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [updating, setUpdating] = useState(null);

  async function loadDashboard() {

    setLoading(true);
    setError("");

    try {

      const [orderData, productData, customerData] =
        await Promise.all([
          getAllOrders(),
          getProducts(),
          getCustomerCount()
        ]);

      setOrders(orderData);
      setProducts(productData);
      setCustomerCount(customerData.totalCustomers);

    } catch {

      setError("Unable to load dashboard.");

    } finally {

      setLoading(false);
    }
  }

  useEffect(() => {
    loadDashboard();
  }, []);

  async function changeStatus(id, status) {

    setUpdating(id);
    setError("");

    try {

      const updated = await updateOrderStatus(id, status);

      setOrders(previous =>
        previous.map(order =>
          order.id === id ? updated : order
        )
      );

    } catch (err) {

      setError(
        err.response?.data?.message ||
        "Unable to update order status."
      );

    } finally {

      setUpdating(null);
    }
  }

  const orderValue = orders
    .filter(order =>
      ["CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED"]
        .includes(order.status)
    )
    .reduce(
      (sum, order) => sum + Number(order.totalAmount),
      0
    );

  const pending = orders.filter(
    order => order.status === "PENDING"
  ).length;

  const delivered = orders.filter(
    order => order.status === "DELIVERED"
  ).length;

  const stock = products.reduce(
    (sum, product) => sum + Number(product.stock),
    0
  );

  return (

    <div className="order-container">

      <h1>NEXORA Admin Dashboard</h1>

      <p className="order-muted">
        Manage products, customers, orders and payments.
      </p>

      <button
        className="order-button"
        onClick={loadDashboard}
        disabled={loading}
      >
        {loading ? "Refreshing..." : "Refresh Dashboard"}
      </button>

      {loading && <p>Loading dashboard...</p>}

      {error && (
        <p className="order-error">{error}</p>
      )}

      {/* Dashboard Statistics */}

      <div className="dashboard-grid">

        {[
          ["Total Products", products.length],
          ["Total Customers", customerCount ?? "—"],
          ["Total Orders", orders.length],
          ["Pending Orders", pending],
          ["Delivered Orders", delivered],
          [
            "Total Order Value",
            "₹" + orderValue.toLocaleString("en-IN")
          ],
          ["Available Stock", stock]

        ].map(([label, value]) => (

          <div
            className="order-card stat-card"
            key={label}
          >
            <p>{label}</p>
            <h2>{value}</h2>
          </div>

        ))}

      </div>

      {/* Order Management */}

      <div className="order-card">

        <h2>Manage Customer Orders</h2>

        <div className="table-scroll">

          <table className="admin-table">

            <thead>
              <tr>
                <th>Order ID</th>
                <th>Customer</th>
                <th>Amount</th>
                <th>Payment</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>

              {orders.map(order => (

                <tr key={order.id}>

                  <td>#{order.id}</td>

                  <td>Customer #{order.userId}</td>

                  <td>
                    ₹{Number(order.totalAmount)
                      .toLocaleString("en-IN")}
                  </td>

                  <td>
                    {paymentLabels[order.paymentMethod] ||
                      order.paymentMethod ||
                      "Unknown"}
                  </td>

                  <td>
                    <span className="order-status">
                      {order.status.replaceAll("_", " ")}
                    </span>
                  </td>

                  <td>

                    {order.status === "PENDING" &&
                    order.paymentMethod === "RAZORPAY" ? (

                      <span style={{
                        color: "#b45309",
                        fontWeight: 600
                      }}>
                        Awaiting Payment
                      </span>

                    ) : nextStatus[order.status] &&
                      (order.paymentMethod === "COD" ||
                       order.paymentStatus === "PAID") ? (

                      <button
                        className="order-button"
                        disabled={updating === order.id}
                        onClick={() =>
                          changeStatus(
                            order.id,
                            nextStatus[order.status]
                          )
                        }
                      >
                        {updating === order.id
                          ? "Updating..."
                          : nextStatus[order.status]
                              .replaceAll("_", " ")}
                      </button>

                    ) : order.status === "CANCELLED" ? (

                      <span style={{
                        color: "#dc2626",
                        fontWeight: 600
                      }}>
                        Cancelled
                      </span>

                    ) : order.status === "DELIVERED" ? (

                      <span style={{
                        color: "#16a34a",
                        fontWeight: 600
                      }}>
                        Completed
                      </span>

                    ) : (

                      <span>No Action</span>

                    )}

                  </td>

                </tr>

              ))}

            </tbody>

          </table>

        </div>

        {!loading && orders.length === 0 && (
          <p>No orders available.</p>
        )}

      </div>

      {/* Payment Management */}

      <AdminPaymentManager />

      {/* Product Management */}

      <AdminProductManager
        products={products}
        onRefresh={loadDashboard}
      />

      {/* Customer Management */}

      <AdminCustomerManager />

    </div>
  );
}
