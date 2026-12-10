
import { useState, useRef, useEffect } from "react";
import {
  createProduct,
  updateProduct,
  deleteProduct
} from "../api/productService";

const categories = [
  "smartphones",
  "laptops",
  "audio",
  "wearables",
  "cameras",
  "home-living"
];

const emptyForm = {
  name: "",
  brand: "",
  category: "smartphones",
  description: "",
  price: "",
  originalPrice: "",
  rating: 0,
  reviewCount: 0,
  stock: "",
  badge: "",
  featured: false,
  imageUrl: ""
};

export default function AdminProductManager({
  products,
  onRefresh
}) {
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("");
  const [form, setForm] = useState({ ...emptyForm });
  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const formRef = useRef(null);

  useEffect(() => {
    if (showForm && formRef.current) {
      formRef.current.scrollIntoView({
        behavior: "smooth",
        block: "center"
      });
    }
  }, [showForm, editingId]);

  const filteredProducts = products.filter(product => {
    const query = search.toLowerCase().trim();

    const matchesSearch =
      `${product.name} ${product.brand}`
        .toLowerCase()
        .includes(query);

    const matchesCategory =
      !category || product.category === category;

    return matchesSearch && matchesCategory;
  });

  function openAddForm() {
    setEditingId(null);
    setForm({ ...emptyForm });
    setShowForm(true);
    setError("");
    setMessage("");
  }

  function openEditForm(product) {
    setEditingId(product.id);

    setForm({
      name: product.name ?? "",
      brand: product.brand ?? "",
      category: product.category,
      description: product.description ?? "",
      price: product.price ?? "",
      originalPrice: product.originalPrice ?? "",
      rating: product.rating ?? 0,
      reviewCount: product.reviewCount ?? 0,
      stock: product.stock ?? 0,
      badge: product.badge ?? "",
      featured: Boolean(product.featured),
      imageUrl: product.imageUrl ?? ""
    });

    setShowForm(true);
    setError("");
    setMessage("");
  }

  function handleChange(event) {
    const { name, value, checked, type } = event.target;

    setForm(previous => ({
      ...previous,
      [name]: type === "checkbox" ? checked : value
    }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setMessage("");

    const payload = {
      ...form,
      name: form.name.trim(),
      brand: form.brand.trim(),
      description: form.description.trim(),
      price: Number(form.price),
      originalPrice: Number(
        form.originalPrice || form.price
      ),
      stock: Number(form.stock),
      rating: Number(form.rating),
      reviewCount: Number(form.reviewCount),
      imageUrl: form.imageUrl.trim() || null
    };

    try {
      if (payload.originalPrice < payload.price) {
        throw new Error(
          "Original price cannot be below selling price."
        );
      }

      if (editingId !== null) {
        await updateProduct(editingId, payload);
        setMessage("Product updated successfully.");
      } else {
        await createProduct(payload);
        setMessage("Product added successfully.");
      }

      setShowForm(false);
      setEditingId(null);
      setForm({ ...emptyForm });

      await onRefresh();

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Unable to save product."
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(product) {
    const confirmed = window.confirm(
      `Delete ${product.name}? This cannot be undone.`
    );

    if (!confirmed) return;

    setSaving(true);
    setError("");
    setMessage("");

    try {
      await deleteProduct(product.id);

      if (editingId === product.id) {
        setShowForm(false);
        setEditingId(null);
      }

      setMessage("Product deleted successfully.");
      await onRefresh();

    } catch (err) {
      setError(
        err.response?.data?.message ||
        "Unable to delete product. It may be linked to an existing order."
      );
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="order-card admin-products">

      <div className="admin-product-header">
        <div>
          <h2>Product Management</h2>
          <p className="order-muted">
            Manage your NEXORA product catalogue.
          </p>
        </div>

        <button
          className="order-button"
          disabled={saving}
          onClick={openAddForm}
        >
          + Add Product
        </button>
      </div>

      {error && (
        <p className="order-error" role="alert">
          {error}
        </p>
      )}

      {message && (
        <p className="admin-success" role="status">
          {message}
        </p>
      )}

      {showForm && (
        <form
          ref={formRef}
          className="admin-product-form"
          onSubmit={handleSubmit}
        >
          <h2>
            {editingId !== null
              ? "Edit Product"
              : "Add New Product"}
          </h2>

          <div className="admin-form-grid">

            {[
              ["name", "Product Name", "text", 150],
              ["brand", "Brand", "text", 80],
              ["price", "Selling Price (₹)", "number"],
              ["originalPrice", "Original Price (₹)", "number"],
              ["stock", "Available Stock", "number"],
              ["badge", "Badge", "text", 40],
              ["rating", "Rating (0–5)", "number"],
              ["reviewCount", "Review Count", "number"]
            ].map(([name, label, type, maxLength]) => (
              <div key={name}>
                <label htmlFor={`product-${name}`}>
                  {label}
                </label>

                <input
                  id={`product-${name}`}
                  name={name}
                  type={type}
                  value={form[name]}
                  onChange={handleChange}
                  maxLength={maxLength}
                  min={
                    type === "number"
                      ? ["price", "originalPrice"].includes(name)
                        ? 0.01
                        : 0
                      : undefined
                  }
                  max={name === "rating" ? 5 : undefined}
                  step={
                    ["price", "originalPrice", "rating"]
                      .includes(name)
                      ? "0.01"
                      : type === "number"
                        ? "1"
                        : undefined
                  }
                  required={
                    ["name", "brand", "price", "stock"]
                      .includes(name)
                  }
                />
              </div>
            ))}

            <div>
              <label htmlFor="product-category">
                Category
              </label>

              <select
                id="product-category"
                name="category"
                value={form.category}
                onChange={handleChange}
                required
              >
                {categories.map(item => (
                  <option key={item} value={item}>
                    {item}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label htmlFor="product-imageUrl">
                Image URL / Local Path
              </label>

              <input
                id="product-imageUrl"
                name="imageUrl"
                value={form.imageUrl}
                onChange={handleChange}
                maxLength={500}
                placeholder="/images/products/..."
              />
            </div>

          </div>

          <label htmlFor="product-description">
            Description
          </label>

          <textarea
            id="product-description"
            name="description"
            value={form.description}
            onChange={handleChange}
            maxLength={1000}
            required
          />

          <label className="admin-checkbox">
            <input
              type="checkbox"
              name="featured"
              checked={form.featured}
              onChange={handleChange}
            />
            Featured Product
          </label>

          <button
            className="order-button"
            type="submit"
            disabled={saving}
          >
            {saving
              ? "Saving..."
              : editingId !== null
                ? "Update Product"
                : "Save Product"}
          </button>

          <button
            className="order-button secondary-button"
            type="button"
            disabled={saving}
            onClick={() => setShowForm(false)}
          >
            Cancel
          </button>

        </form>
      )}

      <div className="admin-product-filters">
        <input
          type="search"
          aria-label="Search products"
          placeholder="Search product or brand..."
          value={search}
          onChange={event => setSearch(event.target.value)}
        />

        <select
          aria-label="Filter by category"
          value={category}
          onChange={event => setCategory(event.target.value)}
        >
          <option value="">All Categories</option>

          {categories.map(item => (
            <option key={item} value={item}>
              {item}
            </option>
          ))}
        </select>
      </div>

      <p className="order-muted">
        Showing {filteredProducts.length} of {products.length} products
      </p>

      <div className="table-scroll">
        <table className="admin-table product-management-table">

          <thead>
            <tr>
              <th>ID</th>
              <th>Product</th>
              <th>Category</th>
              <th>Price</th>
              <th>Stock</th>
              <th>Featured</th>
              <th>Actions</th>
            </tr>
          </thead>

          <tbody>
            {filteredProducts.map(product => (
              <tr key={product.id}>

                <td>#{product.id}</td>

                <td>
                  <div className="admin-product-cell">
                    {product.imageUrl && (
                      <img
                        src={product.imageUrl}
                        alt=""
                        loading="lazy"
                      />
                    )}

                    <div>
                      <strong>{product.name}</strong>
                      <small>{product.brand}</small>
                    </div>
                  </div>
                </td>

                <td>{product.category}</td>

                <td>
                  ₹{Number(product.price)
                    .toLocaleString("en-IN")}
                </td>

                <td>
                  <span className={
                    product.stock === 0
                      ? "stock-empty"
                      : product.stock <= 5
                        ? "stock-low"
                        : "stock-good"
                  }>
                    {product.stock === 0
                      ? "Out of stock"
                      : `${product.stock} units`}
                  </span>
                </td>

                <td>
                  {product.featured ? "Yes" : "No"}
                </td>

                <td>
                  <div className="admin-product-actions">
                    <button
                      type="button"
                      className="admin-edit-button"
                      disabled={saving}
                      onClick={() => openEditForm(product)}
                    >
                      Edit
                    </button>

                    <button
                      className="admin-delete-button"
                      disabled={saving}
                      onClick={() => handleDelete(product)}
                    >
                      Delete
                    </button>
                  </div>
                </td>

              </tr>
            ))}
          </tbody>

        </table>
      </div>

      {filteredProducts.length === 0 && (
        <p className="order-muted">
          No matching products found.
        </p>
      )}

    </section>
  );
}
