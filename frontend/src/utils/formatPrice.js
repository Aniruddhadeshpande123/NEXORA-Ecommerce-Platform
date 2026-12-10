// formatPrice.js
// Turns a number like 12999 into a nicely formatted price "₹12,999".
// Intl.NumberFormat is built into JavaScript, so no library is needed.
// 'en-IN' uses Indian digit grouping (1,00,000) and 'INR' adds the ₹ symbol.
const formatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 0,
});

export function formatPrice(amount) {
  return formatter.format(amount);
}
