// QuantitySelector.jsx – a small  [ − ]  2  [ + ]  control.
// Used on the Product details page and on every row of the Cart page.
//
// Props (inputs from the parent component):
//   value     – the current quantity (a number)
//   onChange  – a function the parent gives us; we call it with the new number
//   min / max – the lowest and highest allowed quantity (max = stock)
//   size      – 'md' (default) or 'sm' for a smaller version in the cart
//
// This component does NOT store the quantity itself. The parent owns the
// value and passes it in. This pattern is called a "controlled component".
import { FiMinus, FiPlus } from 'react-icons/fi';
import './QuantitySelector.css';

function QuantitySelector({ value, onChange, min = 1, max = 99, size = 'md' }) {
  const decrease = () => onChange(Math.max(min, value - 1)); // never below min
  const increase = () => onChange(Math.min(max, value + 1)); // never above max

  return (
    <div className={`qty qty--${size}`}>
      <button
        type="button"
        className="qty__btn"
        onClick={decrease}
        disabled={value <= min} // greyed out when we can't go lower
        aria-label="Decrease quantity"
      >
        <FiMinus />
      </button>

      {/* aria-live tells screen readers to announce the new number */}
      <span className="qty__value" aria-live="polite">
        {value}
      </span>

      <button
        type="button"
        className="qty__btn"
        onClick={increase}
        disabled={value >= max}
        aria-label="Increase quantity"
      >
        <FiPlus />
      </button>
    </div>
  );
}

export default QuantitySelector;
