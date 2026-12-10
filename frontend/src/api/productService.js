
import axiosClient from './axiosClient';

// Get all products
export async function getProducts(params = {}) {
  const response = await axiosClient.get('/products', { params });
  return response.data;
}

// Get product by ID
export async function getProductById(id) {
  const response = await axiosClient.get(`/products/${id}`);
  return response.data;
}

// Get categories
export async function getCategories() {
  const response = await axiosClient.get('/categories');
  return response.data;
}

// Admin: Add product
export async function createProduct(product) {
  const response = await axiosClient.post('/products', product);
  return response.data;
}

// Admin: Update product
export async function updateProduct(id, product) {
  const response = await axiosClient.put(`/products/${id}`, product);
  return response.data;
}

// Admin: Delete product
export async function deleteProduct(id) {
  await axiosClient.delete(`/products/${id}`);
}
