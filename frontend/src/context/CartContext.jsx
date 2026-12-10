// CartContext.jsx
// The shopping cart must be available on MANY pages: the navbar badge,
// product cards, the cart page and checkout. Passing it down through props
// from component to component would be messy ("prop drilling").
//
// React Context solves this: we create the cart state ONCE here, wrap the
// whole app in <CartProvider>, and any component can read or change the
// cart with the useCart() hook.
//
// We use useReducer instead of useState because the cart has several kinds
// of changes (add, update, remove, clear). A reducer keeps all of that
// logic in one predictable function.
import { createContext, useContext, useEffect, useMemo, useReducer } from 'react';

const CartContext = createContext(null);
const STORAGE_KEY = 'nexora_cart';

// ---------- Reducer ----------
// A reducer takes the current state and an "action" (what happened)
// and returns the NEW state. It must never modify the old state directly;
// it always returns new arrays/objects. That is how React detects changes.
function cartReducer(state, action) {
  switch (action.type) {
    case 'ADD_ITEM': {
      const { product, quantity } = action.payload;
      const existing = state.items.find((item) => item.id === product.id);
      if (existing) {
        // Product already in cart: increase its quantity (but not above stock).
        return {
          ...state,
          items: state.items.map((item) =>
            item.id === product.id
              ? { ...item, quantity: Math.min(item.quantity + quantity, product.stock) }
              : item
          ),
        };
      }
      // New product: add it with only the fields the cart needs.
      const newItem = {
        id: product.id,
        name: product.name,
        brand: product.brand,
        price: product.price,
        category: product.category,
        imageUrl: product.imageUrl,
        stock: product.stock,
        quantity: Math.min(quantity, product.stock),
      };
      return { ...state, items: [...state.items, newItem] };
    }

    case 'UPDATE_QUANTITY': {
      const { id, quantity } = action.payload;
      return {
        ...state,
        items: state.items
          .map((item) =>
            item.id === id ? { ...item, quantity: Math.min(quantity, item.stock) } : item
          )
          .filter((item) => item.quantity > 0), // quantity 0 removes the item
      };
    }

    case 'REMOVE_ITEM':
      return { ...state, items: state.items.filter((item) => item.id !== action.payload.id) };

    case 'CLEAR_CART':
      return { ...state, items: [] };

    default:
      return state;
  }
}

// Reads a saved cart from the browser's localStorage so the cart
// survives a page refresh. try/catch protects against broken saved data.
function loadInitialState() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    return saved ? { items: JSON.parse(saved) } : { items: [] };
  } catch {
    return { items: [] };
  }
}

// ---------- Provider component ----------
// Wraps the app and makes the cart available to every child component.
export function CartProvider({ children }) {
  // useReducer(reducer, initialArg, initFunction)
  const [state, dispatch] = useReducer(cartReducer, undefined, loadInitialState);

  // useEffect runs after every change to state.items and saves the cart.
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state.items));
    } catch {
      // Storage can be unavailable (private mode). The cart still works in memory.
    }
  }, [state.items]);

  // useMemo recalculates these values only when the items change.
  const value = useMemo(() => {
    const itemCount = state.items.reduce((sum, item) => sum + item.quantity, 0);
    const subtotal = state.items.reduce((sum, item) => sum + item.price * item.quantity, 0);

    return {
      items: state.items,
      itemCount,
      subtotal,
      addToCart: (product, quantity = 1) =>
        dispatch({ type: 'ADD_ITEM', payload: { product, quantity } }),
      updateQuantity: (id, quantity) =>
        dispatch({ type: 'UPDATE_QUANTITY', payload: { id, quantity } }),
      removeFromCart: (id) => dispatch({ type: 'REMOVE_ITEM', payload: { id } }),
      clearCart: () => dispatch({ type: 'CLEAR_CART' }),
      isInCart: (id) => state.items.some((item) => item.id === id),
    };
  }, [state.items]);

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

// ---------- Custom hook ----------
// Components call useCart() instead of useContext(CartContext).
// It also gives a clear error if someone forgets the <CartProvider>.
export function useCart() {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error('useCart must be used inside <CartProvider>');
  }
  return context;
}
