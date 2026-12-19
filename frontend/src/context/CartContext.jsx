
import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useReducer,
  useCallback
} from 'react';

const CartContext = createContext(null);

const STORAGE_KEY = 'nexora_cart';

function cartReducer(state, action) {
  switch (action.type) {

    case 'ADD_ITEM': {
      const { product, quantity } = action.payload;

      const stock = Number(product.stock);
      const requested = Number(quantity);

      if (
        !Number.isInteger(stock) ||
        !Number.isInteger(requested) ||
        stock <= 0 ||
        requested <= 0
      ) {
        return state;
      }

      const existing = state.items.find(
        item => item.id === product.id
      );

      const previousQuantity = existing?.quantity ?? 0;

      const nextQuantity = Math.min(
        previousQuantity + requested,
        stock
      );

      // Do not display a false success notification
      // when the available stock limit is reached.
      if (nextQuantity <= previousQuantity) {
        return state;
      }

      const nextItems = existing
        ? state.items.map(item =>
            item.id === product.id
              ? {
                  ...item,
                  stock,
                  quantity: nextQuantity
                }
              : item
          )
        : [
            ...state.items,
            {
              id: product.id,
              name: product.name,
              brand: product.brand,
              price: product.price,
              category: product.category,
              imageUrl: product.imageUrl,
              stock,
              quantity: nextQuantity
            }
          ];

      const notificationId =
        state.notificationSequence + 1;

      return {
        ...state,
        items: nextItems,

        notificationSequence: notificationId,

        notification: {
          id: notificationId,
          name: product.name,
          quantity: nextQuantity - previousQuantity
        }
      };
    }

    case 'UPDATE_QUANTITY': {
      const { id, quantity } = action.payload;

      return {
        ...state,
        items: state.items
          .map(item =>
            item.id === id
              ? {
                  ...item,
                  quantity: Math.min(quantity, item.stock)
                }
              : item
          )
          .filter(item => item.quantity > 0)
      };
    }

    case 'REMOVE_ITEM':
      return {
        ...state,
        items: state.items.filter(
          item => item.id !== action.payload.id
        )
      };

    case 'CLEAR_CART':
      return {
        ...state,
        items: [],
        notification: null
      };

    case 'DISMISS_NOTIFICATION':
      if (state.notification?.id !== action.payload.id) {
        return state;
      }

      return {
        ...state,
        notification: null
      };

    default:
      return state;
  }
}

function loadInitialState() {
  let items = [];

  try {
    const saved = localStorage.getItem(STORAGE_KEY);

    const parsed = saved ? JSON.parse(saved) : [];

    if (Array.isArray(parsed)) {
      items = parsed;
    }
  } catch {
    items = [];
  }

  return {
    items,
    notification: null,
    notificationSequence: 0
  };
}

export function CartProvider({ children }) {
  const [state, dispatch] = useReducer(
    cartReducer,
    undefined,
    loadInitialState
  );

  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify(state.items)
      );
    } catch {
      // Cart remains available in memory.
    }
  }, [state.items]);

  const dismissNotification = useCallback(id => {
    dispatch({
      type: 'DISMISS_NOTIFICATION',
      payload: { id }
    });
  }, []);

  const value = useMemo(() => {
    const itemCount = state.items.reduce(
      (sum, item) => sum + item.quantity,
      0
    );

    const subtotal = state.items.reduce(
      (sum, item) => sum + item.price * item.quantity,
      0
    );

    return {
      items: state.items,
      itemCount,
      subtotal,

      notification: state.notification,
      dismissNotification,

      addToCart: (product, quantity = 1) =>
        dispatch({
          type: 'ADD_ITEM',
          payload: { product, quantity }
        }),

      updateQuantity: (id, quantity) =>
        dispatch({
          type: 'UPDATE_QUANTITY',
          payload: { id, quantity }
        }),

      removeFromCart: id =>
        dispatch({
          type: 'REMOVE_ITEM',
          payload: { id }
        }),

      clearCart: () =>
        dispatch({
          type: 'CLEAR_CART'
        }),

      isInCart: id =>
        state.items.some(item => item.id === id)
    };
  }, [
    state.items,
    state.notification,
    dismissNotification
  ]);

  return (
    <CartContext.Provider value={value}>
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  const context = useContext(CartContext);

  if (!context) {
    throw new Error(
      'useCart must be used inside <CartProvider>'
    );
  }

  return context;
}
