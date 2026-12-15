
import { useEffect, useState } from "react";
import {
  getCustomers,
  searchCustomers
} from "../api/customerService";

export default function AdminCustomerManager() {

  const [customers, setCustomers] = useState([]);
  const [keyword, setKeyword] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  async function loadCustomers(search = "") {
    setLoading(true);
    setError("");

    try {
      const data = search.trim()
        ? await searchCustomers(search.trim())
        : await getCustomers();

      setCustomers(data);

    } catch {
      setError("Unable to load customers.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadCustomers();
  }, []);

  function handleSearch(event) {
    event.preventDefault();
    loadCustomers(keyword);
  }

  function handleReset() {
    setKeyword("");
    loadCustomers();
  }

  return (
    <div className="order-card">

      <h2>Customer Management</h2>

      <p className="order-muted">
        View and search registered NEXORA customers.
      </p>

      <form
        onSubmit={handleSearch}
        style={{
          display: "flex",
          flexWrap: "wrap",
          gap: "12px",
          margin: "20px 0"
        }}
      >
        <input
          type="search"
          placeholder="Search by name or email..."
          value={keyword}
          onChange={event =>
            setKeyword(event.target.value)
          }
          style={{
            flex: "1 1 240px",
            padding: "12px",
            border: "1px solid #d1d5db",
            borderRadius: "8px"
          }}
        />

        <button
          type="submit"
          className="order-button"
          disabled={loading}
        >
          Search
        </button>

        <button
          type="button"
          className="order-button"
          onClick={handleReset}
          disabled={loading}
        >
          Reset
        </button>

      </form>

      {loading && <p>Loading customers...</p>}

      {error && (
        <p className="order-error">{error}</p>
      )}

      {!loading && !error && (
        <>
          <p className="order-muted">
            Showing {customers.length} customers
          </p>

          <div className="table-scroll">
            <table className="admin-table">

              <thead>
                <tr>
                  <th>Customer ID</th>
                  <th>Full Name</th>
                  <th>Email Address</th>
                  <th>Role</th>
                </tr>
              </thead>

              <tbody>
                {customers.map(customer => (
                  <tr key={customer.id}>
                    <td>#{customer.id}</td>
                    <td>{customer.name}</td>
                    <td>{customer.email}</td>
                    <td>
                      <span className="order-status">
                        {customer.role}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>

            </table>
          </div>

          {customers.length === 0 && (
            <p>No customers found.</p>
          )}
        </>
      )}

    </div>
  );
}
